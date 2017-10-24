package e2c.tests;

import e2c.E2Compiler;
import e2c.errors.middleend.InvalidIRException;
import e2c.errors.middleend.InvalidIRInstructionException;
import e2c.frontend.ast.Program;
import e2c.frontend.parser.E2Parser;
import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.RealValue;
import e2c.info.SourceInfo;
import e2c.middleend.interpreter.Interpreter;
import e2c.middleend.interpreter.LibraryImplementation;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.visitors.IRSanitizer;
import e2c.tests.util.TestUtil;
import e2c.util.FileUtil;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Executes the test cases for the IR generation pass (a.k.a. milestone 4).
 */
@RunWith(Parameterized.class)
public final class IRGeneratorTest {

  private static final String[] resourcePaths = {
      "/programs",
      "/programs_real",
  };

  /**
   * Generates the list of test cases that should be executed.
   *
   * @return              the list of test cases that should be executed
   * @throws IOException  if some IO operation fails
   */
  @Parameters(name = "{0} -- {1}")
  public static final List<String[]> testData() throws IOException {
    final List<String[]> testPrograms = new ArrayList<String[]>();

    for (final String resourcePath : resourcePaths) {
      TestUtil.findTestPrograms(resourcePath, testPrograms);
    }

    return testPrograms;
  }

  // ==========================================================

  private final String resourceNameProgram;
  private final String resourceNameSubDirectory;

  /**
   * Creates a new instance that represents a single test case.
   *
   * @param resourceNameProgram       the name of the input program
   * @param resourceNameSubDirectory  the name of the directory that contains additional test data
   *                                  (input, output, exit code)
   */
  public IRGeneratorTest(final String resourceNameProgram, final String resourceNameSubDirectory) {
    this.resourceNameProgram = resourceNameProgram;
    this.resourceNameSubDirectory = resourceNameSubDirectory;
  }

  private static final class TestLibraryImplementation implements LibraryImplementation {

    private final Scanner inputScanner;
    private final BufferedReader inputReader;

    private final StringBuilder outputBuilder;

    private int timeCounter;

    public TestLibraryImplementation(final File inputFile) throws Throwable {
      this.inputReader = new BufferedReader(new FileReader(inputFile));
      this.inputScanner = new Scanner(this.inputReader);

      this.outputBuilder = new StringBuilder();
      this.timeCounter = 130391;
    }

    @Override
    public final IntValue writeChar(final IntValue value) {
      final char character = value.toChar();
      this.outputBuilder.append(character);

      return IntValue.ONE;
    }

    @Override
    public final IntValue readChar() {
      try {
        this.inputScanner.useDelimiter("");
        if (this.inputScanner.hasNext()) {
          final long characterValue = this.inputScanner.next().charAt(0);
          this.inputScanner.reset();

          return IntValue.valueOf(characterValue);
        } else {
          this.inputScanner.reset();

          fail("no more character to read");
          return IntValue.ZERO;
        }
      } catch (final Throwable throwable) {
        fail("unable to read next character: " + throwable.getMessage());
        return IntValue.ZERO;
      }
    }

    @Override
    public final IntValue writeInt(final IntValue value) {
      final String string = value.toString();
      this.outputBuilder.append(string);

      return IntValue.valueOf(string.length());
    }

    @Override
    public final IntValue readInt() {
      if (this.inputScanner.hasNextLong()) {
        final long value = this.inputScanner.nextLong();
        return IntValue.valueOf(value);
      } else {
        fail("no more int to read");
        return IntValue.ZERO;
      }
    }

    @Override
    public final IntValue writeReal(final RealValue value) {
      final String string = value.toString();
      this.outputBuilder.append(string);

      return IntValue.valueOf(string.length());
    }

    @Override
    public final RealValue readReal() {
      if (this.inputScanner.hasNextDouble()) {
        return RealValue.valueOf(this.inputScanner.nextDouble());
      } else {
        fail("no more real to read");
        return RealValue.ZERO;
      }
    }

    @Override
    public final IntValue exit(final IntValue value) {
      // do nothing -- exiting the program is handled in the interpreter
      return value;
    }

    @Override
    public final IntValue time() {
      return IntValue.valueOf(++this.timeCounter);
    }

    public final String getOutput() {
      return this.outputBuilder.toString();
    }

  }

  private static final byte getExpectedExitCode(final File resourceExitCode) {
    final String fileContent = FileUtil.readFile(resourceExitCode);
    return (byte) Integer.parseInt(fileContent.trim());
  }

  /**
   * Executes a single test case for the IR generation pass.
   *
   * @throws Throwable  if something fails
   */
  @Test
  public final void testIRGenerator() throws Throwable {
    final File fileCode = TestUtil.getResourceFile(this.resourceNameProgram);
    final SourceInfo sourceInfo = new SourceInfo(fileCode.getAbsolutePath());

    final E2Parser parser = E2Parser.constructParser(fileCode, sourceInfo);
    final Program program = parser.parseProgram();

    final File inputFile = TestUtil.getResourceFile(this.resourceNameSubDirectory + "/input");
    final File outputFile = TestUtil.getResourceFile(this.resourceNameSubDirectory + "/output");
    final File exitCodeFile = TestUtil.getResourceFile(this.resourceNameSubDirectory + "/exitcode");

    // constant folding
    E2Compiler.performConstantFolding(program);

    // type and name analysis
    E2Compiler.performNameAnalysis(program);
    E2Compiler.performTypeAnalysis(program);

    // generate IR code
    final IRProgram irProgram = E2Compiler.translateToIRProgram(program);

    try {
      final IRSanitizer irSanitizer = new IRSanitizer();
      irSanitizer.sanitize(irProgram);
    } catch (final InvalidIRInstructionException exception) {
      fail("generated IR instruction is invalid: " + exception.getInvalidInstruction() + ": "
          + exception.getMessage());
    } catch (final InvalidIRException exception) {
      fail("generated IR is invalid: " + exception.getMessage());
    }

    final Interpreter interpreter = new Interpreter();
    final TestLibraryImplementation library = new TestLibraryImplementation(inputFile);

    final byte actualExitCode = interpreter.interpret(irProgram, library).toByte();
    final byte expectedExitCode = getExpectedExitCode(exitCodeFile);

    assertEquals("wrong exit code", expectedExitCode, actualExitCode);

    final String expectedOutput = FileUtil.readFile(outputFile);
    final String actualOutput = library.getOutput();

    assertEquals("wrong program output", expectedOutput, actualOutput);
  }

}

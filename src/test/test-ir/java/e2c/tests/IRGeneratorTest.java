package e2c.tests;

import e2c.E2Compiler;
import e2c.errors.middleend.InvalidIRException;
import e2c.errors.middleend.InvalidIRInstructionException;
import e2c.frontend.ast.Program;
import e2c.frontend.parser.E2Parser;
import e2c.info.SourceInfo;
import e2c.middleend.interpreter.Interpreter;
import e2c.middleend.interpreter.DefaultLibraryImplementation;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.visitors.IRSanitizer;
import e2c.tests.util.TestUtil;
import e2c.util.io.SafeReader;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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

  private static final byte getExpectedExitCode(final File resourceExitCode) {
    final String fileContent = SafeReader.readFile(resourceExitCode);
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
    final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    final DefaultLibraryImplementation library =
        new DefaultLibraryImplementation(inputFile, outputStream);

    final byte actualExitCode = interpreter.interpret(irProgram, library).toByte();
    final byte expectedExitCode = getExpectedExitCode(exitCodeFile);

    assertEquals("wrong exit code", expectedExitCode, actualExitCode);

    final String expectedOutput = SafeReader.readFile(outputFile);
    final String actualOutput = outputStream.toString();

    assertEquals("wrong program output", expectedOutput, actualOutput);
  }

}

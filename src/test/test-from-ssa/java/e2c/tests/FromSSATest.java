package e2c.tests;

import e2c.frontend.parser.IRParser;
import e2c.info.SourceInfo;
import e2c.middleend.interpreter.DefaultLibraryImplementation;
import e2c.middleend.interpreter.Interpreter;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.visitors.IRSanitizer;
import e2c.middleend.optimizer.OptimizationPass;
import e2c.middleend.optimizer.Optimizer;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Executes the test cases for the SSA back transformation pass.
 */
@RunWith(Parameterized.class)
public final class FromSSATest {

  private static final String PASS_NAME_SSA_BACKTRANSFORMATION = "from-ssa";

  private static final String[] resourcePaths = {
      "/ssa/from-ssa",
  };

  /**
   * Generates the list of test cases that should be executed.
   *
   * @return              the list of test cases that should be executed
   * @throws IOException  if some IO operation fails
   */
  @Parameters(name = "{0}")
  public static final List<String[]> testData() throws IOException {
    final List<String[]> testParameters = new ArrayList<String[]>();

    for (final String resourcePath : resourcePaths) {
      TestUtil.findTestPrograms(resourcePath, "ir", true, testParameters);
    }

    return testParameters;
  }


  // ==========================================================


  private final String resourceNameInputFile;
  private final String resourceNameSubDirectory;

  /**
   * Creates a new instance that represents a single test case.
   *
   * @param resourceNameInputFile     the name of the input program
   * @param resourceNameSubDirectory  the name of the directory that contains additional test data
   */
  public FromSSATest(final String resourceNameInputFile, final String resourceNameSubDirectory) {
    this.resourceNameInputFile = resourceNameInputFile;
    this.resourceNameSubDirectory = resourceNameSubDirectory;
  }

  /**
   * Executes a single test case for the SSA back transformation pass.
   *
   * @throws Throwable  if something fails
   */
  @Test
  public final void testFromSSA() throws Throwable {
    assertTrue("SSA back transformation not implemented (or registered) yet",
        Optimizer.hasOptimizationPass(PASS_NAME_SSA_BACKTRANSFORMATION));

    final File fileCode = TestUtil.getResourceFile(this.resourceNameInputFile);
    final SourceInfo sourceInfo = new SourceInfo(fileCode.getAbsolutePath());

    final IRParser parser = IRParser.constructParser(fileCode, sourceInfo);
    final IRProgram program = parser.parseProgram();

    final OptimizationPass ssaBackTransformationPass =
        Optimizer.createOptimizationPass(PASS_NAME_SSA_BACKTRANSFORMATION);
    ssaBackTransformationPass.optimize(program);

    // check that IR code is still valid
    {
      final IRSanitizer irSanitizer = new IRSanitizer();
      irSanitizer.sanitize(program);
    }

    // check that all phi instructions have been removed
    {
      for (final IRFunction function : program.getFunctions()) {
        assertPhiInstructionsRemoved(function);
      }
    }

    // check that the program executes correctly
    {
      final File inputFile =
          TestUtil.getResourceFile(this.resourceNameSubDirectory + "/input");
      final File outputFile =
          TestUtil.getResourceFile(this.resourceNameSubDirectory + "/output");
      final File exitCodeFile =
          TestUtil.getResourceFile(this.resourceNameSubDirectory + "/exitcode");

      // a naive back transformation without further optimizations may introduce a lot of
      // isntructions which read uninitialized values -> do not warn
      final Interpreter interpreter = new Interpreter(Interpreter.UndefinedHandler.IGNORE);
      final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
      final DefaultLibraryImplementation library =
          new DefaultLibraryImplementation(inputFile, outputStream);

      final byte actualExitCode = interpreter.interpret(program, library).toByte();
      final byte expectedExitCode = getExpectedExitCode(exitCodeFile);

      assertEquals("wrong exit code", expectedExitCode, actualExitCode);

      final String expectedOutput = SafeReader.readFile(outputFile);
      final String actualOutput = outputStream.toString();

      assertEquals("wrong program output", expectedOutput, actualOutput);
    }
  }

  private static final byte getExpectedExitCode(final File resourceExitCode) {
    final String fileContent = SafeReader.readFile(resourceExitCode);
    return (byte) Integer.parseInt(fileContent.trim());
  }

  private static final void assertPhiInstructionsRemoved(final IRFunction function) {
    for (final IRInstruction instruction : function.getInstructions()) {
      assertFalse(
          String.format("function '%s' still contains a phi instruction '%s'",
              function.getName(), instruction.toString()),
          instruction instanceof IRInstruction.PHI);
    }
  }

}

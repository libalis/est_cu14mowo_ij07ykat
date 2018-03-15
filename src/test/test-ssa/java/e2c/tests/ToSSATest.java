package e2c.tests;

import e2c.frontend.parser.IRParser;
import e2c.info.SourceInfo;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IROperand;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.IRVariable;
import e2c.middleend.ir.visitors.IRSanitizer;
import e2c.middleend.optimizer.OptimizationPass;
import e2c.middleend.optimizer.Optimizer;
import e2c.tests.util.TestUtil;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Executes the test cases for the transformation to SSA.
 */
@RunWith(Parameterized.class)
public final class ToSSATest {

  private static final String PASS_NAME_SSA_TRANSFORMATION = "to-ssa";

  private static final String[] resourcePaths = {
      "/ssa/to-ssa",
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
      TestUtil.findTestPrograms(resourcePath, "ir", false, testParameters);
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
   * @param resourceNameSubDirectory  the name of the directory that contains the test program
   */
  public ToSSATest(final String resourceNameInputFile,
      final String resourceNameSubDirectory) {
    this.resourceNameInputFile = resourceNameInputFile;
    this.resourceNameSubDirectory = resourceNameSubDirectory;
  }

  /**
   * Executes a single test case for the SSA transformation pass.
   *
   * @throws Throwable  if something fails
   */
  @Test
  public final void testToSSA() throws Throwable {
    assertTrue("SSA transformation not implemented (or registered) yet",
        Optimizer.hasOptimizationPass(PASS_NAME_SSA_TRANSFORMATION));

    final File fileCode = TestUtil.getResourceFile(this.resourceNameInputFile);
    final SourceInfo sourceInfo = new SourceInfo(fileCode.getAbsolutePath());

    final IRParser parser = IRParser.constructParser(fileCode, sourceInfo);
    final IRProgram program = parser.parseProgram();

    final OptimizationPass ssaTransformationPass =
        Optimizer.createOptimizationPass(PASS_NAME_SSA_TRANSFORMATION);
    ssaTransformationPass.optimize(program);

    // check that IR code is still valid
    final IRSanitizer irSanitizer = new IRSanitizer();
    irSanitizer.sanitize(program);

    for (final IRFunction function : program.getFunctions()) {
      assertSSA(function);
    }
  }

  private static final void assertSSA(final IRFunction function) {
    final Set<IRVariable> ssaVariables = getSSAVariables(function);
    final Set<IRVariable> writtenVariables = new HashSet<>();

    for (final IRInstruction instruction : function.getInstructions()) {
      final IROperand[] writtenOperands = instruction.getWrittenOperands();

      for (final IROperand writtenOperand : writtenOperands) {
        if (writtenOperand instanceof IRVariable) {
          final IRVariable writtenVariable = (IRVariable) writtenOperand;

          if (ssaVariables.contains(writtenVariable)) {
            // variable should be in SSA form
            assertFalse(
                String.format("variable '%s' in function '%s' is written more than once",
                    writtenVariable, function.getName()),
                writtenVariables.contains(writtenVariable));

            writtenVariables.add(writtenVariable);
          }
        }
      }
    }
  }

  private static final Set<IRVariable> getSSAVariables(final IRFunction function) {
    final Set<IRVariable> ssaVariables = new HashSet<>();

    ssaVariables.addAll(function.getParameters());
    ssaVariables.addAll(function.getLocalVariables());
    ssaVariables.addAll(function.getVirtualRegisters());

    return ssaVariables;
  }

}

package e2c.tests;

import e2c.frontend.parser.IRParser;
import e2c.info.SourceInfo;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.optimizer.OptimizationPass;
import e2c.middleend.optimizer.Optimizer;
import e2c.middleend.optimizer.data.ControlFlowGraph;
import e2c.tests.util.ExpectedCFG;
import e2c.tests.util.TestData;
import e2c.tests.util.TestUtil;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Executes the test cases for the control flow graph construction pass.
 */
@RunWith(Parameterized.class)
public final class ControlFlowGraphTest {

  private static final String PASS_NAME_CFG_CONSTRUCTION = "build-cfg";

  private static final String[] resourcePaths = {
      "/control_flow",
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
      TestUtil.findTestResources(resourcePath, "ir", testParameters);
    }

    return testParameters;
  }


  // ==========================================================


  private final String resourceNameInputFile;
  private final String resourceNameTestData;

  /**
   * Creates a new instance that represents a single test case.
   *
   * @param resourceNameInputFile the name of the input program
   * @param resourceNameTestData  the file name of the test data file
   */
  public ControlFlowGraphTest(final String resourceNameInputFile,
      final String resourceNameTestData) {
    this.resourceNameInputFile = resourceNameInputFile;
    this.resourceNameTestData = resourceNameTestData;
  }

  /**
   * Executes a single test case for the control flow graph construction pass.
   *
   * @throws Throwable  if something fails
   */
  @Test
  public final void testControlFlowGraphConstruction() throws Throwable {
    assertTrue("CFG construction not implemented (or registered) yet",
        Optimizer.hasOptimizationPass(PASS_NAME_CFG_CONSTRUCTION));

    final File fileCode = TestUtil.getResourceFile(this.resourceNameInputFile);
    final SourceInfo sourceInfo = new SourceInfo(fileCode.getAbsolutePath());

    final File fileTestData = TestUtil.getResourceFile(this.resourceNameTestData);
    final TestData testData = TestUtil.readTestData(fileTestData);

    final Map<String, ExpectedCFG> expectedCFGs = testData.getExpectedCFGs();

    final IRParser parser = IRParser.constructParser(fileCode, sourceInfo);
    final IRProgram program = parser.parseProgram();

    final OptimizationPass cfgBuilder =
        Optimizer.createOptimizationPass(PASS_NAME_CFG_CONSTRUCTION);
    cfgBuilder.optimize(program);

    for (final IRFunction function : program.getFunctions()) {
      final String functionName = function.getName();

      final ControlFlowGraph actualCFG = function.getControlFlowGraph();

      assertNotNull(
          String.format("no CFG for function '%s' computed", functionName),
          actualCFG);

      assertTrue(
          String.format("no expected CFG for function '%s' available", functionName),
          expectedCFGs.containsKey(functionName));

      final ExpectedCFG expectedCFG = expectedCFGs.get(functionName);
      expectedCFG.assertMatch(actualCFG);
    }
  }

}

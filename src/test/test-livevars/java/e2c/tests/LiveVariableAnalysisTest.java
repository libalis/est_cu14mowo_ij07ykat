package e2c.tests;

import e2c.frontend.parser.IRParser;
import e2c.info.SourceInfo;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.IRVariable;
import e2c.middleend.optimizer.OptimizationPass;
import e2c.middleend.optimizer.Optimizer;
import e2c.middleend.optimizer.data.LiveVariables;
import e2c.tests.util.ExpectedDataFlowResults;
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
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Executes the test cases for the live variable analysis pass.
 */
@RunWith(Parameterized.class)
public final class LiveVariableAnalysisTest {

  private static final String PASS_NAME_LIVE_VARIABLES = "live-vars";
  private static final String YAML_KEY_LIVE_VARIABLES = "liveAfter";

  private static final String[] resourcePaths = {
      "/data_flow",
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
  public LiveVariableAnalysisTest(final String resourceNameInputFile,
      final String resourceNameTestData) {
    this.resourceNameInputFile = resourceNameInputFile;
    this.resourceNameTestData = resourceNameTestData;
  }

  /**
   * Executes a single test case for the live variable analysis pass.
   *
   * @throws Throwable  if something fails
   */
  @Test
  public final void testLiveVariableAnalysis() throws Throwable {
    assertTrue("live variable analysis not implemented (or registered) yet",
        Optimizer.hasOptimizationPass(PASS_NAME_LIVE_VARIABLES));

    final File fileCode = TestUtil.getResourceFile(this.resourceNameInputFile);
    final SourceInfo sourceInfo = new SourceInfo(fileCode.getAbsolutePath());

    final File fileTestData = TestUtil.getResourceFile(this.resourceNameTestData);
    final TestData testData = TestUtil.readTestData(fileTestData);

    final Map<String, List<ExpectedDataFlowResults>> expectedDataFlowResults =
        testData.getExpectedDataFlowResults();

    final IRParser parser = IRParser.constructParser(fileCode, sourceInfo);
    final IRProgram program = parser.parseProgram();

    final OptimizationPass liveVariableAnalysis =
        Optimizer.createOptimizationPass(PASS_NAME_LIVE_VARIABLES);
    liveVariableAnalysis.optimize(program);

    assertTrue("live variable analysis does not compute an instance of 'LiveVariables'",
        (liveVariableAnalysis.getAnalysisResult() instanceof LiveVariables));
    final LiveVariables liveVariables = (LiveVariables) liveVariableAnalysis.getAnalysisResult();

    for (final IRFunction function : program.getFunctions()) {
      final String functionName = function.getName();

      assertTrue(
          String.format("no expected data flow results for function '%s' available", functionName),
          expectedDataFlowResults.containsKey(functionName));

      final List<ExpectedDataFlowResults> expectedDataFlowResultsOfFunction =
          expectedDataFlowResults.get(functionName);

      assertEquals("number of instructions differs",
          expectedDataFlowResultsOfFunction.size(), TestUtil.numberOfInstructions(function));

      int index = 0;
      for (final IRInstruction instruction : function.getInstructions()) {
        final Set<IRVariable> actualResults = liveVariables.resultFor(instruction);

        assertNotNull(
            String.format("no live variables computed for instruction '%s' in function '%s'",
                instruction.toString(), functionName),
            actualResults);

        final ExpectedDataFlowResults expectedResults =
            expectedDataFlowResultsOfFunction.get(index);

        expectedResults.assertMatch(YAML_KEY_LIVE_VARIABLES, actualResults, functionName);

        ++index;
      }
    }
  }

}

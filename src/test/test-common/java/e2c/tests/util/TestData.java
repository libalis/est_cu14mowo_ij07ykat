package e2c.tests.util;

import e2c.info.SourcePosition;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Represents the test data (expected error positions, ...) that is stored in YAML files.
 */
public final class TestData {

  private static final String JSON_PARSER_RULE = "parserRule";
  private static final String JSON_EXPECTED_ERRORS = "expectedErrors";
  private static final String JSON_EXPECTED_AST = "expectedAST";
  private static final String JSON_EXPECTED_CFGS = "expectedCFGs";
  private static final String JSON_EXPECTED_DOMTREES = "expectedDomTrees";
  private static final String JSON_EXPECTED_LOOPS = "naturalLoops";
  private static final String JSON_EXPECTED_DATA_FLOW_RESULTS = "dataFlowResults";

  private String parserRule;
  private ExpectedAST expectedAST;
  private Map<String, ExpectedCFG> expectedCFGs;
  private Map<String, ExpectedDominatorTree> expectedDomTrees;
  private Map<String, Set<Set<String>>> expectedNaturalLoops;
  private Map<String, List<ExpectedDataFlowResults>> expectedDataFlowResults;
  private SourcePosition[] expectedErrorPositions;

  /**
   * Sets the parser rule (used by the Jackson library).
   *
   * @param parserRule  the parser rule
   */
  @JsonProperty(JSON_PARSER_RULE)
  public final void setParserRule(final String parserRule) {
    this.parserRule = parserRule;
  }

  /**
   * Sets the expected errors (used by the Jackson library).
   *
   * @param expectedErrors  the expected errors
   */
  @JsonProperty(JSON_EXPECTED_ERRORS)
  public final void setExpectedErrors(final int[][] expectedErrors) {
    // convert int arrays to SourcePositions
    if (expectedErrors == null) {
      this.expectedErrorPositions = new SourcePosition[0];
    } else {
      final int numberOfExpectedErrors = expectedErrors.length;
      this.expectedErrorPositions = new SourcePosition[numberOfExpectedErrors];

      for (int index = 0; index < numberOfExpectedErrors; ++index) {
        final int[] expectedError = expectedErrors[index];

        assert (expectedError != null);
        assert (expectedError.length == 2);

        final SourcePosition expectedErrorPosition = new SourcePosition(expectedError[0],
            expectedError[1]);
        this.expectedErrorPositions[index] = expectedErrorPosition;
      }
    }
  }

  /**
   * Sets the expected AST (used by the Jackson library).
   *
   * @param expectedAST the expected AST
   */
  @JsonProperty(JSON_EXPECTED_AST)
  public final void setExpectedAST(final ExpectedAST expectedAST) {
    this.expectedAST = expectedAST;
  }

  /**
   * Sets the expected CFGs (used by the Jackson library).
   *
   * @param expectedCFGs the expected CFGs
   */
  @JsonProperty(JSON_EXPECTED_CFGS)
  public final void setExpectedCFGs(final Map<String, ExpectedCFG> expectedCFGs) {
    this.expectedCFGs = expectedCFGs;
  }

  /**
   * Sets the expected dominator trees (used by the Jackson library).
   *
   * @param expectedDomTrees  the expected dominator trees
   */
  @JsonProperty(JSON_EXPECTED_DOMTREES)
  public final void setExpectedDomTrees(final Map<String, ExpectedDominatorTree> expectedDomTrees) {
    this.expectedDomTrees = expectedDomTrees;
  }

  /**
   * Sets the expected natural loops (used by the Jackson library).
   *
   * @param expectedNaturalLoops  the expected natural loops
   */
  @JsonProperty(JSON_EXPECTED_LOOPS)
  public final void setExpectedNaturalLoops(
      final Map<String, Set<Set<String>>> expectedNaturalLoops) {
    this.expectedNaturalLoops = expectedNaturalLoops;
  }

  /**
   * Sets the expected data flow results (used by the Jackson library).
   *
   * @param expectedDataFlowResults the expected data flow results
   */
  @JsonProperty(JSON_EXPECTED_DATA_FLOW_RESULTS)
  public final void setExpectedDataFlowResults(
      final Map<String, List<ExpectedDataFlowResults>> expectedDataFlowResults) {
    this.expectedDataFlowResults = expectedDataFlowResults;
  }

  /**
   * Returns the parser rule that should be used for parsing the test case.
   *
   * @return  the parser rule that should be used for parsing the test case
   */
  @JsonProperty(JSON_PARSER_RULE)
  public final String getParserRule() {
    return this.parserRule;
  }

  /**
   * Returns the expected error positions.
   *
   * @return  the expected error positions
   */
  @JsonProperty(JSON_EXPECTED_ERRORS)
  public final SourcePosition[] getExpectedErrorPositions() {
    return this.expectedErrorPositions;
  }

  /**
   * Returns the expected AST.
   *
   * @return  the expected AST
   */
  @JsonProperty(JSON_EXPECTED_AST)
  public final ExpectedAST getExpectedAST() {
    return this.expectedAST;
  }

  /**
   * Returns the expected CFGs.
   *
   * @return  the expected CFGs
   */
  @JsonProperty(JSON_EXPECTED_CFGS)
  public final Map<String, ExpectedCFG> getExpectedCFGs() {
    return this.expectedCFGs;
  }

  /**
   * Returns the expected dominator trees.
   *
   * @return  the expected dominator trees
   */
  @JsonProperty(JSON_EXPECTED_DOMTREES)
  public final Map<String, ExpectedDominatorTree> getExpectedDomTrees() {
    return this.expectedDomTrees;
  }
 
  /**
   * Returns the expected natural loops.
   *
   * @return  the expected natural loops
   */
  @JsonProperty(JSON_EXPECTED_LOOPS)
  public final Map<String, Set<Set<String>>> getExpectedNaturalLoops() {
    return this.expectedNaturalLoops;
  }

  /**
   * Returns the expected data flow results.
   *
   * @return  the expected data flow results.
   */
  @JsonProperty(JSON_EXPECTED_DATA_FLOW_RESULTS)
  public final Map<String, List<ExpectedDataFlowResults>> getExpectedDataFlowResults() {
    return this.expectedDataFlowResults;
  }

}

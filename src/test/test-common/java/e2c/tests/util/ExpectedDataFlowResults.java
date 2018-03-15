package e2c.tests.util;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Represents the expected data flow results for a single instruction. Used to check if the actually
 * computed results match the expected.
 */
public final class ExpectedDataFlowResults {

  private static final String JSON_INSTRUCTION = "instruction";
  private static final String JSON_RESULTS = "results";

  private String instruction;
  private Map<String, List<String>> results;

  private ExpectedDataFlowResults() {
    /* intentionally left blank -- needed for deserialization */
  }

  /**
   * Returns the instruction as string.
   *
   * @return  the instruction
   */
  @JsonProperty(JSON_INSTRUCTION)
  public final String getInstruction() {
    return this.instruction;
  }

  /**
   * Sets the instruction as string.
   *
   * @param instruction the instruction
   */
  @JsonProperty(JSON_INSTRUCTION)
  public final void setInstruction(final String instruction) {
    this.instruction = instruction;
  }

  /**
   * Returns the expected data flow results.
   *
   * @return  the expected data flow results.
   */
  @JsonProperty(JSON_RESULTS)
  public final Map<String, List<String>> getResults() {
    return this.results;
  }

  /**
   * Sets the expected data flow results.
   *
   * @param results the expected data flow results
   */
  @JsonProperty(JSON_RESULTS)
  public final void setResults(final Map<String, List<String>> results) {
    this.results = results;
  }

  /**
   * Compares the expected data flow results for a given property with the actually computed results
   * and fails the currently running test if they do not match.
   *
   * @param propertyName  the name of the property for which results should be compared
   * @param actualResults the actual data flow results that the expected results should be matched
   *                      against
   * @param functionName  the name of the function for which the results are currently checked
   */
  public final void assertMatch(final String propertyName, final Set<?> actualResults,
      final String functionName) {
    assertTrue(String.format("no expected results for '%s' available", propertyName),
        this.results.containsKey(propertyName));

    final List<String> expectedList = this.results.get(propertyName);

    final List<String> actualList = new ArrayList<>(actualResults.size());
    {
      for (final Object element : actualResults) {
        actualList.add(element.toString());
      }
    }

    Collections.sort(actualList);
    Collections.sort(expectedList);

    assertEquals(
        String.format("data flow results for '%s' differ for instruction '%s' in function '%s'",
            propertyName, this.instruction, functionName),
        expectedList, actualList);
  }

}


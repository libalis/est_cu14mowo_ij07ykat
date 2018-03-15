package e2c.tests.util;

import e2c.middleend.optimizer.data.BasicBlock;
import e2c.middleend.optimizer.data.ControlFlowGraph;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;

/**
 * Represents a CFG as expected by a test case. Used to check if the actually generated CFG has the
 * expected structure.
 */
public final class ExpectedCFG {

  private static final String JSON_EDGES = "edges";

  private Map<String, List<String>> edges; 

  private ExpectedCFG() {
    /* intentionally left blank -- needed for deserialization */
  }

  /**
   * Returns a map describing the expected edges of the control flow graph.
   *
   * @return  a map describing the expected edges of the control flow graph
   */
  @JsonProperty(JSON_EDGES)
  public final Map<String, List<String>> getEdges() {
    return this.edges;
  }

  /**
   * Sets the map describing the expected edges of the control flow graph.
   *
   * @param edges the map describing the expected edges of the control flow graph
   */
  @JsonProperty(JSON_EDGES)
  public final void setEdges(final Map<String, List<String>> edges) {
    this.edges = edges;
  }

  /**
   * Compares the expected CFG with an actual CFG and fails the currently runnint test if they do
   * not match.
   *
   * @param controlFlowGraph  the actual control flow graph that the expected CFG should be matched
   *                          against
   */
  public final void assertMatch(final ControlFlowGraph controlFlowGraph) {
    final String functionName = controlFlowGraph.getFunction().getName();

    // check nodes
    {
      final Set<String> expectedNodes = new TreeSet<>(this.edges.keySet());

      final Set<String> actualNodes = new TreeSet<>();
      {
        for (final BasicBlock basicBlock : controlFlowGraph) {
          actualNodes.add(basicBlock.getName());
        }
      }

      assertEquals(
          String.format("nodes of control flow graph of function '%s' differ", functionName),
          expectedNodes, actualNodes);
    }

    // check edges
    {
      for (final BasicBlock basicBlock : controlFlowGraph) {
        final String basicBlockName = basicBlock.getName();
        assert (this.edges.containsKey(basicBlockName));

        final List<String> expectedEdges = this.edges.get(basicBlockName);

        final List<String> actualEdges = new ArrayList<>(expectedEdges.size());
        {
          for (final BasicBlock successor : controlFlowGraph.getSuccessors(basicBlock)) {
            actualEdges.add(successor.getName());
          }
        }

        assertEquals(
            String.format("successors of basic block '%s' in function '%s' differ",
                basicBlockName, functionName),
            expectedEdges, actualEdges);
      }
    }
  }

}


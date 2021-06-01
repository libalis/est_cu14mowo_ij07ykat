package e2c.middleend.optimizer.data;

import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRVariable;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Represents an interference graph, i.e., a graph consisting of IR variables that are connected by
 * an (undirected) edge if their life spans collide. Can be used, e.g., for register allocation.
 */
public final class InterferenceGraph {

  private final Map<IRVariable, Set<IRVariable>> edges;

  /**
   * Creates an empty interference graph. Use {@link #forFunction(IRFunction)} to create an
   * interference graph for a given IR function.
   */
  private InterferenceGraph() {
    this.edges = new HashMap<IRVariable, Set<IRVariable>>();
  }

  /**
   * Creates a new interference graph for the given function. The function's IR variables are added
   * as nodes; the edges have to be added manually afterwards.
   *
   * @param function  the IR function for which the interference graph should be created
   * @return          the newly created interference graph
   */
  public static final InterferenceGraph forFunction(final IRFunction function) {
    final InterferenceGraph interferenceGraph = new InterferenceGraph();

    // add nodes for parameters
    {
      final List<IRVariable> parameters = function.getParameters();
      for (final IRVariable parameter : parameters) {
        interferenceGraph.addNode(parameter);
      }
    }

    // add nodes for local variables
    {
      final List<IRVariable> localVariables = function.getLocalVariables();
      for (final IRVariable localVariable : localVariables) {
        interferenceGraph.addNode(localVariable);
      }
    }

    // add nodes for virtual registers
    {
      final List<IRVariable> virtualRegisters = function.getVirtualRegisters();
      for (final IRVariable virtualRegister : virtualRegisters) {
        interferenceGraph.addNode(virtualRegister);
      }
    }

    return interferenceGraph;
  }

  /**
   * Returns the set of variables that are contained in this interference graph.
   *
   * @return  set set of variables that are contained in this interference graph
   */
  public final Set<IRVariable> getNodes() {
    return Collections.unmodifiableSet(this.edges.keySet());
  }

  private final void addNode(final IRVariable variable) {
    if (this.edges.containsKey(variable)) {
      return;
    }

    final Set<IRVariable> edges = new HashSet<>();
    this.edges.put(variable, edges);
  }

  private final Set<IRVariable> getEdgesModifiable(final IRVariable variable) {
    if (this.edges.containsKey(variable)) {
      return this.edges.get(variable);
    }

    final Set<IRVariable> edges = new HashSet<>();
    this.edges.put(variable, edges);

    return edges;
  }

  /**
   * Returns the set of adjacent nodes for a given IR variable, i.e., other variables that the given
   * IR variable collides with.
   *
   * @param variable  the variable for which the neighbors should be returned
   * @return          the neighbors of the given IR variable in the interference graph
   */
  public final Set<IRVariable> getEdges(final IRVariable variable) {
    return Collections.unmodifiableSet(getEdgesModifiable(variable));
  }

  /**
   * Adds an edge between two variables to this interference graph. Edges are used to represent the
   * fact that the life spans of two variables collide.
   *
   * @param variableOne first incident variable
   * @param variableTwo second incident variable
   */
  public final void addEdge(final IRVariable variableOne, final IRVariable variableTwo) {
    final Set<IRVariable> edgesOne = getEdgesModifiable(variableOne);
    final Set<IRVariable> edgesTwo = getEdgesModifiable(variableTwo);

    edgesOne.add(variableTwo);
    edgesTwo.add(variableOne);
  }

  /**
   * Returns whether two variables are connected by an edge in the interference graph, i.e., whether
   * their respective life spans collide.
   *
   * @param variableOne first incident variable
   * @param variableTwo second incident variable
   * @return            true, if the two variables are connected by an edge, i.e., if their life
   *                    spans collide
   */
  public final boolean hasEdge(final IRVariable variableOne, final IRVariable variableTwo) {
    return getEdges(variableOne).contains(variableTwo);
  }

  /**
   * Returns the number of nodes (i.e., variables) that this interference graph consists of.
   *
   * @return  the number of nodes (i.e., variables) that this interference graph consists of
   */
  public final int numberOfNodes() {
    return this.edges.size();
  }

  /**
   * Returns the number of edges that a given variable has in this interference graph (i.e., the
   * number of life spans that the given variable collides with).
   *
   * @param variable  the IR variable of which the number of incident edges should be returned
   * @return          the number of incident edges for the given IR variable
   */
  public final int numberOfEdges(final IRVariable variable) {
    return getEdges(variable).size();
  }

  /**
   * "Merges" two variables in this interference graph. Note that the variables are still
   * represented as separate nodes afterwards. Instead, all edges of the first variable are added as
   * edges of the second variable and vice versa.
   *
   * @param variableOne the first variable that should be merged with the second
   * @param variableTwo the second variable that should be merged with the first
   */
  public final void mergeNodes(final IRVariable variableOne, final IRVariable variableTwo) {
    final Set<IRVariable> edgesOne = getEdgesModifiable(variableOne);
    final Set<IRVariable> edgesTwo = getEdgesModifiable(variableTwo);

    for (final IRVariable edgeOne : edgesOne) {
      addEdge(variableTwo, edgeOne);
    }

    for (final IRVariable edgeTwo : edgesTwo) {
      addEdge(variableOne, edgeTwo);
    }
  }

}

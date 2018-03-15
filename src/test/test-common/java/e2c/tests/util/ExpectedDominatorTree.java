package e2c.tests.util;

import e2c.middleend.optimizer.data.BasicBlock;
import e2c.middleend.optimizer.data.DominatorTree;
import e2c.middleend.optimizer.data.DominatorTree.DominatorTreeNode;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Represents a dominator tree as expected by a test case. Used to check if the actually generated
 * dominator tree has the expected structure.
 */
public final class ExpectedDominatorTree {

  private static final String JSON_BLOCK = "block";
  private static final String JSON_CHILDREN = "children";
  private static final String JSON_FRONTIER = "frontier";

  private String basicBlock;
  private List<ExpectedDominatorTree> children;
  private List<String> dominanceFrontier;

  private ExpectedDominatorTree() {
    /* intentionally left blank -- needed for deserialization */
  }

  /**
   * Returns the name of the root node's basic block.
   *
   * @return  the name of the root node's basic block
   */
  @JsonProperty(JSON_BLOCK)
  public final String getBasicBlock() {
    return this.basicBlock;
  }

  /**
   * Sets the name of the root node's basic block.
   *
   * @param basicBlock  the name of the root node's basic block
   */
  @JsonProperty(JSON_BLOCK)
  public final void setBasicBlock(final String basicBlock) {
    this.basicBlock = basicBlock;
  }

  /**
   * Returns the list of the root node's children.
   *
   * @return  the list of the root node's children
   */
  @JsonProperty(JSON_CHILDREN)
  public final List<ExpectedDominatorTree> getChildren() {
    return this.children;
  }

  /**
   * Sets the list of the root node's children.
   *
   * @param children  the list of the root node's children
   */
  @JsonProperty(JSON_CHILDREN)
  public final void setChildren(final List<ExpectedDominatorTree> children) {
    this.children = children;
  }

  /**
   * Returns the root node's dominance frontier.
   *
   * @return  the root node's dominance frontier
   */
  @JsonProperty(JSON_FRONTIER)
  public final List<String> getDominanceFrontier() {
    return this.dominanceFrontier;
  }

  /**
   * Sets the root node's dominance frontier.
   *
   * @param dominanceFrontier the root node's dominance frontier
   */
  @JsonProperty(JSON_FRONTIER)
  public final void setDominanceFrontier(final List<String> dominanceFrontier) {
    this.dominanceFrontier = dominanceFrontier;
  }

  /**
   * Compares the expected dominator tree with an actual dominator tree and fails the currently
   * running test if they do not match.
   *
   * @param dominatorTree the actual dominator tree that the expected dominator tree should be
   *                      matched against
   */
  public final void assertMatch(final DominatorTree dominatorTree) {
    assert (dominatorTree.getControlFlowGraph() != null);
    final String functionName = dominatorTree.getControlFlowGraph().getFunction().getName();

    assertMatch(dominatorTree.getRootNode(), functionName);
  }

  private final void assertMatch(final DominatorTreeNode dominatorTreeNode,
      final String functionName) {
    final BasicBlock basicBlock = dominatorTreeNode.getBasicBlock();

    // check basic block
    {
      assertEquals(
          String.format("basic blocks differ in function '%s'", functionName),
          this.basicBlock, basicBlock.getName());
    }

    // check children
    {
      final List<DominatorTreeNode> actualChildren = dominatorTreeNode.getChildren();

      final int expectedNumberOfChildren = (this.children == null) ? 0 : this.children.size();
      final int actualNumberOfChildren = actualChildren.size();

      assertEquals(
          String.format("number of children of '%s' in function '%s' differs",
              basicBlock.getName(), functionName),
          expectedNumberOfChildren, actualNumberOfChildren);

      assert (expectedNumberOfChildren == actualNumberOfChildren);
      for (int index = 0; index < expectedNumberOfChildren; ++index) {
        final ExpectedDominatorTree expectedChild = this.children.get(index);
        final DominatorTreeNode actualChild = actualChildren.get(index);

        expectedChild.assertMatch(actualChild, functionName);
      }
    }

    // check dominance frontier
    {
      final List<String> actualDominanceFrontier = new ArrayList<>(this.dominanceFrontier.size());
      for (final BasicBlock frontierBlock : dominatorTreeNode.getDominanceFrontier()) {
        actualDominanceFrontier.add(frontierBlock.getName());
      }

      assertEquals(
          String.format("dominance frontier of '%s' in function '%s' differs",
              basicBlock.getName(), functionName),
          this.dominanceFrontier, actualDominanceFrontier);
    }
  }

}


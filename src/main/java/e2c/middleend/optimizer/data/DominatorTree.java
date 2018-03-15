package e2c.middleend.optimizer.data;

import e2c.errors.InternalCompilerException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Represents a dominator tree as computed by the dominance analysis pass. This class also provides
 * means for storing the dominance frontier for each basic block.
 */
public final class DominatorTree {

  /**
   * Represents a single node (containing a single basic block) in the dominator tree.
   */
  public static final class DominatorTreeNode implements Comparable<DominatorTreeNode> {

    private final BasicBlock basicBlock;

    private final DominatorTreeNode parent;
    private final List<DominatorTreeNode> children;

    private final List<BasicBlock> dominanceFrontier;

    /**
     * Creates a new dominator tree node.
     *
     * @param basicBlock  the basic block that belongs to the new dominator tree node
     * @param parent      the parent of the new node in the dominator tree
     */
    private DominatorTreeNode(final BasicBlock basicBlock, final DominatorTreeNode parent) {
      this.basicBlock = basicBlock;

      this.parent = parent;
      this.children = new ArrayList<DominatorTreeNode>();

      this.dominanceFrontier = new ArrayList<BasicBlock>();
    }

    /**
     * Returns the basic block that belongs to this domintator tree node.
     *
     * @return  the basic block that belongs to this dominator tree node
     */
    public final BasicBlock getBasicBlock() {
      return this.basicBlock;
    }

    /**
     * Returns the parent of this node in the dominator tree.
     *
     * @return  the parent of this node in the dominator tree
     */
    public final DominatorTreeNode getParent() {
      return this.parent;
    }

    /**
     * Adds another node to this node's children in the dominator tree. This method should only be
     * used by the methods of the {@link DominatorTree} class.
     *
     * @param node  the node that should be added as child
     */
    private final void addChild(final DominatorTreeNode node) {
      this.children.add(node);
      // sort children such that the dominator tree is unambiguous
      Collections.sort(this.children);
    }

    /**
     * Returns the list of children of this node in the dominator tree.
     *
     * @return  the list of children of this node in the dominator tree
     */
    public final List<DominatorTreeNode> getChildren() {
      return Collections.unmodifiableList(this.children);
    }

    /**
     * Adds a basic block to the dominance frontier of this dominator tree node.
     *
     * @param basicBlock  the basic block that should be added to the dominance frontier
     */
    public final void addToDominanceFrontier(final BasicBlock basicBlock) {
      this.dominanceFrontier.add(basicBlock);
      // sort dominance frontier such that it is unambiguous
      Collections.sort(this.dominanceFrontier);
    }

    /**
     * Returns the dominance frontier of this dominator tree node.
     *
     * @return  the dominance frontier of this dominator tree node
     */
    public final List<BasicBlock> getDominanceFrontier() {
      return Collections.unmodifiableList(this.dominanceFrontier);
    }

    @Override
    public final int compareTo(final DominatorTreeNode other) {
      return this.basicBlock.compareTo(other.basicBlock);
    }

  }


  private final DominatorTreeNode rootNode;
  private final Map<BasicBlock, DominatorTreeNode> basicBlocks;

  private final ControlFlowGraph controlFlowGraph;

  /**
   * Creates a new dominator tree with the given root node.
   *
   * @param rootNode          the root node of the new dominator tree
   * @param controlFlowGraph  the control flow graph that the new dominator tree belongs to
   */
  public DominatorTree(final BasicBlock rootNode, final ControlFlowGraph controlFlowGraph) {
    this.rootNode = new DominatorTreeNode(rootNode, null);

    this.basicBlocks = new HashMap<BasicBlock, DominatorTreeNode>();
    this.basicBlocks.put(rootNode, this.rootNode);

    this.controlFlowGraph = controlFlowGraph;
  }

  /**
   * Returns the root node of this dominator tree.
   *
   * @return  the root node of this dominator tree
   */
  public final DominatorTreeNode getRootNode() {
    return this.rootNode;
  }

  /**
   * Returns the control flow graph that this dominator tree belongs to.
   *
   * @return  the control flow graph that this dominator tree belongs to
   */
  public final ControlFlowGraph getControlFlowGraph() {
    return this.controlFlowGraph;
  }

  /**
   * Returns a collection of all nodes of this dominator tree.
   *
   * @return  a collection of all nodes of this dominator tree
   */
  public final Collection<DominatorTreeNode> getNodes() {
    return Collections.unmodifiableSet(new HashSet<DominatorTreeNode>(this.basicBlocks.values()));
  }

  /**
   * Returns the node that belongs to the given basic block in the dominator tree.
   *
   * @param basicBlock  the basic block for which the node should be returned
   * @return            the node that belongs to the given basic block
   */
  public final DominatorTreeNode getNodeFor(final BasicBlock basicBlock) {
    if (!this.basicBlocks.containsKey(basicBlock)) {
      throw new InternalCompilerException(
          String.format("dominator tree does not contain basic block %s", basicBlock));
    }

    return this.basicBlocks.get(basicBlock);
  }

  /**
   * Adds a basic block as child node of another basic block in the dominator tree. Note that the
   * new child may not be contained in the dominator tree yet.
   *
   * @param parent  the parent of the new child
   * @param child   the child that should be added
   */
  public final void addChild(final BasicBlock parent, final BasicBlock child) {
    if (this.basicBlocks.containsKey(child)) {
      throw new InternalCompilerException(
          String.format("dominator tree already contains basic block %s", child));
    }

    final DominatorTreeNode parentNode = getNodeFor(parent);
    assert (parentNode != null);

    final DominatorTreeNode childNode = new DominatorTreeNode(child, parentNode);
    parentNode.addChild(childNode);

    this.basicBlocks.put(child, childNode);
  }

  /**
   * Returns whether a basic block dominates another basic block as represented by this dominator
   * tree.
   *
   * @param dominator the dominator basic block
   * @param dominated the dominated basic block
   * @return          true, if the first block dominates the second
   */
  public final boolean dominates(final BasicBlock dominator, final BasicBlock dominated) {
    final DominatorTreeNode dominatorNode = getNodeFor(dominator);
    final DominatorTreeNode dominatedNode = getNodeFor(dominated);

    DominatorTreeNode current = dominatedNode;

    while (current != null) {
      if (current == dominatorNode) {
        return true;
      }

      current = current.getParent();
    }
    
    return false;
  }

}

package e2c.middleend.optimizer.data;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Represents a natural loop in a control flow graph.
 */
public final class NaturalLoop implements Iterable<BasicBlock> {
  
  private final BasicBlock header;
  private final SortedSet<BasicBlock> loopNodes;

  /**
   * Creates a new natural loop.
   *
   * @param header    the header of the loop, i.e., the basic block that dominates all other basic
   *                  blocks of the loop
   * @param loopNodes all basic blocks that the natural loop consists of
   */
  public NaturalLoop(final BasicBlock header, final Collection<BasicBlock> loopNodes) {
    this.header = header;
    this.loopNodes = new TreeSet<BasicBlock>(loopNodes);

    if (!this.loopNodes.contains(header)) {
      this.loopNodes.add(header);
    }
  }

  /**
   * Returns the header of this natural loop, i.e., the basic block that dominates all other basic
   * blocks of the loop.
   *
   * @return  the header of this natural loop
   */
  public final BasicBlock getHeader() {
    return this.header;
  }

  /**
   * Adds a basic block to this natural loop.
   *
   * @param loopNode  the basic block that should be added
   */
  public final void addLoopNode(final BasicBlock loopNode) {
    this.loopNodes.add(loopNode);
  }

  /**
   * Returns the set of basic block that this natural loop consists of (including its header).
   *
   * @return  the set of basic block that this natural loop consists of
   */
  public final Set<BasicBlock> getLoopNodes() {
    return Collections.unmodifiableSet(this.loopNodes);
  }

  /**
   * Returns the number of basic blocks that this natural loop consists of.
   *
   * @return  the number of basic blocks that this natural loop consists of
   */
  public final int numberOfNodes() {
    return this.loopNodes.size();
  }

  /**
   * Returns whether this natural loop contains the given basic block.
   *
   * @param basicBlock  the basic block that should be searched for
   * @return            true, if this natural loop contains the given basic block
   */
  public final boolean containsBasicBlock(final BasicBlock basicBlock) {
    return this.loopNodes.contains(basicBlock);
  }

  /**
   * Returns whether this natural loop if an inner loop of another one, i.e., if all nodes of this
   * loop are also contained in the other loop.
   *
   * @param other the possible outer loop
   * @return      true, if this loop is an inner loop of the given loop
   */
  public final boolean isInnerLoopOf(final NaturalLoop other) {
    return other.loopNodes.containsAll(this.loopNodes);
  }

  @Override
  public final Iterator<BasicBlock> iterator() {
    return Collections.unmodifiableSet(this.loopNodes).iterator();
  }
  
  @Override
  public final String toString() {
    final StringBuilder builder = new StringBuilder();

    builder.append("{");

    boolean first = true;
    for (final BasicBlock loopNode : this.loopNodes) {
      if (first) {
        first = false;
      } else {
        builder.append(",");
      }
      builder.append(loopNode.toString());
    }

    builder.append("}");

    return builder.toString();
  }

  @Override
  public final int hashCode() {
    return this.loopNodes.hashCode();
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof NaturalLoop)) {
      return false;
    }

    final NaturalLoop otherNaturalLoop = (NaturalLoop) other;
    return this.loopNodes.equals(otherNaturalLoop.loopNodes);
  }

}

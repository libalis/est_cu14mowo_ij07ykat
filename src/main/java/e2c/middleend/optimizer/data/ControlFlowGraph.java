package e2c.middleend.optimizer.data;

import e2c.errors.InternalCompilerException;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRInstruction.Jump;
import e2c.middleend.ir.IRInstruction.LABEL;
import e2c.middleend.ir.IRProgram;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Represents the control flow graph of a single IR function.
 */
public final class ControlFlowGraph implements Iterable<BasicBlock> {

  private final IRFunction function;
  private final IRProgram program;

  private int idCounter;

  private final List<BasicBlock> basicBlocks;
  private final BasicBlock entryBlock;
  private final BasicBlock exitBlock;

  private DominatorTree dominatorTree;
  private final Set<NaturalLoop> naturalLoops;

  /**
   * Creates a new control flow graph that is associated with a given function. Entry and exit nodes
   * are automatically created and connected by an edge.
   *
   * @param function  the IR function that this control flow graph belongs to
   * @param program   the IR program containing the IR function
   */
  public ControlFlowGraph(final IRFunction function, final IRProgram program) {
    this.function = function;
    this.program = program;

    this.basicBlocks = new ArrayList<BasicBlock>();

    this.entryBlock = createBasicBlock("ENTRY", null, null);
    this.exitBlock = createBasicBlock("EXIT", null, null);

    addControlFlowEdge(this.entryBlock, this.exitBlock);

    this.naturalLoops = new LinkedHashSet<NaturalLoop>();
  }

  /**
   * Returns the IR function that this control flow graph belongs to.
   *
   * @return  the IR function that this control flow graph belongs to
   */
  public final IRFunction getFunction() {
    return this.function;
  }

  /**
   * Returns the IR program that this control flow graph belongs to.
   *
   * @return  the IR program that this control flow graph belongs to
   */
  public final IRProgram getProgram() {
    return this.program;
  }

  /**
   * Returns the basic block that contains the given instruction.
   *
   * @param instruction the instruction for which the basic block should be determined
   * @return            the basic block that contains the given instruction
   */
  public final BasicBlock getBasicBlockFor(final IRInstruction instruction) {
    for (final BasicBlock basicBlock : this.basicBlocks) {
      for (final IRInstruction containedInstruction : basicBlock) {
        if (instruction == containedInstruction) {
          return basicBlock;
        }
      }
    }
  
    throw new InternalCompilerException(String.format(
        "instruction '%s' not contained in control flow graph", instruction));
  }

  /**
   * Returns a mapping from IR instructions to their respective basic block in the control flow
   * graph.
   *
   * @return  the mapping from IR instructions to their respective basic block
   */
  public final Map<IRInstruction, BasicBlock> getContainingBasicBlocks() {
    final Map<IRInstruction, BasicBlock> containingBasicBlocks = new HashMap<>();

    for (final BasicBlock basicBlock : this.basicBlocks) {
      for (final IRInstruction instruction : basicBlock) {
        containingBasicBlocks.put(instruction, basicBlock);
      }
    }

    return containingBasicBlocks;
  }

  /**
   * Returns a list of all basic blocks contained in this control flow graph in a deterministic,
   * reproducible ordering.
   *
   * @return  a set of all basic blocks contained in this control flow graph
   */
  public final List<BasicBlock> getBasicBlocks() {
    // the list of basic blocks is already sorted
    return Collections.unmodifiableList(this.basicBlocks);
  }

  /**
   * Returns the entry block of this control flow graph.
   *
   * @return  the entry block of this control flow graph
   */
  public final BasicBlock getEntryBlock() {
    return this.entryBlock;
  }

  /**
   * Returns the exit block of this control flow graph.
   *
   * @return  the exit block of this control flow graph
   */
  public final BasicBlock getExitBlock() {
    return this.exitBlock;
  }

  /**
   * Creates a new basic block and adds it to this control flow graph.
   *
   * @param firstInstruction  the first instruction of the basic block
   * @param lastInstruction   the last instruction of the basic block
   * @return                  the newly created basic block
   */
  public final BasicBlock createBasicBlock(final IRInstruction firstInstruction,
      final IRInstruction lastInstruction) {
    return createBasicBlock(null, firstInstruction, lastInstruction);
  }

  private final BasicBlock createBasicBlock(final String name,
      final IRInstruction firstInstruction, final IRInstruction lastInstruction) {
    final int id = this.idCounter++;

    final BasicBlock basicBlock =
        new BasicBlock(id, name, firstInstruction, lastInstruction, this.function);

    this.basicBlocks.add(basicBlock);
    Collections.sort(this.basicBlocks);

    return basicBlock;
  }

  /**
   * Removes the given basic block (as well as all incident edges) from this control flow graph.
   *
   * @param basicBlock  the basic block that should be removed from this control flow graph
   */
  public final void deleteBasicBlock(final BasicBlock basicBlock) {
    if (basicBlock == this.entryBlock) {
      throw new InternalCompilerException("cannot delete entry block");
    }

    if (basicBlock == this.exitBlock) {
      throw new InternalCompilerException("cannot delete exit block");
    }

    // delete instructions from function
    for (final IRInstruction instruction : basicBlock) {
      this.function.getInstructions().remove(instruction);
    }

    // delete control flow edges
    {
      final List<BasicBlock> predecessors = new ArrayList<>(basicBlock.getPredecessors());
      for (final BasicBlock predecessor : predecessors) {
        removeControlFlowEdge(predecessor, basicBlock);
      }

      final List<BasicBlock> successors = new ArrayList<>(basicBlock.getSuccessors());
      for (final BasicBlock successor : successors) {
        removeControlFlowEdge(basicBlock, successor);
      }
    }

    // delete node
    this.basicBlocks.remove(basicBlock);
  }

  /**
   * Adds a control flow edge from one basic block to another.
   *
   * @param from  the source of the control flow edge
   * @param to    the target of the control flow edge
   */
  public final void addControlFlowEdge(final BasicBlock from, final BasicBlock to) {
    from.addSuccessor(to);
    to.addPredecessor(from);
  }

  /**
   * Removes the control flow edge from one basic block to another.
   *
   * @param from  the source of the control flow edge
   * @param to    the target of the control flow edge
   */
  public final void removeControlFlowEdge(final BasicBlock from, final BasicBlock to) {
    from.removeSuccessor(to);
    to.removePredecessor(from);
  }

  /**
   * Returns whether two basic blocks are connected by a control flow edge.
   *
   * @param from  the source of the control flow edge
   * @param to    the target of the control flow edge
   * @return      true, if the given control flow edge exists
   */
  public final boolean hasControlFlowEdge(final BasicBlock from, final BasicBlock to) {
    return from.getSuccessors().contains(to);
  }

  /**
   * Returns a list of a basic block's CFG predecessors.
   *
   * @param basicBlock  the basic block for which predecessors should be returned
   * @return            the basic block's CFG predecessors
   */
  public final List<BasicBlock> getPredecessors(final BasicBlock basicBlock) {
    return Collections.unmodifiableList(basicBlock.getPredecessors());
  }

  /**
   * Returns a list of a basic block's CFG successors.
   *
   * @param basicBlock  the basic block for which successors should be returned
   * @return            the basic block's CFG successors
   */
  public final List<BasicBlock> getSuccessors(final BasicBlock basicBlock) {
    return Collections.unmodifiableList(basicBlock.getSuccessors());
  }

  /**
   * Returns the number of predecessors that the given basic block has in the control flow graph.
   *
   * @param basicBlock  the basic block for which the number of predecessors should be returned
   * @return            the number of predecessors of the basic block in the control flow graph
   */
  public final int getNumberOfPredecessors(final BasicBlock basicBlock) {
    return basicBlock.getPredecessors().size();
  }

  /**
   * Returns the number of successors that the given basic block has in the control flow graph.
   *
   * @param basicBlock  the basic block for which the number of successors should be returned
   * @return            the number of successors of the basic block in the control flow graph
   */
  public final int getNumberOfSuccessors(final BasicBlock basicBlock) {
    return basicBlock.getSuccessors().size();
  }

  /**
   * Returns the number of basic blocks that this control flow graph consists of (including the
   * entry and exit nodes).
   *
   * @return  the number of basic blocks in this control flow graph
   */
  public final int getNumberOfBasicBlocks() {
    return this.basicBlocks.size();
  }

  /**
   * Creates a pre-header for a given basic block in the control flow graph that begins with a new
   * label. The pre-header becomes the only predecessor of the basic block and all previous
   * predecessors (except for predecessors which are stated explicitly) are linked to the new
   * pre-header. This method may be used, e.g., for the hoisting of loop invariant instructions.
   *
   * @param basicBlock            the basic block for which the pre-header should be created
   * @param unpatchedPredecessors the predecessors that should not be patched, i.e., that should
   *                              still point to the original basic block afterwards
   * @return                      the newly created pre-header basic block
   */
  public final BasicBlock createPreHeaderFor(final BasicBlock basicBlock,
      final Set<BasicBlock> unpatchedPredecessors) {
    final IRInstruction firstInstruction = basicBlock.getFirstInstruction();
    assert (firstInstruction != null);

    final LABEL preHeaderLabel = this.program.createLabel();
    this.function.getInstructions().insertBefore(preHeaderLabel, firstInstruction);

    final BasicBlock preHeader = createBasicBlock(null, preHeaderLabel, preHeaderLabel);

    final LABEL basicBlockLabel;
    {
      if (firstInstruction instanceof LABEL) {
        basicBlockLabel = (LABEL) firstInstruction;
      } else {
        basicBlockLabel = null;
      }
    }

    final List<BasicBlock> predecessors = new ArrayList<>(getPredecessors(basicBlock));

    for (final BasicBlock predecessor : predecessors) {
      if (unpatchedPredecessors.contains(predecessor)) {
        continue;
      }

      removeControlFlowEdge(predecessor, basicBlock);
      addControlFlowEdge(predecessor, preHeader);

      final IRInstruction lastInstruction = predecessor.getLastInstruction();

      if (lastInstruction instanceof Jump) {
        final Jump lastJump = (Jump) lastInstruction;
        final LABEL lastJumpLabel = lastJump.getTarget();

        if (lastJumpLabel == basicBlockLabel) {
          // jump that needs to be patched
          lastJump.setTarget(preHeaderLabel);
        } else {
          // 'fall-through' case -> do nothing
        }
      } else {
        // 'fall-through' case -> do nothing
      }
    }

    // the new pre-header has exactly one successor -- the basic block for which it was created
    addControlFlowEdge(preHeader, basicBlock);

    return preHeader;
  }

  /**
   * Returns the dominator tree that was computed for this control flow graph (or null if not
   * comuted yet).
   *
   * @return  the dominator tree that was computed for this control flow graph (or null if not
   *          computed yet)
   */
  public final DominatorTree getDominatorTree() {
    return this.dominatorTree;
  }

  /**
   * Sets the dominator tree for this control flow graph.
   *
   * @param dominatorTree the dominator tree for this control flow graph
   */
  public final void setDominatorTree(final DominatorTree dominatorTree) {
    this.dominatorTree = dominatorTree;
  }

  /**
   * Removes all detected natural loops from this control flow graph.
   */
  public final void clearNaturalLoops() {
    this.naturalLoops.clear();
  }

  /**
   * Adds a natural loop to this control flow graph.
   *
   * @param naturalLoop the natural loop that should be added to this control flow graph
   */
  public final void addNaturalLoop(final NaturalLoop naturalLoop) {
    this.naturalLoops.add(naturalLoop);
  }

  /**
   * Returns the set of all natural loops that were detected for this control flow graph.
   *
   * @return  the set of all natural loops
   */
  public final Set<NaturalLoop> getNaturalLoops() {
    return Collections.unmodifiableSet(this.naturalLoops);
  }

  @Override
  public final Iterator<BasicBlock> iterator() {
    return getBasicBlocks().iterator();
  }

}

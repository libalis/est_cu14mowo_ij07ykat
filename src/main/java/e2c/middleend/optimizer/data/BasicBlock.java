package e2c.middleend.optimizer.data;

import e2c.errors.InternalCompilerException;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRInstructionList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static e2c.middleend.ir.IRInstruction.*;

/**
 * Represents a single basic block in a control flow graph.
 */
public final class BasicBlock implements Iterable<IRInstruction>, Comparable<BasicBlock> {

  // if set to true, additional sanity checks are performed (this may help detect bugs in the
  // compiler implementation but introduces some runtime overhead)
  private static final boolean PERFORM_CHECKS = true;

  private final int id;
  private final String name;
  
  private IRInstruction firstInstruction;
  private IRInstruction lastInstruction;

  private final IRFunction function;

  private final List<BasicBlock> predecessors;
  private final List<BasicBlock> successors;

  /**
   * Creates a new basic block with the given ID and name.
   *
   * @param id                the ID of the basic block
   * @param name              the name of the basic block (if set to null, a name based on the ID of
   *                          of the basic block is set)
   * @param firstInstruction  the first instruction that is contained in the basic block
   * @param lastInstruction   the last instruction that is contained in the basic block
   * @param function          the IR function that contains this basic block
   */
  protected BasicBlock(final int id, final String name, final IRInstruction firstInstruction,
      final IRInstruction lastInstruction, final IRFunction function) {
    this.id = id;
    this.name = (name != null) ? name : "B" + id;

    if ((firstInstruction == null) ^ (lastInstruction == null)) {
      throw new InternalCompilerException("either both instructions have to be null or none");
    }

    this.firstInstruction = firstInstruction;
    this.lastInstruction = lastInstruction;

    this.function = function;

    if (firstInstruction != null && lastInstruction != null) {
      if (PERFORM_CHECKS && !contains(lastInstruction)) {
        throw new InternalCompilerException(
            "last instruction of basic block is not a successor of its first instruction");
      }
    }

    this.predecessors = new ArrayList<BasicBlock>();
    this.successors = new ArrayList<BasicBlock>();
  }

  /**
   * Returns the name of the basic block.
   *
   * @return  the name of the basic block
   */
  public final String getName() {
    return this.name;
  }

  /**
   * Returns the ID of the basic block.
   *
   * @return  the ID of the basic block
   */
  public final int getId() {
    return this.id;
  }

  /**
   * Returns the first instruction that is contained in the basic block.
   *
   * @return  the first instruction that is contained in the basic block
   */
  public final IRInstruction getFirstInstruction() {
    return this.firstInstruction;
  }

  /**
   * Returns the last instruction that is contained in the basic block.
   *
   * @return  the last instruction that is contained in the basic block
   */
  public final IRInstruction getLastInstruction() {
    return this.lastInstruction;
  }

  /**
   * Returns whether a given instruction is contained in the basic block.
   *
   * @param instruction the instruction that should be searched for
   * @return            true, if the given instruction is contained in the basic block
   */
  public final boolean contains(final IRInstruction instruction) {
    IRInstruction candidate = this.firstInstruction;

    while (candidate != null) {
      if (candidate == instruction) {
        return true;
      }

      if (candidate == this.lastInstruction) {
        return false;
      }

      candidate = candidate.getNext();
    }

    return false;
  }

  private final void checkNotLinked(final IRInstruction instruction) {
    if (instruction.getPrevious() != null || instruction.getNext() != null) {
      throw new InternalCompilerException("instruction is already linked in a list");
    }
  }

  /**
   * Inserts the given instruction at the beginning of the basic block. Note that the instruction
   * may not be contained in a list yet.
   *
   * @param instruction the instruction that should be inserted
   */
  public final void prepend(final IRInstruction instruction) {
    checkNotLinked(instruction);

    if (this.firstInstruction == null) {
      assert (this.lastInstruction == null);

      this.firstInstruction = instruction;
      this.lastInstruction = instruction;
    } else {
      assert (this.lastInstruction != null);

      final IRInstructionList instructions = this.function.getInstructions();
      instructions.insertBefore(instruction, this.firstInstruction);

      this.firstInstruction = instruction;
    }
  }

  /**
   * Inserts the given instruction at the beginning of the basic block. If the basic block begins
   * with a label, the instruction is inserted after it. Note that the instruction may not be
   * contained in a list yet.
   *
   * @param instruction the instruction that should be inserted
   */
  public final void prependAfterLabels(final IRInstruction instruction) {
    checkNotLinked(instruction);

    if (this.firstInstruction == null) {
      prepend(instruction);
      return;
    }

    assert (this.lastInstruction != null);

    IRInstruction insertionPoint = this.firstInstruction;

    // there might be multiple labels at the beginning of the basic block
    while (insertionPoint instanceof LABEL) {
      if (insertionPoint == this.lastInstruction) {
        // last instruction of basic block is a label -> simply append instruction
        append(instruction);
        return;
      }

      insertionPoint = insertionPoint.getNext();
    }

    assert (insertionPoint != null);
    insertBefore(instruction, insertionPoint);
  }

  /**
   * Inserts the given instruction at the end of the basic block. Note that the instruction may not
   * be contained in a list yet.
   *
   * @param instruction the instruction that should be inserted
   */
  public final void append(final IRInstruction instruction) {
    checkNotLinked(instruction);

    if (this.lastInstruction == null) {
      assert (this.firstInstruction == null);

      this.firstInstruction = instruction;
      this.lastInstruction = instruction;
    } else {
      assert (this.firstInstruction != null);

      final IRInstructionList instructions = this.function.getInstructions();
      instructions.insertAfter(instruction, this.lastInstruction);

      this.lastInstruction = instruction;
    }
  }

  /**
   * Inserts the given instruction at the end of the basic block. If the basic block ends with a
   * jump instruction, the instruction is inserted before it. Note that the instruction may not be
   * contained in a list yet.
   *
   * @param instruction the instruction that should be inserted
   */
  public final void appendBeforeJump(final IRInstruction instruction) {
    checkNotLinked(instruction);

    if (this.lastInstruction == null) {
      append(instruction);
      return;
    }

    assert (this.firstInstruction != null);

    if (this.lastInstruction instanceof Jump) {
      // there should be at most one jump instruction at the end of each basic block
      assert ((this.firstInstruction == this.lastInstruction)
          || !(this.lastInstruction.getPrevious() instanceof Jump));
      insertBefore(instruction, this.lastInstruction);
    } else {
      // last instruction is not a jump instruction -> simply append instruction
      append(instruction);
    }
  }

  /**
   * Inserts an instruction right before another instruction of the basic block. Note that the new
   * instruction may not be contained in a list yet and that the other instruction has to be
   * contained in this basic block.
   *
   * @param toPrepend the instruction that should be inserted
   * @param other     the instruction before which the new instruction should be inserted
   */
  public final void insertBefore(final IRInstruction toPrepend, final IRInstruction other) {
    checkNotLinked(toPrepend);

    if (PERFORM_CHECKS && !contains(other)) {
      throw new InternalCompilerException(
          "existing instruction is not contained in the basic block");
    }

    assert (this.firstInstruction != null);
    assert (this.lastInstruction != null);

    final IRInstructionList instructions = this.function.getInstructions();
    instructions.insertBefore(toPrepend, other);

    if (other == this.firstInstruction) {
      this.firstInstruction = toPrepend;
    }
  }

  /**
   * Inserts an instruction right after another instruction of the basic block. Note that the new
   * instruction may not be contained in a list yet and that the other instruction has to be
   * contained in this basic block.
   *
   * @param toAppend  the instruction that should be inserted
   * @param other     the instruction after which the new instruction should be inserted
   */
  public final void insertAfter(final IRInstruction toAppend, final IRInstruction other) {
    checkNotLinked(toAppend);

    if (PERFORM_CHECKS && !contains(other)) {
      throw new InternalCompilerException(
          "existing instruction is not contained in the basic block");
    }

    assert (this.firstInstruction != null);
    assert (this.lastInstruction != null);

    final IRInstructionList instructions = this.function.getInstructions();
    instructions.insertAfter(toAppend, other);

    if (other == this.lastInstruction) {
      this.lastInstruction = toAppend;
    }
  }

  /**
   * Removes the given instruction from the basic block. Note that the instruction has to be
   * contained in this basic block. If the basic block becomes empty after deletion, a dummy NOP
   * operation is inserted.
   *
   * @param instruction the instruction that should be removed from the basic block
   */
  public final void remove(final IRInstruction instruction) {
    if (PERFORM_CHECKS && !contains(instruction)) {
      throw new InternalCompilerException(
          "instruction is not contained in the basic block and thus cannot be removed from it");
    }

    assert (this.firstInstruction != null);
    assert (this.lastInstruction != null);

    final IRInstructionList instructions = this.function.getInstructions();

    if (this.firstInstruction == instruction) {
      if (this.lastInstruction == instruction) {
        // the only instruction of the basic block is removed -> basic block is now empty
        // this may cause problems since we are no longer able to insert any new instructions
        // -> add placeholder NOP instruction instead...
        final NOP nop = new NOP();
        instructions.insertBefore(nop, instruction);

        this.firstInstruction = nop;
        this.lastInstruction = nop;
      } else {
        // the first instruction is removed but the last instruction remains the same
        this.firstInstruction = this.firstInstruction.getNext();
      }
    } else if (this.lastInstruction == instruction) {
      assert (this.firstInstruction != null);
      // the last instruction is removed but the first instruction remains the same
      this.lastInstruction = this.lastInstruction.getPrevious();
    }

    instructions.remove(instruction);
  }

  /**
   * Adds a CFG predecessor to this basic block's list of predecessors. Note that this method should
   * only be called by the methods of the {@link ControlFlowGraph} class.
   *
   * @param predecessor the basic block that should be added as CFG predecessor
   */
  protected final void addPredecessor(final BasicBlock predecessor) {
    this.predecessors.add(predecessor);
    // sort predecessors such that the control flow graph is unambiguous
    Collections.sort(this.predecessors);
  }

  /**
   * Adds a CFG successor to this basic block's list of successors. Note that this method should
   * only be called by the methods of the {@link ControlFlowGraph} class.
   *
   * @param successor the basic block that should be added as CFG successor
   */
  protected final void addSuccessor(final BasicBlock successor) {
    this.successors.add(successor);
    // sort successors such that the control flow graph is unambiguous
    Collections.sort(this.successors);
  }

  /**
   * Removes a CFG predecessor from this basic block's list of predecessors. Note that this method
   * should only be called by the methods of the {@link ControlFlowGraph} class.
   *
   * @param predecessor the basic block that should be removed as CFG predecessor
   */
  protected final void removePredecessor(final BasicBlock predecessor) {
    this.predecessors.remove(predecessor);
  }

  /**
   * Removes a CFG successor from this basic block's list of successors. Note that this method
   * should only be called by the methods of the {@link ControlFlowGraph} class.
   *
   * @param successor the basic block that should be removed as CFG successor
   */
  protected final void removeSuccessor(final BasicBlock successor) {
    this.successors.remove(successor);
  }

  /**
   * Returns a list of this basic blocks's predecessors in the control flow graph (incoming edges).
   *
   * @return  a list of this basic block's predecessors in the control flow graph
   */
  public final List<BasicBlock> getPredecessors() {
    return Collections.unmodifiableList(this.predecessors);
  }

  /**
   * Returns a list of this basic blocks's successors in the control flow graph (outgoing edges).
   *
   * @return  a list of this basic blocks's successors in the control flow graph
   */
  public final List<BasicBlock> getSuccessors() {
    return Collections.unmodifiableList(this.successors);
  }

  @Override
  public final Iterator<IRInstruction> iterator() {
    return iterator(this.firstInstruction);
  }

  /**
   * Returns an iterator for the instructions of this basic block, starting at the given
   * instruction. Note that the instruction has to be contained in this basic block.
   *
   * @param startInstruction  the instruction at which the iterator should begin
   * @return                  an iterator for the instructions of this basic block, starting at the
   *                          given instruction
   */
  public final Iterator<IRInstruction> iterator(final IRInstruction startInstruction) {
    if (PERFORM_CHECKS && !(startInstruction == null || contains(startInstruction))) {
      throw new InternalCompilerException(
          "instruction is not contained in the basic block");
    }

    return new Iterator<IRInstruction>() {

      private IRInstruction current = startInstruction;
      private IRInstruction toRemove = null;

      @Override
      public final boolean hasNext() {
        return (this.current != null);
      }

      @Override
      public final IRInstruction next() {
        if (!hasNext()) {
          throw new NoSuchElementException();
        }

        final IRInstruction next = this.current;
        this.toRemove = next;

        if (next == BasicBlock.this.lastInstruction) {
          this.current = null;
        } else {
          this.current = this.current.getNext();
        }

        return next;
      }

      @Override
      public final void remove() {
        if (this.toRemove == null) {
          throw new IllegalStateException();
        }

        BasicBlock.this.remove(this.toRemove);
        this.toRemove = null;
      }

    };
  }

  /**
   * Returns an iterator for the instructions of the basic block in reverse order (i.e., an iterator
   * from the basic block's last instruction to its first).
   *
   * @return  an iterator for the instructions of the basic block in reverse order
   */
  public final Iterator<IRInstruction> reverseIterator() {
    return reverseIterator(this.lastInstruction);
  }

  /**
   * Returns an iterator for the instructions of the basic block in reverse order (i.e., an iterator
   * from the basic block's last instruction to its first), starting at the given instruction. Note
   * that the instruction has to be contained in the given basic block.
   *
   * @param startInstruction  the instruction at which the iterator should begin
   * @return                  an iterator for the instructions of the basic block in reverse order
   */
  public final Iterator<IRInstruction> reverseIterator(final IRInstruction startInstruction) {
    if (PERFORM_CHECKS && !(startInstruction == null || contains(startInstruction))) {
      throw new InternalCompilerException(
          "instruction is not contained in the basic block");
    }

    return new Iterator<IRInstruction>() {

      private IRInstruction current = startInstruction;
      private IRInstruction toRemove = null;

      @Override
      public final boolean hasNext() {
        return (this.current != null);
      }

      @Override
      public final IRInstruction next() {
        if (!hasNext()) {
          throw new NoSuchElementException();
        }

        final IRInstruction next = this.current;
        this.toRemove = next;

        if (next == BasicBlock.this.firstInstruction) {
          this.current = null;
        } else {
          this.current = this.current.getPrevious();
        }

        return next;
      }

      @Override
      public final void remove() {
        if (this.toRemove == null) {
          throw new IllegalStateException();
        }

        BasicBlock.this.remove(this.toRemove);
        this.toRemove = null;
      }

    };
  }

  @Override
  public final int compareTo(final BasicBlock other) {
    return this.id - other.id;
  }

  @Override
  public final String toString() {
    return this.name;
  }

}

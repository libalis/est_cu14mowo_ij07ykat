package e2c.middleend.ir;

import e2c.middleend.ir.visitors.IRVisitor;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A sequence of IR instructions (i.e., the content of an IR function).
 */
public final class IRInstructionList implements Iterable<IRInstruction> {

  private IRInstruction head;
  private IRInstruction tail;

  /**
   * Creates a new sequence of IR instructions.
   */
  public IRInstructionList() {
    this.head = null;
    this.tail = null;
  }

  /**
   * Adds a new IR instruction at the beginning of this sequence.
   *
   * @param instruction the instruction to prepend
   */
  public final void prepend(final IRInstruction instruction) {
    if (this.head == null) {
      assert (this.tail == null);

      this.head = instruction;
      this.tail = instruction;

      instruction.setPrevious(null);
      instruction.setNext(null);
    } else {
      insertBefore(instruction, this.head);
    }
  }

  /**
   * Adds a new IR instruction at the end of this sequence.
   *
   * @param instruction the instruction to append
   */
  public final void append(final IRInstruction instruction) {
    if (this.tail == null) {
      assert (this.head == null);

      this.head = instruction;
      this.tail = instruction;

      instruction.setPrevious(null);
      instruction.setNext(null);
    } else {
      insertAfter(instruction, this.tail);
    }
  }

  /**
   * Returns the first instruction of this sequence (or null if this sequence does not contain any
   * instructions).
   *
   * @return the first instruction of this sequence
   */
  public final IRInstruction getFirstInstruction() {
    return this.head;
  }

  /**
   * Returns the last instruction of this sequence (or null if this sequence does not contain any
   * instructions).
   *
   * @return the last instruction of this sequence
   */
  public final IRInstruction getLastInstruction() {
    return this.tail;
  }

  /**
   * Inserts a new IR instruction directly before another instruction that is already contained in
   * this sequence.
   *
   * @param toPrepend the new IR instruction that should be inserted
   * @param other     the other IR instruction before which the new one is inserted
   */
  public final void insertBefore(final IRInstruction toPrepend, final IRInstruction other) {
    assert (toPrepend != null);
    assert (other != null);

    toPrepend.setPrevious(other.getPrevious());
    toPrepend.setNext(other);

    if (other.getPrevious() != null) {
      other.getPrevious().setNext(toPrepend);
    }
    other.setPrevious(toPrepend);

    if (other == this.head) {
      this.head = toPrepend;
    }
  }

  /**
   * Inserts a new IR instruction directly after another instruction that is already contained in
   * this sequence.
   *
   * @param toAppend  the new IR instruction that should be inserted
   * @param other     the other IR instruction after which the new one is inserted
   */
  public final void insertAfter(final IRInstruction toAppend, final IRInstruction other) {
    assert (toAppend != null);
    assert (other != null);

    toAppend.setNext(other.getNext());
    toAppend.setPrevious(other);

    if (other.getNext() != null) {
      other.getNext().setPrevious(toAppend);
    }
    other.setNext(toAppend);

    if (other == this.tail) {
      this.tail = toAppend;
    }
  }

  /**
   * Removes an IR instruction from this sequence.
   *
   * @param instruction the instruction that should be removed
   */
  public final void remove(final IRInstruction instruction) {
    final IRInstruction previous = instruction.getPrevious();
    final IRInstruction next = instruction.getNext();

    if (previous != null) {
      previous.setNext(next);
    } else {
      assert (this.head == instruction);
      this.head = next;
    }

    if (next != null) {
      next.setPrevious(previous);
    } else {
      assert (this.tail == instruction);
      this.tail = previous;
    }

    instruction.setPrevious(null);
    instruction.setNext(null);
  }

  @Override
  public final Iterator<IRInstruction> iterator() {
    return new Iterator<IRInstruction>() {

      private IRInstruction current = IRInstructionList.this.head;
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

        this.current = this.current.getNext();

        return next;
      }

      @Override
      public final void remove() {
        if (this.toRemove == null) {
          throw new IllegalStateException();
        }

        IRInstructionList.this.remove(this.toRemove);
        this.toRemove = null;
      }

    };
  }

  /**
   * 'accept' method for the visitor pattern (necessary for double dispatch).
   *
   * @param visitor   the visitor that visits this sequence
   * @param parameter parameter that should be passed to the visitor
   * @param <P>       type of the visitor's parameters
   * @param <R>       type of the visitor's return values
   * @return          the visitor's return value for this sequence
   */
  public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

}

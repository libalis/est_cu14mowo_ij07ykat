package e2c.middleend.ir;

import e2c.errors.InternalCompilerException;
import e2c.frontend.semantics.types.PrimitiveType;
import e2c.frontend.semantics.types.Type;
import e2c.middleend.ir.visitors.IRVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract superclass for all IR instructions. This class also provides means for chaining
 * instructions in a sequence ({@link e2c.middleend.ir.IRInstructionList}).
 * The actual IR instructions are defined as inner classes of this class.
 */
public abstract class IRInstruction implements Cloneable {

  private IRInstruction previous;
  private IRInstruction next;

  /**
   * Returns the predecessor of this instruction in the instruction list in which it is contained.
   *
   * @return the predecessor of this instruction
   */
  public final IRInstruction getPrevious() {
    return this.previous;
  }

  /**
   * Sets the predecessor of this instruction in the instruction list in which it is contained.
   *
   * @param previous the new predecessor of this instruction
   */
  public final void setPrevious(final IRInstruction previous) {
    this.previous = previous;
  }

  /**
   * Returns the successor of this instruction in the instruction list in which it is contained.
   *
   * @return the successor of this instruction
   */
  public final IRInstruction getNext() {
    return this.next;
  }

  /**
   * Sets the successor of this instruction in the instruction list in which it is contained.
   *
   * @param next the new successor of this instruction
   */
  public final void setNext(final IRInstruction next) {
    this.next = next;
  }

  /**
   * Returns the mnemonic of this instruction, i.e., the human-readable string representation.
   *
   * @return mnemonic of this instruction
   */
  public abstract String mnemonic();

  /**
   * Returns an array containing the operands which are read by this IR instruction.
   *
   * @return operands which are read by this IR instruction
   */
  public abstract IROperand[] getReadOperands();

  /**
   * Returns an array containing the operands which are written by this IR instruction.
   *
   * @return operands which are written by this IR instruction
   */
  public abstract IROperand[] getWrittenOperands();

  /**
   * Returns an identical copy of the instruction using the same operands.
   *
   * @return  the copy of the instruction
   */
  @Override
  public abstract IRInstruction clone();

  /**
   * 'accept' method for the visitor pattern (necessary for double dispatch).
   *
   * @param visitor   the visitor that visits this instruction
   * @param parameter parameter that should be passed to the visitor
   * @param <P>       type of the visitor's parameters
   * @param <R>       type of the visitor's return values
   * @return          the visitor's return value for this instruction
   */
  public abstract <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter);

  @Override
  public abstract String toString();


  // ===============================================================


  /**
   * Abstract superclass for all IR instructions that are (conditional or unconditional) jump
   * instructions.
   */
  public abstract static class Jump extends IRInstruction {

    /**
     * The target label of this jump.
     */
    protected LABEL target;

    /**
     * Creates a new jump instruction.
     *
     * @param target  the target label of the jump
     */
    public Jump(final LABEL target) {
      this.target = target;
    }

    /**
     * Returns the target label of this jump.
     *
     * @return the target label of this jump
     */
    public final LABEL getTarget() {
      return this.target;
    }

    /**
     * Sets the target label of this jump.
     *
     * @param target  the new target label of this jump
     */
    public final void setTarget(final LABEL target) {
      this.target = target;
    }

  }

  /**
   * Abstract superclass for all IR instructions that are conditional jumps.
   */
  public abstract static class ConditionalJump extends Jump {

    /**
     * The left operand of the comparison.
     */
    protected IROperand leftOperand;

    /**
     * The right operand of the comparison.
     */
    protected IROperand rightOperand;

    /**
     * Creates a new conditional jump.
     *
     * @param target        the target label of the jump
     * @param leftOperand   the left operand of the comparison
     * @param rightOperand  the right operand of the comparison
     */
    public ConditionalJump(final LABEL target, final IROperand leftOperand,
        final IROperand rightOperand) {
      super(target);

      this.leftOperand = leftOperand;
      this.rightOperand = rightOperand;
    }

    /**
     * Returns the left operand of the comparison.
     *
     * @return the left operand of the comparison
     */
    public final IROperand getLeftOperand() {
      return this.leftOperand;
    }

    /**
     * Sets the left operand of the comparison.
     *
     * @param leftOperand the new left operand of the comparison
     */
    public final void setLeftOperand(final IROperand leftOperand) {
      this.leftOperand = leftOperand;
    }

    /**
     * Returns the right operand of the comparison.
     *
     * @return the right operand of the comparison
     */
    public final IROperand getRightOperand() {
      return this.rightOperand;
    }

    /**
     * Sets the right operand of the comparison.
     *
     * @param rightOperand the new right operand of the comparison
     */
    public final void setRightOperand(final IROperand rightOperand) {
      this.rightOperand = rightOperand;
    }

    @Override
    public final IROperand[] getReadOperands() {
      return new IROperand[] {this.leftOperand, this.rightOperand};
    }

    @Override
    public final IROperand[] getWrittenOperands() {
      return new IROperand[0];
    }

    @Override
    public String toString() {
      return String.format("%s %s, %s, %s",
          this.mnemonic(), this.leftOperand,
          this.rightOperand, this.target.mnemonic());
    }

  }

  /**
   * Abstract superclass for IR instructions in which a variable is assigned a value.
   */
  public abstract static class Assignment extends IRInstruction {

    /**
     * The target variable which is assigned by this instruction.
     */
    protected IRVariable targetVariable;

    /**
     * Creates a new assignment instruction.
     *
     * @param targetVariable  the target variable which is assigned by this instruction
     */
    public Assignment(final IRVariable targetVariable) {
      this.targetVariable = targetVariable;
    }

    /**
     * Returns the target variable which is assigned by this instruction.
     *
     * @return the target variable which is assigned by this instruction
     */
    public final IRVariable getTargetVariable() {
      return this.targetVariable;
    }

    /**
     * Sets the target variable which is assigned by this instruction.
     *
     * @param targetVariable the target variable which is assigned by this instruction
     */
    public final void setTargetVariable(final IRVariable targetVariable) {
      this.targetVariable = targetVariable;
    }

    @Override
    public final IROperand[] getWrittenOperands() {
      if (this.targetVariable != null) {
        return new IROperand[] {this.targetVariable};
      } else {
        // a call instruction is an assignment with a possibly empty target variable...
        return new IROperand[0];
      }
    }

  }

  /**
   * Abstract superclass for arithmetic binary operations.
   */
  public abstract static class BinaryOperation extends Assignment {

    /**
     * The left operand of the binary operation.
     */
    protected IROperand leftOperand;

    /**
     * The right operand of the binary operation.
     */
    protected IROperand rightOperand;

    /**
     * Creates a new binary operation instruction.
     *
     * @param targetVariable  the target variable which the result value is assigned to
     * @param leftOperand     the left operand of the binary operation
     * @param rightOperand    the right operand of the binary operation
     */
    public BinaryOperation(final IRVariable targetVariable, final IROperand leftOperand,
        final IROperand rightOperand) {
      super(targetVariable);

      this.leftOperand = leftOperand;
      this.rightOperand = rightOperand;
    }

    /**
     * Returns the left operand of this binary operation.
     *
     * @return the left operand of this binary operation
     */
    public final IROperand getLeftOperand() {
      return this.leftOperand;
    }

    /**
     * Sets the left operand of this binary operation.
     *
     * @param leftOperand the left operand of this binary operation
     */
    public final void setLeftOperand(final IROperand leftOperand) {
      this.leftOperand = leftOperand;
    }

    /**
     * Returns the right operand of this binary operation.
     *
     * @return the right operand of this binary operation
     */
    public final IROperand getRightOperand() {
      return this.rightOperand;
    }

    /**
     * Sets the right operand of this binary operation.
     *
     * @param rightOperand the right operand of this binary operation
     */
    public final void setRightOperand(final IROperand rightOperand) {
      this.rightOperand = rightOperand;
    }

    @Override
    public final IROperand[] getReadOperands() {
      return new IROperand[] {this.leftOperand, this.rightOperand};
    }

    @Override
    public String toString() {
      return String.format("%s = %s %s, %s",
          this.targetVariable, this.mnemonic(),
          this.leftOperand, this.rightOperand);
    }

  }

  /**
   * Abstract superclass for all type cast instructions.
   */
  public abstract static class CastOperation extends Assignment {

    /**
     * Operand that is casted to another type.
     */
    protected IROperand castedOperand;

    /**
     * Source type of the cast operation.
     */
    protected final Type sourceType;

    /**
     * Target type of the cast operation.
     */
    protected final Type targetType;

    /**
     * Creates a new type cast instruction.
     *
     * @param targetVariable  the variable which the casted value is assigned to
     * @param castedOperand   the operand that is casted to another type
     * @param sourceType      the source type of the cast operation
     * @param targetType      the target type of the cast operation
     */
    public CastOperation(final IRVariable targetVariable, final IROperand castedOperand,
        final Type sourceType, final Type targetType) {
      super(targetVariable);

      this.castedOperand = castedOperand;
      this.sourceType = sourceType;
      this.targetType = targetType;
    }

    /**
     * Returns the source type of the cast operation.
     *
     * @return the source type of the cast operation
     */
    public final Type getSourceType() {
      return this.sourceType;
    }

    /**
     * Returns the target type of the cast operation.
     *
     * @return the target type of the cast operation
     */
    public final Type getTargetType() {
      return this.targetType;
    }

    /**
     * Returns the operand that is casted to another type.
     *
     * @return the operand that is casted to another type
     */
    public final IROperand getCastedOperand() {
      return this.castedOperand;
    }

    /**
     * Sets the operand that is casted to another type.
     *
     * @param castedOperand the operand that is casted to another type
     */
    public final void setCastedOperand(final IROperand castedOperand) {
      this.castedOperand = castedOperand;
    }

    @Override
    public final IROperand[] getReadOperands() {
      return new IROperand[] {this.castedOperand};
    }

    @Override
    public String toString() {
      return String.format("%s = %s %s",
          this.targetVariable, this.mnemonic(),
          this.castedOperand);
    }

  }


  // ===============================================================


  /**
   * A NOP operation (does nothing).
   */
  public static final class NOP extends IRInstruction {

    @Override
    public final String mnemonic() {
      return "nop";
    }

    @Override
    public final IROperand[] getReadOperands() {
      return new IROperand[0];
    }

    @Override
    public final IROperand[] getWrittenOperands() {
      return new IROperand[0];
    }

    @Override
    public final NOP clone() {
      return new NOP();
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

    @Override
    public final String toString() {
      return this.mnemonic();
    }

  }

  /**
   * A label that can be jumped to by jump instructions. Labels are identified by their number.
   */
  public static final class LABEL extends IRInstruction {

    private final int number;

    /**
     * Creates a new label with a given number.
     *
     * @param number  the number of the new label
     */
    public LABEL(final int number) {
      this.number = number;
    }

    @Override
    public final String mnemonic() {
      return "L" + this.number;
    }

    /**
     * Returns the number of this label.
     *
     * @return the number of this label
     */
    public final int getNumber() {
      return this.number;
    }

    @Override
    public final IROperand[] getReadOperands() {
      return new IROperand[0];
    }

    @Override
    public final IROperand[] getWrittenOperands() {
      return new IROperand[0];
    }

    @Override
    public final LABEL clone() {
      return new LABEL(this.number);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

    @Override
    public final String toString() {
      return this.mnemonic() + ":";
    }

  }

  /**
   * A MOV operation that copies a source operand to a target variable.
   */
  public static final class MOV extends Assignment {

    private IROperand sourceOperand;

    /**
     * Creates a new MOV instruction.
     *
     * @param targetVariable  the target variable which is assigned by the MOV
     * @param sourceOperand   the source operand which is copied to the target variable
     */
    public MOV(final IRVariable targetVariable, final IROperand sourceOperand) {
      super(targetVariable);

      this.sourceOperand = sourceOperand;
    }

    /**
     * Returns the source operand of this MOV instruction which is copied to the target variable.
     *
     * @return  the source operand of this MOV instruction
     */
    public final IROperand getSourceOperand() {
      return this.sourceOperand;
    }

    /**
     * Sets the source operand of this MOV instruction which is copied to the target variable.
     *
     * @param sourceOperand the source operand of this MOV instruction
     */
    public final void setSourceOperand(final IROperand sourceOperand) {
      this.sourceOperand = sourceOperand;
    }

    @Override
    public final IROperand[] getReadOperands() {
      return new IROperand[] {this.sourceOperand};
    }

    @Override
    public final String mnemonic() {
      return "mov";
    }

    @Override
    public final MOV clone() {
      return new MOV(this.targetVariable, this.sourceOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

    @Override
    public final String toString() {
      return String.format("%s = %s %s", this.targetVariable, this.mnemonic(), this.sourceOperand);
    }

  }

  /**
   * A PHI instruction for programs in SSA form.
   */
  public static final class PHI extends Assignment {

    private final List<IROperand> sourceOperands;

    /**
     * Creates a new PHI instruction.
     *
     * @param targetVariable  the target variable which is assigned by the PHI operation
     */
    public PHI(final IRVariable targetVariable) {
      this(targetVariable, new ArrayList<IROperand>());
    }

    /**
     * Creates a new PHI instruction with the given source operands.
     *
     * @param targetVariable  the target variable which is assigned by the PHI operation
     * @param sourceOperands  the source operands of the PHI operation (one per predecessor in the
     *                        control flow graph)
     */
    public PHI(final IRVariable targetVariable, final List<IROperand> sourceOperands) {
      super(targetVariable);
      this.sourceOperands = sourceOperands;
    }

    /**
     * Returns the source operands of this PHI instruction.
     *
     * @return  the source operands of this PHI instruction
     */
    public final List<IROperand> getSourceOperands() {
      return Collections.unmodifiableList(this.sourceOperands);
    }

    /**
     * Adds a source operand.
     *
     * @param sourceOperand the source operand to add
     */
    public final void addSourceOperand(final IROperand sourceOperand) {
      this.sourceOperands.add(sourceOperand);
    }

    /**
     * Removes a source operand.
     *
     * @param index the index of the operand which should be removed
     */
    public final void removeSourceOperand(final int index) {
      if (index < 0 || index >= this.sourceOperands.size()) {
        throw new InternalCompilerException("no source operand at position " + index);
      }

      this.sourceOperands.remove(index);
    }

    /**
     * Replaces a source operand with a new one.
     *
     * @param index         the position of the source operand that should be replaced (must point
     *                      to a source operand that has already been added before)
     * @param sourceOperand the new source operand that replaces the old one
     */
    public final void setSourceOperand(final int index, final IROperand sourceOperand) {
      if (index < 0 || index >= this.sourceOperands.size()) {
        throw new InternalCompilerException("no source operand at position " + index);
      }

      this.sourceOperands.set(index, sourceOperand);
    }

    @Override
    public final IROperand[] getReadOperands() {
      return this.sourceOperands.toArray(new IROperand[this.sourceOperands.size()]);
    }

    @Override
    public final String mnemonic() {
      return "phi";
    }

    @Override
    public final PHI clone() {
      return new PHI(this.targetVariable, new ArrayList<>(this.sourceOperands));
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

    @Override
    public final String toString() {
      final StringBuilder builder = new StringBuilder();

      builder.append(this.targetVariable);
      builder.append(" = ");
      builder.append(this.mnemonic());
      builder.append("(");

      boolean firstOperand = true;
      for (final IROperand sourceOperand : this.sourceOperands) {
        if (firstOperand) {
          firstOperand = false;
        } else {
          builder.append(", ");
        }

        builder.append(sourceOperand);
      }

      builder.append(")");

      return builder.toString();
    }

  }

  /**
   * A LOAD instruction that loads an array element and saves it to a variable.
   */
  public static final class LOAD extends Assignment {

    private IRVariable arrayVariable;
    private IROperand index;

    /**
     * Creates a new LOAD instruction. Multi-dimensional arrays are handled like one-dimensional
     * ones, i.e., the index operand of a multi-dimensional array load corresponds to the index of
     * the serialized (flattened) array.
     *
     * @param targetVariable  the target variable which is assigned to by this LOAD
     * @param arrayVariable   the array from which an element is loaded
     * @param index           the index of the loaded element
     */
    public LOAD(final IRVariable targetVariable, final IRVariable arrayVariable,
        final IROperand index) {
      super(targetVariable);

      this.arrayVariable = arrayVariable;
      this.index = index;
    }

    /**
     * Returns the array from which an element is loaded.
     *
     * @return the array from which an element is loaded
     */
    public final IRVariable getArrayVariable() {
      return this.arrayVariable;
    }

    /**
     * Sets the array from which an element is loaded.
     *
     * @param arrayVariable the array from which an element is loaded
     */
    public final void setArrayVariable(final IRVariable arrayVariable) {
      this.arrayVariable = arrayVariable;
    }

    /**
     * Returns the index of the loaded element. Multi-dimensional arrays are handled like
     * one-dimensional ones, i.e., the index operand of a multi-dimensional array load corresponds
     * to the index of the serialized (flattened) array.
     *
     * @return the index of the loaded element
     */
    public final IROperand getIndex() {
      return this.index;
    }

    /**
     * Sets the index of the loaded element. Multi-dimensional arrays are handled like
     * one-dimensional ones, i.e., the index operand of a multi-dimensional array load corresponds
     * to the index of the serialized (flattened) array.
     *
     * @param index the index of the loaded element
     */
    public final void setIndex(final IROperand index) {
      this.index = index;
    }

    @Override
    public final IROperand[] getReadOperands() {
      return new IROperand[] {this.arrayVariable, this.index};
    }

    @Override
    public final String mnemonic() {
      return "load";
    }

    @Override
    public final LOAD clone() {
      return new LOAD(this.targetVariable, this.arrayVariable, this.index);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

    @Override
    public final String toString() {
      return String.format("%s = %s %s[%s]",
          this.targetVariable, this.mnemonic(),
          this.arrayVariable, this.index);
    }

  }

  /**
   * A STORE instruction that stores a source operand to an array element.
   */
  public static final class STORE extends IRInstruction {

    private IRVariable arrayVariable;
    private IROperand index;
    private IROperand sourceOperand;

    /**
     * Creates a new STORE instruction. Multi-dimensional arrays are handled like one-dimensional
     * ones, i.e., the index operand of a multi-dimensional array load corresponds to the index of
     * the serialized (flattened) array.
     *
     * @param arrayVariable the array in which the element is written
     * @param index         the index of the written array element
     * @param sourceOperand the source operand which is stored to the array
     */
    public STORE(final IRVariable arrayVariable, final IROperand index,
        final IROperand sourceOperand) {
      this.arrayVariable = arrayVariable;
      this.index = index;
      this.sourceOperand = sourceOperand;
    }

    /**
     * Returns the array in which the element is written.
     *
     * @return the array in which the element is written
     */
    public final IRVariable getArrayVariable() {
      return this.arrayVariable;
    }

    /**
     * Sets the array in which the element is written.
     *
     * @param arrayVariable the array in which the element is written
     */
    public final void setArrayVariable(final IRVariable arrayVariable) {
      this.arrayVariable = arrayVariable;
    }

    /**
     * Returns the index of the written element. Multi-dimensional arrays are handled like
     * one-dimensional ones, i.e., the index operand of a multi-dimensional array load corresponds
     * to the index of the serialized (flattened) array.
     *
     * @return the index of the written element
     */
    public final IROperand getIndex() {
      return this.index;
    }

    /**
     * Sets the index of the written element. Multi-dimensional arrays are handled like
     * one-dimensional ones, i.e., the index operand of a multi-dimensional array load corresponds
     * to the index of the serialized (flattened) array.
     *
     * @param index the index of the written element
     */
    public final void setIndex(final IROperand index) {
      this.index = index;
    }

    /**
     * Returns the source operand which is stored to the array.
     *
     * @return the source operand which is stored to the array
     */
    public final IROperand getSourceOperand() {
      return this.sourceOperand;
    }

    /**
     * Sets the source operand which is stored to the array.
     *
     * @param sourceOperand the source operand which is stored to the array
     */
    public final void setSourceOperand(final IROperand sourceOperand) {
      this.sourceOperand = sourceOperand;
    }

    @Override
    public final IROperand[] getReadOperands() {
      return new IROperand[] {this.index, this.sourceOperand, this.arrayVariable};
    }

    @Override
    public final IROperand[] getWrittenOperands() {
      return new IROperand[] {};
    }

    @Override
    public final String mnemonic() {
      return "store";
    }

    @Override
    public final STORE clone() {
      return new STORE(this.arrayVariable, this.index, this.sourceOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

    @Override
    public final String toString() {
      return String.format("%s[%s] = %s %s",
          this.arrayVariable, this.index,
          this.mnemonic(), this.sourceOperand);
    }

  }

  /**
   * An arithmetic ADD instruction.
   */
  public static final class ADD extends BinaryOperation {

    /**
     * Creates a new ADD instruction.
     *
     * @param targetVariable  the target variable which the result value is assigned to
     * @param leftOperand     the left operand of the binary operation
     * @param rightOperand    the right operand of the binary operation
     */
    public ADD(final IRVariable targetVariable, final IROperand leftOperand,
        final IROperand rightOperand) {
      super(targetVariable, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "add";
    }

    @Override
    public final ADD clone() {
      return new ADD(this.targetVariable, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * An arithmetic SUB instruction.
   */
  public static final class SUB extends BinaryOperation {

    /**
     * Creates a new SUB instruction.
     *
     * @param targetVariable  the target variable which the result value is assigned to
     * @param leftOperand     the left operand of the binary operation
     * @param rightOperand    the right operand of the binary operation
     */
    public SUB(final IRVariable targetVariable,
        final IROperand leftOperand, final IROperand rightOperand) {
      super(targetVariable, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "sub";
    }

    @Override
    public final SUB clone() {
      return new SUB(this.targetVariable, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * An arithmetic MUL instruction.
   */
  public static final class MUL extends BinaryOperation {

    /**
     * Creates a new MUL instruction.
     *
     * @param targetVariable  the target variable which the result value is assigned to
     * @param leftOperand     the left operand of the binary operation
     * @param rightOperand    the right operand of the binary operation
     */
    public MUL(final IRVariable targetVariable,
        final IROperand leftOperand, final IROperand rightOperand) {
      super(targetVariable, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "mul";
    }

    @Override
    public final MUL clone() {
      return new MUL(this.targetVariable, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * An arithmetic DIV instruction.
   */
  public static final class DIV extends BinaryOperation {

    /**
     * Creates a new DIV instruction.
     *
     * @param targetVariable  the target variable which the result value is assigned to
     * @param leftOperand     the left operand of the binary operation
     * @param rightOperand    the right operand of the binary operation
     */
    public DIV(final IRVariable targetVariable,
        final IROperand leftOperand, final IROperand rightOperand) {
      super(targetVariable, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "div";
    }

    @Override
    public final DIV clone() {
      return new DIV(this.targetVariable, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * A JMP instruction (unconditional jump).
   */
  public static final class JMP extends Jump {

    /**
     * Creates a new unconditional jump instruction.
     *
     * @param target  the target label to which this jump instruction jumps to
     */
    public JMP(final LABEL target) {
      super(target);
    }

    @Override
    public final String mnemonic() {
      return "jmp";
    }

    @Override
    public final IROperand[] getReadOperands() {
      return new IROperand[0];
    }


    @Override
    public final IROperand[] getWrittenOperands() {
      return new IROperand[0];
    }

    @Override
    public final JMP clone() {
      return new JMP(this.target);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

    @Override
    public final String toString() {
      return String.format("%s %s", this.mnemonic(), this.target.mnemonic());
    }

  }

  /**
   * A JEQ conditional jump instruction (jump if equal).
   */
  public static final class JEQ extends ConditionalJump {

    /**
     * Creates a new JEQ instruction (jump if equal).
     *
     * @param target        the target variable this instruction jumps to if the comparison is true
     * @param leftOperand   the left operand of the comparison
     * @param rightOperand  the right operand of the comparison
     */
    public JEQ(final LABEL target, final IROperand leftOperand, final IROperand rightOperand) {
      super(target, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "jeq";
    }

    @Override
    public final JEQ clone() {
      return new JEQ(this.target, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * A JNE conditional jump instruction (jump if not equal).
   */
  public static final class JNE extends ConditionalJump {

    /**
     * Creates a new JNE instruction (jump if not equal).
     *
     * @param target        the target variable this instruction jumps to if the comparison is true
     * @param leftOperand   the left operand of the comparison
     * @param rightOperand  the right operand of the comparison
     */
    public JNE(final LABEL target, final IROperand leftOperand, final IROperand rightOperand) {
      super(target, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "jne";
    }

    @Override
    public final JNE clone() {
      return new JNE(this.target, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * A JLT conditional jump instruction (jump if less than).
   */
  public static final class JLT extends ConditionalJump {

    /**
     * Creates a new JLT instruction (jump if less than).
     *
     * @param target        the target variable this instruction jumps to if the comparison is true
     * @param leftOperand   the left operand of the comparison
     * @param rightOperand  the right operand of the comparison
     */
    public JLT(final LABEL target, final IROperand leftOperand, final IROperand rightOperand) {
      super(target, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "jlt";
    }

    @Override
    public final JLT clone() {
      return new JLT(this.target, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * A JLE conditional jump instruction (jump if less or equal).
   */
  public static final class JLE extends ConditionalJump {

    /**
     * Creates a new JLE instruction (jump if less or equal).
     *
     * @param target        the target variable this instruction jumps to if the comparison is true
     * @param leftOperand   the left operand of the comparison
     * @param rightOperand  the right operand of the comparison
     */
    public JLE(final LABEL target, final IROperand leftOperand, final IROperand rightOperand) {
      super(target, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "jle";
    }

    @Override
    public final JLE clone() {
      return new JLE(this.target, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * A JGT conditional jump instruction (jump if greater than).
   */
  public static final class JGT extends ConditionalJump {

    /**
     * Creates a new JGT instruction (jump if greater than).
     *
     * @param target        the target variable this instruction jumps to if the comparison is true
     * @param leftOperand   the left operand of the comparison
     * @param rightOperand  the right operand of the comparison
     */
    public JGT(final LABEL target, final IROperand leftOperand, final IROperand rightOperand) {
      super(target, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "jgt";
    }

    @Override
    public final JGT clone() {
      return new JGT(this.target, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * A JGE conditional jump instruction (jump if greater or equal).
   */
  public static final class JGE extends ConditionalJump {

    /**
     * Creates a new JGE instruction (jump if greater or equal).
     *
     * @param target        the target variable this instruction jumps to if the comparison is true
     * @param leftOperand   the left operand of the comparison
     * @param rightOperand  the right operand of the comparison
     */
    public JGE(final LABEL target, final IROperand leftOperand, final IROperand rightOperand) {
      super(target, leftOperand, rightOperand);
    }

    @Override
    public final String mnemonic() {
      return "jge";
    }

    @Override
    public final JGE clone() {
      return new JGE(this.target, this.leftOperand, this.rightOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * A CALL instruction (function call).
   */
  public static final class CALL extends Assignment {

    private String callee; // using a string here allows us to call library functions easily
    private Type returnType;
    private final List<IROperand> arguments;

    /**
     * Creates a new CALL instruction.
     *
     * @param targetVariable  the target variable which the result of the function call is assigned
     *                        to (may be null)
     * @param callee          the name of the callee function
     * @param returnType      the return type of the callee function
     */
    public CALL(final IRVariable targetVariable, final String callee, final Type returnType) {
      this(targetVariable, callee, returnType, new ArrayList<IROperand>());
    }

    /**
     * Creates a new CALL instruction.
     *
     * @param targetVariable  the target variable which the result of the function call is assigned
     *                        to (may be null)
     * @param callee          the name of the callee function
     * @param returnType      the return type of the callee function
     * @param arguments       the list of operands which are passed as arguments
     */
    public CALL(final IRVariable targetVariable, final String callee, final Type returnType,
        final List<IROperand> arguments) {
      super(targetVariable);

      this.callee = callee;
      this.returnType = returnType;
      this.arguments = arguments;
    }

    /**
     * Returns the name of the callee function.
     *
     * @return the name of the callee function
     */
    public final String getCallee() {
      return this.callee;
    }

    /**
     * Sets the name of the callee function.
     *
     * @param callee the name of the callee function
     */
    public final void setCallee(final String callee) {
      this.callee = callee;
    }

    /**
     * Returns the return type of the callee function.
     *
     * @return the return type of the callee function
     */
    public final Type getReturnType() {
      return this.returnType;
    }

    /**
     * Sets the return type of the callee function.
     *
     * @param returnType  the return type of the callee function
     */
    public final void setReturnType(final Type returnType) {
      this.returnType = returnType;
    }

    /**
     * Returns a list of the operands that are passed as arguments to the callee.
     *
     * @return a list of the operands that are passed as arguments
     */
    public final List<IROperand> getArguments() {
      return Collections.unmodifiableList(this.arguments);
    }

    /**
     * Adds an argument operand.
     *
     * @param argument  the argument operand to add
     */
    public final void addArgument(final IROperand argument) {
      this.arguments.add(argument);
    }

    /**
     * Replaces an argument operand with a new one.
     *
     * @param index     the position of the argument operand that should be replaced (must point to
     *                  an argument operand that has already been added before)
     * @param argument  the new argument operand that replaces the old one
     */
    public final void setArgument(final int index, final IROperand argument) {
      if (index < 0 || index >= this.arguments.size()) {
        throw new InternalCompilerException("no argument at position " + index);
      }

      this.arguments.set(index, argument);
    }

    @Override
    public final String mnemonic() {
      return "call";
    }

    @Override
    public final IROperand[] getReadOperands() {
      return this.arguments.toArray(new IROperand[this.arguments.size()]);
    }

    @Override
    public final CALL clone() {
      return new CALL(this.targetVariable, this.callee, this.returnType,
          new ArrayList<>(this.arguments));
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

    @Override
    public final String toString() {
      final StringBuilder builder = new StringBuilder();

      if (this.targetVariable != null) {
        builder.append(targetVariable);
        builder.append(" = ");
      }

      builder.append(this.mnemonic());
      builder.append(" ");

      builder.append(this.callee);
      builder.append("(");

      boolean first = true;
      for (final IROperand argument : this.arguments) {
        if (!first) {
          builder.append(", ");
        } else {
          first = false;
        }

        builder.append(argument);
      }

      builder.append(")");

      return builder.toString();
    }

  }

  /**
   * A RET instruction (return from function).
   */
  public static final class RET extends IRInstruction {

    private IROperand returnValue;

    /**
     * Creates a new RET instruction without a return value.
     */
    public RET() {
      this.returnValue = null;
    }

    /**
     * Creates a new RET instruction with a return value.
     *
     * @param returnValue the value that is returned by the return instruction
     */
    public RET(final IROperand returnValue) {
      this.returnValue = returnValue;
    }

    /**
     * Returns whether this return instruction returns a value.
     *
     * @return true, if this return instruction returns a value
     */
    public final boolean hasReturnValue() {
      return (this.returnValue != null);
    }

    /**
     * Returns the return value of this return instruction.
     *
     * @return the return value of this return instruction
     */
    public final IROperand getReturnValue() {
      return this.returnValue;
    }

    /**
     * Sets the return value of this return instruction.
     *
     * @param returnValue the new return value of this return instruction
     */
    public final void setReturnValue(final IROperand returnValue) {
      this.returnValue = returnValue;
    }

    @Override
    public final IROperand[] getReadOperands() {
      if (hasReturnValue()) {
        return new IROperand[] {this.returnValue};
      } else {
        return new IROperand[0];
      }
    }

    @Override
    public final IROperand[] getWrittenOperands() {
      return new IROperand[0];
    }

    @Override
    public final String mnemonic() {
      return "ret";
    }

    @Override
    public final RET clone() {
      return new RET(this.returnValue);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

    @Override
    public final String toString() {
      if (this.hasReturnValue()) {
        return String.format("%s %s", this.mnemonic(), this.returnValue);
      } else {
        return this.mnemonic();
      }
    }

  }

  /**
   * An I2R instruction (type cast from integer to real).
   */
  public static final class I2R extends CastOperation {

    /**
     * Creates a new I2R instruction (type cast from integer to real).
     *
     * @param targetVariable  the target variable which the casted value is assigned to
     * @param castedOperand   the source operand which is casted from integer to real
     */
    public I2R(final IRVariable targetVariable, final IROperand castedOperand) {
      super(targetVariable, castedOperand, PrimitiveType.IntType, PrimitiveType.RealType);
    }

    @Override
    public final String mnemonic() {
      return "i2r";
    }

    @Override
    public final I2R clone() {
      return new I2R(this.targetVariable, this.castedOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

  /**
   * A R2I instruction (type cast from real to integer).
   */
  public static final class R2I extends CastOperation {

    /**
     * Creates a new R2I instruction (type cast from real to integer).
     *
     * @param targetVariable  the target variable which the casted value is assigned to
     * @param castedOperand   the source operand which is casted from real to integer
     */
    public R2I(final IRVariable targetVariable, final IROperand castedOperand) {
      super(targetVariable, castedOperand, PrimitiveType.RealType, PrimitiveType.IntType);
    }

    @Override
    public final String mnemonic() {
      return "r2i";
    }

    @Override
    public final R2I clone() {
      return new R2I(this.targetVariable, this.castedOperand);
    }

    @Override
    public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
      return visitor.visit(this, parameter);
    }

  }

}

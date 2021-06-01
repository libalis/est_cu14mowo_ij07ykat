package e2c.middleend.optimizer.data;

import e2c.errors.InternalCompilerException;
import e2c.frontend.semantics.types.Type;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRInstruction.BinaryOperation;
import e2c.middleend.ir.IROperand;
import e2c.middleend.ir.IRVariable;

/**
 * Represents an expression that is computed by a single IR instruction. Used in the available
 * expression analysis pass to represent expressions that are available at a certain program point.
 * Expressions are canonized (i.e., the operands are swapped to a canonical ordering if possible).
 */
public final class Expression {

  /**
   * Represents the operator of an expression.
   */
  public static enum OperatorKind {

    /**
     * Addition.
     */
    ADD("+", true),

    /**
     * Subtraction.
     */
    SUB("-", false),

    /**
     * Multiplication.
     */
    MUL("*", true),

    /**
     * Division.
     */
    DIV("/", false);

    private final String stringRepresentation;
    private final boolean isCommutative;

    private OperatorKind(final String stringRepresentation, final boolean isCommutative) {
      this.stringRepresentation = stringRepresentation;
      this.isCommutative = isCommutative;
    }

    /**
     * Returns the string representation of the operator.
     *
     * @return  the string representation of the operator
     */
    public final String getStringRepresentation() {
      return this.stringRepresentation;
    }

    /**
     * Returns whether this operator is commutative.
     *
     * @return  true, if this operator is commutative
     */
    public final boolean isCommutative() {
      return this.isCommutative;
    }

    @Override
    public final String toString() {
      return this.stringRepresentation;
    }

  }

  private final OperatorKind operator;
  private final Type type;
  private final IROperand leftOperand;
  private final IROperand rightOperand;

  /**
   * Creates a new expression with the given operator and operands. Operands are swapped to a
   * canonical ordering if possible.
   *
   * @param operator      the operator of the expression
   * @param type          the type of the operands
   * @param leftOperand   the left operand
   * @param rightOperand  the right operand
   */
  public Expression(final OperatorKind operator, final Type type,
      final IROperand leftOperand, final IROperand rightOperand) {
    this.operator = operator;
    this.type = type;

    if (!operator.isCommutative()
        || (leftOperand.toString().compareTo(rightOperand.toString()) < 0)) {
      this.leftOperand = leftOperand;
      this.rightOperand = rightOperand;
    } else {
      this.leftOperand = rightOperand;
      this.rightOperand = leftOperand;
    }
  }

  /**
   * Returns the expression that is computed by the given instruction. Note that the instruction has
   * to be an arithmetic instruction (ADD, SUB, MUL, DIV; to check this, use
   * {@link #computesExpression(IRInstruction)}).
   *
   * @param instruction the (arithmetic) instruction for which the computed expression should be
   *                    determined
   * @return            the expression that is computed by the instruction
   */
  public static final Expression forInstruction(final IRInstruction instruction) {
    if (!(instruction instanceof BinaryOperation)) {
      throw new InternalCompilerException(
          String.format("cannot create expression for a '%s' instruction", instruction.mnemonic()));
    }

    final BinaryOperation binaryOperation = (BinaryOperation) instruction;

    final Type type = binaryOperation.getTargetVariable().getType();

    final IROperand leftOperand = binaryOperation.getLeftOperand();
    final IROperand rightOperand = binaryOperation.getRightOperand();

    final OperatorKind operator;
    {
      if (binaryOperation instanceof IRInstruction.ADD) {
        operator = OperatorKind.ADD;
      } else if (binaryOperation instanceof IRInstruction.SUB) {
        operator = OperatorKind.SUB;
      } else if (binaryOperation instanceof IRInstruction.MUL) {
        operator = OperatorKind.MUL;
      } else if (binaryOperation instanceof IRInstruction.DIV) {
        operator = OperatorKind.DIV;
      } else {
        throw new InternalCompilerException(String.format(
            "cannot create expression for a '%s' instruction", instruction.mnemonic()));
      }
    }

    return new Expression(operator, type, leftOperand, rightOperand);
  }

  /**
   * Checks whether the given instruction is an arithmetic instruction that computes an expression.
   *
   * @param instruction the instruction that should be checked
   * @return            true, if the given instruction is an arithmetic instruction that computes
   *                    an expression
   */
  public static final boolean computesExpression(final IRInstruction instruction) {
    return (instruction instanceof IRInstruction.ADD)
        || (instruction instanceof IRInstruction.SUB)
        || (instruction instanceof IRInstruction.MUL)
        || (instruction instanceof IRInstruction.DIV);
  }

  /**
   * Returns the operator of this expression.
   *
   * @return  the operator of this expression.
   */
  public final OperatorKind getOperator() {
    return this.operator;
  }

  /**
   * Returns the type of this expression's operands.
   *
   * @return  the type of this expression's operands.
   */
  public final Type getType() {
    return this.type;
  }

  /**
   * Returns the left operand of this expression.
   *
   * @return  the left operand of this expression
   */
  public final IROperand getLeftOperand() {
    return this.leftOperand;
  }

  /**
   * Returns the right operand of this expression.
   *
   * @return  the right operand of this expression
   */
  public final IROperand getRightOperand() {
    return this.rightOperand;
  }

  /**
   * Checks whether this expression uses the given IR operand.
   *
   * @param operand the IR operand that should be checked for
   * @return        true, if this expression uses the given IR operand
   */
  public final boolean containsOperand(final IROperand operand) {
    return (this.leftOperand.equals(operand) || this.rightOperand.equals(operand));
  }

  private final boolean isGlobalVariable(final IROperand operand) {
    return ((operand instanceof IRVariable) && ((IRVariable) operand).isGlobal());
  }

  /**
   * Checks whether this expression uses at least one global variable.
   *
   * @return  true, if this expression uses at least one global variable
   */
  public final boolean containsGlobalVariable() {
    return (isGlobalVariable(this.leftOperand) || isGlobalVariable(this.rightOperand));
  }

  @Override
  public final int hashCode() {
    int hashCode = 13;
    hashCode = 37 * hashCode + this.operator.hashCode();
    hashCode = 37 * hashCode + this.leftOperand.hashCode();
    hashCode = 37 * hashCode + this.rightOperand.hashCode();
    return hashCode;
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof Expression)) {
      return false;
    }

    final Expression otherExpression = (Expression) other;

    return (this.operator == otherExpression.operator
        && this.leftOperand.equals(otherExpression.leftOperand)
        && this.rightOperand.equals(otherExpression.rightOperand));
  }

  @Override
  public final String toString() {
    return String.format(
        "%s %s %s", this.leftOperand, this.operator, this.rightOperand);
  }

}

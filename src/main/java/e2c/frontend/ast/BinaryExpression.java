package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract superclass for all binary expression AST nodes.
 */
public final class BinaryExpression extends Expression {

  /**
   * Represents the different operators a binary expression can have.
   */
  public static enum BinaryOperator {
    /**
     * Logical 'or'.
     */
    OR            ("or",  0, true, false, false),
    /**
     * Logical 'and'.
     */
    AND           ("and", 1, true, false, false),

    /**
     * Arithmetic addition ('+').
     */
    PLUS          ("+",   3, false, true, false),
    /**
     * Arithmetic subtraction ('-').
     */
    MINUS         ("-",   3, false, true, false),
    /**
     * Arithmetic multiplication ('*').
     */
    MUL           ("*",   4, false, true, false),
    /**
     * Arithmetic division ('/').
     */
    DIV           ("/",   4, false, true, false),

    /**
     * Compare if equal.
     */
    EQUALS        ("==",  2, false, false, true),
    /**
     * Compare if not equal.
     */
    NOT_EQUALS    ("!=",  2, false, false, true),
    /**
     * Compare if less.
     */
    LESS          ("<",   2, false, false, true),
    /**
     * Compare if less or equal.
     */
    LESS_EQUALS   ("<=",  2, false, false, true),
    /**
     * Compare if greater.
     */
    GREATER       (">",   2, false, false, true),
    /**
     * Compare if greater or equal.
     */
    GREATER_EQUALS(">=",  2, false, false, true);

    /**
     * The precedence of this binary operator (a higher value means a higher precedence).
     */
    public final int precedence;

    /**
     * The string representation of this binary operator.
     */
    public final String stringRepresentation;

    /**
     * Specifies whether this binary operator is a logical operator.
     */
    public final boolean isLogicalOperator;

    /**
     * Specifies whether this binary operator is an arithmetic operator.
     */
    public final boolean isArithmeticOperator;

    /**
     * Specifies whether this binary operator is a compare operator.
     */
    public final boolean isCompareOperator;

    private BinaryOperator(final String stringRepresentation, final int precedence,
        final boolean isLogicalOperator, final boolean isArithmeticOperator,
        final boolean isCompareOperator) {
      this.precedence = precedence;
      this.stringRepresentation = stringRepresentation;
      this.isLogicalOperator = isLogicalOperator;
      this.isArithmeticOperator = isArithmeticOperator;
      this.isCompareOperator = isCompareOperator;
    }

    @Override
    public final String toString() {
      return this.stringRepresentation;
    }

  }

  private BinaryOperator operator;
  private Expression leftOperand;
  private Expression rightOperand;

  /**
   * Creates a new AST node that represents a binary expression.
   *
   * @param sourceRange   specifies the position in the input program
   * @param operator      the binary operator of this expression
   * @param leftOperand   the expression on the left hand side
   * @param rightOperand  the expression on the right hand side
   */
  public BinaryExpression(final SourceRange sourceRange,
      final BinaryOperator operator,
      final Expression leftOperand, final Expression rightOperand) {
    super(sourceRange);

    this.operator = operator;
    this.leftOperand = leftOperand;
    this.rightOperand = rightOperand;
  }

  /**
   * Returns the binary operator of this expression.
   *
   * @return the binary operator of this expression
   */
  public final BinaryOperator getOperator() {
    return this.operator;
  }

  /**
   * Returns the expression on the left hand side.
   *
   * @return the expression on the left hand side
   */
  public final Expression getLeftOperand() {
    return this.leftOperand;
  }

  /**
   * Replaces the expression on the left hand side with a new one.
   *
   * @param leftOperand the new expression on the left hand side that replaces the old one
   */
  public final void setLeftOperand(final Expression leftOperand) {
    this.leftOperand = leftOperand;
  }

  /**
   * Returns the expression on the right hand side.
   *
   * @return the expression on the right hand side
   */
  public final Expression getRightOperand() {
    return this.rightOperand;
  }

  /**
   * Replaces the expression on the right hand side with a new one.
   *
   * @param rightOperand the new expression on the right hand side that replaces the old one
   */
  public final void setRightOperand(final Expression rightOperand) {
    this.rightOperand = rightOperand;
  }

  /**
   * Replaces the binary operator of this expression.
   *
   * @param operator the new binary operator that replaces the old one
   */
  public final void setOperator(final BinaryOperator operator) {
    this.operator = operator;
  }

  /**
   * Returns whether this binary expression is a logical expression (as defined by the operator).
   *
   * @return true, if this binary expression is a logical expression
   */
  public final boolean isLogicalExpression() {
    return this.operator.isLogicalOperator;
  }

  /**
   * Returns whether this binary expression is an arithmetic expression (as defined by the
   * operator).
   *
   * @return true, if this binary expression is an arithmetic expression
   */
  public final boolean isArithmeticExpression() {
    return this.operator.isArithmeticOperator;
  }

  /**
   * Returns whether this binary expression is a compare expression (as defined by the operator).
   *
   * @return true, if this binary expression is a compare expression
   */
  public final boolean isCompareExpression() {
    return this.operator.isCompareOperator;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final String toString() {
    return this.operator.stringRepresentation;
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(2);
    children.add(this.leftOperand);
    children.add(this.rightOperand);

    return children;
  }

}

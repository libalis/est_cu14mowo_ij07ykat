package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * AST node that represents an assign statement.
 */
public final class AssignStatement extends Statement {

  private Expression leftHandSide;
  private Expression rightHandSide;

  /**
   * Creates a new AST node that represents an assign statement.
   *
   * @param sourceRange   specifies the position in the input program
   * @param leftHandSide  expression on the assignment's left hand side
   * @param rightHandSide expression on the assignment's right hand side
   */
  public AssignStatement(final SourceRange sourceRange,
      final Expression leftHandSide, final Expression rightHandSide) {
    super(sourceRange);

    this.leftHandSide = leftHandSide;
    this.rightHandSide = rightHandSide;
  }

  /**
   * Returns the expression on the assignment's left hand side.
   *
   * @return the expression on the assignment's left hand side
   */
  public final Expression getLeftHandSide() {
    return this.leftHandSide;
  }

  /**
   * Replaces the expression on the assignment's left hand side with a new one.
   *
   * @param leftHandSide the assignment's new left hand side expression
   */
  public final void setLeftHandSide(final Expression leftHandSide) {
    this.leftHandSide = leftHandSide;
  }

  /**
   * Returns the expression on the assignment's right hand side.
   *
   * @return the expression on the assignment's right hand side
   */
  public final Expression getRightHandSide() {
    return this.rightHandSide;
  }

  /**
   * Replaces the expression on the assignment's right hand side with a new one.
   *
   * @param rightHandSide the assignment's new right hand side expression
   */
  public final void setRightHandSide(final Expression rightHandSide) {
    this.rightHandSide = rightHandSide;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final String toString() {
    return ":=";
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(2);
    children.add(this.leftHandSide);
    children.add(this.rightHandSide);

    return children;
  }

}

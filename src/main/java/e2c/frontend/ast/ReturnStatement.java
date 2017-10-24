package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * AST node that represents a return statement.
 */
public final class ReturnStatement extends Statement {

  private Expression returnValue;

  /**
   * Creates a new AST node that represents a return statement without a return value expression
   * (needed for void functions).
   *
   * @param sourceRange specifies the position in the source program
   */
  public ReturnStatement(final SourceRange sourceRange) {
    super(sourceRange);
  }

  /**
   * Creates a new AST node that represents a return statement with a return value expression.
   *
   * @param sourceRange specifies the position in the source program
   * @param returnValue the return value expression of this return statement
   */
  public ReturnStatement(final SourceRange sourceRange, final Expression returnValue) {
    super(sourceRange);

    this.returnValue = returnValue;
  }

  /**
   * Returns whether this return statement has a return value expression.
   *
   * @return true, if this return statement has a return value expression
   */
  public final boolean hasReturnValue() {
    return (this.returnValue != null);
  }

  /**
   * Returns the return value expression of this return statement. May be null if the return
   * statement does not have a return value.
   *
   * @return the return value expression (or null if the return statement does not return anything)
   */
  public final Expression getReturnValue() {
    return this.returnValue;
  }

  /**
   * Replaces the return value expression of this return statement with a new one.
   *
   * @param returnValue the new return value expression that replaces the old one
   */
  public final void setReturnValue(final Expression returnValue) {
    this.returnValue = returnValue;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(1);
    if (this.hasReturnValue()) {
      children.add(this.returnValue);
    }

    return children;
  }

}

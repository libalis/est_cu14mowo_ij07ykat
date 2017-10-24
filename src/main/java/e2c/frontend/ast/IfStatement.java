package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * AST node that represents an if statement (with an optional else block).
 */
public final class IfStatement extends Statement {

  private Expression condition;
  private final Block thenBlock;
  private final Block elseBlock;

  /**
   * Creates a new AST node that represents an if statement with an else block.
   *
   * @param sourceRange specifies the position in the input program
   * @param condition   conditional expression of the if statement
   * @param thenBlock   then block
   * @param elseBlock   else block
   */
  public IfStatement(final SourceRange sourceRange, final Expression condition,
      final Block thenBlock, final Block elseBlock) {
    super(sourceRange);

    this.condition = condition;
    this.thenBlock = thenBlock;
    this.elseBlock = elseBlock;
  }

  /**
   * Creates a new AST node that represents an if statement without an else block.
   *
   * @param sourceRange specifies the position in the input program
   * @param condition   conditional expression of the if statement
   * @param thenBlock   then block
   */
  public IfStatement(final SourceRange sourceRange, final Expression condition,
      final Block thenBlock) {
    super(sourceRange);

    this.condition = condition;
    this.thenBlock = thenBlock;
    this.elseBlock = null;
  }

  /**
   * Returns the conditional expression of the if statement.
   *
   * @return the conditional expression of the if statement
   */
  public final Expression getCondition() {
    return this.condition;
  }

  /**
   * Replaces the conditional expression of the if statement with a new one.
   *
   * @param condition the new conditional expression that replaces the old one
   */
  public final void setCondition(final Expression condition) {
    this.condition = condition;
  }

  /**
   * Returns the then block of the if statement.
   *
   * @return the then block of the if statement
   */
  public final Block getThenBlock() {
    return this.thenBlock;
  }

  /**
   * Returns the else block of the if statement (may be null).
   *
   * @return the else block of the if statement (may be null)
   */
  public final Block getElseBlock() {
    return this.elseBlock;
  }

  /**
   * Returns whether the if statement has an else block.
   *
   * @return true, if the if statement has an else block
   */
  public final boolean hasElseBlock() {
    return (this.elseBlock != null);
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>();
    children.add(this.condition);
    children.add(this.thenBlock);
    if (hasElseBlock()) {
      children.add(this.elseBlock);
    }

    return children;
  }

}

package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

public final class WhileStatement extends Statement {
  private Expression condition;
  private final Block block;

  public WhileStatement(final SourceRange sourceRange, final Expression condition, final Block block) {
    super(sourceRange);
    this.condition = condition;
    this.block = block;
  }

  public final Expression getCondition() {
    return this.condition;
  }

  public final void setCondition(final Expression condition) {
    this.condition = condition;
  }

  public final Block getBlock() {
    return this.block;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(2);
    children.add(this.condition);
    children.add(this.block);
    return children;
  }
}

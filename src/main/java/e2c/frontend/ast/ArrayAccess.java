package e2c.frontend.ast;

import e2c.errors.InternalCompilerException;
import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ArrayAccess extends Expression {
  private final Identifier identifier;
  private final List<Expression> arithmeticExpressions;

  public ArrayAccess(final SourceRange sourceRange, final Identifier identifier) {
    super(sourceRange);
    this.identifier = identifier;
    this.arithmeticExpressions = new ArrayList<Expression>();
  }

  public final Identifier getIdentifier() {
    return this.identifier;
  }

  public final void addArithmeticExpression(final Expression argument) {
    this.arithmeticExpressions.add(argument);
  }

  public final void setArithmeticExpression(final int index, final Expression argument) {
    if (index < 0 || index >= this.arithmeticExpressions.size()) {
      throw new InternalCompilerException(
          String.format("invalid index for argument expression: %d", index));
    }
    this.arithmeticExpressions.set(index, argument);
  }

  public final List<Expression> getArithmeticExpressions() {
    return Collections.unmodifiableList(this.arithmeticExpressions);
  }

  public final int getNumberOfArguments() {
    return this.arithmeticExpressions.size();
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(this.getNumberOfArguments() + 1);
    children.add(this.identifier);
    children.addAll(this.arithmeticExpressions);
    return children;
  }
}

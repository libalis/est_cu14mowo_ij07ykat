package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * AST node that represents a type cast expression.
 */
public final class TypeCast extends Expression {

  private Expression castedExpression;
  private final TypeName targetTypeName;

  /**
   * Creates a new AST node that represents a type cast expression.
   *
   * @param sourceRange       specifies the position in the source program
   * @param castedExpression  the expression the value of which is casted to another type
   * @param targetTypeName    type name of the cast's target type
   */
  public TypeCast(final SourceRange sourceRange, final Expression castedExpression,
      final TypeName targetTypeName) {
    super(sourceRange);

    this.castedExpression = castedExpression;
    this.targetTypeName = targetTypeName;
  }

  /**
   * Returns the type name of the cast's target type.
   *
   * @return the type name of the cast's target type
   */
  public final TypeName getTargetTypeName() {
    return this.targetTypeName;
  }

  /**
   * Returns the expression the value of which is casted to another type.
   *
   * @return the expression the value of which is casted to another type
   */
  public final Expression getCastedExpression() {
    return this.castedExpression;
  }

  /**
   * Sets the expression the value of which is casted to another type.
   *
   * @param castedExpression  the expression the value of which is casted to another type
   */
  public final void setCastedExpression(final Expression castedExpression) {
    this.castedExpression = castedExpression;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(2);
    children.add(this.targetTypeName);
    children.add(this.castedExpression);

    return children;
  }

}

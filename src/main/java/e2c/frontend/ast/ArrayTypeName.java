package e2c.frontend.ast;

import e2c.errors.InternalCompilerException;
import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * AST node that represents an array type name (as used in the definition of an array variable).
 */
public final class ArrayTypeName extends TypeName {

  private final TypeName baseTypeName;
  private final List<Expression> sizeExpressions;

  /**
   * Creates a new AST node that represents an array type name. The expressions for the size of the
   * array are added manually later (makes construction easier).
   *
   * @param sourceRange   specifies the position in the input program
   * @param baseTypeName  type name of the array's base type
   */
  public ArrayTypeName(final SourceRange sourceRange, final TypeName baseTypeName) {
    super(sourceRange);

    this.baseTypeName = baseTypeName;
    this.sizeExpressions = new ArrayList<Expression>();
  }

  /**
   * Returns the type name of the array's base type.
   *
   * @return the type name of the array's base type
   */
  public final TypeName getBaseTypeName() {
    return this.baseTypeName;
  }

  /**
   * Adds a size expression to this array type name. By adding a size expression, the dimensionality
   * of the array type increases by one.
   *
   * @param sizeExpression  the expression that specifies the size of the new dimension
   */
  public final void addSizeExpression(final Expression sizeExpression) {
    this.sizeExpressions.add(sizeExpression);
  }

  /**
   * Replaces a size expression with a new one.
   *
   * @param index           the position of the size expression that should be replaced
   *                        (must point to a size expression that has already been added before)
   * @param sizeExpression  the new size expression that replaces the old one
   */
  public final void setSizeExpression(final int index, final Expression sizeExpression) {
    if (index < 0 || index >= this.sizeExpressions.size()) {
      throw new InternalCompilerException("invalid index for size expression: " + index);
    }

    this.sizeExpressions.set(index, sizeExpression);
  }

  /**
   * Returns a list of all size expressions.
   *
   * @return a list of all size expressions
   */
  public final List<Expression> getSizeExpressions() {
    return Collections.unmodifiableList(this.sizeExpressions);
  }

  /**
   * Returns the dimensionality of this array type name (i.e., the number of size expressions).
   *
   * @return the dimensionality of this array type name
   */
  public final int getDimensionality() {
    return this.sizeExpressions.size();
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(2);
    children.add(this.baseTypeName);
    children.addAll(this.sizeExpressions);

    return children;
  }

}

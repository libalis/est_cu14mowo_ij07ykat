package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * AST node that represents a primitive type name (i.e., 'int' or 'real').
 */
public final class PrimitiveTypeName extends TypeName {

  private final String stringRepresentation;

  /**
   * Creates a new AST node that represents a primitive type name.
   *
   * @param sourceRange           specifies the position in the input program
   * @param stringRepresentation  the string representation of the primitive type name
   */
  public PrimitiveTypeName(final SourceRange sourceRange, final String stringRepresentation) {
    super(sourceRange);

    this.stringRepresentation = stringRepresentation;
  }

  /**
   * Returns the string representation of this primitive type name.
   *
   * @return the string representation of this primitive type name
   */
  public final String getStringRepresentation() {
    return this.stringRepresentation;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final String toString() {
    return String.format("<%s>", this.stringRepresentation);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>();
    return children;
  }

}

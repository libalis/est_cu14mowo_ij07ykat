package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * AST node that represents a parameter declaration.
 */
public final class ParameterDeclaration extends Declaration {

  private final TypeName typeName;

  /**
   * Creates a new AST node that represents a parameter declaration.
   *
   * @param sourceRange specifies the position in the input program
   * @param identifier  the identifier of the declared parameter
   * @param typeName    the type name of the parameter's type
   */
  public ParameterDeclaration(final SourceRange sourceRange, final Identifier identifier,
      final TypeName typeName) {
    super(sourceRange, identifier);

    this.typeName = typeName;
  }

  /**
   * Returns the type name of the parameter's type.
   *
   * @return the type name of the parameter's type
   */
  public final TypeName getTypeName() {
    return this.typeName;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(2);
    children.add(this.identifier);
    children.add(this.typeName);

    return children;
  }

}

package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * AST node that represents the declaration (or rather a definition) of a function.
 */
public final class FunctionDeclaration extends Declaration {

  private final List<ParameterDeclaration> parameterDeclarations;
  private final TypeName returnTypeName;
  private final Block functionBody;

  /**
   * Creates a new AST node that represents the declaration of a function. The parameter
   * declarations are added manually later (makes construction easier).
   *
   * @param sourceRange     specifies the position in the source program
   * @param functionName    identifier for the name of the declared function
   * @param returnTypeName  type name of the declared function's return type
   * @param functionBody    body of the declared function
   */
  public FunctionDeclaration(final SourceRange sourceRange, final Identifier functionName,
      final TypeName returnTypeName, final Block functionBody) {
    super(sourceRange, functionName);

    this.parameterDeclarations = new ArrayList<ParameterDeclaration>();
    this.returnTypeName = returnTypeName;
    this.functionBody = functionBody;
  }

  /**
   * Creates a new AST node that represents the declaration of *void* a function. The parameter
   * declarations are added manually later (makes construction easier).
   *
   * @param sourceRange     specifies the position in the source program
   * @param functionName    identifier for the name of the declared function
   * @param functionBody    body of the declared function
   */
  public FunctionDeclaration(final SourceRange sourceRange, final Identifier functionName,
      final Block functionBody) {
    super(sourceRange, functionName);

    this.parameterDeclarations = new ArrayList<ParameterDeclaration>();
    this.returnTypeName = null; // = void
    this.functionBody = functionBody;
  }

  /**
   * Returns the identifier for the name of the declared function.
   *
   * @return the identifier for the name of the declared function
   */
  public final Identifier getFunctionName() {
    return super.getIdentifier();
  }

  /**
   * Adds a parameter declaration to this function declaration.
   *
   * @param parameterDeclaration the parameter declaration to add
   */
  public final void addParameterDeclaration(final ParameterDeclaration parameterDeclaration) {
    this.parameterDeclarations.add(parameterDeclaration);
  }

  /**
   * Returns a list of all the parameter declarations of this function declaration.
   *
   * @return a list of all the parameter declarations of this function declaration
   */
  public final List<ParameterDeclaration> getParameterDeclarations() {
    return Collections.unmodifiableList(this.parameterDeclarations);
  }

  /**
   * Returns the number of parameters of this function declaration.
   *
   * @return the number of parameters of this function declaration
   */
  public final int getNumberOfParameters() {
    return this.parameterDeclarations.size();
  }

  /**
   * Returns the type name of the return type of this function declaration.
   *
   * @return the type name of the return type of this function declaration
   */
  public final TypeName getReturnTypeName() {
    return this.returnTypeName;
  }

  /**
   * Returns whether the declared function is a void function.
   *
   * @return true, if the declared function is a void function
   */
  public final boolean isVoid() {
    return (this.returnTypeName == null);
  }

  /**
   * Returns the body of the declared function.
   *
   * @return the body of the declared function
   */
  public final Block getFunctionBody() {
    return this.functionBody;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>();
    children.add(this.identifier);
    children.addAll(this.parameterDeclarations);
    if (!isVoid()) {
      children.add(this.returnTypeName);
    }
    children.add(this.functionBody);

    return children;
  }

}

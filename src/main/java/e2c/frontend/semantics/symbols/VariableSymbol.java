package e2c.frontend.semantics.symbols;

import e2c.errors.InternalCompilerException;
import e2c.frontend.ast.Declaration;
import e2c.frontend.semantics.types.Type;

/**
 * Represents a variable symbol.
 */
public final class VariableSymbol extends Symbol {

  /**
   * The scope in which the variable was defined. We differentiate three different scopes (global,
   * parameter, local).
   */
  public static enum Scope {
    /**
     * For global variables.
     */
    GLOBAL_SCOPE,
    /**
     * For parameters.
     */
    PARAMETER_SCOPE,
    /**
     * For local variables.
     */
    LOCAL_SCOPE,
  }

  private final Scope scope;

  /**
   * Creates a new variable symbol.
   *
   * @param name        the name of the variable
   * @param type        the type of the variable
   * @param declaration the declaration AST node that defined the variable
   * @param scope       the scope that the variable was defined in
   */
  public VariableSymbol(final String name, final Type type, final Declaration declaration,
      final Scope scope) {
    super(name, declaration);

    this.type = type;
    this.scope = scope;
  }

  /**
   * Creates a new variable symbol.
   *
   * @param name        the name of the variable
   * @param declaration the declaration AST node that defined the variable
   * @param scope       the scope that the variable was defined in
   */
  public VariableSymbol(final String name, final Declaration declaration, final Scope scope) {
    super(name, declaration);

    this.scope = scope;
  }

  @Override
  public final void setType(final Type type) {
    if (!type.isPossibleVariableType()) {
      throw new InternalCompilerException("invalid type for a variable symbol: " + type);
    }

    super.setType(type);
  }

  /**
   * Returns the scope that the variable was defined in.
   *
   * @return  the scope that the variable was defined in
   */
  public final Scope getScope() {
    return this.scope;
  }

}

package e2c.frontend.semantics.symbols;

import e2c.errors.InternalCompilerException;
import e2c.frontend.ast.FunctionDeclaration;
import e2c.frontend.semantics.types.FunctionType;
import e2c.frontend.semantics.types.Type;

/**
 * Represents a function symbol.
 */
public final class FunctionSymbol extends Symbol {

  /**
   * Creates a new function symbol.
   *
   * @param name        the name of the function
   * @param type        the type of the function
   * @param declaration the declaration AST node of the function (null for predefined functions
   *                    without declarations)
   */
  public FunctionSymbol(final String name, final FunctionType type,
      final FunctionDeclaration declaration) {
    super(name, declaration);
    this.type = type;
  }

  /**
   * Creates a new function symbol.
   *
   * @param name        the name of the function
   * @param declaration the declaration AST node of the function (null for predefined functions
   *                    without declarations)
   */
  public FunctionSymbol(final String name, final FunctionDeclaration declaration) {
    super(name, declaration);
  }

  @Override
  public final void setType(final Type type) {
    if (!(type instanceof FunctionType)) {
      throw new InternalCompilerException("a FunctionType needs a FunctionType as type");
    }

    super.setType(type);
  }

}

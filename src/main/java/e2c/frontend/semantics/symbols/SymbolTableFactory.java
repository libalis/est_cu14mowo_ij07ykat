package e2c.frontend.semantics.symbols;

import e2c.frontend.ast.FunctionDeclaration;

/**
 * A simple factory for symbol tables. This decouples the creation of a new symbol table from the
 * actual implementation such that the implementation can easily be replaced.
 */
public final class SymbolTableFactory {

  private SymbolTableFactory() {
    /* intentionally left blank; no instances should be created */
  }

  private static final FunctionDeclaration NO_DECLARATION = null;

  /**
   * Array containing unique symbols for all predefined functions (i.e., E2 library functions).
   */
  public static final FunctionSymbol[] predefinedFunctions =
      { /* TODO add symbols for predefined library functions here */ };

}

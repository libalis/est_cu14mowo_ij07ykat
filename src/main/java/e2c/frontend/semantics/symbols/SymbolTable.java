package e2c.frontend.semantics.symbols;

import e2c.errors.frontend.symbols.SymbolAlreadyDefinedException;
import e2c.errors.frontend.symbols.SymbolNotDefinedException;
import e2c.info.SourcePosition;

import java.util.Collection;

/**
 * Interface describing the operations an implementation of a symbol table has to provide.
 */
public interface SymbolTable {

  /**
   * Create and enter a new visibility scope.
   */
  public void enterScope();

  /**
   * Leave the current visibility scope.
   */
  public void leaveScope();

  /**
   * Tells whether the symbol table currently has at least one scope.
   *
   * @return  true, if the symbol table currently has at least one scope
   */
  public boolean hasScope();

  /**
   * Add a new symbol to the current visibility scope of the symbol table.
   *
   * @param symbol                          the symbol that should be added
   * @throws SymbolAlreadyDefinedException  if the symbol is already defined
   */
  public void putSymbol(final Symbol symbol) throws SymbolAlreadyDefinedException;

  /**
   * Search the symbol table for a symbol with the given name.
   *
   * @param name                        the name which should be searched for
   * @param position                    the source position at which the lookup is performed (needed
   *                                    in case of an error to specify the error position)
   * @return                            the symbol that belongs to the name
   * @throws SymbolNotDefinedException  if the name has not been defined
   */
  public Symbol lookupSymbol(final String name, final SourcePosition position)
      throws SymbolNotDefinedException;

  /**
   * Returns a collection of all symbols that have *ever* been added to the symbol table.
   *
   * @return  a collection of all symbols that have *ever* been added
   */
  public Collection<Symbol> allSymbols();

}

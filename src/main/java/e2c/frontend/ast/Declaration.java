package e2c.frontend.ast;

import e2c.frontend.semantics.symbols.Symbol;
import e2c.info.SourceRange;

/**
 * Abstract superclass for AST nodes that represent declarations (e.g., variable declarations).
 */
public abstract class Declaration extends ASTNode {

  /**
   * The identifier that is declared by this declaration.
   */
  protected final Identifier identifier;

  /**
   * The symbol that is declared by this declaration (as set by the symbol analysis pass).
   */
  protected Symbol symbol;

  /**
   * Creates a new AST node that represents a declaration.
   *
   * @param sourceRange specifies the position in the input program
   * @param identifier  the identifier that is declared by this declaration
   */
  public Declaration(final SourceRange sourceRange, final Identifier identifier) {
    super(sourceRange);
    this.identifier = identifier;
  }

  /**
   * Returns the identifier that is declared by this declaration.
   *
   * @return the identifier that is declared by this declaration
   */
  public final Identifier getIdentifier() {
    return this.identifier;
  }

  /**
   * Returns the symbol that is declared by this declaration (as set by the symbol analysis pass).
   *
   * @return the symbol that is declared by this declaration
   */
  public final Symbol getSymbol() {
    return this.symbol;
  }

  /**
   * Sets the symbol that is declared by this declaration (set by the symbol analysis pass).
   *
   * @param symbol the symbol that is declared by this declaration
   */
  public final void setSymbol(final Symbol symbol) {
    this.symbol = symbol;
  }

}

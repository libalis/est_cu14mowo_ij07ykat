package e2c.errors.frontend.symbols;

import e2c.errors.CompilationError;
import e2c.frontend.ast.Declaration;
import e2c.frontend.semantics.symbols.Symbol;
import e2c.info.SourcePosition;

/**
 * Exception that is thrown if the input program illegally redefines a symbol (as determined by the
 * name analysis pass). Use the factory method {@link #buildFor(Symbol, Symbol)} to create a new
 * instance.
 */
public final class SymbolAlreadyDefinedException extends SymbolTableException {

  private final Symbol originalSymbol;
  private final Symbol redefinedSymbol;

  private final SourcePosition positionOriginalSymbol;
  private final SourcePosition positionRedefinedSymbol;

  private SymbolAlreadyDefinedException(final Symbol originalSymbol, final Symbol redefinedSymbol,
      final SourcePosition positionOriginalSymbol, final SourcePosition positionRedefinedSymbol,
      final CompilationError compilationError) {
    super(compilationError);

    this.originalSymbol = originalSymbol;
    this.redefinedSymbol = redefinedSymbol;
    this.positionOriginalSymbol = positionOriginalSymbol;
    this.positionRedefinedSymbol = positionRedefinedSymbol;
  }

  /**
   * Creates a new exception instance.
   *
   * @param originalSymbol  the original symbol (i.e., the first definition)
   * @param redefinedSymbol the redefined symbol (i.e., the second definition)
   * @return                the created exception instance
   */
  public static final SymbolAlreadyDefinedException buildFor(final Symbol originalSymbol,
      final Symbol redefinedSymbol) {
    final SourcePosition positionOriginalSymbol = getPosition(originalSymbol);
    final SourcePosition positionRedefinedSymbol = getPosition(redefinedSymbol);

    final CompilationError compilationError = new CompilationError(positionRedefinedSymbol,
        String.format("symbol '%s' already defined at [%s]",
            redefinedSymbol.getName(), positionOriginalSymbol));

    return new SymbolAlreadyDefinedException(originalSymbol, redefinedSymbol,
        positionOriginalSymbol, positionRedefinedSymbol, compilationError);
  }

  private static final SourcePosition getPosition(final Symbol symbol) {
    final Declaration declaration = symbol.getDeclaration();

    if (declaration == null) {
      return SourcePosition.UNKNOWN;
    }

    return declaration.getSourcePosition();
  }

  /**
   * Returns the original symbol that was redefined (i.e., the first definition).
   *
   * @return the original symbol that was redefined
   */
  public final Symbol getOriginalSymbol() {
    return this.originalSymbol;
  }

  /**
   * Returns the redefined symbol (i.e., the second definition).
   *
   * @return  the redefined symbol
   */
  public final Symbol getRedefinedSymbol() {
    return this.redefinedSymbol;
  }

  /**
   * Returns the position of the original symbol in the source program.
   *
   * @return  the position of the original symbol in the source program
   */
  public final SourcePosition getPositionOriginalSymbol() {
    return this.positionOriginalSymbol;
  }

  /**
   * Returns the position of the redefined symbol in the source program.
   *
   * @return  the position of the redefined symbol in the source program
   */
  public final SourcePosition getPositionRedefinedSymbol() {
    return this.positionRedefinedSymbol;
  }

}

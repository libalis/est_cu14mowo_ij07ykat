package e2c.errors.frontend.symbols;

import e2c.errors.CompilationError;
import e2c.info.SourcePosition;

/**
 * Exception that is thrown if the input program illegally uses an undefined symbol (as determined
 * by the name analysis pass). Use the factory method {@link #buildFor(String, SourcePosition)} to
 * create a new instance.
 */
public final class SymbolNotDefinedException extends SymbolTableException {

  private final String name;
  private final SourcePosition position;

  private SymbolNotDefinedException(final String name, final SourcePosition position,
      final CompilationError compilationError) {
    super(compilationError);

    this.name = name;
    this.position = position;
  }

  /**
   * Creates a new exception instance.
   *
   * @param name      the name of the symbol that was used without definition
   * @param position  the position of the error in the input program
   * @return          the created exception instance
   */
  public static final SymbolNotDefinedException buildFor(final String name,
      final SourcePosition position) {
    final CompilationError compilationError =
        new CompilationError(position, String.format("symbol '%s' not defined", name));

    return new SymbolNotDefinedException(name, position, compilationError);
  }

  /**
   * Returns the name of the symbol that was used without definition.
   *
   * @return  the name of the symbol that was used without definition
   */
  public final String getName() {
    return this.name;
  }

  /**
   * Returns the position of the error in the input program.
   *
   * @return the position of the error in the input program
   */
  public final SourcePosition getPosition() {
    return this.position;
  }

}

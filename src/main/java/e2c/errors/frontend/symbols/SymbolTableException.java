package e2c.errors.frontend.symbols;

import e2c.errors.CompilationError;
import e2c.errors.CompilationFailedException;

/**
 * Abstract base class for exceptions that signal an error during the name analysis pass.
 */
public abstract class SymbolTableException extends CompilationFailedException {

  private static final int EXIT_CODE = 3;

  /**
   * The compilation error that describes the error.
   */
  protected final CompilationError compilationError;

  /**
   * Creates a new exception instance.
   *
   * @param compilationError  the compilation error that describes the error
   */
  protected SymbolTableException(final CompilationError compilationError) {
    super(compilationError);
    this.compilationError = compilationError;
  }

  @Override
  public final String getMessage() {
    return this.compilationError.toString();
  }

  @Override
  public final int exitCode() {
    return EXIT_CODE;
  }

}

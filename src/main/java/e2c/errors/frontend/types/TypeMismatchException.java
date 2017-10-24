package e2c.errors.frontend.types;

import e2c.errors.CompilationError;
import e2c.errors.CompilationFailedException;
import e2c.info.SourcePosition;

/**
 * Exception that is thrown if the input program violates the E2 typing rules (as determined by
 * the type analysis pass).
 */
public final class TypeMismatchException extends CompilationFailedException {

  private static final int EXIT_CODE = 4;

  private final CompilationError compilationError;

  /**
   * Creates a new exception instance.
   *
   * @param compilationError  the compilation error that describes the typing violation
   */
  public TypeMismatchException(final CompilationError compilationError) {
    super(compilationError);
    this.compilationError = compilationError;
  }

  /**
   * Creates a new exception instance.
   *
   * @param errorPosition the position in the source program where the error occurred
   * @param message       a textual description that describes the typing violation
   */
  public TypeMismatchException(final SourcePosition errorPosition, final String message) {
    this(new CompilationError(errorPosition, message));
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

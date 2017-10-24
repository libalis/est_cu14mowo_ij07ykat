package e2c.errors.frontend.parser;

import e2c.errors.CompilationError;
import e2c.errors.CompilationFailedException;

import java.util.List;

/**
 * Exception that is thrown if at least one error occurred during parsing.
 */
public final class ParsingFailedException extends CompilationFailedException {

  private static final int EXIT_CODE = 2;

  /**
   * Creates a new exception instance for a single error.
   *
   * @param compilationError  the single error
   */
  public ParsingFailedException(final CompilationError compilationError) {
    super(compilationError);
  }

  /**
   * Creates a new exception instance for a list of errors.
   *
   * @param compilationErrors the list of errors
   */
  public ParsingFailedException(final List<CompilationError> compilationErrors) {
    super(compilationErrors);
  }

  @Override
  public final String toString() {
    final StringBuilder builder = new StringBuilder();

    boolean first = true;
    for (final CompilationError compilationError : this.compilationErrors) {
      if (!first) {
        builder.append('\n');
      } else {
        first = false;
      }

      builder.append(compilationError.toString());
    }

    return builder.toString();
  }

  @Override
  public final String getMessage() {
    return this.toString();
  }

  @Override
  public final int exitCode() {
    return EXIT_CODE;
  }

}

package e2c.errors;

/**
 * This class is meant to be used for exceptions that signal an internal problem in the compiler and
 * that should actually never been thrown (independent of whether the input program is valid or
 * not). Examples include unhandled cases in a visitor or missing AST attributes.
 */
public class InternalCompilerException extends RuntimeException {

  /**
   * Creates a new internal compiler exception.
   *
   * @param message the message that describes the exception
   */
  public InternalCompilerException(final String message) {
    super(message);
  }

  /**
   * Creates a new internal compiler exception.
   *
   * @param message the message that describes the exception
   * @param cause   the root cause of the exception
   */
  public InternalCompilerException(final String message, final Throwable cause) {
    super(message, cause);
  }

}

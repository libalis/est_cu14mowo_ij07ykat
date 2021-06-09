package e2c.middleend.interpreter;

/**
 * Exception that is thrown when the interpreter is aborted (e.g., due to undefined behavior in
 * 'strict' mode).
 */
public final class InterpreterAbortedException extends RuntimeException {

  /**
   * Creates a new instance of {@link InterpreterAbortedException}.
   *
   * @param message the error message that describes the exception
   */
  public InterpreterAbortedException(final String message) {
    super(message);
  }

  /**
   * Creates a new instance of {@link InterpreterAbortedException}.
   *
   * @param format  format string for the error message that describes the exception
   * @param objects arguments referenced in the format string
   */
  public InterpreterAbortedException(final String format, final Object... objects) {
    super(String.format(format, objects));
  }

}

package e2c.middleend.interpreter;

public final class InterpreterAbortedException extends RuntimeException {

  public InterpreterAbortedException(final String message) {
    super(message);
  }

  public InterpreterAbortedException(final String format, final Object... objects) {
    super(String.format(format, objects));
  }

}

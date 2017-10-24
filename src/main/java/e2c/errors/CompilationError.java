package e2c.errors;

import e2c.info.SourcePosition;

/**
 * An instance of this class represents a single compilation error in the input program (e.g., use
 * of an undefined variable). It specifies the position of the error in the input program and a
 * textual message that describes the error. The different exception classes encapsulate one or more
 * instances of this class (since, for example, during parsing multiple errors can occur).
 */
public final class CompilationError {

  private final SourcePosition position;
  private final String message;

  /**
   * Creates a new compilation error with the given position and textual description.
   *
   * @param position  the position of the error in the input program
   * @param message   the textual description of the error
   */
  public CompilationError(final SourcePosition position, final String message) {
    this.position = position;
    this.message = message;
  }

  /**
   * Returns the position of the error in the input program.
   *
   * @return  the position of the error in the input program
   */
  public final SourcePosition getPosition() {
    return this.position;
  }

  /**
   * Returns the textual description of the error.
   *
   * @return  the textual description of the error
   */
  public final String getMessage() {
    return this.message;
  }

  @Override
  public final String toString() {
    return String.format("[%s]: %s", this.position, this.message);
  }

}

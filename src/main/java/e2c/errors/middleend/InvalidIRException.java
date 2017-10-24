package e2c.errors.middleend;

import e2c.errors.InternalCompilerException;
import e2c.middleend.ir.IRProgram;

/**
 * Exception that is thrown if the program's IR representation contains any errors (should not
 * occur). If a single IR instruction is invalid, use {@link InvalidIRInstructionException} instead.
 */
public class InvalidIRException extends InternalCompilerException {

  /**
   * The IR program that contains the error.
   */
  protected final IRProgram program;

  /**
   * Creates a new exception instance.
   *
   * @param program the IR program that contains the error
   * @param message the textual description that describes the error
   */
  public InvalidIRException(final IRProgram program, final String message) {
    super(message);
    this.program = program;
  }

  /**
   * Returns the IR program that contains the error.
   *
   * @return  the IR program that contains the error
   */
  public final IRProgram getProgram() {
    return this.program;
  }

}

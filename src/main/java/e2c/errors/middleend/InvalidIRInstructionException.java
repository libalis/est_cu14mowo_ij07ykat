package e2c.errors.middleend;

import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRProgram;

/**
 * Exception that is thrown if a single IR instruction is invalid (e.g., if types do not match).
 * Should not occur.
 */
public final class InvalidIRInstructionException extends InvalidIRException {

  private final IRInstruction invalidInstruction;

  /**
   * Creates a new exception instance.
   *
   * @param program             the IR program that contains the error
   * @param invalidInstruction  the invalid IR instruction
   * @param message             the textual description that describes the error
   */
  public InvalidIRInstructionException(final IRProgram program,
      final IRInstruction invalidInstruction, final String message) {
    super(program, message);
    this.invalidInstruction = invalidInstruction;
  }

  /**
   * Returns the invalid IR instruction.
   *
   * @return  the invalid IR instruction
   */
  public final IRInstruction getInvalidInstruction() {
    return this.invalidInstruction;
  }

}

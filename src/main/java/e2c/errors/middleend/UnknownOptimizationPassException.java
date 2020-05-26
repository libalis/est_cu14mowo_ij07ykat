package e2c.errors.middleend;

import e2c.errors.InternalCompilerException;

/**
 * Exception that is thrown if an unknown optimization pass should be applied.
 */
public class UnknownOptimizationPassException extends InternalCompilerException {

  private final String passName;

  /**
   * Creates a new exception instance.
   *
   * @param passName  the name of the pass
   */
  public UnknownOptimizationPassException(final String passName) {
    super(String.format("unknown optimization pass: '%s'", passName));
    this.passName = passName;
  }

  /**
   * Returns the name of the unknown optimization pass.
   *
   * @return  the name of the unknown optimization pass.
   */
  public final String getPassName() {
    return this.passName;
  }

}

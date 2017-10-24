package e2c.middleend.ir;

import e2c.frontend.semantics.types.Type;

/**
 * Abstract superclass for objects that represent an operand in the IR code. An operand is either
 * a constant ({@link IRConstant}) or a variable ({@link IRVariable}).
 */
public abstract class IROperand {

  /**
   * The type of the operand.
   */
  protected final Type type;

  /**
   * Creates a new instance of an IR operand.
   *
   * @param type the type of the operand
   */
  public IROperand(final Type type) {
    this.type = type;
  }

  /**
   * Returns the type of this operand.
   *
   * @return the type of this operand
   */
  public final Type getType() {
    return this.type;
  }

  @Override
  public abstract String toString();

}

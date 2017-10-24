package e2c.middleend.ir;

import e2c.frontend.semantics.types.PrimitiveType;
import e2c.frontend.semantics.values.IntValue;

/**
 * Represents an integer constant in the IR code.
 */
public final class IRIntConstant extends IRConstant<IntValue> {

  /**
   * Creates a new integer constant.
   *
   * @param value the value of the constant
   */
  public IRIntConstant(final IntValue value) {
    super(PrimitiveType.IntType, value);
  }

  @Override
  public final String toString() {
    return "$" + this.value.toString();
  }

}

package e2c.middleend.ir;

import e2c.frontend.semantics.types.PrimitiveType;
import e2c.frontend.semantics.values.RealValue;

/**
 * Represents a real constant in the IR code.
 */
public final class IRRealConstant extends IRConstant<RealValue> {

  /**
   * Creates a new real constant.
   *
   * @param value the value of the constant
   */
  public IRRealConstant(final RealValue value) {
    super(PrimitiveType.RealType, value);
  }

  @Override
  public final String toString() {
    return "$" + this.value.toString();
  }

}

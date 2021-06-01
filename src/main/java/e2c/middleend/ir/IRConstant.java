package e2c.middleend.ir;

import e2c.frontend.semantics.types.Type;
import e2c.frontend.semantics.values.NumericValue;

/**
 * Abstract superclass for objects that represent a constant operand in the IR code.
 * @param <V> type of the constant's value (e.g., {@link e2c.frontend.semantics.values.IntValue})
 */
public abstract class IRConstant<V extends NumericValue<?>> extends IROperand {

  /**
   * The value of the constant.
   */
  protected final V value;

  /**
   * Creates a new constant operand.
   *
   * @param type  type of the constant
   * @param value value of the constant
   */
  protected IRConstant(final Type type, final V value) {
    super(type);

    this.value = value;
  }

  /**
   * Returns the value of the constant.
   *
   * @return the value of the constant
   */
  public final V getValue() {
    return this.value;
  }

  @Override
  public abstract String toString();

  @Override
  public final int hashCode() {
    return this.value.hashCode();
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof IRConstant)) {
      return false;
    }

    final IRConstant<?> otherConstant = (IRConstant<?>) other;
    return this.value.equals(otherConstant.value);
  }

}

package e2c.frontend.semantics.values;

import java.util.Locale;

/**
 * Represents an IEEE 754 floating point value with double precision.
 */
public final class RealValue implements NumericValue<RealValue> {

  /**
   * Representation of the value 0.0.
   */
  public static final RealValue ZERO = RealValue.valueOf(0.0);

  /**
   * Representation of the value 1.0.
   */
  public static final RealValue ONE = RealValue.valueOf(1.0);

  private final double value;

  /**
   * Creates a new real value.
   *
   * @param value the value of the real
   */
  public RealValue(final double value) {
    this.value = value;
  }

  /**
   * Converts a Java double value to a real value.
   *
   * @param value the value of the real
   * @return      the representation of the real value
   */
  public static final RealValue valueOf(final double value) {
    return new RealValue(value);
  }

  /**
   * Converts a Java String to a real value.
   *
   * @param string  the string representation of the real's value
   * @return        the representation of the real value
   */
  public static final RealValue valueOf(final String string) {
    return new RealValue(Double.parseDouble(string));
  }

  @Override
  public final RealValue add(final RealValue other) {
    return new RealValue(this.value + other.value);
  }

  @Override
  public final RealValue sub(final RealValue other) {
    return new RealValue(this.value - other.value);
  }

  @Override
  public final RealValue mul(final RealValue other) {
    return new RealValue(this.value * other.value);
  }

  @Override
  public final RealValue div(final RealValue other) {
    return new RealValue(this.value / other.value);
  }

  @Override
  public int compareTo(final RealValue other) {
    return Double.compare(this.value, other.value);
  }

  /**
   * Converts this real value to a Java float value.
   *
   * @return  this real value as a Java float value
   */
  public final float toFloat() {
    return (float) this.value;
  }

  /**
   * Converts this real value to a Java double value.
   *
   * @return  this real value as a Java double value
   */
  public final double toDouble() {
    return (double) this.value;
  }

  @Override
  public final String toString() {
    return String.format(Locale.ENGLISH, "%f", this.value);
  }

  @Override
  public final int hashCode() {
    return Double.valueOf(this.value).hashCode();
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof RealValue)) {
      return false;
    }

    final RealValue otherRealValue = (RealValue) other;

    return this.value == otherRealValue.value;
  }

}

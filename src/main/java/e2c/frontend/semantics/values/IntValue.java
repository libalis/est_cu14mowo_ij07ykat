package e2c.frontend.semantics.values;

import java.math.BigInteger;

/**
 * Represents a 64 bit integer value.
 */
public final class IntValue implements NumericValue<IntValue> {

  /**
   * Representation of the value 0.
   */
  public static final IntValue ZERO = IntValue.valueOf(0);

  /**
   * Representation of the value 1.
   */
  public static final IntValue ONE = IntValue.valueOf(1);

  /**
   * Representation of the value -1.
   */
  public static final IntValue MINUS_ONE = IntValue.valueOf(-1);

  /**
   * Representation of the smallest possible value;
   */
  public static final IntValue MIN_VALUE = IntValue.valueOf(Long.MIN_VALUE);

  /**
   * Representation of the largest possible value;
   */
  public static final IntValue MAX_VALUE = IntValue.valueOf(Long.MAX_VALUE);

  private final long value;

  /**
   * Creates a new integer value.
   *
   * @param value the value of the integer
   */
  public IntValue(final long value) {
    this.value = value;
  }

  /**
   * Converts a Java long value to an integer value.
   *
   * @param value the value of the integer
   * @return      the representation of the integer value
   */
  public static final IntValue valueOf(final long value) {
    return new IntValue(value);
  }

  /**
   * Converts a Java String to an integer value.
   *
   * @param string  the string representation of the integer's value
   * @return        the representation of the integer value
   */
  public static final IntValue valueOf(final String string) {
    return new IntValue((new BigInteger(string)).longValue());
  }

  @Override
  public final IntValue add(final IntValue other) {
    return new IntValue(this.value + other.value);
  }

  @Override
  public final IntValue sub(final IntValue other) {
    return new IntValue(this.value - other.value);
  }

  @Override
  public final IntValue mul(final IntValue other) {
    return new IntValue(this.value * other.value);
  }

  @Override
  public final IntValue div(final IntValue other) {
    return new IntValue(this.value / other.value);
  }

  @Override
  public int compareTo(final IntValue other) {
    return Long.compare(this.value, other.value);
  }

  /**
   * Converts this integer value to a Java byte value.
   *
   * @return  this integer as a Java byte value
   */
  public final byte toByte() {
    return (byte) this.value;
  }

  /**
   * Converts this integer value to a Java long value.
   *
   * @return  this integer as a Java long value
   */
  public final char toChar() {
    return (char) this.value;
  }

  /**
   * Converts this integer value to a Java int value.
   *
   * @return  this integer as a Java int value
   */
  public final int toInt() {
    return (int) this.value;
  }

  /**
   * Converts this integer value to a Java long value.
   *
   * @return  this integer as a Java long value
   */
  public final long toLong() {
    return (long) this.value;
  }

  @Override
  public final String toString() {
    return String.format("%d", this.value);
  }

  @Override
  public final int hashCode() {
    return (int) (this.value ^ (this.value >>> 32));
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof IntValue)) {
      return false;
    }

    final IntValue otherIntValue = (IntValue) other;

    return this.value == otherIntValue.value;
  }

}

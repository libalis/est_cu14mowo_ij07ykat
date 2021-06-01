package e2c.frontend.semantics.values;

/**
 * Defines the operations of numeric values. We use the subclasses to represent values of correct
 * size and range (to correctly handle constant folding and interpretation).
 *
 * @param <T> concrete subclass (for more specific signatures)
 */
public interface NumericValue<T extends NumericValue<?>> extends Comparable<T> {

  /**
   * Addition of two numeric values.
   *
   * @param other the second operand
   * @return      the result of the addition
   */
  public T add(final T other);

  /**
   * Subtraction of two numeric values.
   *
   * @param other the second operand
   * @return      the result of the subtraction
   */
  public T sub(final T other);

  /**
   * Multiplication of two numeric values.
   *
   * @param other the second operand
   * @return      the result of the multiplication
   */
  public T mul(final T other);

  /**
   * Division of two numeric values.
   *
   * @param other the second operand
   * @return      the result of the division
   */
  public T div(final T other);

  @Override
  public int compareTo(final T other);

  @Override
  public boolean equals(final Object other);

  @Override
  public int hashCode();

}

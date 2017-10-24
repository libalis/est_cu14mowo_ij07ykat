package e2c.info;

/**
 * Represents a source range in the input program (i.e., from a source position to another one).
 */
public final class SourceRange {

  /**
   * A special source range that represents an unknown range.
   */
  public static final SourceRange UNKNOWN =
      new SourceRange(SourcePosition.UNKNOWN, SourcePosition.UNKNOWN);

  private SourcePosition begin;
  private SourcePosition end;

  /**
   * Creates a new source range.
   *
   * @param begin the beginning of the range (i.e., first position)
   * @param end   the end of the range (i.e., last position)
   */
  public SourceRange(final SourcePosition begin, final SourcePosition end) {
    this.begin = begin;
    this.end = end;
  }

  /**
   * Returns the beginning of the range (i.e., first position).
   *
   * @return  the beginning of the range
   */
  public final SourcePosition getBegin() {
    return this.begin;
  }

  /**
   * Sets the beginning of the range (i.e., first position).
   *
   * @param begin the new beginning of the range
   */
  public final void setBegin(final SourcePosition begin) {
    this.begin = begin;
  }

  /**
   * Returns the end of the range (i.e., last position).
   *
   * @return  the end of the range
   */
  public final SourcePosition getEnd() {
    return this.end;
  }

  /**
   * Sets the end of the range (i.e., last position).
   *
   * @param end the new end of the range
   */
  public final void setEnd(final SourcePosition end) {
    this.end = end;
  }

  @Override
  public final String toString() {
    return String.format("%s--%s", this.begin, this.end);
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof SourceRange)) {
      return false;
    }

    final SourceRange otherSourceRange = (SourceRange) other;

    return this.begin.equals(otherSourceRange.begin) && this.end.equals(otherSourceRange.end);
  }

}

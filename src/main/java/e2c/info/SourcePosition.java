package e2c.info;

/**
 * Represents a position in the input program (relative to the beginning of the file).
 */
public final class SourcePosition implements Comparable<SourcePosition> {

  /**
   * A special source position that represents an unknown position.
   */
  public static final SourcePosition UNKNOWN = new SourcePosition(-1, -1);

  private final int line;
  private final int column;

  /**
   * Creates a new source position.
   *
   * @param line    the line in the input file
   * @param column  the column in the line
   */
  public SourcePosition(final int line, final int column) {
    this.line = line;
    this.column = column;
  }

  /**
   * Returns the line in the input file.
   *
   * @return  the line in the input file
   */
  public final int getLine() {
    return this.line;
  }

  /**
   * Returns the column in the line.
   *
   * @return  the column in the line
   */
  public final int getColumn() {
    return this.column;
  }

  @Override
  public final String toString() {
    if (this == SourcePosition.UNKNOWN) {
      return "<UNKNOWN>";
    }

    return String.format("%d:%d", this.line, this.column);
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof SourcePosition)) {
      return false;
    }

    final SourcePosition otherSourcePosition = (SourcePosition) other;

    return this.line == otherSourcePosition.line && this.column == otherSourcePosition.column;
  }

  @Override
  public final int compareTo(final SourcePosition other) {
    if (this.line != other.line) {
      return this.line - other.line;
    }

    return this.column - other.column;
  }

}

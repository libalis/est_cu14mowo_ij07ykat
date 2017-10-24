package e2c.backend.memory;

/**
 * Represents a memory location that is accessed relative to the current function's frame pointer.
 * These memory locations are used for (spilled) local variables.
 */
public final class StackFrameLocation extends MemoryLocation {

  private final int offset;

  /**
   * Creates a new memory location that is accessed relative to the frame pointer.
   *
   * @param offset  the offset relative to the frame pointer
   */
  public StackFrameLocation(final int offset) {
    this.offset = offset;
  }

  /**
   * Returns the offset relative to the frame pointer.
   *
   * @return  the offset relative to the frame pointer
   */
  public final int getOffset() {
    return this.offset;
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof StackFrameLocation)) {
      return false;
    }

    final StackFrameLocation otherStackFrameLocation = (StackFrameLocation) other;
    return this.offset == otherStackFrameLocation.offset;
  }

}

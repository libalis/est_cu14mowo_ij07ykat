package e2c.backend.memory;

/**
 * Represents a static memory location (used for global variables).
 */
public final class StaticLocation extends MemoryLocation {

  private final String symbolicName;

  /**
   * Creates a new static memory location with the given symbolic name.
   *
   * @param symbolicName  the symbolic name of the static memory location
   */
  public StaticLocation(final String symbolicName) {
    this.symbolicName = symbolicName;
  }

  /**
   * Returns the symbolic name of the static memory location.
   *
   * @return  the symbolic name of the static memory location
   */
  public final String getSymbolicName() {
    return this.symbolicName;
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof StaticLocation)) {
      return false;
    }

    final StaticLocation otherStaticLocation = (StaticLocation) other;
    return this.symbolicName.equals(otherStaticLocation.symbolicName);
  }

}

package e2c.backend.memory;

/**
 * Represents a physical hardware register.
 */
public final class HardwareRegister extends MemoryLocation {

  private final String registerName;
  private final int size;

  /**
   * Creates a new physical hardware register with the given name.
   *
   * @param registerName  the name of the register
   * @param size          size of the register in bytes
   */
  public HardwareRegister(final String registerName, final int size) {
    this.registerName = registerName;
    this.size = size;
  }

  /**
   * Returns the name of the hardware register.
   *
   * @return  the name of the hardware register
   */
  public final String getRegisterName() {
    return this.registerName;
  }

  /**
   * Returns the size of the register in bytes.
   *
   * @return  the size of the register in bytes
   */
  public final int getSize() {
    return this.size;
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof HardwareRegister)) {
      return false;
    }

    final HardwareRegister otherHardwareRegister = (HardwareRegister) other;
    return this.registerName.equals(otherHardwareRegister.registerName);
  }

  @Override
  public final String toString() {
    return this.registerName;
  }

}

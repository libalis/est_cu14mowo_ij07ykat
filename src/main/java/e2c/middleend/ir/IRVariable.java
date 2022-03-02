package e2c.middleend.ir;

import e2c.backend.memory.MemoryLocation;
import e2c.frontend.semantics.types.Type;

/**
 * Represents a variable in the IR code.
 */
public final class IRVariable extends IROperand {

  private final String name;
  private boolean global;
  private final boolean isVirtualRegister;

  private MemoryLocation memoryLocation;

  /**
   * This variable is used to make the IR interpreter more efficient; do not touch.
   */
  public int interpreterIndex;

  /**
   * Creates a new IR variable.
   *
   * @param name    the name of the variable
   * @param type    the type of the variable
   * @param global  true (resp. false), if the variable is global (resp. local)
   */
  public IRVariable(final String name, final Type type, final boolean global) {
    this(name, type, global, false);
  }

  /**
   * Creates a new IR variable.
   *
   * @param name              the name of the variable
   * @param type              the type of the variable
   * @param global            true (resp. false), if the variable is global (resp. local)
   * @param isVirtualRegister true, if the variable is a virtual register
   */
  public IRVariable(final String name, final Type type, final boolean global,
      final boolean isVirtualRegister) {
    super(type);

    this.name = name;
    this.global = global;
    this.isVirtualRegister = isVirtualRegister;
  }

  /**
   * Returns the name of the variable.
   *
   * @return the name of the variable
   */
  public final String getName() {
    return this.name;
  }

  /**
   * Returns whether this variable is a global variable.
   *
   * @return true, if this variable is a global variable
   */
  public final boolean isGlobal() {
    return this.global;
  }

  /**
   * Sets whether this variable is a global variable.
   *
   * @param global true, if this variable is a global variable, false otherwise
   */
  public final void setGlobal(final boolean global) {
    this.global = global;
  }

  /**
   * Returns whether this variable is a virtual register.
   *
   * @return true, if this variable is a virtual register
   */
  public final boolean isVirtualRegister() {
    return this.isVirtualRegister;
  }

  /**
   * Returns the memory location this variable has been assigned to.
   *
   * @return the memory location this variable has been assigned to
   */
  public final MemoryLocation getMemoryLocation() {
    return this.memoryLocation;
  }

  /**
   * Assigns this variable to a memory location.
   *
   * @param memoryLocation the memory location this variable is assigned to
   */
  public final void setMemoryLocation(final MemoryLocation memoryLocation) {
    this.memoryLocation = memoryLocation;
  }

  @Override
  public final String toString() {
    return this.name;
  }

}

package e2c.backend;

import e2c.backend.memory.HardwareRegister;
import e2c.backend.memory.MemoryLocation;
import e2c.frontend.semantics.types.Type;

/**
 * Provides methods that describe the characteristics of a target architecture. This allows us to
 * abstract away from the concrete architecture during, e.g., memory location assignment.
 */
public abstract class TargetInfo {

  /**
   * Returns the size in bytes of values of a given type.
   *
   * @param type  the type
   * @return      the size in bytes of values of the given type
   */
  public abstract int sizeOf(final Type type);

  /**
   * Returns the size in bytes of an address (pointer).
   *
   * @return  the size in bytes of an address (pointer)
   */
  public abstract int sizeOfAddress();

  /**
   * Returns an array containing all registers that should be used for parameter passing (in the
   * given order).
   *
   * @return  an array containing all registers that should be used for parameter passing
   */
  public abstract HardwareRegister[] parameterRegisters();

  /**
   * Returns the memory location to which a function's result should be written to.
   *
   * @return  the memory location to which a function's result should be written to
   */
  public abstract MemoryLocation returnLocation();

  /**
   * Returns an array containing all callee save registers.
   *
   * @return  an array containing all callee save registers
   */
  public abstract HardwareRegister[] calleeSaveRegisters();

  /**
   * Returns an array containing all caller save registers.
   *
   * @return  an array containing all caller save registers
   */
  public abstract HardwareRegister[] callerSaveRegisters();

  private final boolean contains(final Object element, final Object[] array) {
    for (final Object arrayElement : array) {
      if (element == arrayElement) {
        return true;
      }
    }

    return false;
  }

  /**
   * Returns whether a hardware register is a callee save register.
   *
   * @param register  the register that should be checked
   * @return          true, if the hardware register is a callee save register
   */
  public final boolean isCalleeSave(final HardwareRegister register) {
    return contains(register, calleeSaveRegisters());
  }

  /**
   * Returns whether a hardware register is a caller save register.
   *
   * @param register  the register that should be checked
   * @return          true, if the hardware register is a caller save register
   */
  public final boolean isCallerSave(final HardwareRegister register) {
    return contains(register, callerSaveRegisters());
  }

}

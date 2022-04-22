package e2c.backend.memory.assignment;

import e2c.backend.memory.HardwareRegister;
import e2c.middleend.ir.IRProgram;

import java.util.List;

/**
 * Interface for classes that assign memory locations to an IR program's variables.
 */
public interface MemoryLocationAssigner {

  /**
   * Assigns memory locations to an IR program's variables.
   *
   * @param program     the IR program for which memory locations should be assigned
   */
  public void assignMemoryLocations(final IRProgram program);

  /**
   *  Returns the hardware registers that are not assigned to variables and that can thus be used
   *  as 'scratch' registers for temporary values (without saving/restoring its old value).
   *
   * @return            hardware registers that can be used as 'scratch' registers
   */
  public List<HardwareRegister> scratchRegisters();

}

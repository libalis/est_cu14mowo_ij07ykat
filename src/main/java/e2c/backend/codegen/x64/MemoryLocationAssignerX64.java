package e2c.backend.codegen.x64;

import e2c.backend.memory.*;
import e2c.backend.memory.assignment.*;
import e2c.middleend.ir.*;

import java.util.Arrays;
import java.util.List;

public class MemoryLocationAssignerX64 implements MemoryLocationAssigner {
  TargetInfoX64 targetInfoX64 = new TargetInfoX64();

  public void assignMemoryLocations(final IRProgram program) {
    for(IRVariable globalVariable : program.getGlobalVariables()) {
      globalVariable.setMemoryLocation(new StaticLocation(globalVariable.getName()));
    }
    for(IRFunction function : program.getFunctions()) {
      int stackFrameSize = 0;
      for(IRVariable parameter : function.getParameters()) {
        parameter.setMemoryLocation(new StackFrameLocation(stackFrameSize));
        stackFrameSize += targetInfoX64.sizeOf(parameter.getType());
      }
      for(IRVariable localVariable : function.getLocalVariables()) {
        localVariable.setMemoryLocation(new StackFrameLocation(stackFrameSize));
        stackFrameSize += targetInfoX64.sizeOf(localVariable.getType());
      }
      for(IRVariable virtualRegister : function.getVirtualRegisters()) {
        virtualRegister.setMemoryLocation(new StackFrameLocation(stackFrameSize));
        stackFrameSize += targetInfoX64.sizeOf(virtualRegister.getType());
      }
      function.setStackFrameSize(stackFrameSize);
    }
  }

  public List<HardwareRegister> scratchRegisters() {
    return Arrays.asList(targetInfoX64.callerSaveRegisters());
  }
}

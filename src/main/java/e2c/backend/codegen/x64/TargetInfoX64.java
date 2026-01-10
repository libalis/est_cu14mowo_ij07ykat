package e2c.backend.codegen.x64;

import e2c.backend.TargetInfo;
import e2c.backend.memory.*;
import e2c.frontend.semantics.types.*;

import java.util.HashMap;

public class TargetInfoX64 extends TargetInfo {
  HashMap<String, HardwareRegister> hashMap = new HashMap<String, HardwareRegister>() {{
    put("rax", new HardwareRegister("rax", 8));
    put("rcx", new HardwareRegister("rcx", 8));
    put("rdx", new HardwareRegister("rdx", 8));
    put("rbx", new HardwareRegister("rbx", 8));
    put("rbp", new HardwareRegister("rbp", 8));
    put("rsi", new HardwareRegister("rsi", 8));
    put("rdi", new HardwareRegister("rdi", 8));
    put("r8", new HardwareRegister("r8", 8));
    put("r9", new HardwareRegister("r9", 8));
    put("r10", new HardwareRegister("r10", 8));
    put("r11", new HardwareRegister("r11", 8));
    put("r12", new HardwareRegister("r12", 8));
    put("r13", new HardwareRegister("r13", 8));
    put("r14", new HardwareRegister("r14", 8));
    put("r15", new HardwareRegister("r15", 8));
    put("rflags", new HardwareRegister("rflags", 8));
  }};

  public int sizeOf(final Type type) {
    if(type instanceof ArrayType arrayType) return arrayType.getSerializedLength().toInt() * sizeOf(arrayType.getBaseType());
    else if(type == PrimitiveType.IntType || type == PrimitiveType.RealType) return 4;
    else if(type == PrimitiveType.BoolType) return 1;
    else return -1;
  }

  public int sizeOfAddress() {
    return 8;
  }

  public HardwareRegister[] parameterRegisters() {
    return new HardwareRegister[] {
      hashMap.get("rdi"),
      hashMap.get("rsi"),
      hashMap.get("rdx"),
      hashMap.get("rcx"),
      hashMap.get("r8"),
      hashMap.get("r9")
    };
  }

  public MemoryLocation returnLocation() {
    return hashMap.get("rax");
  }

  public HardwareRegister[] calleeSaveRegisters() {
    return new HardwareRegister[] {
      hashMap.get("rbx"),
      hashMap.get("rbp"),
      hashMap.get("r12"),
      hashMap.get("r13"),
      hashMap.get("r14"),
      hashMap.get("r15")
    };
  }

  public HardwareRegister[] callerSaveRegisters() {
    return new HardwareRegister[] {
      hashMap.get("rax"),
      hashMap.get("rcx"),
      hashMap.get("rdx"),
      hashMap.get("rsi"),
      hashMap.get("rdi"),
      hashMap.get("r8"),
      hashMap.get("r9"),
      hashMap.get("r10"),
      hashMap.get("r11"),
      hashMap.get("rflags")
    };
  }
}

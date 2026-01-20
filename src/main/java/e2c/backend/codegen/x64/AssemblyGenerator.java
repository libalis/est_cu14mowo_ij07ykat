package e2c.backend.codegen.x64;

import e2c.backend.memory.HardwareRegister;
import e2c.backend.memory.StackFrameLocation;
import e2c.backend.memory.StaticLocation;
import e2c.frontend.semantics.types.ArrayType;
import e2c.middleend.ir.*;
import e2c.middleend.ir.visitors.BaseIRVisitor;
import e2c.util.io.SafeWriter;

import java.util.List;
import java.util.Objects;

public class AssemblyGenerator extends BaseIRVisitor<Void, Void> {
  private final SafeWriter writer;
  private final MemoryLocationAssignerX64 memoryLocationAssignerX64;
  private final TargetInfoX64 targetInfoX64;

  public AssemblyGenerator(final SafeWriter writer) {
    this.writer = writer;
    memoryLocationAssignerX64 = new MemoryLocationAssignerX64();
    targetInfoX64 = new TargetInfoX64();
  }

  public final void analyze(final IRProgram program) {
    memoryLocationAssignerX64.assignMemoryLocations(program);
    program.accept(this, null);
    writer.flush();
  }

  @Override
  public Void visit(final IRProgram program, final Void parameter) {
    this.writer.write(".bss\n");
    for(IRVariable irVariable : program.getGlobalVariables()) {
      StaticLocation staticLocation = (StaticLocation) irVariable.getMemoryLocation();
      this.writer.write(".lcomm " + staticLocation.getSymbolicName() + ", " + targetInfoX64.sizeOf(irVariable.getType()) + "\n");
    }

    this.writer.write(".text\n");
    final List<IRFunction> functions = program.getFunctions();
    for(final IRFunction function : functions) {
      function.accept(this, parameter);
    }

    return null;
  }

  private String getRegister(int size, int index) {
    HardwareRegister[] callerSaveRegisters = targetInfoX64.callerSaveRegisters();
    if(index <= -1 || index >= callerSaveRegisters.length - 2) throw new IndexOutOfBoundsException();
    return callerSaveRegisters[index + 1].toString();
  };

  String resetStack;

  @Override
  public Void visit(final IRFunction function, final Void parameter) {
    this.writer.write(".global " + function.getName() + "\n");
    this.writer.write(function.getName() + ":\n");

    this.writer.write("  pushq %rbp\n");
    this.writer.write("  movq %rsp, %rbp\n");
    this.writer.write("  subq $8, %rbp\n");

    this.writer.write("  subq $" + function.getStackFrameSize() + ", %rsp\n");

    resetStack = "  addq $" + function.getStackFrameSize() + ", %rsp\n";

    for(IRVariable irVariable : function.getParameters()) {
      StackFrameLocation stackFrameLocation = (StackFrameLocation) irVariable.getMemoryLocation();
      int size = targetInfoX64.sizeOf(irVariable.getType());
      // parameters
      // rip
      // rbp
      // variables
      this.writer.write("  movq " +
        (2 * 8 + stackFrameLocation.getOffset() + size) + "(%rbp), " +
        getRegister(size, 0) + "\n");
      this.writer.write("  movq " +
        getRegister(size, 0) + ", " +
        -stackFrameLocation.getOffset() + "(%rbp)\n");
    }

    final IRInstructionList instructions = function.getInstructions();
    instructions.accept(this, parameter);

    return null;
  }

  private void prolog(IRInstruction irInstruction) {
    this.writer.write("# " + irInstruction.toString() + "\n");
  }

  @Override
  public Void visit(final IRInstruction.NOP nop, final Void parameter) {
    this.writer.write("  ");
    prolog(nop);
    this.writer.write("  nop\n");
    return null;
  }

  @Override
  public Void visit(final IRInstruction.LABEL label, final Void parameter) {
    prolog(label);
    this.writer.write(label.toString() + "\n");
    return null;
  }

  private String getOperand(IROperand irOperand) {
    String operand = "";
    if(irOperand instanceof IRIntConstant irIntConstant) {
      operand = "$" + irIntConstant.getValue().toInt();
      if(!operand.equals(irOperand.toString())) {
        String register = getRegister(8, 2);
        this.writer.write("  movq " + irOperand.toString() + ", " + register + "\n");
        operand = register;
      }
    } else {
      IRVariable irVariable = (IRVariable) irOperand;
      if(irVariable.isGlobal()) {
        StaticLocation staticLocation = (StaticLocation) irVariable.getMemoryLocation();
        operand = staticLocation.getSymbolicName();
      } else {
        StackFrameLocation stackFrameLocation = (StackFrameLocation) irVariable.getMemoryLocation();
        operand = -stackFrameLocation.getOffset() + "(%rbp)";
      }
    }
    return operand;
  }

  @Override
  public Void visit(final IRInstruction.MOV mov, final Void parameter) {
    this.writer.write("  ");
    prolog(mov);
    String register = getRegister(targetInfoX64.sizeOf(mov.getTargetVariable().getType()),0);
    this.writer.write("  movq " + getOperand(mov.getSourceOperand()) + ", " + register + "\n");
    this.writer.write("  movq " + register + ", " + getOperand(mov.getTargetVariable()) + "\n");
    return null;
  }

  @Override
  public Void visit(final IRInstruction.LOAD load, final Void parameter) {
    this.writer.write("  ");
    prolog(load);
    int arraySize = targetInfoX64.sizeOf(((ArrayType) load.getArrayVariable().getType()).getBaseType());
    int indexSize = targetInfoX64.sizeOf(load.getIndex().getType());

    String indexRegister = getRegister(indexSize, 0);
    this.writer.write("  movq " + getOperand(load.getIndex()) + ", " + indexRegister + "\n");
    this.writer.write("  imulq $" + arraySize + ", " + indexRegister + "\n");

    String arrayRegister = getRegister(arraySize, 1);
    if(load.getArrayVariable().isGlobal()) {
      this.writer.write("  leaq " + ((StaticLocation) load.getArrayVariable().getMemoryLocation()).getSymbolicName() + ", " + arrayRegister + "\n");
      this.writer.write("  addq " + indexRegister + ", " + arrayRegister + "\n");
    } else {
      this.writer.write("  leaq " + -((StackFrameLocation) load.getArrayVariable().getMemoryLocation()).getOffset() + "(%rbp), " + arrayRegister + "\n");
      this.writer.write("  subq " + indexRegister + ", " + arrayRegister + "\n");
    }

    this.writer.write("  movq (" + arrayRegister + "), " + arrayRegister + "\n");
    this.writer.write("  movq " + arrayRegister + ", " + getOperand(load.getTargetVariable()) + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.STORE store, final Void parameter) {
    this.writer.write("  ");
    prolog(store);
    int arraySize = targetInfoX64.sizeOf(((ArrayType) store.getArrayVariable().getType()).getBaseType());
    int indexSize = targetInfoX64.sizeOf(store.getIndex().getType());

    String indexRegister = getRegister(indexSize, 0);
    this.writer.write("  movq " + getOperand(store.getIndex()) + ", " + indexRegister + "\n");
    this.writer.write("  imulq $" + arraySize + ", " + indexRegister + "\n");

    String arrayRegister = getRegister(arraySize, 1);
    if(store.getArrayVariable().isGlobal()) {
      this.writer.write("  leaq " + ((StaticLocation) store.getArrayVariable().getMemoryLocation()).getSymbolicName() + ", " + arrayRegister + "\n");
      this.writer.write("  addq " + indexRegister + ", " + arrayRegister + "\n");
    } else {
      this.writer.write("  leaq " + -((StackFrameLocation) store.getArrayVariable().getMemoryLocation()).getOffset() + "(%rbp), " + arrayRegister + "\n");
      this.writer.write("  subq " + indexRegister + ", " + arrayRegister + "\n");
    }

    this.writer.write("  movq " + getOperand(store.getSourceOperand()) + ", " + indexRegister + "\n");
    this.writer.write("  movq " + indexRegister + ", (" + arrayRegister + ")\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.ADD add, final Void parameter) {
    this.writer.write("  ");
    prolog(add);
    String register = getRegister(targetInfoX64.sizeOf(add.getTargetVariable().getType()), 0);
    this.writer.write("  movq " + getOperand(add.getRightOperand()) + ", " + register + "\n");

    this.writer.write("  addq " + getOperand(add.getLeftOperand()) + ", " + register + "\n");
    this.writer.write("  movq " + register + ", " + getOperand(add.getTargetVariable()) + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.SUB sub, final Void parameter) {
    this.writer.write("  ");
    prolog(sub);
    String register = getRegister(targetInfoX64.sizeOf(sub.getTargetVariable().getType()), 0);
    this.writer.write("  movq " + getOperand(sub.getLeftOperand()) + ", " + register + "\n");

    this.writer.write("  subq " + getOperand(sub.getRightOperand()) + ", " + register + "\n");
    this.writer.write("  movq " + register + ", " + getOperand(sub.getTargetVariable()) + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.MUL mul, final Void parameter) {
    this.writer.write("  ");
    prolog(mul);
    String register = getRegister(targetInfoX64.sizeOf(mul.getTargetVariable().getType()), 0);
    this.writer.write("  movq " + getOperand(mul.getRightOperand()) + ", " + register + "\n");

    this.writer.write("  imulq " + getOperand(mul.getLeftOperand()) + ", " + register + "\n");
    this.writer.write("  movq " + register + ", " + getOperand(mul.getTargetVariable()) + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.DIV div, final Void parameter) {
    this.writer.write("  ");
    prolog(div);
    this.writer.write("  movq " + getOperand(div.getLeftOperand()) + ", " + targetInfoX64.returnLocation().toString() + "\n");
    this.writer.write("  cqo\n");

    String register = getRegister(targetInfoX64.sizeOf(div.getTargetVariable().getType()), 0);
    this.writer.write("  movq " + getOperand(div.getRightOperand()) + ", " + register + "\n");

    this.writer.write("  idivq " + register + "\n");
    this.writer.write("  movq " + targetInfoX64.returnLocation().toString() + ", " + getOperand(div.getTargetVariable()) + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.JMP jmp, final Void parameter) {
    this.writer.write("  ");
    prolog(jmp);
    this.writer.write("  jmp " + jmp.getTarget().mnemonic() + "\n");
    return null;
  }

  @Override
  public Void visit(final IRInstruction.JEQ jeq, final Void parameter) {
    this.writer.write("  ");
    prolog(jeq);
    String register = getRegister(targetInfoX64.sizeOf(jeq.getLeftOperand().getType()), 0);
    this.writer.write("  movq " + getOperand(jeq.getLeftOperand()) + ", " + register + "\n");

    this.writer.write("  cmpq " + getOperand(jeq.getRightOperand()) + ", " + register + "\n");
    this.writer.write("  je " + jeq.getTarget().mnemonic() + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.JNE jne, final Void parameter) {
    this.writer.write("  ");
    prolog(jne);
    String register = getRegister(targetInfoX64.sizeOf(jne.getLeftOperand().getType()), 0);
    this.writer.write("  movq " + getOperand(jne.getLeftOperand()) + ", " + register + "\n");

    this.writer.write("  cmpq " + getOperand(jne.getRightOperand()) + ", " + register + "\n");
    this.writer.write("  jne " + jne.getTarget().mnemonic() + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.JLT jlt, final Void parameter) {
    this.writer.write("  ");
    prolog(jlt);
    String register = getRegister(targetInfoX64.sizeOf(jlt.getLeftOperand().getType()), 0);
    this.writer.write("  movq " + getOperand(jlt.getLeftOperand()) + ", " + register + "\n");

    this.writer.write("  cmpq " + getOperand(jlt.getRightOperand()) + ", " + register + "\n");
    this.writer.write("  jl " + jlt.getTarget().mnemonic() + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.JLE jle, final Void parameter) {
    this.writer.write("  ");
    prolog(jle);
    String register = getRegister(targetInfoX64.sizeOf(jle.getLeftOperand().getType()), 0);
    this.writer.write("  movq " + getOperand(jle.getLeftOperand()) + ", " + register + "\n");

    this.writer.write("  cmpq " + getOperand(jle.getRightOperand()) + ", " + register + "\n");
    this.writer.write("  jle " + jle.getTarget().mnemonic() + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.JGT jgt, final Void parameter) {
    this.writer.write("  ");
    prolog(jgt);
    String register = getRegister(targetInfoX64.sizeOf(jgt.getLeftOperand().getType()), 0);
    this.writer.write("  movq " + getOperand(jgt.getLeftOperand()) + ", " + register + "\n");

    this.writer.write("  cmpq " + getOperand(jgt.getRightOperand()) + ", " + register + "\n");
    this.writer.write("  jg " + jgt.getTarget().mnemonic() + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.JGE jge, final Void parameter) {
    this.writer.write("  ");
    prolog(jge);
    String register = getRegister(targetInfoX64.sizeOf(jge.getLeftOperand().getType()), 0);
    this.writer.write("  movq " + getOperand(jge.getLeftOperand()) + ", " + register + "\n");

    this.writer.write("  cmpq " + getOperand(jge.getRightOperand()) + ", " + register + "\n");
    this.writer.write("  jge " + jge.getTarget().mnemonic() + "\n");

    return null;
  }

  @Override
  public Void visit(final IRInstruction.CALL call, final Void parameter) {
    this.writer.write("  ");
    prolog(call);
    for(int i = call.getArguments().size() - 1; i >= 0; i--) {
      IROperand irOperand = call.getArguments().get(i);
      String register = getRegister(targetInfoX64.sizeOf(irOperand.getType()), 0);
      this.writer.write("  movq " + getOperand(irOperand) + ", " + register + "\n");
      this.writer.write("  pushq " + register + "\n");
    }
    this.writer.write("  call " + call.getCallee() + "\n");
    if(call.getTargetVariable() != null) {
      this.writer.write("  movq " + targetInfoX64.returnLocation().toString() + ", " + getOperand(call.getTargetVariable()) + "\n");
    }
    this.writer.write("  addq $" + (8 * call.getArguments().size()) + ", %rsp\n");
    return null;
  }

  @Override
  public Void visit(final IRInstruction.RET ret, final Void parameter) {
    this.writer.write("  ");
    prolog(ret);
    if(ret.hasReturnValue()) {
      this.writer.write("  movq " + getOperand(ret.getReturnValue()) + ", " + targetInfoX64.returnLocation().toString() + "\n");
    }
    this.writer.write(resetStack);
    this.writer.write("  movq %rbp, %rsp\n");
    this.writer.write("  addq $8, %rsp\n");
    this.writer.write("  popq %rbp\n");
    this.writer.write("  ret\n");
    return null;
  }
}

package e2c.middleend.ir.visitors;

import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRInstructionList;
import e2c.middleend.ir.IRProgram;

import java.util.List;

/**
 * Abstract base class for IR visitors. This visitor implementation traverses the program's
 * functions and their instructions in a sequential manner and provides multiple callback methods.
 * Subclasses typically re-use some of the traversal logic of this base class and only override
 * the necessary methods.
 *
 * @param <P> the type of the visitor's parameters
 * @param <R> the type of the visitor's return values
 */
public abstract class BaseIRVisitor<P, R> implements IRVisitor<P, R> {

  /**
   * Callback method that is called when an arbitrary instruction is visited. The default
   * implementation is empty and may be overridden by a subclass.
   *
   * @param instruction the instruction that is visited
   * @param parameter   the visitor's parameter
   * @return            the visitor's return value
   */
  protected R instruction(final IRInstruction instruction, final P parameter) {
    /* intentionally left blank -- may be implemented in subclass */
    return null;
  }

  /**
   * Callback method that is called when an assignment instruction is visited. The default
   * implementation is empty and may be overridden by a subclass.
   *
   * @param assignment  the assignment instruction that is visited
   * @param parameter   the visitor's parameter
   * @return            the visitor's return value
   */
  protected R assignment(final IRInstruction.Assignment assignment, final P parameter) {
    return instruction(assignment, parameter);
  }

  /**
   * Callback method that is called when a binary operation instruction is visited. The default
   * implementation is empty and may be overridden by a subclass.
   *
   * @param binaryOperation the binary operation instruction that is visited
   * @param parameter       the visitor's parameter
   * @return                the visitor's return value
   */
  protected R binaryOperation(final IRInstruction.BinaryOperation binaryOperation,
      final P parameter) {
    return assignment(binaryOperation, parameter);
  }

  /**
   * Callback method that is called when a (conditional or unconditional) jump instruction is
   * visited. The default implementation is empty and may be overridden by a subclass.
   *
   * @param jump      the jump instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  protected R jump(final IRInstruction.Jump jump, final P parameter) {
    return instruction(jump, parameter);
  }

  /**
   * Callback method that is called when a conditional jump instruction is visited. The default
   * implementation is empty and may be overridden by a subclass.
   *
   * @param conditionalJump the conditional jump instruction that is visited
   * @param parameter       the visitor's parameter
   * @return                the visitor's return value
   */
  protected R conditionalJump(final IRInstruction.ConditionalJump conditionalJump,
      final P parameter) {
    return jump(conditionalJump, parameter);
  }

  /**
   * Callback method that is called when a type cast instruction is visited. The default
   * implementation is empty and may be overridden by a subclass.
   *
   * @param castOperation the type cast instruction that is visited
   * @param parameter     the visitor's parameter
   * @return              the visitor's return value
   */
  protected R castOperation(final IRInstruction.CastOperation castOperation, final P parameter) {
    return instruction(castOperation, parameter);
  }


  // ============================================================


  @Override
  public R visit(final IRProgram program, final P parameter) {
    final List<IRFunction> functions = program.getFunctions();
    for (final IRFunction function : functions) {
      function.accept(this, parameter);
    }

    return null;
  }

  @Override
  public R visit(final IRFunction function, final P parameter) {
    final IRInstructionList instructions = function.getInstructions();
    instructions.accept(this, parameter);

    return null;
  }

  @Override
  public R visit(final IRInstructionList instructions, final P parameter) {
    for (final IRInstruction instruction : instructions) {
      instruction.accept(this, parameter);
    }

    return null;
  }

  @Override
  public R visit(final IRInstruction.NOP nop, final P parameter) {
    return instruction(nop, parameter);
  }

  @Override
  public R visit(final IRInstruction.LABEL label, final P parameter) {
    return instruction(label, parameter);
  }

  @Override
  public R visit(final IRInstruction.MOV mov, final P parameter) {
    return assignment(mov, parameter);
  }

  @Override
  public R visit(final IRInstruction.PHI phi, final P parameter) {
    return assignment(phi, parameter);
  }

  @Override
  public R visit(final IRInstruction.LOAD load, final P parameter) {
    return assignment(load, parameter);
  }

  @Override
  public R visit(final IRInstruction.STORE store, final P parameter) {
    return instruction(store, parameter);
  }

  @Override
  public R visit(final IRInstruction.ADD add, final P parameter) {
    return binaryOperation(add, parameter);
  }

  @Override
  public R visit(final IRInstruction.SUB sub, final P parameter) {
    return binaryOperation(sub, parameter);
  }

  @Override
  public R visit(final IRInstruction.MUL mul, final P parameter) {
    return binaryOperation(mul, parameter);
  }

  @Override
  public R visit(final IRInstruction.DIV div, final P parameter) {
    return binaryOperation(div, parameter);
  }

  @Override
  public R visit(final IRInstruction.JMP jmp, final P parameter) {
    return jump(jmp, parameter);
  }

  @Override
  public R visit(final IRInstruction.JEQ jeq, final P parameter) {
    return conditionalJump(jeq, parameter);
  }

  @Override
  public R visit(final IRInstruction.JNE jne, final P parameter) {
    return conditionalJump(jne, parameter);
  }

  @Override
  public R visit(final IRInstruction.JLT jlt, final P parameter) {
    return conditionalJump(jlt, parameter);
  }

  @Override
  public R visit(final IRInstruction.JLE jle, final P parameter) {
    return conditionalJump(jle, parameter);
  }

  @Override
  public R visit(final IRInstruction.JGT jgt, final P parameter) {
    return conditionalJump(jgt, parameter);
  }

  @Override
  public R visit(final IRInstruction.JGE jge, final P parameter) {
    return conditionalJump(jge, parameter);
  }

  @Override
  public R visit(final IRInstruction.CALL call, final P parameter) {
    return assignment(call, parameter);
  }

  @Override
  public R visit(final IRInstruction.RET ret, final P parameter) {
    return instruction(ret, parameter);
  }

  @Override
  public R visit(final IRInstruction.I2R i2r, final P parameter) {
    return castOperation(i2r, parameter);
  }

  @Override
  public R visit(final IRInstruction.R2I r2i, final P parameter) {
    return castOperation(r2i, parameter);
  }

}

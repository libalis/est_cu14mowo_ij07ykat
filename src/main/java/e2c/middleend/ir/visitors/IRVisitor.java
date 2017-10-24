package e2c.middleend.ir.visitors;

import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstructionList;
import e2c.middleend.ir.IRProgram;

import static e2c.middleend.ir.IRInstruction.*;

/**
 * Interface for the visitor pattern applied to the IR classes.
 *
 * @param <P> the type of the visitor's parameters
 * @param <R> the type of the visitor's return values
 */
public interface IRVisitor<P, R> {

  /**
   * Visits an IR program.
   *
   * @param program   the IR program that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final IRProgram program, final P parameter);

  /**
   * Visits an IR function.
   *
   * @param function  the IR function that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final IRFunction function, final P parameter);

  /**
   * Visits an IR instruction list.
   *
   * @param instructions  the IR instruction list that is visited
   * @param parameter     the visitor's parameter
   * @return              the visitor's return value
   */
  public R visit(final IRInstructionList instructions, final P parameter);

  /**
   * Visits a NOP instruction.
   *
   * @param nop       the NOP instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final NOP nop, final P parameter);

  /**
   * Visits a LABEL.
   *
   * @param label     the LABEL that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final LABEL label, final P parameter);

  /**
   * Visits a MOV instruction.
   *
   * @param mov       the MOV instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final MOV mov, final P parameter);

  /**
   * Visits a PHI instruction.
   *
   * @param phi       the PHI instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final PHI phi, final P parameter);

  /**
   * Visits a LOAD instruction.
   *
   * @param load      the LOAD instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final LOAD load, final P parameter);

  /**
   * Visits a STORE instruction.
   *
   * @param store     the STORE instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final STORE store, final P parameter);

  /**
   * Visits a ADD instruction.
   *
   * @param add       the ADD instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final ADD add, final P parameter);

  /**
   * Visits a SUB instruction.
   *
   * @param sub       the SUB instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final SUB sub, final P parameter);

  /**
   * Visits a MUL instruction.
   *
   * @param mul       the MUL instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final MUL mul, final P parameter);

  /**
   * Visits a DIV instruction.
   *
   * @param div       the DIV instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final DIV div, final P parameter);

  /**
   * Visits a JMP instruction.
   *
   * @param jmp       the JMP instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final JMP jmp, final P parameter);

  /**
   * Visits a JEQ instruction.
   *
   * @param jeq       the JEQ instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final JEQ jeq, final P parameter);

  /**
   * Visits a JNE instruction.
   *
   * @param jne       the JNE instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final JNE jne, final P parameter);

  /**
   * Visits a JLT instruction.
   *
   * @param jlt       the JLT instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final JLT jlt, final P parameter);

  /**
   * Visits a JLE instruction.
   *
   * @param jle       the JLE instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final JLE jle, final P parameter);

  /**
   * Visits a JGT instruction.
   *
   * @param jgt       the JGT instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final JGT jgt, final P parameter);

  /**
   * Visits a JGE instruction.
   *
   * @param jge       the JGE instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final JGE jge, final P parameter);

  /**
   * Visits a CALL instruction.
   *
   * @param call      the CALL instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final CALL call, final P parameter);

  /**
   * Visits a RET instruction.
   *
   * @param ret       the RET instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final RET ret, final P parameter);

  /**
   * Visits a I2R instruction.
   *
   * @param i2r       the I2R instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final I2R i2r, final P parameter);

  /**
   * Visits a R2I instruction.
   *
   * @param r2i       the R2I instruction that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final R2I r2i, final P parameter);

}

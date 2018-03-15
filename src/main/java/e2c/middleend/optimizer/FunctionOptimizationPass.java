package e2c.middleend.optimizer;

import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRProgram;

/**
 * Optimization pass that is applied to all functions individually.
 */
public abstract class FunctionOptimizationPass extends OptimizationPass {

  @Override
  public final boolean optimize(final IRProgram program) {
    boolean change = false;
    
    for (final IRFunction function : program.getFunctions()) {
      change |= optimize(function, program);
    }

    return change;
  }

  /**
   * Optimizes the given IR function.
   *
   * @param function  the IR function that should be optimized
   * @param program   the IR program that the function belongs to
   *
   * @return          true if the optimization changed the IR code
   */
  public abstract boolean optimize(final IRFunction function, final IRProgram program);

}

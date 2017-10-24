package e2c.middleend.optimizer;

import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRProgram;

/**
 * Optimization pass that is applied to all functions individually.
 */
public abstract class FunctionOptimizationPass extends OptimizationPass {

  @Override
  public final void optimize(final IRProgram program) {
    for (final IRFunction function : program.getFunctions()) {
      optimize(function, program);
    }
  }

  /**
   * Optimizes the given IR function.
   *
   * @param function  the IR function that should be optimized
   * @param program   the IR program that the function belongs to
   */
  public abstract void optimize(final IRFunction function, final IRProgram program);

}

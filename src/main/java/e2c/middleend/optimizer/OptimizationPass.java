package e2c.middleend.optimizer;

import e2c.middleend.ir.IRProgram;

/**
 * Abstract base class for all optimization passes that the {@link Optimizer} can apply to IR
 * programs.
 */
public abstract class OptimizationPass {

  /**
   * Optimizes the given IR program.
   *
   * @param program the IR program that should be optimized
   */
  public abstract void optimize(final IRProgram program);

}

package e2c.middleend.optimizer;

import e2c.middleend.ir.IRProgram;
import e2c.middleend.optimizer.data.AnalysisResult;

/**
 * Common base class for all optimization (and analysis) passes that the {@link Optimizer} can apply
 * to IR programs.
 */
public abstract class OptimizationPass {

  /**
   * Optimizes (or analyzes) the given IR program.
   *
   * @param program the IR program that should be optimized
   *
   * @return        true if the optimization changed the IR code
   */
  public abstract boolean optimize(final IRProgram program);

  /**
   * Returns the analysis results that were computed during the pass. If a pass does not compute any
   * results, it should return an instance of {@link e2c.middleend.optimizer.data.NoAnalysisResult}
   * (or null).
   *
   * @return  the analysis results that were computed during the pass
   */
  public abstract AnalysisResult<?, ?> getAnalysisResult();

}

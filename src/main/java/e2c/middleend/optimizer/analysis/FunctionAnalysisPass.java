package e2c.middleend.optimizer.analysis;

import e2c.middleend.optimizer.FunctionOptimizationPass;

/**
 * Common super class for all passes that implement an analysis on the IR code, i.e., that do
 * <b>not</b> change the instructions of the program.
 */
public abstract class FunctionAnalysisPass extends FunctionOptimizationPass {

  /* intentionally left blank */

}

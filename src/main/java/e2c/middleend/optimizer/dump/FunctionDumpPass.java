package e2c.middleend.optimizer.dump;

import e2c.middleend.optimizer.FunctionOptimizationPass;
import e2c.middleend.optimizer.data.NoAnalysisResult;

/**
 * Common super class for all passes that dump information to a file or stdout, i.e., that do
 * <b>not</b> compute any analysis results, nor change the instructions of the program.
 */
public abstract class FunctionDumpPass extends FunctionOptimizationPass {

  @Override
  public final NoAnalysisResult getAnalysisResult() {
    // a dump pass does not compute any analysis results
    return null;
  }

}

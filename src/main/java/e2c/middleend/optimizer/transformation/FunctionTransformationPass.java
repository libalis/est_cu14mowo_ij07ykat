package e2c.middleend.optimizer.transformation;

import e2c.middleend.optimizer.FunctionOptimizationPass;
import e2c.middleend.optimizer.data.NoAnalysisResult;

/**
 * Common super class for all passes that implement an actual optimization, i.e., passes that may
 * actually change the instructions of a program .
 */
public abstract class FunctionTransformationPass extends FunctionOptimizationPass {

  @Override
  public final NoAnalysisResult getAnalysisResult() {
    // a transformation pass does not compute any analysis results
    return null;
  }

}

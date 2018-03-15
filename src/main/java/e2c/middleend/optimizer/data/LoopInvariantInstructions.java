package e2c.middleend.optimizer.data;

import e2c.middleend.ir.IRInstruction;

import java.util.Set;

/**
 * Represents the results of the analysis pass that detects loop invariant instructions, i.e., a
 * mapping from natural loops to the invariant IR instructions they contain.
 */
public final class LoopInvariantInstructions
    extends AnalysisResult<NaturalLoop, Set<IRInstruction>> {

  /* intentionally left blank */

}

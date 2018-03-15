package e2c.middleend.optimizer.data;

import e2c.middleend.ir.IRInstruction;

import java.util.Set;

/**
 * Represents the results that are computed in the available expression analysis pass, i.e., it maps
 * IR instructions to the sets of expressions that are available immediately before the instruction.
 */
public final class AvailableExpressions extends AnalysisResult<IRInstruction, Set<Expression>> {

  /* intentionally left blank */

}

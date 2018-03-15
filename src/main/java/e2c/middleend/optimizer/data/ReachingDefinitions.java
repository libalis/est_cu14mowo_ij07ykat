package e2c.middleend.optimizer.data;

import e2c.middleend.ir.IRInstruction;

import java.util.Set;

/**
 * Represents the results of the reaching definition analysis pass, i.e., a mapping from IR
 * instructions to the sets of IR instructions that contain a variable definition that may reach
 * the instruction.
 */
public final class ReachingDefinitions extends AnalysisResult<IRInstruction, Set<IRInstruction>> {

  /* intentionally left blank */

}

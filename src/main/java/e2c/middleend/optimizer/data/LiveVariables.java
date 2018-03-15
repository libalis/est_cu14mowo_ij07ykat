package e2c.middleend.optimizer.data;

import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRVariable;

import java.util.Set;

/**
 * Represents the results of the live variable analysis pass, i.e., a mapping from IR instructions
 * to the sets of IR variables that are live immediately after the instruction.
 */
public final class LiveVariables extends AnalysisResult<IRInstruction, Set<IRVariable>> {

  /* intentionally left blank */

}

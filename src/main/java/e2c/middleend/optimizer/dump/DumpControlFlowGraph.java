package e2c.middleend.optimizer.dump;

import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.optimizer.Optimizer;
import e2c.middleend.optimizer.data.BasicBlock;
import e2c.middleend.optimizer.data.ControlFlowGraph;
import e2c.util.io.FileUtil;
import e2c.util.io.SafeWriter;

import java.util.List;

/**
 * "Optimization" pass that writes Dot descriptions for a program's control flow graphs to output
 * files.
 */
public final class DumpControlFlowGraph extends FunctionDumpPass {

  private static final String PASS_CFG_CONSTRUCTION = "build-cfg";

  private final boolean dumpInstructions;

  /**
   * Creates a new instance of the pass.
   *
   * @param dumpInstructions  specifies whether the instructions should be contained in the output
   *                          (or whether the basic blocks are shortened)
   */
  public DumpControlFlowGraph(final boolean dumpInstructions) {
    this.dumpInstructions = dumpInstructions;
  }

  @Override
  public final boolean optimize(final IRFunction function, final IRProgram program) {
    final ControlFlowGraph controlFlowGraph;
    {
      if (function.getControlFlowGraph() == null) {
        if (!Optimizer.hasOptimizationPass(PASS_CFG_CONSTRUCTION)) {
          // CFG construction pass not implemented (or registered) yet
          return false;
        }
        Optimizer.createOptimizationPass(PASS_CFG_CONSTRUCTION).optimize(program);
      }

      controlFlowGraph = function.getControlFlowGraph();
      assert (controlFlowGraph != null);
    }

    final String functionName = function.getName();
    final String programName = program.getSourceInfo().getFileName();

    final String dumpFileName =
        FileUtil.changeFileExtension(programName, "." + functionName + ".cfg.dot");
    final SafeWriter writer = SafeWriter.openFile(dumpFileName);

    dumpControlFlowGraph(controlFlowGraph, writer);

    writer.close();

    return false;
  }

  private final void dumpBasicBlock(final BasicBlock basicBlock, final SafeWriter writer) {
    final StringBuilder builder = new StringBuilder();

    final int id = basicBlock.getId();
    final String name = basicBlock.toString();

    builder.append(String.format("  b%d [shape=box, label=<<B>%s</B><BR/>", id, name));

    if (this.dumpInstructions) {
      for (final IRInstruction instruction : basicBlock) {
        builder.append(instruction.toString());
        builder.append("<BR ALIGN=\"LEFT\"/>");
      }
    }

    builder.append(">];\n");

    writer.write(builder.toString());
  }

  private final void dumpEdges(final BasicBlock basicBlock, final ControlFlowGraph controlFlowGraph,
      final SafeWriter writer) {
    final int id = basicBlock.getId();

    final List<BasicBlock> successors = controlFlowGraph.getSuccessors(basicBlock);
    for (final BasicBlock successor : successors) {
      final int successorId = successor.getId();
      writer.write("  b%d -> b%d;\n", id, successorId);
    }
  }

  private final void dumpControlFlowGraph(final ControlFlowGraph controlFlowGraph,
      final SafeWriter writer) {
    writer.write("digraph G {\n");
    writer.write("  node [fontname=\"Droid Sans Mono\"];\n");

    final List<BasicBlock> basicBlocks = controlFlowGraph.getBasicBlocks();

    // dump basic blocks
    {
      for (final BasicBlock basicBlock : basicBlocks) {
        dumpBasicBlock(basicBlock, writer);
      }
    }

    // dump control flow edges
    {
      for (final BasicBlock basicBlock : basicBlocks) {
        dumpEdges(basicBlock, controlFlowGraph, writer);
      }
    }

    writer.write("}\n");
  }

}

package e2c.middleend.optimizer.dump;

import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.optimizer.Optimizer;
import e2c.middleend.optimizer.data.BasicBlock;
import e2c.middleend.optimizer.data.ControlFlowGraph;
import e2c.middleend.optimizer.data.DominatorTree;
import e2c.middleend.optimizer.data.DominatorTree.DominatorTreeNode;
import e2c.util.io.FileUtil;
import e2c.util.io.SafeWriter;

/**
 * "Optimization" pass that writes Dot descriptions for a program's dominator trees to output
 * files.
 */
public final class DumpDominatorTree extends FunctionDumpPass {

  private static final String PASS_CFG_CONSTRUCTION = "build-cfg";
  private static final String PASS_DOMTREE_CONSTRUCTION = "build-domtree";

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

    final DominatorTree dominatorTree;
    {
      if (controlFlowGraph.getDominatorTree() == null) {
        if (!Optimizer.hasOptimizationPass(PASS_DOMTREE_CONSTRUCTION)) {
          // dominator tree construction pass not implemented (or registered) yet
          return false;
        }
        Optimizer.createOptimizationPass(PASS_DOMTREE_CONSTRUCTION).optimize(program);
      }

      dominatorTree = controlFlowGraph.getDominatorTree();
      assert (dominatorTree != null);
    }

    final String functionName = function.getName();
    final String programName = program.getSourceInfo().getFileName();

    final String dumpFileName =
        FileUtil.changeFileExtension(programName, "." + functionName + ".domtree.dot");
    final SafeWriter writer = SafeWriter.openFile(dumpFileName);

    dumpDominatorTree(dominatorTree, writer);

    writer.close();

    return false;
  }

  private final void dumpDominatorTreeNode(final DominatorTreeNode node,
      final SafeWriter writer) {
    final BasicBlock basicBlock = node.getBasicBlock();
    writer.write("  b%d [label=<<B>%s</B>>];\n", basicBlock.getId(), basicBlock);

    for (final DominatorTreeNode child : node.getChildren()) {
      dumpDominatorTreeNode(child, writer);

      final BasicBlock childBasicBlock = child.getBasicBlock();
      writer.write("  b%d -> b%d;\n", basicBlock.getId(), childBasicBlock.getId());
    }
  }

  private final void dumpDominatorTree(final DominatorTree dominatorTree,
      final SafeWriter writer) {
    writer.write("digraph G {\n");
    writer.write("  node [fontname=\"Droid Sans Mono\"];\n");

    final DominatorTreeNode rootNode = dominatorTree.getRootNode();
    dumpDominatorTreeNode(rootNode, writer);

    writer.write("}\n");
  }

}

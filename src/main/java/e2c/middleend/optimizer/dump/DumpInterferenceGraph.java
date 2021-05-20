package e2c.middleend.optimizer.dump;

import e2c.errors.InternalCompilerException;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.IRVariable;
import e2c.middleend.optimizer.FunctionOptimizationPass;
import e2c.middleend.optimizer.OptimizationPass;
import e2c.middleend.optimizer.Optimizer;
import e2c.middleend.optimizer.data.AnalysisResult;
import e2c.middleend.optimizer.data.InterferenceGraph;
import e2c.middleend.optimizer.data.InterferenceGraphs;
import e2c.util.FileUtil;

import java.io.BufferedWriter;
import java.util.HashMap;
import java.util.Map;

/**
 * "Optimization" pass that writes Dot descriptions for a program's interference graphs to output
 * files.
 */
public final class DumpInterferenceGraph extends FunctionDumpPass {

  private static final String PASS_INTERFERENCE_GRAPH_CONSTRUCTION = "build-interference-graph";

  private final boolean includeGlobalVariables;

  /**
   * Creates a new instance of the pass.
   *
   * @param includeGlobalVariables  specifies whether global variables should be included in the
   *                                output
   */
  public DumpInterferenceGraph(final boolean includeGlobalVariables) {
    this.includeGlobalVariables = includeGlobalVariables;
  }

  @Override
  public final boolean optimize(final IRFunction function, final IRProgram program) {
    if (!Optimizer.hasOptimizationPass(PASS_INTERFERENCE_GRAPH_CONSTRUCTION)) {
      // interference graph construction pass not implemented (or registered) yet
      return false;
    }

    final OptimizationPass interferenceGraphConstruction =
        Optimizer.createOptimizationPass(PASS_INTERFERENCE_GRAPH_CONSTRUCTION);

    if (interferenceGraphConstruction instanceof FunctionOptimizationPass) {
      ((FunctionOptimizationPass) interferenceGraphConstruction).optimize(function, program);
    } else {
      interferenceGraphConstruction.optimize(program);
    }

    final AnalysisResult<?, ?> analysisResult = interferenceGraphConstruction.getAnalysisResult();

    if (!(analysisResult instanceof InterferenceGraphs)) {
      throw new InternalCompilerException(
          "interference graph construction did not return interference graphs");
    }

    final InterferenceGraphs interferenceGraphs = (InterferenceGraphs) analysisResult;

    if (!interferenceGraphs.hasResultFor(function)) {
      throw new InternalCompilerException(
          String.format("interference graph missing for function '%s'", function.getName()));
    }

    final InterferenceGraph interferenceGraph = interferenceGraphs.resultFor(function);
    assert (interferenceGraph != null);


    final String functionName = function.getName();
    final String programName = program.getSourceInfo().getFileName();

    final String dumpFileName =
        FileUtil.changeFileExtension(programName, "." + functionName + ".interference.dot");
    final BufferedWriter writer = FileUtil.openFileForWriting(dumpFileName);

    dumpInterferenceGraph(interferenceGraph, writer);

    FileUtil.closeWriter(writer);

    return false;
  }

  private final void dumpInterferenceGraph(final InterferenceGraph interferenceGraph,
      final BufferedWriter writer) {
    FileUtil.write("graph G {\n", writer);
    FileUtil.write("  node [fontname=\"Droid Sans Mono\"];\n", writer);

    int idCounter = 0;
    final Map<IRVariable, Integer> variableIDs = new HashMap<>();

    for (final IRVariable variable : interferenceGraph.getNodes()) {
      if (!this.includeGlobalVariables && variable.isGlobal()) {
        continue;
      }

      final int variableID = idCounter++;
      variableIDs.put(variable, variableID);

      FileUtil.write(
          String.format("  v%d [shape=box, label=\"%s\"];\n", variableID, variable.getName()),
          writer);
    }

    for (final IRVariable variableOne : interferenceGraph.getNodes()) {
      if (!this.includeGlobalVariables && variableOne.isGlobal()) {
        continue;
      }

      final int variableOneID = variableIDs.get(variableOne);

      for (final IRVariable variableTwo : interferenceGraph.getEdges(variableOne)) {
        if (!this.includeGlobalVariables && variableTwo.isGlobal()) {
          continue;
        }

        assert (variableIDs.containsKey(variableTwo));
        final int variableTwoID = variableIDs.get(variableTwo);

        if (variableOneID < variableTwoID) {
          FileUtil.write(String.format("  v%d -- v%d;\n", variableOneID, variableTwoID), writer);
        }
      }
    }

    FileUtil.write("}\n", writer);
  }

}

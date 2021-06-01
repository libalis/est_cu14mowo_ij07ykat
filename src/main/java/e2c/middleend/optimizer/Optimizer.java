package e2c.middleend.optimizer;

import e2c.errors.middleend.UnknownOptimizationPassException;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.visitors.DumpIR;
import e2c.middleend.optimizer.analysis.*;
import e2c.middleend.optimizer.dump.*;
import e2c.middleend.optimizer.transformation.*;
import e2c.util.FileUtil;

import java.io.BufferedWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The optimizer manages a list of optimization passes and provides a method that applies these
 * to a given IR program.
 */
public final class Optimizer {

  /**
   * Helper interface for factories that instantiate optimization passes (used for the registration
   * of passes by their name).
   */
  private interface OptimizationPassFactory {

    /**
     * Instantiates a new optimization pass.
     *
     * @return  the newly created optimization pass
     */
    public OptimizationPass createOptimizationPass();

  }

  private static final String PASS_DUMP_CFG = "dump-cfg";
  private static final String PASS_DUMP_CFG_SHORT = "dump-cfg-short";
  private static final String PASS_DUMP_DOMTREE = "dump-domtree";
  private static final String PASS_DUMP_INTERFERENCE_GRAPH = "dump-interference-graph";
  private static final String PASS_DUMP_INTERFERENCE_GRAPH_FULL = "dump-interference-graph-full";

  private static final Map<String, OptimizationPassFactory> passes = new HashMap<>();

  static {
    // register optimization passes

    // TODO register optimization passes

    // dump passes
    registerOptimizationPass(PASS_DUMP_CFG, () -> new DumpControlFlowGraph(true));
    registerOptimizationPass(PASS_DUMP_CFG_SHORT, () -> new DumpControlFlowGraph(false));
    registerOptimizationPass(PASS_DUMP_DOMTREE, () -> new DumpDominatorTree());
    registerOptimizationPass(PASS_DUMP_INTERFERENCE_GRAPH, () -> new DumpInterferenceGraph(false));
    registerOptimizationPass(PASS_DUMP_INTERFERENCE_GRAPH_FULL,
        () -> new DumpInterferenceGraph(true));
  }

  /**
   * Registers a new optimization pass by its name. The name can be used to specify the optimization
   * pass on the command line.
   *
   * @param name        the name of the optimization pass
   * @param passFactory the factory that creates new instances of the optimization pass
   */
  public static final void registerOptimizationPass(final String name,
      final OptimizationPassFactory passFactory) {
    Optimizer.passes.put(name, passFactory);
  }

  /**
   * Returns whether an optimization pass with the given name has been registered.
   *
   * @param name  the name of the optimization pass
   * @return      true, if an optimization pass with the given name has been registered
   */
  public static final boolean hasOptimizationPass(final String name) {
    return Optimizer.passes.containsKey(name);
  }

  /**
   * Creates a new instance of the optimization pass with the given name.
   *
   * @param name  the name of the optimization pass that should be instantiated
   * @return      the newly created instance of the optimization pass
   * @throws UnknownOptimizationPassException if no optimization pass with the given name has been
   *                                          registered
   */
  public static final OptimizationPass createOptimizationPass(final String name) {
    if (!hasOptimizationPass(name)) {
      throw new UnknownOptimizationPassException(name);
    }

    return Optimizer.passes.get(name).createOptimizationPass();
  }


  /* ******************************************************************************************** */


  private final boolean dumpAfterEachPass;
  private final List<OptimizationPass> optimizationPasses;

  /**
   * Creates a new optimizer.
   *
   * @param dumpAfterEachPass tells whether the program's IR code should be dumped after each
   *                          optimization pass
   */
  public Optimizer(final boolean dumpAfterEachPass) {
    this.dumpAfterEachPass = dumpAfterEachPass;
    this.optimizationPasses = new ArrayList<>();
  }

  /**
   * Adds an optimization pass.
   *
   * @param optimizationPass  the optimization pass to add
   */
  public final void addOptimizationPass(final OptimizationPass optimizationPass) {
    this.optimizationPasses.add(optimizationPass);
  }

  /**
   * Adds an optimization pass by its name.
   *
   * @param name  the name of the optimization pass to add
   */
  public final void addOptimizationPass(final String name) {
    final OptimizationPass optimizationPass = Optimizer.createOptimizationPass(name);
    addOptimizationPass(optimizationPass);
  }

  /**
   * Applies all registered optimization passes to a given IR program.
   *
   * @param program the program that should be optimized
   */
  public final void optimize(final IRProgram program) {
    final String programName = program.getSourceInfo().getFileName();
    final DumpIR dumpIR = new DumpIR();

    if (this.dumpAfterEachPass) {
      final String dumpFileName = FileUtil.changeFileExtension(programName, ".0.before.ir");
      final BufferedWriter writer = FileUtil.openFileForWriting(dumpFileName);
      dumpIR.dump(program, writer);
      FileUtil.closeWriter(writer);
    }

    int passNumber = 1;

    for (final OptimizationPass optimizationPass : this.optimizationPasses) {
      optimizationPass.optimize(program);

      if (this.dumpAfterEachPass) {
        final String dumpFileName = FileUtil.changeFileExtension(programName,
            String.format(".%d.%s.ir", passNumber, optimizationPass.getClass().getSimpleName()));
        final BufferedWriter writer = FileUtil.openFileForWriting(dumpFileName);
        dumpIR.dump(program, writer);
        FileUtil.closeWriter(writer);
      }

      ++passNumber;
    }
  }

}

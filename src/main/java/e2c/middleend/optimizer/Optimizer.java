package e2c.middleend.optimizer;

import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.visitors.DumpIR;
import e2c.util.FileUtil;

import java.io.BufferedWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper class that manages a list of optimization passes and provides a method that applies these
 * to a given IR program.
 */
public final class Optimizer {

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
   * Applies all registered optimization passes on a given IR program.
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

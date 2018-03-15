package e2c.util;

import e2c.backend.BackendSelector;

/**
 * Encapsulates all configuration options of the E2 assembler.
 */
public final class AssemblerOptions extends CommonOptions {

  /**
   * Creates a new instance of the E2 assembler options.
   *
   * @param fileNameInput         the input file name
   * @param fileNameOutput        the output file name
   * @param stopBeforeAssembler   true, if the compilation process should be stopped before the
   *                              assembler is called
   * @param stopBeforeLinker      true, if the compilation process should be stopped before the
   *                              linker is called
   * @param keepIntermediateFiles true, if the intermediate files (assembler output, linker output)
   *                              should be kept (i.e., not deleted)
   * @param backendSelector       the backend selector
   * @param optimize              true, if the program should be optimized
   * @param optimizationDumps     true, if some of the optimization results should be dumped
   * @param optimizationPasses    comma separated list of optimization passes that should be applied
   * @param interpret             true, if the program should be interpreted
   * @param fileNameIRDump        the file name for the IR dump
   */
  public AssemblerOptions(final String fileNameInput, final String fileNameOutput,
      final boolean stopBeforeAssembler, final boolean stopBeforeLinker,
      final boolean keepIntermediateFiles, final BackendSelector backendSelector,
      final boolean optimize, final boolean optimizationDumps, final String optimizationPasses,
      final boolean interpret, final String fileNameIRDump) {
    super(fileNameInput, fileNameOutput, stopBeforeAssembler, stopBeforeLinker,
        keepIntermediateFiles, backendSelector, optimize, optimizationDumps, optimizationPasses,
        interpret, fileNameIRDump);
  }

}


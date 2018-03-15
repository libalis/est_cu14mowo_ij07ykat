package e2c.util;

import e2c.backend.BackendSelector;

/**
 * Encapsulates all configuration options of the E2 compiler.
 */
public final class CompilerOptions extends CommonOptions {

  private final String fileNameDotAST;

  /**
   * Creates a new instance of the E2 compiler options.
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
   * @param fileNameDotAST        the name of the file to which the Dot description should be
   *                              written
   */
  public CompilerOptions(final String fileNameInput, final String fileNameOutput,
      final boolean stopBeforeAssembler, final boolean stopBeforeLinker,
      final boolean keepIntermediateFiles, final BackendSelector backendSelector,
      final boolean optimize, final boolean optimizationDumps, final String optimizationPasses,
      final boolean interpret, final String fileNameIRDump, final String fileNameDotAST) {
    super(fileNameInput, fileNameOutput, stopBeforeAssembler, stopBeforeLinker,
        keepIntermediateFiles, backendSelector, optimize, optimizationDumps, optimizationPasses,
        interpret, fileNameIRDump);
    this.fileNameDotAST = fileNameDotAST;
  }

  /**
   * Returns whether a Dot description should be created.
   *
   * @return  true, if a Dot description should be created
   */
  public final boolean shouldWriteDotFile() {
    return this.fileNameDotAST != null;
  }

  /**
   * Returns the name of the file to which the Dot description should be written (or null if no
   * Dot description should be created).
   *
   * @return  the name of the file to which the Dot description should be written
   */
  public final String getDotFileName() {
    return this.fileNameDotAST;
  }

}

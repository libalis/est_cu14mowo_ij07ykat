package e2c.util;

import e2c.backend.BackendSelector;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import java.io.PrintWriter;

/**
 * Helper class for handling the command line arguments of the compiler and assembler.
 *
 * @param <T> the type of the options that are returned (compiler and assembler provide different
 *            options)
 */
public abstract class ArgsHandler<T extends CommonOptions> {

  /**
   * Argument handler for the compiler.
   */
  public static final ArgsHandler<CompilerOptions> CompilerArgsHandler =
      new ArgsHandler<CompilerOptions>("e2c") {

    private static final String OPTION_PRINT_DOT = "dot";

    @Override
    protected final void setAdditionalOptions() {
      this.commandLineOptions.addOption(
          Option.builder(null).longOpt(OPTION_PRINT_DOT)
              .hasArg().optionalArg(true).argName("file")
              .desc("generate a Dot file for the AST and write it to <file>")
              .build());
    }

    private final String getDotFileName(final CommandLine commandLine) {
      if (!commandLine.hasOption(OPTION_PRINT_DOT)) {
        return null;
      }

      final String inputFileName = getInputFileName(commandLine);
      final String defaultDotFileName = FileUtil.changeFileExtension(inputFileName, ".dot");

      return commandLine.getOptionValue(OPTION_PRINT_DOT, defaultDotFileName);
    }

    @Override
    protected final CompilerOptions createOptions(final CommandLine commandLine) {
      // common options
      final String fileNameInput = getInputFileName(commandLine);
      final String fileNameOutput = getOutputFileName(commandLine);
      final boolean stopBeforeAssembler = getStopBeforeAssembler(commandLine);
      final boolean stopBeforeLinker = getStopBeforeLinker(commandLine);
      final boolean keepIntermediateFiles = getKeepIntermediateFiles(commandLine);
      final BackendSelector backendSelector = getBackendSelector(commandLine);
      final boolean optimize = getOptimize(commandLine);
      final boolean optimizationDumps = getOptimizationDumps(commandLine);
      final String optimizationPasses = getOptimizationPasses(commandLine);
      final boolean interpret = getInterpret(commandLine);
      final String fileNameIRDump = getIRDumpFileName(commandLine);

      // additional options
      final String dotFileName = getDotFileName(commandLine);

      return new CompilerOptions(fileNameInput, fileNameOutput, stopBeforeAssembler,
          stopBeforeLinker, keepIntermediateFiles, backendSelector, optimize, optimizationDumps,
          optimizationPasses, interpret, fileNameIRDump, dotFileName);
    }

  };


  /**
   * Argument handler for the assembler.
   */
  public static final ArgsHandler<AssemblerOptions> AssemblerArgsHandler =
      new ArgsHandler<AssemblerOptions>("e2as") {

    @Override
    protected final void setAdditionalOptions() {
      // the assembler currently does not support any additional command line arguments
    }

    @Override
    protected final AssemblerOptions createOptions(final CommandLine commandLine) {
      // common options
      final String fileNameInput = getInputFileName(commandLine);
      final String fileNameOutput = getOutputFileName(commandLine);
      final boolean stopBeforeAssembler = getStopBeforeAssembler(commandLine);
      final boolean stopBeforeLinker = getStopBeforeLinker(commandLine);
      final boolean keepIntermediateFiles = getKeepIntermediateFiles(commandLine);
      final BackendSelector backendSelector = getBackendSelector(commandLine);
      final boolean optimize = getOptimize(commandLine);
      final boolean optimizationDumps = getOptimizationDumps(commandLine);
      final String optimizationPasses = getOptimizationPasses(commandLine);
      final boolean interpret = getInterpret(commandLine);
      final String fileNameIRDump = getIRDumpFileName(commandLine);

      return new AssemblerOptions(fileNameInput, fileNameOutput, stopBeforeAssembler,
          stopBeforeLinker, keepIntermediateFiles, backendSelector, optimize, optimizationDumps,
          optimizationPasses, interpret, fileNameIRDump);
    }

  };

  private static final String OPTION_OUTPUT_FILE = "o";
  private static final String OPTION_OUTPUT_FILE_LONG = "output";

  private static final String OPTION_STOP_BEFORE_ASSEMBLER = "S";
  private static final String OPTION_STOP_BEFORE_LINKER = "c";

  private static final String OPTION_KEEP_INTERMEDIATE_FILES = "keep";

  private static final String OPTION_BACKEND = "b";
  private static final String OPTION_BACKEND_LONG = "back-end";

  private static final String OPTION_OPTIMIZE = "O";
  private static final String OPTION_OPTIMIZE_LONG = "optimize";

  private static final String OPTION_OPTIMIZATION_PASSES = "passes";

  private static final String OPTION_OPTIMIZATION_DUMPS = "opt-dump";

  private static final String OPTION_INTERPRET = "x";
  private static final String OPTION_INTERPRET_LONG = "interpret";

  private static final String OPTION_DUMP_IR = "dump-ir";

  // -----------------------------------------------------------------------------

  private final String programName;


  /**
   * The allowed command line options.
   */
  protected final Options commandLineOptions;

  private ArgsHandler(final String programName) {
    this.programName = programName;
    this.commandLineOptions = new Options();

    setCommonOptions();
    setAdditionalOptions();
  }

  private final void setCommonOptions() {
    this.commandLineOptions.addOption(
        Option.builder(OPTION_STOP_BEFORE_ASSEMBLER)
            .desc("do not assemble")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(OPTION_STOP_BEFORE_LINKER)
            .desc("do not link")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(null).longOpt(OPTION_KEEP_INTERMEDIATE_FILES)
            .desc("do not delete intermediate files")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(OPTION_OUTPUT_FILE).longOpt(OPTION_OUTPUT_FILE_LONG)
            .hasArg().optionalArg(true).argName("file")
            .desc("write generated code to <file>")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(OPTION_BACKEND).longOpt(OPTION_BACKEND_LONG)
            .hasArg().optionalArg(true).argName(BackendSelector.getOptionsString())
            .desc("back end that should be used for code generation")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(OPTION_OPTIMIZE).longOpt(OPTION_OPTIMIZE_LONG)
            .desc("perform optimizations on the program's IR code")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(null).longOpt(OPTION_OPTIMIZATION_DUMPS)
            .desc("dump some of the optimization results to files")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(null).longOpt(OPTION_OPTIMIZATION_PASSES)
            .hasArg().argName("list of passes") 
            .desc("perform optimization passes in the given order")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(OPTION_INTERPRET).longOpt(OPTION_INTERPRET_LONG)
            .desc("interpret the program's IR code")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(null).longOpt(OPTION_DUMP_IR)
            .hasArg().optionalArg(true).argName("file")
            .desc("dump the program's IR code to <file>")
            .build());
  }

  /**
   * Callback method for adding command line options that are specific for the compiler/assembler.
   */
  protected abstract void setAdditionalOptions();

  /**
   * Callback method that builds the options from a parsed command line.
   *
   * @param commandLine the parsed command line
   * @return            the options that are created from the command line arguments
   */
  protected abstract T createOptions(final CommandLine commandLine);

  /**
   * Returns the input file name as specified as command line option.
   *
   * @param commandLine the parsed command line
   * @return            the input file name
   */
  protected final String getInputFileName(final CommandLine commandLine) {
    // should have been checked in parseArgs
    assert (commandLine.getArgList().size() == 1);

    return commandLine.getArgList().get(0);
  }

  private final String getDefaultOutputFileName(final CommandLine commandLine) {
    final String inputFileName = getInputFileName(commandLine);
    final BackendSelector backendSelector = getBackendSelector(commandLine);

    if (backendSelector == null) {
      return null;
    }

    final String defaultFileExtension;
    {
      if (getStopBeforeAssembler(commandLine)) {
        defaultFileExtension = backendSelector.getFileExtensionAssemblerCode();
      } else if (getStopBeforeLinker(commandLine)) {
        defaultFileExtension = backendSelector.getFileExtensionObjectFile();
      } else {
        defaultFileExtension = backendSelector.getFileExtensionProgram();
      }
    }

    return FileUtil.changeFileExtension(inputFileName, defaultFileExtension);
  }

  /**
   * Returns the output file name as specified as command line option (or null if no output file
   * name was set).
   *
   * @param commandLine the parsed command line
   * @return            the output file name
   */
  protected final String getOutputFileName(final CommandLine commandLine) {
    if (!commandLine.hasOption(OPTION_OUTPUT_FILE)) {
      return getDefaultOutputFileName(commandLine);
    }

    final String providedOutputFileName = commandLine.getOptionValue(OPTION_OUTPUT_FILE);
    if (providedOutputFileName != null) {
      return providedOutputFileName;
    }

    return getDefaultOutputFileName(commandLine);
  }

  /**
   * Returns whether the 'do not assemble' option was set as command line option.
   *
   * @param commandLine the parsed command line
   * @return            true, if the 'do not assemble' option was set
   */
  protected final boolean getStopBeforeAssembler(final CommandLine commandLine) {
    return commandLine.hasOption(OPTION_STOP_BEFORE_ASSEMBLER);
  }

  /**
   * Returns whether the 'do not link' option was set as command line option.
   *
   * @param commandLine the parsed command line
   * @return            true, if the 'do not link' option was set
   */
  protected final boolean getStopBeforeLinker(final CommandLine commandLine) {
    return commandLine.hasOption(OPTION_STOP_BEFORE_LINKER);
  }

  /**
   * Returns whether the 'keep intermediate files' option was set as command line option.
   *
   * @param commandLine the parsed command line
   * @return            true, if the 'keep intermediate files' option was set
   */
  protected final boolean getKeepIntermediateFiles(final CommandLine commandLine) {
    return commandLine.hasOption(OPTION_KEEP_INTERMEDIATE_FILES);
  }

  /**
   * Returns the backend selector as specified as command line option (or the default backend
   * selector if no selector was specified).
   *
   * @param commandLine the parsed command line
   * @return            the backend selector
   */
  protected final BackendSelector getBackendSelector(final CommandLine commandLine) {
    // if the backend option was not set explicitly, we use the default backend (if available)
    if (!commandLine.hasOption(OPTION_BACKEND)) {
      if (BackendSelector.hasDefault()) {
        return BackendSelector.getDefault();
      } else {
        return null;
      }
    }

    final String optionString = commandLine.getOptionValue(OPTION_BACKEND);
    final BackendSelector backendSelector = BackendSelector.fromOptionString(optionString);

    if (backendSelector == null) {
      System.err.format("[!] unknown backend '%s'\n", optionString);
      printUsageOnStderr();

      System.exit(1);
    }

    return backendSelector;
  }

  /**
   * Returns whether the 'optimize' option was set as command line option.
   *
   * @param commandLine the parsed command line
   * @return            true, if the 'optimize' option was set
   */
  protected final boolean getOptimize(final CommandLine commandLine) {
    return commandLine.hasOption(OPTION_OPTIMIZE);
  }

  /**
   * Returns the comma separated list of optimization passes that were specified via the 'passes'
   * command line option.
   *
   * @param commandLine the parsed command line
   * @return            comma separated list of optimization passes (or null if 'passes' option was
   *                    not set)
   */
  protected final String getOptimizationPasses(final CommandLine commandLine) {
    if (!commandLine.hasOption(OPTION_OPTIMIZATION_PASSES)) {
      return null;
    }

    return commandLine.getOptionValue(OPTION_OPTIMIZATION_PASSES);
  }

  /**
   * Returns whether the 'opt-dump' option was set as command line option.
   *
   * @param commandLine the parsed command line
   * @return            true, if the 'opt-dump' option was set
   */
  protected final boolean getOptimizationDumps(final CommandLine commandLine) {
    return commandLine.hasOption(OPTION_OPTIMIZATION_DUMPS);
  }

  /**
   * Returns whether the 'interpret' option was set as command line option.
   *
   * @param commandLine the parsed command line
   * @return            true, if the 'interpret' option was set
   */
  protected final boolean getInterpret(final CommandLine commandLine) {
    return commandLine.hasOption(OPTION_INTERPRET);
  }

  /**
   * Returns the file name for the IR dump as specified as command line option (or null if option
   * was not set).
   *
   * @param commandLine the parsed command line
   * @return            the file name for the IR dump
   */
  protected final String getIRDumpFileName(final CommandLine commandLine) {
    if (!commandLine.hasOption(OPTION_DUMP_IR)) {
      return null;
    }

    final String inputFileName = getInputFileName(commandLine);
    final String defaultIRDumpFileName =
        FileUtil.changeFileExtension(inputFileName, ".ir");

    return commandLine.getOptionValue(OPTION_DUMP_IR, defaultIRDumpFileName);
  }

  /**
   * Parses the command line options and returns an instance of
   * {@link CompilerOptions}/{@link AssemblerOptions} (or null if command line options are invalid).
   *
   * @param args  the command line options
   * @return      the compiler/assembler options
   */
  public final T parseArgs(final String[] args) {
    final CommandLineParser commandLineParser = new DefaultParser();

    try {
      final CommandLine commandLine = commandLineParser.parse(this.commandLineOptions, args);

      final String[] positionalArguments = commandLine.getArgs();
      if (positionalArguments.length == 0) {
        System.err.println("[!] missing argument <input file>");
        return null;
      }

      return createOptions(commandLine);
    } catch (final ParseException exception) {
      System.err.format("[!] %s\n", exception.getMessage());
      return null;
    }
  }

  /**
   * Prints the command line usage information.
   *
   * @param printWriter the writer to which the usage information should be printed
   */
  public final void printUsage(final PrintWriter printWriter) {
    final HelpFormatter formatter = new HelpFormatter();
    formatter.setOptionComparator(null); // ensures ordering as declared
    formatter.printHelp(printWriter, 100, this.programName + " <input file>", null,
        this.commandLineOptions, 2, HelpFormatter.DEFAULT_DESC_PAD, null, true);

    printWriter.flush();
  }

  /**
   * Prints the command line usage information to STDOUT.
   */
  public final void printUsageOnStdout() {
    printUsage(new PrintWriter(System.out));
  }

  /**
   * Prints the command line usage information to STDERR.
   */
  public final void printUsageOnStderr() {
    printUsage(new PrintWriter(System.err));
  }

}

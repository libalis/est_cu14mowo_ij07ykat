package e2c.util.args;

import e2c.backend.BackendSelector;
import e2c.util.io.FileUtil;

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

    private static final String OPTION_CHECK_ONLY = "C";
    private static final String OPTION_CHECK_ONLY_LONG = "check-only";

    private static final String OPTION_PRINT_STATISTICS = "stats";

    private static final String OPTION_PRINT_DOT = "dot";

    private static final String OPTION_RUNTIME = "runtime";

    @Override
    protected final void setAdditionalOptions() {
      this.commandLineOptions.addOption(
          Option.builder(OPTION_CHECK_ONLY).longOpt(OPTION_CHECK_ONLY_LONG)
              .desc("only check if the input program is valid (but do not translate it)")
              .build());

      this.commandLineOptions.addOption(
          Option.builder(null).longOpt(OPTION_PRINT_STATISTICS)
              .hasArg().optionalArg(true).argName("file")
              .desc("collect statistics about the AST and write it to <file>")
              .build());

      this.commandLineOptions.addOption(
          Option.builder(null).longOpt(OPTION_PRINT_DOT)
              .hasArg().optionalArg(true).argName("file")
              .desc("generate a Dot file for the AST and write it to <file>")
              .build());

      this.commandLineOptions.addOption(
          Option.builder(null).longOpt(OPTION_RUNTIME)
              .desc("allow redefinition of standard library functions")
              .build());
    }

    @Override
    protected final CompilerOptions createOptions(final CommandLine commandLine) {
      final CompilerOptions compilerOptions = new CompilerOptions();

      // common options
      handleCommonOptions(compilerOptions, commandLine);

      // additional options
      compilerOptions.checkOnly = commandLine.hasOption(OPTION_CHECK_ONLY);
      compilerOptions.fileNameStatistics =
          getFileName(commandLine, OPTION_PRINT_STATISTICS, ".stats");
      compilerOptions.fileNameDot = getFileName(commandLine, OPTION_PRINT_DOT, ".dot");
      compilerOptions.runtime = commandLine.hasOption(OPTION_RUNTIME);

      return compilerOptions;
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
      final AssemblerOptions assemblerOptions = new AssemblerOptions();

      // common options
      handleCommonOptions(assemblerOptions, commandLine);

      // the assembler currently does not support any additional command line arguments

      return assemblerOptions;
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

  private static final String OPTION_INTERPRET_STRICT_LONG = "interpret-strict";

  private static final String OPTION_DUMP_IR = "dump-ir";


  // -----------------------------------------------------------------------------------------------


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
            .hasArg().optionalArg(true).argName("back end")
            .desc(
                "back end that should be used for code generation; "
                + "currently supported back ends: " + BackendSelector.getOptionsString(", "))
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
        Option.builder().longOpt(OPTION_INTERPRET_STRICT_LONG)
            .desc("interpret the program's IR code and abort upon undefined behavior")
            .build());

    this.commandLineOptions.addOption(
        Option.builder(null).longOpt(OPTION_DUMP_IR)
            .hasArg().optionalArg(true).argName("file")
            .desc("dump the program's IR code to <file>")
            .build());
  }

  /**
   * Receives an instance of {@link CommonOptions} (i.e., either {@link CompilerOptions} or {@link
   * AssemblerOptions}) and sets the common compiler/assembler options according to the command line
   * options.
   *
   * @param commonOptions the {@link CommonOptions} instance that should be constructed
   * @param commandLine   the parsed command line
   */
  protected final void handleCommonOptions(final CommonOptions commonOptions,
      final CommandLine commandLine) {
    commonOptions.fileNameInput = getInputFileName(commandLine);
    commonOptions.fileNameOutput = getOutputFileName(commandLine);
    commonOptions.stopBeforeAssembler = commandLine.hasOption(OPTION_STOP_BEFORE_ASSEMBLER);
    commonOptions.stopBeforeLinker = commandLine.hasOption(OPTION_STOP_BEFORE_LINKER);
    commonOptions.keepIntermediateFiles = commandLine.hasOption(OPTION_KEEP_INTERMEDIATE_FILES);
    commonOptions.backendSelector = getBackendSelector(commandLine);
    commonOptions.optimize = commandLine.hasOption(OPTION_OPTIMIZE);
    commonOptions.optimizationDumps = commandLine.hasOption(OPTION_OPTIMIZATION_DUMPS);
    commonOptions.optimizationPasses = commandLine.getOptionValue(OPTION_OPTIMIZATION_PASSES, null);
    commonOptions.interpret = commandLine.hasOption(OPTION_INTERPRET);
    commonOptions.interpretStrict = commandLine.hasOption(OPTION_INTERPRET_STRICT_LONG);
    commonOptions.fileNameIRDump = getFileName(commandLine, OPTION_DUMP_IR, ".ir");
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
   * Returns the file name for a given option (i.e., either the file name explicitly specified by
   * the user or a default file name that is derived from the input file name) or null if the option
   * has not been set.
   *
   * @param commandLine          the parsed command line
   * @param option               the option's name
   * @param defaultFileExtension file extension that is used to derive the default file name from
   *                             the input file name if no file name is explicitly specified
   * @return                     the file name for the given option (or null if the option has not
   *                             been set)
   */
  protected final String getFileName(final CommandLine commandLine, final String option,
      final String defaultFileExtension) {
    if (!commandLine.hasOption(option)) {
      return null;
    }

    final String inputFileName = getInputFileName(commandLine);
    final String defaultFileName =
        FileUtil.changeFileExtension(inputFileName, defaultFileExtension);

    return commandLine.getOptionValue(option, defaultFileName);
  }

  /**
   * Returns the input file name as specified as command line option.
   *
   * @param commandLine the parsed command line
   * @return            the input file name
   */
  private final String getInputFileName(final CommandLine commandLine) {
    // should have been checked in parseArgs
    assert (commandLine.getArgList().size() == 1);

    return commandLine.getArgList().get(0);
  }

  /**
   * Returns the default output file name for the compilation result.
   *
   * @param commandLine the parsed command line
   * @return            the default output file name for the compilation result
   */
  private final String getDefaultOutputFileName(final CommandLine commandLine) {
    final String inputFileName = getInputFileName(commandLine);
    final BackendSelector backendSelector = getBackendSelector(commandLine);

    if (backendSelector == null) {
      return null;
    }

    final String defaultFileExtension;
    {
      if (commandLine.hasOption(OPTION_STOP_BEFORE_ASSEMBLER)) {
        defaultFileExtension = backendSelector.getFileExtensionAssemblerCode();
      } else if (commandLine.hasOption(OPTION_STOP_BEFORE_LINKER)) {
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
  private final String getOutputFileName(final CommandLine commandLine) {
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
   * Returns the backend selector as specified as command line option (or the default backend
   * selector if no selector was specified).
   *
   * @param commandLine the parsed command line
   * @return            the backend selector
   */
  private final BackendSelector getBackendSelector(final CommandLine commandLine) {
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

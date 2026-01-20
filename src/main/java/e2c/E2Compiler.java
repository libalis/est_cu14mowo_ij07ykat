package e2c;

import e2c.backend.Backend;
import e2c.backend.BackendSelector;
import e2c.errors.CompilationFailedException;
import e2c.errors.InternalCompilerException;
import e2c.frontend.ast.ASTNode;
import e2c.frontend.ast.Program;
import e2c.frontend.ast.visitors.*;
import e2c.frontend.parser.E2Parser;
import e2c.frontend.semantics.values.IntValue;
import e2c.info.SourceInfo;
import e2c.middleend.interpreter.Interpreter;
import e2c.middleend.interpreter.InterpreterAbortedException;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.visitors.DumpIR;
import e2c.middleend.ir.visitors.IRSanitizer;
import e2c.middleend.optimizer.OptimizationPass;
import e2c.middleend.optimizer.Optimizer;
import e2c.middleend.optimizer.analysis.*;
import e2c.middleend.optimizer.dump.*;
import e2c.middleend.optimizer.transformation.*;
import e2c.util.args.ArgsHandler;
import e2c.util.args.CommonOptions;
import e2c.util.args.CompilerOptions;
import e2c.util.io.FileUtil;
import e2c.util.io.SafeWriter;

import java.io.File;

/**
 * Main class for the E2 compiler.
 */
public final class E2Compiler {

  public static final int EXIT_CODE_UNDEFINED_BEHAVIOR = 133;

  /**
   * Entry point of the E2 compiler.
   *
   * @param args command line arguments as provided by the user
   */
  public static final void main(final String[] args) {
    try {
      final CompilerOptions compilerOptions = ArgsHandler.CompilerArgsHandler.parseArgs(args);

      if (compilerOptions == null) {
        ArgsHandler.CompilerArgsHandler.printUsageOnStderr();
        System.exit(1);
      }

      final E2Compiler compiler = new E2Compiler(compilerOptions);
      compiler.run();
    } catch (final CompilationFailedException exception) {
      System.err.println(exception.getMessage());
      System.exit(exception.exitCode());
    } catch (final InternalCompilerException exception) {
      System.err.println("[!] an error occurred: " + exception.getMessage());
      exception.printStackTrace();
      System.exit(1);
    }
  }

  // ===============================================================

  private final CompilerOptions compilerOptions;

  /**
   * Creates a new instance of the E2 compiler from the given options.
   *
   * @param compilerOptions the options that configure the compiler instance
   */
  public E2Compiler(final CompilerOptions compilerOptions) {
    this.compilerOptions = compilerOptions;
  }

  /**
   * Runs the whole compilation process (as configured by the constructor arguments). May throw an
   * exception if an analysis pass (e.g., name analysis) fails.
   */
  public final void run() {
    final String inputFileName = this.compilerOptions.fileNameInput;

    if (!FileUtil.fileExists(inputFileName)) {
      throw new InternalCompilerException(
          String.format("input file '%s' does not exist", inputFileName));
    }

    if (!FileUtil.canReadFile(inputFileName)) {
      throw new InternalCompilerException(
          String.format("cannot read input file '%s'", inputFileName));
    }

    final File inputFile = new File(inputFileName);
    final SourceInfo sourceInfo = new SourceInfo(inputFile.getAbsolutePath());

    final Program program = E2Parser.constructParser(inputFile, sourceInfo).parseProgram();

    if (this.compilerOptions.fileNameStatistics != null) {
      writeStatistics(program);
    }

    // TODO write dot file
    if (this.compilerOptions.fileNameDot != null) {
      writeDot(program, false, false);
    }

    // TODO perform name analysis, constant folding, and type analysis
    performNameAnalysis(program, this.compilerOptions.runtime);

    performConstantFolding(program);

    if (this.compilerOptions.fileNameDot != null) {
      writeDot(program, true, false);
    }

    performTypeAnalysis(program);

    if (this.compilerOptions.fileNameDot != null) {
      writeDot(program, false, true);
    }

    if (this.compilerOptions.checkOnly) {
      return;
    }

    // TODO translate program to IR code
    final IRProgram irProgram = translateToIRProgram(program);

    final IRSanitizer irSanitizer = new IRSanitizer();
    if (!this.compilerOptions.runtime) {
      irSanitizer.sanitize(irProgram);
    }

    if (this.compilerOptions.optimize) {
      performOptimizations(irProgram, this.compilerOptions.optimizationDumps,
          this.compilerOptions.fileNameIRDump != null);
    }

    if (this.compilerOptions.optimizationPasses != null) {
      applyOptimizationPasses(irProgram, this.compilerOptions.optimizationPasses,
          this.compilerOptions.fileNameIRDump != null);
    }

    if (this.compilerOptions.fileNameIRDump != null) {
      dumpIR(irProgram);
    }

    if (this.compilerOptions.interpret || this.compilerOptions.interpretStrict) {
      interpret(irProgram, this.compilerOptions.interpretStrict);
      return; // we do not want to generate code after interpretation
    }

    if (this.compilerOptions.shouldGenerateCode()) {
      generateCode(irProgram);
    }
  }

  /**
   * Performs the constant folding pass on the given AST and returns the root node of the
   * resulting AST.
   *
   * @param node  the root of the AST that the constant folding pass should be performed on
   * @return      the root of the AST after constant folding
   */
  public static final ASTNode performConstantFolding(final ASTNode node) {
    // TODO implement constant folding
    final ConstantFolding constantFolding = new ConstantFolding();
    return constantFolding.analyze(node);
  }

  /**
   * Performs the name analysis for the given program. Throws an exception if the analysis fails.
   *
   * @param program the program that the name analysis should be performed on
   */
  public static final void performNameAnalysis(final Program program, boolean runtime) {
    // TODO implement name analysis
    final NameAnalysis nameAnalysis = new NameAnalysis(runtime);
    nameAnalysis.analyze(program);
  }

  public static final void performNameAnalysis(final Program program) {
    performNameAnalysis(program, false);
  }

  /**
   * Performs the type analysis for the given program. Throws an exception if the analysis fails.
   *
   * @param program the program that the type analysis should be performed on
   */
  public static final void performTypeAnalysis(final Program program) {
    // TODO implement type analysis
    final TypeAnalysis typeAnalysis = new TypeAnalysis();
    typeAnalysis.analyze(program);
  }

  /**
   * Applies optimization passes to the given IR program.
   *
   * @param program           the IR program that should be optimized
   * @param optimizationDumps true, if some of the optimization results should be dumped to files
   * @param dumpAfterEachPass true, if the program's IR code should be dumped to file after each
   *                          optimization pass
   */
  public static final void performOptimizations(final IRProgram program,
      final boolean optimizationDumps, final boolean dumpAfterEachPass) {
    final Optimizer optimizer = new Optimizer(dumpAfterEachPass);

    // TODO add optimization passes

    if (optimizationDumps) {
      optimizer.addOptimizationPass(new DumpControlFlowGraph(true));
    }

    if (optimizationDumps) {
      optimizer.addOptimizationPass(new DumpDominatorTree());
    }

    optimizer.optimize(program);
  }

  /**
   * Applies a list of specific optimization passes to the given IR program.
   *
   * @param program             the IR program that should be optimized
   * @param optimizationPasses  comma separated list of optimization passes that should be applied
   * @param dumpAfterEachPass   true, if the program's IR code should be dumped to file after each
   *                            optimization pass
   */
  public static final void applyOptimizationPasses(final IRProgram program,
      final String optimizationPasses, final boolean dumpAfterEachPass) {
    final Optimizer optimizer = new Optimizer(dumpAfterEachPass);

    final String[] passNames = optimizationPasses.split(",");
    for (final String passName : passNames) {
      // throws an UnknownOptimizationPassException if pass with the given name does not exist
      final OptimizationPass optimizationPass = Optimizer.createOptimizationPass(passName);
      optimizer.addOptimizationPass(optimizationPass);
    }

    optimizer.optimize(program);
  }

  /**
   * Translates the given program (AST) to IR code.
   *
   * @param program the program that should be translated to IR code
   * @return        the generated IR code
   */
  public static final IRProgram translateToIRProgram(final Program program) {
    // TODO implement translation to IR
    IRGenerator irGenerator = new IRGenerator();
    return irGenerator.analyze(program);
  }

  /**
   * Interprets the given IR program.
   *
   * @param program the IR program that should be interpreted
   * @param strict  specifies whether the interpreter should be run in 'strict' mode (i.e., whether
   *                it should terminate as soon as it encounters any undefined behavior)
   */
  public static final void interpret(final IRProgram program, final boolean strict) {
    final Interpreter interpreter;
    {
      if (strict) {
        interpreter = new Interpreter(Interpreter.UndefinedHandler.ERROR);
      } else {
        interpreter = new Interpreter(Interpreter.UndefinedHandler.WARN);
      }
    }
    try {
      final IntValue exitCode = interpreter.interpret(program);
      System.out.flush();
      System.exit(exitCode.toInt());
    } catch (final InterpreterAbortedException aborted) {
      System.out.flush();
      System.err.println("[!] " + aborted.getMessage());
      System.exit(EXIT_CODE_UNDEFINED_BEHAVIOR);
    }
  }

  private final void generateCode(final IRProgram program) {
    generateCode(program, this.compilerOptions);
  }

  /**
   * Generates target code for the given IR program and executes the assembler and linker (if not
   * specified otherwise).
   *
   * @param program the IR program for which target code should be generated
   * @param options the options that control the code generation step
   */
  public static final void generateCode(final IRProgram program, final CommonOptions options) {
    final String outputFileName = options.fileNameOutput;
    final BackendSelector backendSelector = options.backendSelector;

    assert (outputFileName != null);
    assert (backendSelector != null);

    final Backend backend = backendSelector.createBackend();

    final boolean stopBeforeAssembler = options.stopBeforeAssembler;
    final String assemblerCodeFileName =
        (stopBeforeAssembler)
            ? outputFileName
            : outputFileName + backendSelector.getFileExtensionAssemblerCode();

    backend.generateCode(program, assemblerCodeFileName);

    if (stopBeforeAssembler) {
      return;
    }

    final boolean stopBeforeLinker = options.stopBeforeLinker;
    final String objectFileName =
        (stopBeforeLinker)
            ? outputFileName
            : outputFileName + backendSelector.getFileExtensionObjectFile();

    backend.runAssembler(assemblerCodeFileName, objectFileName);

    if (!options.keepIntermediateFiles && !assemblerCodeFileName.equals(objectFileName)) {
      if (FileUtil.fileExists(assemblerCodeFileName)) {
        FileUtil.deleteFile(assemblerCodeFileName);
      } else {
        // Better solution is an error message in backend.runAssembler if assembler fails
        throw new InternalCompilerException("[!] no code file was generated");
      }
    }

    if (options.stopBeforeLinker) {
      return;
    }

    backend.runLinker(objectFileName, outputFileName);

    if (!options.keepIntermediateFiles && !objectFileName.equals(outputFileName)) {
      if (FileUtil.fileExists(objectFileName)) {
        FileUtil.deleteFile(objectFileName);
      } else {
        // Better solution is an error message in backend.runLinker if linker fails
        throw new InternalCompilerException("[!] assembler did not create an object file");
      }
    }
  }

  /**
   * Collects and prints some statistics about an AST and writes it to a file.
   *
   * @param program the program for that statistics should be printed.
   */
  private final void writeStatistics(final Program program) {
    final String statisticsFileName = this.compilerOptions.fileNameStatistics;
    final SafeWriter writer = SafeWriter.openFile(statisticsFileName);

    final StatisticsVisitor statisticsVisitor = new StatisticsVisitor(writer);
    statisticsVisitor.analyze(program);

    writer.close();
  }

  private final void writeDot(final Program program, final boolean folded, final boolean typing) {
    final String fileNameDot;
    if(!folded && !typing) {
      fileNameDot = this.compilerOptions.fileNameDot;
    } else if(folded && !typing) {
      fileNameDot = FileUtil.changeFileExtension(this.compilerOptions.fileNameDot, ".folded.dot");
    } else if(!folded) {
      fileNameDot = FileUtil.changeFileExtension(this.compilerOptions.fileNameDot, ".typing.dot");
    } else {
      throw new InternalCompilerException("[!] no dot file was generated");
    }
    final SafeWriter writer = SafeWriter.openFile(fileNameDot);
    final DotGenerator dotGenerator = new DotGenerator(writer);
    dotGenerator.analyze(program);
    writer.close();
  }

  private final void dumpIR(final IRProgram program) {
    final String dumpIRFileName = this.compilerOptions.fileNameIRDump;
    final DumpIR dumpIR = new DumpIR();

    final SafeWriter writer = SafeWriter.openFile(dumpIRFileName);
    dumpIR.dump(program, writer);

    writer.close();
  }

}

package e2c;

import e2c.errors.CompilationFailedException;
import e2c.errors.InternalCompilerException;
import e2c.frontend.parser.IRParser;
import e2c.frontend.semantics.values.IntValue;
import e2c.info.SourceInfo;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.visitors.DumpIR;
import e2c.middleend.ir.visitors.IRSanitizer;
import e2c.util.ArgsHandler;
import e2c.util.AssemblerOptions;
import e2c.util.FileUtil;

import java.io.BufferedWriter;
import java.io.File;

/**
 * Main class for the E2 assembler that translates IR code to the target language.
 */
public final class E2Assembler {

  /**
   * Entry point of the E2 assembler that translates IR code to the target language.
   *
   * @param args command line arguments as provided by the user
   */
  public static final void main(final String[] args) {
    try {
      final AssemblerOptions assemblerOptions = ArgsHandler.AssemblerArgsHandler.parseArgs(args);

      if (assemblerOptions == null) {
        ArgsHandler.AssemblerArgsHandler.printUsageOnStderr();
        System.exit(1);
      }

      final E2Assembler assembler = new E2Assembler(assemblerOptions);
      assembler.run();
    } catch (final CompilationFailedException exception) {
      System.err.println(exception.getMessage());
      System.exit(exception.exitCode());
    } catch (final InternalCompilerException exception) {
      System.err.println("[!] an error occurred: " + exception.getMessage());
      System.exit(1);
    }
  }


  // ===============================================================


  private final AssemblerOptions assemblerOptions;


  /**
   * Creates a new instance of the E2 assembler from the given options.
   *
   * @param assemblerOptions the options that configure the assembler instance
   */
  public E2Assembler(final AssemblerOptions assemblerOptions) {
    this.assemblerOptions = assemblerOptions;
  }

  /**
   * Runs the whole compilation process (as configured by the constructor arguments). May throw an
   * exception if an analysis pass (e.g., name analysis) fails.
   */
  public final void run() {
    final String inputFileName = this.assemblerOptions.fileNameInput;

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

    final IRProgram irProgram = IRParser.constructParser(inputFile, sourceInfo).parseProgram();

    // sanitize program
    {
      final IRSanitizer sanitizer = new IRSanitizer();
      sanitizer.sanitize(irProgram);
    }

    if (this.assemblerOptions.optimizationPasses != null) {
      E2Compiler.applyOptimizationPasses(irProgram,
          this.assemblerOptions.optimizationPasses,
          this.assemblerOptions.fileNameIRDump != null);
    }

    if (this.assemblerOptions.optimize) {
      E2Compiler.performOptimizations(irProgram,
          this.assemblerOptions.optimizationDumps,
          this.assemblerOptions.fileNameIRDump != null);
    }

    if (this.assemblerOptions.fileNameIRDump != null) {
      dumpIR(irProgram);
    }

    if (this.assemblerOptions.interpret || this.assemblerOptions.interpretStrict) {
      final IntValue exitCode =
          E2Compiler.interpret(irProgram, this.assemblerOptions.interpretStrict);
      System.exit(exitCode.toInt());
      return; // we do not want to generate code after interpretation
    }

    if (this.assemblerOptions.shouldGenerateCode()) {
      E2Compiler.generateCode(irProgram, this.assemblerOptions);
    }
  }

  private final void dumpIR(final IRProgram program) {
    final String dumpIRFileName = this.assemblerOptions.fileNameIRDump;
    final DumpIR dumpIR = new DumpIR();

    final BufferedWriter writer = FileUtil.openFileForWriting(dumpIRFileName);
    dumpIR.dump(program, writer);

    FileUtil.closeWriter(writer);
  }

}

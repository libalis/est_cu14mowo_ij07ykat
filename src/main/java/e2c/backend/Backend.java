package e2c.backend;

import e2c.middleend.ir.IRProgram;

import java.io.File;

/**
 * Represents a backend that is used for the code generation step (i.e., the translation into the
 * target language).
 */
public abstract class Backend {

  /**
   * Generates code for the given IR program and writes it to the file with the given name.
   *
   * @param program   the IR program to generate code for
   * @param fileName  the name of the file to which the generated code should be written
   */
  public final void generateCode(final IRProgram program, final String fileName) {
    generateCode(program, new File(fileName));
  }

  /**
   * Generates code for the given IR program and writes it to the given file.
   *
   * @param program the IR program to generate code for
   * @param file    the file to which the generated code should be written
   */
  public abstract void generateCode(final IRProgram program, final File file);

  /**
   * Runs the assembler on the given file.
   *
   * @param inputFileName   the name of the file that should be assembled
   * @param outputFileName  the name of the file to which the result should be written
   */
  public final void runAssembler(final String inputFileName, final String outputFileName) {
    runAssembler(new File(inputFileName), new File(outputFileName));
  }

  /**
   * Runs the assembler on the given file.
   *
   * @param inputFile   the file that should be assembled
   * @param outputFile  the file to which the result should be written
   */
  public abstract void runAssembler(final File inputFile, final File outputFile);

  /**
   * Runs the linker on the given file (and the runtime library, if necessary).
   *
   * @param inputFileName   the name of the file that should be linked
   * @param outputFileName  the name of the file to which the result should be written
   */
  public final void runLinker(final String inputFileName, final String outputFileName) {
    runLinker(new File(inputFileName), new File(outputFileName));
  }

  /**
   * Runs the linker on the given file (and the runtime library, if necessary).
   *
   * @param inputFile   the file that should be linked
   * @param outputFile  the file to which the result should be written
   */
  public abstract void runLinker(final File inputFile, final File outputFile);

}

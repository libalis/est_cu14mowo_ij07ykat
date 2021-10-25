package e2c.frontend.parser;

import e2c.antlr.E2IRLexer;
import e2c.antlr.E2IRParser;
import e2c.errors.CompilationError;
import e2c.errors.InternalCompilerException;
import e2c.errors.frontend.parser.ErrorListener;
import e2c.errors.frontend.parser.ParsingFailedException;
import e2c.frontend.parser.builder.IRBuilder;
import e2c.info.SourceInfo;
import e2c.middleend.ir.IRProgram;

import org.antlr.v4.runtime.ANTLRInputStream;
import org.antlr.v4.runtime.CommonTokenStream;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

/**
 * The driver for the IR code parser. Create a new instance with one of the 'constructParser'
 * methods and then call {@link #parseProgram()} on it.
 */
public final class IRParser {

  private final SourceInfo sourceInfo;

  private final E2IRLexer lexer;
  private final E2IRParser parser;

  private final ErrorListener errorListener;

  private IRParser(final SourceInfo sourceInfo, final ErrorListener errorListener,
      final E2IRLexer lexer, final E2IRParser parser) {
    this.sourceInfo = sourceInfo;
    this.errorListener = errorListener;
    this.lexer = lexer;
    this.parser = parser;
  }

  private static final IRParser constructParser(final ANTLRInputStream inputStream,
      final SourceInfo sourceInfo) {
    final ErrorListener errorListener = new ErrorListener(false);

    final E2IRLexer lexer = new E2IRLexer(inputStream);
    {
      lexer.removeErrorListeners();
      lexer.addErrorListener(errorListener);
    }

    final CommonTokenStream tokenStream = new CommonTokenStream(lexer);

    final E2IRParser parser = new E2IRParser(tokenStream);
    {
      parser.removeErrorListeners();
      parser.addErrorListener(errorListener);
    }

    return new IRParser(sourceInfo, errorListener, lexer, parser);
  }

  /**
   * Creates a new parser instance.
   *
   * @param inputFile   the input file
   * @param sourceInfo  information about the input file
   * @return            a parser instance that parses the input file
   */
  public static final IRParser constructParser(final File inputFile, final SourceInfo sourceInfo) {
    try {
      final ANTLRInputStream inputStream = new ANTLRInputStream(new FileInputStream(inputFile));
      return constructParser(inputStream, sourceInfo);
    } catch (final IOException exception) {
      throw new InternalCompilerException("unable to read input file: " + exception.getMessage());
    }
  }

  /**
   * Creates a new parser instance.
   *
   * @param input       the input string that should be parsed
   * @param sourceInfo  information about the input string
   * @return            a parser instance that parses the input string
   */
  public static final IRParser constructParser(final String input, final SourceInfo sourceInfo) {
    final ANTLRInputStream inputStream = new ANTLRInputStream(input);
    return constructParser(inputStream, sourceInfo);
  }

  /**
   * Parses the input file or input string.
   *
   * @return                         the IR representation for the input file/string
   * @throws ParsingFailedException  if the parser detects syntax errors
   */
  public final IRProgram parseProgram() throws ParsingFailedException {
    final E2IRParser.ProgramContext programContext = this.parser.program();

    if (!this.errorListener.successful()) {
      final List<CompilationError> compilationErrors = this.errorListener.getCompilationErrors();
      throw new ParsingFailedException(compilationErrors);
    }

    final IRBuilder irBuilder = new IRBuilder(this.sourceInfo);
    return irBuilder.buildIR(programContext);
  }

}

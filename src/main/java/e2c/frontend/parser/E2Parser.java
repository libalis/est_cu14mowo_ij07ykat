package e2c.frontend.parser;

import e2c.errors.CompilationError;
import e2c.errors.InternalCompilerException;
import e2c.errors.frontend.parser.ErrorListener;
import e2c.errors.frontend.parser.ParsingFailedException;
import e2c.frontend.ast.Program;
import e2c.info.SourceInfo;

import org.antlr.v4.runtime.ANTLRInputStream;
import org.antlr.v4.runtime.CommonTokenStream;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

/**
 * The driver for the E2 parser. Create a new instance with one of the 'constructParser' methods
 * and then call {@link #parseProgram()} on it.
 */
public final class E2Parser {

  private final SourceInfo sourceInfo;

  private final e2c.antlr.E2Lexer lexer;
  private final e2c.antlr.E2Parser parser;

  private final ErrorListener errorListener;

  private E2Parser(final SourceInfo sourceInfo, final ErrorListener errorListener,
      final e2c.antlr.E2Lexer lexer, final e2c.antlr.E2Parser parser) {
    this.sourceInfo = sourceInfo;
    this.errorListener = errorListener;
    this.lexer = lexer;
    this.parser = parser;
  }

  private static final E2Parser constructParser(final ANTLRInputStream inputStream,
      final SourceInfo sourceInfo) {
    final ErrorListener errorListener = new ErrorListener();

    final e2c.antlr.E2Lexer lexer = new e2c.antlr.E2Lexer(inputStream);
    {
      lexer.removeErrorListeners();
      lexer.addErrorListener(errorListener);
    }

    final CommonTokenStream tokenStream = new CommonTokenStream(lexer);

    final e2c.antlr.E2Parser parser = new e2c.antlr.E2Parser(tokenStream, sourceInfo);
    {
      parser.removeErrorListeners();
      parser.addErrorListener(errorListener);
    }

    return new E2Parser(sourceInfo, errorListener, lexer, parser);
  }

  /**
   * Creates a new parser instance.
   *
   * @param inputFile   the input file
   * @param sourceInfo  information about the input file
   * @return            a parser instance that parses the input file
   */
  public static final E2Parser constructParser(final File inputFile, final SourceInfo sourceInfo) {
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
  public static final E2Parser constructParser(final String input, final SourceInfo sourceInfo) {
    final ANTLRInputStream inputStream = new ANTLRInputStream(input);
    return constructParser(inputStream, sourceInfo);
  }

  /**
   * Parses the input file or input string.
   *
   * @return                         the AST for the input file/string
   * @throws ParsingFailedException  if the parser detects syntax errors
   */
  public final Program parseProgram() throws ParsingFailedException {
    Program program = null;

    try {
      final e2c.antlr.E2Parser.ProgramContext programContext = this.parser.program();
      program = programContext.ast;
    } catch (final Exception exception) {
      if (this.errorListener.successful()) {
        throw exception;
      }
    }

    if (!this.errorListener.successful()) {
      final List<CompilationError> compilationErrors = this.errorListener.getCompilationErrors();
      throw new ParsingFailedException(compilationErrors);
    }

    assert (program != null);
    return program;
  }

}

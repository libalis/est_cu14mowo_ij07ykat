package e2c.tests.util;

import e2c.antlr.E2Lexer;
import e2c.antlr.E2Parser;
import e2c.errors.CompilationError;
import e2c.errors.frontend.parser.ErrorListener;
import e2c.errors.frontend.parser.ParsingFailedException;
import e2c.frontend.ast.ASTNode;
import e2c.info.SourcePosition;

import org.antlr.v4.runtime.ANTLRInputStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Helper class that allows parsing the test case code with an arbitrary parser rule (e.g.,
 * arithmeticExpression).
 */
public final class TestParser {

  private final ErrorListener errorListener;
  private final E2Parser actualParser;

  private TestParser(final E2Parser actualParser, final ErrorListener errorListener) {
    this.actualParser = actualParser;
    this.errorListener = errorListener;
  }

  /**
   * Creates a new instance for the given input file.
   *
   * @param inputFile     the input file for which the parser should be created
   * @return              a new parser instance
   * @throws IOException  if some IO operation fails
   */
  public static final TestParser constructParser(final File inputFile) throws IOException {
    final ErrorListener errorListener = new ErrorListener(true);

    final ANTLRInputStream inputStream = new ANTLRInputStream(new FileInputStream(inputFile));

    final E2Lexer lexer = new E2Lexer(inputStream);
    {
      lexer.removeErrorListeners();
      lexer.addErrorListener(errorListener);
    }

    final CommonTokenStream tokenStream = new CommonTokenStream(lexer);

    final E2Parser parser = new E2Parser(tokenStream);
    {
      parser.removeErrorListeners();
      parser.addErrorListener(errorListener);
    }

    return new TestParser(parser, errorListener);
  }

  /**
   * Parses the input file with the given parser rule (e.g., arithmeticExpression).
   *
   * @param parserRule              the name of the parser rule
   * @return                        a {@link ParserRuleContext} as returned by Antlr which can then
   *                                be converted to an AST using the
   *                                {@link e2c.frontend.parser.builder.ASTBuilder}
   * @throws NoSuchMethodException  if the given parser rule does not exist
   * @throws IllegalAccessException if the given parser rule cannot be called
   * @throws Throwable              if some exception occurs during parsing
   */
  public final ASTNode parse(final String parserRule) throws NoSuchMethodException,
      IllegalAccessException, Throwable {
    final Method parserMethod = E2Parser.class.getDeclaredMethod(parserRule);
    final Field astField = parserMethod.getReturnType().getDeclaredField("ast");

    ParserRuleContext result = null;

    try {
      result = (ParserRuleContext) parserMethod.invoke(this.actualParser);
      return (ASTNode) astField.get(result);
    } catch (final InvocationTargetException exception) {
      final Throwable targetException = exception.getTargetException();

      if (!(targetException instanceof ParsingFailedException)) {
        throw targetException;
      }

      return null;
    }
  }

  /**
   * Returns whether the input program has been successfully parsed.
   *
   * @return  true, if the input program has been successfully parsed
   */
  public final boolean successful() {
    return this.errorListener.successful();
  }

  /**
   * Returns the error positions of the errors that occurred during parsing.
   *
   * @return  the error positions of the errors that occurred during parsing
   */
  public final SourcePosition[] getErrorPositions() {
    final List<CompilationError> compilationErrors = this.errorListener.getCompilationErrors();

    return TestUtil.getErrorPositions(compilationErrors);
  }

}

package e2c.errors.frontend.parser;

import e2c.errors.CompilationError;
import e2c.info.SourcePosition;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * This error listener provides the callback method
 * {@link #syntaxError(Recognizer, Object, int, int, String, RecognitionException)} that is called
 * by the ANTLR runtime for each syntax error that occurs during parsing. For each input program a
 * new instance of this class should be created that is then handed to the ANTLR runtime. After
 * parsing, the instance contains all compilation errors for the input program (or none if parsing
 * was successful).
 */
public final class ErrorListener extends BaseErrorListener {

  private final boolean failOnError;
  private final List<CompilationError> compilationErrors;

  /**
   * Creates a new error listener.
   *
   * @param failOnError if set to true, the listener immediately throws a
                        {@link ParsingFailedException} upon the first syntax error
   */
  public ErrorListener(final boolean failOnError) {
    this.compilationErrors = new LinkedList<CompilationError>();
    this.failOnError = failOnError;
  }

  @Override
  public final void syntaxError(final Recognizer<?, ?> recognizer, final Object offendingSymbol,
      final int line, final int charPosition, final String message,
      final RecognitionException recognitionException) {
    final SourcePosition position = new SourcePosition(line, charPosition);
    final CompilationError compilationError = new CompilationError(position, message);
    this.compilationErrors.add(compilationError);

    if (this.failOnError) {
      throw new ParsingFailedException(this.compilationErrors);
    }
  }

  /**
   * Returns whether parsing was successful (i.e., if no errors occurred).
   *
   * @return  true, if parsing was successful
   */
  public final boolean successful() {
    return this.compilationErrors.isEmpty();
  }

  /**
   * Returns the list of compilation errors that occurred during parsing (if no errors occurred,
   * an empty list is returned).
   *
   * @return  the list of compilation errors that occurred during parsing
   */
  public final List<CompilationError> getCompilationErrors() {
    return Collections.unmodifiableList(this.compilationErrors);
  }

}

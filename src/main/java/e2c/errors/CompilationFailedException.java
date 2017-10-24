package e2c.errors;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An exception that occurs due to errors in the input program (e.g., use of an undefined
 * variable). A single exception might represent multiple compilation errors.
 */
public abstract class CompilationFailedException extends RuntimeException {

  /**
   * The list of all compilation errors that this exception contains.
   */
  protected final List<CompilationError> compilationErrors;

  /**
   * Creates a new exception instance that contains a single compilation error.
   *
   * @param compilationError  the single compilation error that the exception contains
   */
  public CompilationFailedException(final CompilationError compilationError) {
    this.compilationErrors = new ArrayList<CompilationError>(1);
    this.compilationErrors.add(compilationError);
  }

  /**
   * Creates a new exception instance.
   *
   * @param compilationErrors the list of compilation errors that the exception contains
   */
  public CompilationFailedException(final List<CompilationError> compilationErrors) {
    this.compilationErrors = compilationErrors;
  }

  /**
   * Returns the list of compilation errors that this exception contains.
   *
   * @return  the list of compilation errors that this exception contains
   */
  public final List<CompilationError> getCompilationErrors() {
    return Collections.unmodifiableList(this.compilationErrors);
  }

  @Override
  public abstract String getMessage();

  /**
   * Returns the program's exit code that is associated with this exception.
   *
   * @return  the program's exit code that is associated with this exception
   */
  public abstract int exitCode();

}

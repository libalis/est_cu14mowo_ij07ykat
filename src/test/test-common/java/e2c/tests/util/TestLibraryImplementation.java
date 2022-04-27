package e2c.tests.util;

import e2c.frontend.semantics.values.IntValue;
import e2c.middleend.interpreter.DefaultLibraryImplementation;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;

/**
 * Interpreter implementation of the e2 standard library used for test executions.
 */
public final class TestLibraryImplementation extends DefaultLibraryImplementation {

  private int timeCounter;

  /**
   * Creates a new instance of the library implementation.
   *
   * @param inputFile       the input file used for reading
   * @param outputStream    the output stream used for writing
   * @throws Throwable      if something fails
   */
  public TestLibraryImplementation(final File inputFile, final OutputStream outputStream)
      throws Throwable {
    super(new FileInputStream(inputFile), outputStream);

    this.timeCounter = 130391;
  }

  @Override
  public final IntValue time() {
    return IntValue.valueOf(++this.timeCounter);
  }

}

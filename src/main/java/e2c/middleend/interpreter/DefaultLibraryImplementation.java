package e2c.middleend.interpreter;

import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.RealValue;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Default Java implementation of the E2 library functions.
 */
public final class DefaultLibraryImplementation implements LibraryImplementation, AutoCloseable {

  private final InputStream input;
  private final OutputStream output;

  /**
   * Creates a new default library implementation with stdin.
   */
  public DefaultLibraryImplementation() {
    this(new BufferedInputStream(System.in), new BufferedOutputStream(System.out));
  }

  /**
   * Creates a new default library implementation that reads the program input from a file.
   *
   * @param inputFile       the input file used for reading
   * @param outputStream    the output stream used for writing
   * @throws Throwable      if something fails
   */
  public DefaultLibraryImplementation(final File inputFile, final OutputStream outputStream)
      throws Throwable {
    this(new FileInputStream(inputFile), outputStream);
  }

  /**
   * Creates a new default library implementation.
   *
   * @param inputStream     the input stream used for reading
   * @param outputStream    the ouput stream used for writing
   */
  public DefaultLibraryImplementation(final InputStream inputStream,
      final OutputStream outputStream) {
    this.input = inputStream;
    this.output = outputStream;
  }

  @Override
  public final IntValue writeChar(final IntValue value) {
    try {
      this.output.write(value.toInt());
    } catch (final IOException exception) {
      throw new RuntimeException("unable to write char", exception);
    }

    return IntValue.ONE;
  }

  private final long readByte() {
    try {
      this.output.flush();
      final long value = this.input.read();

      if (value == -1) {
        // reached end of input
        return -1;
      }

      return value;
    } catch (final IOException exception) {
      throw new RuntimeException("unable to read next input byte", exception);
    }
  }

  @Override
  public final IntValue readChar() {
    return IntValue.valueOf(readByte());
  }

  @Override
  public final IntValue writeInt(final IntValue value) {
    final String string = value.toString();
    try {
      this.output.write(string.getBytes());
    } catch (final IOException exception) {
      throw new RuntimeException("unable to write int", exception);
    }

    return IntValue.valueOf(string.length());
  }

  @Override
  public final IntValue readInt() {
    long nextByte;
    long sign;
    long value;

    nextByte = readByte();
    sign = 1;
    value = 0;

    // skip all characters that do not belong to an int
    while (nextByte != '-' && (nextByte < '0' || nextByte > '9')) {
      nextByte = readByte();

      if (nextByte == -1) {
        // reached end of input
        return IntValue.ZERO;
      }
    }

    // check if int is negative
    if (nextByte == '-') {
      sign = -1;
      nextByte = readByte();
    }

    // consume all characters that belong to the int (+ 1 additional trailing character)
    while (nextByte >= '0' && nextByte <= '9') {
      value = value * 10 + sign * (nextByte - '0');
      nextByte = readByte();
    }

    return IntValue.valueOf(value);
  }

  @Override
  public final IntValue writeReal(final RealValue value) {
    final String string = value.toString();
    try {
      this.output.write(string.getBytes());
    } catch (final IOException exception) {
      throw new RuntimeException("unable to write real", exception);
    }

    return IntValue.valueOf(string.length());
  }

  @Override
  public final RealValue readReal() {
    final StringBuilder builder = new StringBuilder();

    long nextByte = readByte();

    // skip all characters that do not belong to a real
    while (nextByte != '-' && (nextByte < '0' || nextByte > '9') && nextByte != '.') {
      nextByte = readByte();

      if (nextByte == -1) {
        return RealValue.ZERO;
      }
    }

    // check if real is negative
    if (nextByte == '-') {
      builder.append("-");
      nextByte = readByte();
    }

    boolean foundDot = false;

    // consume all characters that belong to the real (+ 1 additional trailing character)
    while ((nextByte >= '0' && nextByte <= '9') || (nextByte == '.' && !foundDot)) {
      builder.append((char)(nextByte));

      foundDot |= (nextByte == '.');

      nextByte = readByte();
    }

    return RealValue.valueOf(Double.parseDouble(builder.toString()));
  }

  @Override
  public final IntValue exit(final IntValue value) {
    // do nothing -- exiting the program is handled in the interpreter
    return value;
  }

  @Override
  public final void close() throws IOException {
    this.output.flush();
  }

}

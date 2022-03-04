package e2c.middleend.interpreter;

import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.RealValue;

import java.io.BufferedInputStream;
import java.io.IOException;

/**
 * Default Java implementation of the E2 library functions.
 */
public final class DefaultLibraryImplementation implements LibraryImplementation {

  private final Interpreter.UndefinedHandler undefinedHandler;

  private final BufferedInputStream input;
  
  /**
   * Creates a new default library implementation that warns upon undefined behavior.
   */
  public DefaultLibraryImplementation() {
    this(Interpreter.UndefinedHandler.WARN);
  }

  /**
   * Creates a new default library implementation.
   *
   * @param undefinedHandler  specifies how the library implementation should act upon undefined
   *                          behavior during execution
   */
  public DefaultLibraryImplementation(final Interpreter.UndefinedHandler undefinedHandler) {
    this.undefinedHandler = undefinedHandler;
    this.input = new BufferedInputStream(System.in);
  }

  @Override
  public final IntValue writeChar(final IntValue value) {
    final char character = value.toChar();
    System.out.print(character);

    return IntValue.ONE;
  }

  private final long readByte() {
    try {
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
    final String string = String.valueOf(value);
    System.out.print(value);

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
    System.out.print(string);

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
  public final IntValue time() {
    return IntValue.valueOf(System.currentTimeMillis());
  }

}

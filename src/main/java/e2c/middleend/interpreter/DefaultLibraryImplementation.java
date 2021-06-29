package e2c.middleend.interpreter;

import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.RealValue;

import java.util.Scanner;

/**
 * Default Java implementation of the E2 library functions.
 */
public final class DefaultLibraryImplementation implements LibraryImplementation {

  private final Interpreter.UndefinedHandler undefinedHandler;

  private final Scanner scanner;

  /**
   * Creates a new default library implementation that warns upon undefined behavior.
   */
  public DefaultLibraryImplementation() {
    this(Interpreter.UndefinedHandler.WARN);
  }

  /**
   * Creates a new default library implementation.
   *
   * @param undefinedHandler      specifies how the library implementation should act upon undefined
   *                              behavior during execution
   */
  public DefaultLibraryImplementation(final Interpreter.UndefinedHandler undefinedHandler) {
    this.undefinedHandler = undefinedHandler;
    this.scanner = new Scanner(System.in);
  }

  private final boolean reachedEndOfInput() {
    this.scanner.useDelimiter("");
    final boolean reachedEndOfInput = !this.scanner.hasNext();
    this.scanner.reset();

    return reachedEndOfInput;
  }

  @Override
  public final IntValue writeChar(final IntValue value) {
    final char character = value.toChar();
    System.out.print(character);

    return IntValue.ONE;
  }

  @Override
  public final IntValue readChar() {
    try {
      this.scanner.useDelimiter("");

      if (reachedEndOfInput()) {
        this.scanner.reset();

        return IntValue.MINUS_ONE;
      } else {
        final long characterValue = this.scanner.next().charAt(0);
        this.scanner.reset();

        return IntValue.valueOf(characterValue);
      }
    } catch (final Throwable throwable) {
      this.undefinedHandler.handle("unable to read next character: %s", throwable.getMessage());
      return IntValue.ZERO;
    }
  }

  @Override
  public final IntValue writeInt(final IntValue value) {
    final String string = String.valueOf(value);
    System.out.print(value);

    return IntValue.valueOf(string.length());
  }

  @Override
  public final IntValue readInt() {
    while (!this.scanner.hasNextLong()) {
      if (reachedEndOfInput()) {
        return IntValue.ZERO;
      }

      // skip the next character
      readChar();
    }

    assert (this.scanner.hasNextLong());
    return IntValue.valueOf(this.scanner.nextLong());
  }

  @Override
  public final IntValue writeReal(final RealValue value) {
    final String string = value.toString();
    System.out.print(string);

    return IntValue.valueOf(string.length());
  }

  @Override
  public final RealValue readReal() {
    while (!this.scanner.hasNextDouble()) {
      if (reachedEndOfInput()) {
        return RealValue.ZERO;
      }

      // skip the next character
      readChar();
    }

    assert (this.scanner.hasNextDouble());
    return RealValue.valueOf(this.scanner.nextDouble());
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

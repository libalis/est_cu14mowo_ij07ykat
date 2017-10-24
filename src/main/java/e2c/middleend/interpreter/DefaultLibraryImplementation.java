package e2c.middleend.interpreter;

import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.RealValue;

import java.io.IOException;
import java.util.Scanner;

/**
 * Default Java implementation of the E2 library functions.
 */
public final class DefaultLibraryImplementation implements LibraryImplementation {

  private final Scanner scanner;

  /**
   * Creates a new default library implementation.
   */
  public DefaultLibraryImplementation() {
    this.scanner = new Scanner(System.in);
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
      return IntValue.valueOf(System.in.read());
    } catch (final IOException exception) {
      System.out.println("WARNING: reading character failed");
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
    if (this.scanner.hasNextLong()) {
      return IntValue.valueOf(this.scanner.nextLong());
    } else {
      System.out.println("WARNING: invalid integer");
      return IntValue.ZERO;
    }
  }

  @Override
  public final IntValue writeReal(final RealValue value) {
    final String string = value.toString();
    System.out.print(string);

    return IntValue.valueOf(string.length());
  }

  @Override
  public final RealValue readReal() {
    if (this.scanner.hasNextDouble()) {
      return RealValue.valueOf(this.scanner.nextDouble());
    } else {
      System.out.println("WARNING: invalid real");
      return RealValue.ZERO;
    }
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

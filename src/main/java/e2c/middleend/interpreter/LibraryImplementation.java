package e2c.middleend.interpreter;

import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.RealValue;

/**
 * This is the interface for a Java implementation of the E2 library functions as used by the
 * IR interpreter. See {@link e2c.middleend.interpreter.DefaultLibraryImplementation} for a default
 * implementation. Executing the (JUnit) test programs requires a special implementation of most
 * functions.
 */
public interface LibraryImplementation {

  /**
   * Implementation of the writeChar() library function.
   *
   * @param value the value that should be printed as a character
   * @return      the number of written characters
   */
  public IntValue writeChar(final IntValue value);

  /**
   * Implementation of the readChar() library function.
   *
   * @return  the read character (or 0 if reading failed)
   */
  public IntValue readChar();

  /**
   * Implementation of the writeInt() library function.
   *
   * @param value the value that should be printed as integer
   * @return      the number of written characters
   */
  public IntValue writeInt(final IntValue value);

  /**
   * Implementation of the readInt() library function.
   *
   * @return  the read integer value (or 0 if reading failed)
   */
  public IntValue readInt();

  /**
   * Implementation of the writeReal() library function.
   *
   * @param value the value that should be printed as a floating point value
   * @return      the number of written characters
   */
  public IntValue writeReal(final RealValue value);

  /**
   * Implementation of thre readReal() library function.
   *
   * @return  the read floating point value (or 0 if reading failed)
   */
  public RealValue readReal();

  /**
   * Implementation of the exit() library function.
   *
   * @param value exit code of the program
   * @return      unimportant; interpreter terminates execution
   */
  public IntValue exit(final IntValue value);

  /**
   * Implementation of the time() library function.
   *
   * @return  current time stamp as integer value
   */
  public IntValue time();

}

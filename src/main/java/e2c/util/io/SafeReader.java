package e2c.util.io;

import e2c.errors.InternalCompilerException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * Utility class that wraps a {@link BufferedReader} for reading from a file. The provided methods
 * catch the checked exceptions of the {@link BufferedReader} and throw an unchecked exception of
 * type {@link InternalCompilerException} instead.
 */
public final class SafeReader {

  private final BufferedReader reader;

  private SafeReader(final BufferedReader reader) {
    this.reader = reader;
  }

  /**
   * Opens the file with the given name as {@link SafeReader} for subsequent reading.
   *
   * @param fileName  the name of the file that should be opened for reading
   * @return          a {@link SafeReader} that can be read from
   */
  public static final SafeReader openFile(final String fileName) {
    final File file = new File(fileName);
    return openFile(file);
  }

  /**
   * Opens a file as {@link SafeReader} for subsequent reading.
   *
   * @param file  the file that should be opened for reading
   * @return      a {@link SafeReader} that can be read from
   */
  public static final SafeReader openFile(final File file) {
    try {
      final FileReader fileReader = new FileReader(file);
      final BufferedReader reader = new BufferedReader(fileReader);
      return new SafeReader(reader);
    } catch (final IOException exception) {
      throw new InternalCompilerException(
          String.format("unable to open file '%s' for reading", file.getPath()));
    }
  }

  /**
   * Reads the given file's content into a single string.
   *
   * @param file  the file that should be read
   * @return      the file's content
   */
  public static final String readFile(final File file) {
    final StringBuilder builder = new StringBuilder();

    final SafeReader reader = openFile(file);

    // NOTE: do not use readLine() since it dismisses line-termination characters...
    try {
      int character;
      while ((character = reader.read()) != -1) {
        builder.append((char) character);
      }
    } catch (final Exception exception) {
      throw new InternalCompilerException(
          String.format("unable to read file '%s: %s", exception.getMessage(), file));
    }

    reader.close();

    return builder.toString();
  }

  /**
   * Reads the next character from this {@link SafeReader}.
   *
   * @return  the character read (or -1 if there are no more characters to read)
   */
  public final int read() {
    try {
      return this.reader.read();
    } catch (final IOException exception) {
      throw new RuntimeException(exception);
    }
  }

  /**
   * Reads the next line from this {@link SafeReader}.
   *
   * @return  the line read (or null if there are no more lines to read)
   */
  public final String readLine() {
    try {
      return this.reader.readLine();
    } catch (final IOException exception) {
      throw new RuntimeException(exception);
    }
  }

  /**
   * Closes the {@link SafeReader}.
   */
  public final void close() {
    try {
      this.reader.close();
    } catch (final IOException exception) {
      throw new RuntimeException(exception);
    }
  }

}

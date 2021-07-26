package e2c.util.io;

import e2c.errors.InternalCompilerException;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;

/**
 * Utility class that wraps a {@link BufferedWriter} for writing to a file. The provided methods
 * catch the checked exceptions of the {@link BufferedWriter} and throw an unchecked exception of
 * type {@link InternalCompilerException} instead.
 */
public final class SafeWriter {

  private final BufferedWriter writer;

  private SafeWriter(final BufferedWriter writer) {
    this.writer = writer;
  }

  /**
   * Opens stdout as a {@link SafeWriter} for subsequent writing.
   *
   * @return  a {@link SafeWriter} that can be written to
   */
  public static final SafeWriter openStdOut() {
    try {
      final BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(System.out));
      return new SafeWriter(writer);
    } catch (final Exception exception) {
      throw new InternalCompilerException("unable to open stdout for writing");
    }
  }

  /**
   * Opens the file with the given name as {@link SafeWriter} for subsequent writing. Use "-" as
   * file name to create a writer for stdout.
   *
   * @param fileName  the name of the file that should be opened for writing
   * @return          a {@link SafeWriter} that can be written to
   */
  public static final SafeWriter openFile(final String fileName) {
    if ("-".equals(fileName)) {
      return openStdOut();
    } else {
      final File file = new File(fileName);
      return openFile(file);
    }
  }

  /**
   * Opens a file as {@link SafeWriter} for subsequent writing.
   *
   * @param file  the file that should be opened for writing
   * @return      a {@link SafeWriter} that can be written to
   */
  public static final SafeWriter openFile(final File file) {
    try {
      final BufferedWriter writer = new BufferedWriter(new FileWriter(file));
      return new SafeWriter(writer);
    } catch (final IOException exception) {
      throw new InternalCompilerException(
          String.format("unable to open file '%s' for writing", file.getPath()));
    }
  }

  /**
   * Writes a string to this {@link SafeWriter}.
   *
   * @param string  the string that should be written
   * @return        this {@link SafeWriter} (allows for chained calls)
   */
  public final SafeWriter write(final String string) {
    try {
      this.writer.write(string);
    } catch (final IOException exception) {
      throw new RuntimeException(exception);
    }

    return this;
  }

  /**
   * Writes an object's serialization to this {@link SafeWriter} (or "null" if the given object is
   * null).
   *
   * @param object  the object that should be written
   * @return        this {@link SafeWriter} (allows for chained calls)
   */
  public final SafeWriter write(final Object object) {
    return write(object == null ? "null" : object.toString());
  }

  /**
   * Writes a formatted string to this {@link SafeWriter} using the specified format string and
   * arguments.
   *
   * @param formatString    the format string
   * @param formatArguments the arguments for the format string
   * @return        this {@link SafeWriter} (allows for chained calls)
   */
  public final SafeWriter write(final String formatString, final Object... formatArguments) {
    return write(String.format(formatString, formatArguments));
  }

  /**
   * Flushes the {@link SafeWriter}.
   */
  public final void flush() {
    try {
      this.writer.flush();
    } catch (final IOException exception) {
      throw new RuntimeException(exception);
    }
  }

  /**
   * Closes the {@link SafeWriter}.
   */
  public final void close() {
    try {
      this.writer.close();
    } catch (final IOException exception) {
      throw new RuntimeException(exception);
    }
  }

}

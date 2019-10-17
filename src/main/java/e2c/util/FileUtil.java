package e2c.util;

import e2c.errors.InternalCompilerException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;

/**
 * Provides several helper methods for dealing with files.
 */
public final class FileUtil {

  private FileUtil() {
    /* intentionally left blank; no instance should be created */
  }

  /**
   * Changes the file extension of a given file name.
   *
   * @param originalFileName  the original file name
   * @param newExtension      the new file extension
   * @return                  the resulting file name
   */
  public static final String changeFileExtension(final String originalFileName,
      final String newExtension) {
    final int positionOfLastSeparator = originalFileName.lastIndexOf(File.separator);
    final int positionOfLastDot = originalFileName.lastIndexOf('.');

    if (positionOfLastDot <= positionOfLastSeparator) {
      // last file name of path does not contain a file extension -> append new extension
      return originalFileName + newExtension;
    } else {
      // last file name of path already contains an extension -> replace it
      return originalFileName.substring(0, positionOfLastDot) + newExtension;
    }
  }

  /**
   * Returns whether the file with the given name exists (and if it is a normal file).
   *
   * @param fileName  name of the file that should be checked
   * @return          true, if the file exists and is a normal file
   */
  public static final boolean fileExists(final String fileName) {
    final File file = new File(fileName);
    return fileExists(file);
  }

  /**
   * Returns whether a file exists (and if it is a normal file).
   *
   * @param file  the file that should be checked
   * @return      true, if the file exists and is a normal file
   */
  public static final boolean fileExists(final File file) {
    return file.exists() && file.isFile();
  }

  /**
   * Returns whether the file with the given name can be read.
   *
   * @param fileName  the name of the file that should be checked
   * @return          true, if the file can be read
   */
  public static final boolean canReadFile(final String fileName) {
    final File file = new File(fileName);
    return canReadFile(file);
  }

  /**
   * Returns whether a file can be read.
   *
   * @param file  the file that should be checked
   * @return      true, if the file can be read
   */
  public static final boolean canReadFile(final File file) {
    return fileExists(file) && file.canRead();
  }

  /**
   * Opens the file with the given name as {@link BufferedWriter} for subsequent writing. Use "-" as
   * file name to create a writer for stdout.
   *
   * @param fileName  the name of the file that should be opened for writing
   * @return          a {@link BufferedWriter} that can be written to
   */
  public static final BufferedWriter openFileForWriting(final String fileName) {
    if ("-".equals(fileName)) {
      try {
        return new BufferedWriter(new OutputStreamWriter(System.out));
      } catch (final Throwable throwable) {
        throw new InternalCompilerException("unable to open stdout for writing");
      }
    } else {
      final File file = new File(fileName);
      return openFileForWriting(file);
    }
  }

  /**
   * Opens a file as {@link BufferedWriter} for subsequent writing.
   *
   * @param file  the file that should be opened for writing
   * @return      a {@link BufferedWriter} that can be written to
   */
  public static final BufferedWriter openFileForWriting(final File file) {
    try {
      final FileWriter fileWriter = new FileWriter(file);
      return new BufferedWriter(fileWriter);
    } catch (final IOException exception) {
      throw new InternalCompilerException(
          String.format("unable to open file '%s' for writing", file.getPath()));
    }
  }

  /**
   * Opens the file with the given name as {@link BufferedReader} for subsequent reading.
   *
   * @param fileName  the name of the file that should be opened for reading
   * @return          a {@link BufferedReader} that can be read from
   */
  public static final BufferedReader openFileForReading(final String fileName) {
    final File file = new File(fileName);
    return openFileForReading(file);
  }

  /**
   * Opens a file as {@link BufferedReader} for subsequent reading.
   *
   * @param file  the file that should be opened for reading
   * @return      a {@link BufferedReader} that can be read from
   */
  public static final BufferedReader openFileForReading(final File file) {
    try {
      final FileReader fileReader = new FileReader(file);
      return new BufferedReader(fileReader);
    } catch (final IOException exception) {
      throw new InternalCompilerException(
          String.format("unable to open file '%s' for reading", file.getPath()));
    }
  }

  /**
   * Closes a {@link BufferedWriter}.
   *
   * @param writer  the {@link BufferedWriter} that should be closed
   */
  public static final void closeWriter(final BufferedWriter writer) {
    try {
      writer.close();
    } catch (final IOException exception) {
      throw new InternalCompilerException("unable to close writer");
    }
  }

  /**
   * Closes a {@link BufferedReader}.
   *
   * @param reader  the {@link BufferedReader} that should be closed
   */
  public static final void closeReader(final BufferedReader reader) {
    try {
      reader.close();
    } catch (final IOException exception) {
      throw new InternalCompilerException("unable to close reader");
    }
  }

  /**
   * Writes an object's string representation to a {@link BufferedWriter}.
   *
   * @param object  the object that should be serialized
   * @param writer  the writer to which the object's string representation should be written
   */
  public static final void write(final Object object, final BufferedWriter writer) {
    write(object.toString(), writer);
  }

  /**
   * Writes a string to a {@link BufferedWriter}.
   *
   * @param string  the string that should be written
   * @param writer  the writer to which the string should be written
   */
  public static final void write(final String string, final BufferedWriter writer) {
    try {
      writer.write(string);
    } catch (final IOException exception) {
      throw new InternalCompilerException("unable to write to writer", exception);
    }
  }

  /**
   * Writes a formatted string to a {@link BufferedWriter} using the specified format string and
   * arguments.
   *
   * See also https://docs.oracle.com/javase/8/docs/api/java/util/Formatter.html#syntax
   *
   * @param writer  the writer to which the formatted string should be written
   * @param format  a format string
   * @param objects arguments referenced by the format specifiers in the format string.
   */
  public static final void format(final BufferedWriter writer, final String format,
      final Object... objects) {
    write(String.format(format, objects), writer);
  }

  /**
   * Opens a file, writes a string to it, and flushes/closes it.
   *
   * @param content the new content of the file
   * @param file    the file that should be written to
   */
  public static final void writeFile(final String content, final File file) {
    final BufferedWriter writer = openFileForWriting(file);
    write(content, writer);
    flushWriter(writer);
    closeWriter(writer);
  }

  /**
   * Reads the given file's content into a single string.
   *
   * @param file  the file that should be read
   * @return      the file's content
   */
  public static final String readFile(final File file) {
    final StringBuilder builder = new StringBuilder();

    final BufferedReader reader = openFileForReading(file);

    // NOTE: do not use readLine() since it dismisses line-termination characters...
    try {
      int character;
      while ((character = reader.read()) != -1) {
        builder.append((char) character);
      }
    } catch (final IOException exception) {
      throw new InternalCompilerException(
          String.format("unable to read file '%s: %s", exception.getMessage(), file));
    }

    closeReader(reader);

    return builder.toString();
  }

  /**
   * Flushes a writer to disk.
   *
   * @param writer  the writer that should be flushed
   */
  public static final void flushWriter(final BufferedWriter writer) {
    try {
      writer.flush();
    } catch (final IOException exception) {
      throw new InternalCompilerException("unable to flush writer", exception);
    }
  }

  /**
   * Deletes the file with the given name. Throws an {@link InternalCompilerException} if file
   * could not be deleted.
   *
   * @param fileName  the name of the file that should be deleted
   */
  public static final void deleteFile(final String fileName) {
    deleteFile(new File(fileName));
  }

  /**
   * Deletes the given file. Throws an {@link InternalCompilerException} if file could not be
   * deleted.
   *
   * @param file  the file that should be deleted
   */
  public static final void deleteFile(final File file) {
    if (!file.delete()) {
      throw new InternalCompilerException(
          String.format("unable to delete file '%s'", file.getName()));
    }
  }

  /**
   * Executes the given command line in a new process.
   *
   * @param commandLine the command line that should be executed
   * @return            the exit code of the process
   */
  public static final int exec(final String[] commandLine) {
    try {
      final Process process = (new ProcessBuilder()).inheritIO().command(commandLine).start();
      process.waitFor();

      return process.exitValue();
    } catch (final Throwable throwable) {
      throw new InternalCompilerException(
          "unable to execute command line: " + throwable.getMessage());
    }
  }

}

package e2c.util.io;

import e2c.errors.InternalCompilerException;

import java.io.File;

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

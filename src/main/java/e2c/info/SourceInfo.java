package e2c.info;

/**
 * Contains information about the input program.
 */
public final class SourceInfo {

  private final String fileName;

  /**
   * Creates a new instance that contains information about the input program.
   *
   * @param fileName  the file name of the input program
   */
  public SourceInfo(final String fileName) {
    this.fileName = fileName;
  }

  /**
   * Returns the file name of the input program.
   *
   * @return  the file name of the input program
   */
  public final String getFileName() {
    return this.fileName;
  }

}

package e2c.util.args;

/**
 * Encapsulates all configuration options of the e2 compiler.
 */
public final class CompilerOptions extends CommonOptions {

  /**
   * True, if the compiler should only check if the input program is valid (and not translate it).
   */
  public boolean checkOnly;

  /**
   * Name of the file that the statistics of the AST should be written to (or null if the
   * statistics of the AST should not be dumped).
   */
  public String fileNameStatistics;

  /**
   * Name of the file that the AST should be written to as Dot description (or null if the AST
   * should not be dumped as Dot).
   */
  public String fileNameDot;

  public boolean runtime;

}

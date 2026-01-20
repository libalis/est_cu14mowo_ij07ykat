package e2c.backend;

import e2c.errors.InternalCompilerException;

/**
 * Enum that specifies all available backends and that provides methods for the selection of a
 * backend via command line arguments.
 */
public enum BackendSelector {

  // NOTE: the first listed backend is the default backend

  // TODO <= replace ; with the definition of a backend selector
  BACKEND_X64("x64", ".s", ".o", "") {
    @Override
    public final Backend createBackend() {
      return new e2c.backend.codegen.x64.BackendX64();
    }
  };

  private final String name;
  private final String fileExtensionAssemblerCode;
  private final String fileExtensionObjectFile;
  private final String fileExtensionProgram;

  /**
   * Creates a new backend selector.
   *
   * @param name                        the name of the backend selector (used as command line
                                        option)
   * @param fileExtensionAssemblerCode  the default file extension of the generated assembler code
                                        files
   * @param fileExtensionObjectFile     the default file extension of the generated object files
   * @param fileExtensionProgram        the default file extension of the generated programs
   */
  private BackendSelector(final String name, final String fileExtensionAssemblerCode,
      final String fileExtensionObjectFile, final String fileExtensionProgram) {
    this.name = name;
    this.fileExtensionAssemblerCode = fileExtensionAssemblerCode;
    this.fileExtensionObjectFile = fileExtensionObjectFile;
    this.fileExtensionProgram = fileExtensionProgram;
  }

  /**
   * Returns the name of the backend selector (used as command line option).
   *
   * @return  the name of the backend selector
   */
  public final String getName() {
    return this.name;
  }

  /**
   * Creates a new backend corresponding to this backend selector. NOTE: This method has to be
   * overridden in the enum's instances (we cannot use an abstract method here since Java does not
   * allow an abstract enum with possibly zero instances...).
   *
   * @return  a new backend corresponding to this backend selector
   */
  public Backend createBackend() {
    throw new InternalCompilerException(
        String.format("the backend selector '%s' does not provide a method for creating a backend",
            this.name()));
  }

  /**
   * Returns the backend selector's default file extension for the generated assembler code files.
   *
   * @return  the backend selector's default file extension for the generated assembler code files
   */
  public final String getFileExtensionAssemblerCode() {
    return this.fileExtensionAssemblerCode;
  }

  /**
   * Returns the backend selector's default file extension for the generated object files.
   *
   * @return  the backend selector's default file extension for the generated object files
   */
  public final String getFileExtensionObjectFile() {
    return this.fileExtensionObjectFile;
  }

  /**
   * Returns the backend selector's default file extension for the generated programs.
   *
   * @return  the backend selector's default file extension for the generated programs
   */
  public final String getFileExtensionProgram() {
    return this.fileExtensionProgram;
  }

  /**
   * Returns the backend selector the name of which matches a given string (or null if no selector
   * with the given name is available). This method is used to determine the backend selector based
   * on the option string that the user specified as command line argument.
   *
   * @param optionString  the name of the backend selector
   * @return              the backend selector
   */
  public static final BackendSelector fromOptionString(final String optionString) {
    for (final BackendSelector backendSelector : values()) {
      if (backendSelector.name.equals(optionString)) {
        return backendSelector;
      }
    }

    return null;
  }

  /**
   * Returns a string representation of all available backend selectors. The result is used for
   * the command line usage information.
   *
   * @return  a string representation of all available backend selectors
   */
  public static final String getOptionsString() {
    return getOptionsString(" | ");
  }

  /**
   * Returns a string representation of all available backend selectors. The result is used for
   * the command line usage information.
   *
   * @param separator separator between the elements
   * @return          a string representation of all available backend selectors
   */
  public static final String getOptionsString(final String separator) {
    final StringBuilder builder = new StringBuilder();

    boolean first = true;
    for (final BackendSelector backendSelector : values()) {
      if (!first) {
        builder.append(separator);
      } else {
        first = false;
      }

      builder.append(backendSelector.name);
    }

    return builder.toString();
  }

  /**
   * Returns whether a default backend selector exists (the first specified selector).
   *
   * @return  true, if a default backend selector exists
   */
  public static final boolean hasDefault() {
    return BackendSelector.values().length > 0;
  }

  /**
   * Returns the default backend selector (the first specified selector).
   *
   * @return                            the default backend selector
   * @throws InternalCompilerException  if no default backend selector exists
   */
  public static final BackendSelector getDefault() {
    final BackendSelector[] availableBackends = BackendSelector.values();

    if (availableBackends.length == 0) {
      throw new InternalCompilerException("no back ends available");
    }

    return availableBackends[0];
  }

}

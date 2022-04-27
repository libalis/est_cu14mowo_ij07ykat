package e2c.frontend.semantics.types;

import e2c.frontend.ast.TypeName;

/**
 * Abstract base class for all classes that represent E2 types.
 */
public abstract class Type {

  private final boolean possibleVariableType;
  private final boolean possibleParameterType;
  private final boolean possibleReturnType;

  /**
   * Creates a new instance of a type.
   *
   * @param possibleVariableType  whether this type may be used as the type of a variable
   * @param possibleParameterType whether this type may be used as the type of a parameter
   * @param possibleReturnType    whether this type may be used as a function's return type
   */
  public Type(final boolean possibleVariableType, final boolean possibleParameterType,
      final boolean possibleReturnType) {
    this.possibleVariableType = possibleVariableType;
    this.possibleParameterType = possibleParameterType;
    this.possibleReturnType = possibleReturnType;
  }

  /**
   * Returns whether this type may be used as the type of a variable.
   *
   * @return whether this type may be used as the type of a variable
   */
  public final boolean isPossibleVariableType() {
    return this.possibleVariableType;
  }

  /**
   * Returns whether this type may be used as the type of a parameter.
   *
   * @return whether this type may be used as the type of a parameter
   */
  public final boolean isPossibleParameterType() {
    return this.possibleParameterType;
  }

  /**
   * Returns whether this type may be used as a function's return type.
   *
   * @return whether this type may be used as a function's return type
   */
  public final boolean isPossibleReturnType() {
    return this.possibleReturnType;
  }

  /**
   * Returns the {@link e2c.frontend.ast.TypeName} that represents this type in the AST if possible
   * (needed for adding the nodes for a type cast).
   *
   * @return  the AST type name that represents this type in the AST (if possible)
   */
  public abstract TypeName toTypeName();

  /**
   * Returns whether it is allowed to assign a variable of this type a value of otherType. If this
   * type is not equal to the other type, an implicit cast has to be inserted.
   *
   * @param otherType the other type
   * @return          true, if it is allowed to assign a variable of this type a value of otherType
   */
  public abstract boolean isAssignableFrom(final Type otherType);

  /**
   * Returns whether it is allowed to (explicitly) cast a value of this type to a value of
   * targetType.
   *
   * @param targetType  the target type
   * @return            true, if it is allowed to (explicitly) cast a value of this type to a value
   *                    of the target type
   */
  public abstract boolean canBeCastedTo(final Type targetType);

  @Override
  public abstract String toString();

  @Override
  public abstract boolean equals(final Object other);

}

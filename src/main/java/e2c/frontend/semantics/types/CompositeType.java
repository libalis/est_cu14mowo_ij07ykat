package e2c.frontend.semantics.types;

/**
 * Abstract base class for classes that represent composite types.
 */
public abstract class CompositeType extends Type {

  /**
   * Creates a new composite type.
   *
   * @param possibleVariableType  whether this type can be used as the type of a variable
   * @param possibleParameterType whether this type can be used as the type of a parameter
   * @param possibleReturnType    whether this type can be used as a function's return type
   */
  protected CompositeType(final boolean possibleVariableType, final boolean possibleParameterType,
      final boolean possibleReturnType) {
    super(possibleVariableType, possibleParameterType, possibleReturnType);
  }

  @Override
  public final boolean isAssignableFrom(final Type otherType) {
    return false;
  }

  @Override
  public final boolean canBeCastedTo(final Type targetType) {
    return false;
  }

}

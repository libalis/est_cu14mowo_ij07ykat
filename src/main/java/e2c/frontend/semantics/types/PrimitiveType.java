package e2c.frontend.semantics.types;

import e2c.errors.InternalCompilerException;
import e2c.frontend.ast.PrimitiveTypeName;
import e2c.frontend.ast.TypeName;
import e2c.info.SourceRange;

/**
 * Abstract base class for classes that represent the primitive E2 types.
 */
public abstract class PrimitiveType extends Type {

  /**
   * Represents E2's 'int' type.
   */
  public static final PrimitiveType IntType = new PrimitiveType("int", true, true, true) {

    @Override
    public final PrimitiveTypeName toTypeName() {
      return new PrimitiveTypeName(SourceRange.UNKNOWN, getStringRepresentation());
    }

    @Override
    public final boolean isAssignableFrom(final Type otherType) {
      return (otherType == IntType);
    }

    @Override
    public final boolean canBeCastedTo(final Type targetType) {
      // 'int' can be casted to 'real' and 'int'
      return (targetType == RealType) || (targetType == IntType);
    }

  };

  /**
   * Represents E2's 'real' type.
   */
  public static final PrimitiveType RealType = new PrimitiveType("real", true, true, true) {

    @Override
    public TypeName toTypeName() {
      return new PrimitiveTypeName(SourceRange.UNKNOWN, getStringRepresentation());
    }

    @Override
    public boolean isAssignableFrom(Type otherType) {
      // if the other type is 'int' an implicit cast to 'real' is allowed
      return (otherType == IntType) || (otherType == RealType);
    }

    @Override
    public boolean canBeCastedTo(Type targetType) {
      // 'real' can be casted to 'int' or 'real'
      return (targetType == IntType) || (targetType == RealType);
    }

  };

  /**
   * Represents E2's 'void' type (as needed for functions that do not return a value).
   */
  public static final PrimitiveType VoidType = new PrimitiveType("void", false, false, true) {

    @Override
    public TypeName toTypeName() {
      throw new InternalCompilerException("cannot create a 'TypeName' for 'VoidType'");
    }

    @Override
    public boolean isAssignableFrom(Type otherType) {
      return false;
    }

    @Override
    public boolean canBeCastedTo(Type targetType) {
      return (targetType == VoidType);
    }

  };

  /**
   * Represents E2's 'bool' type (as needed for conditions).
   */
  public static final PrimitiveType BoolType = new PrimitiveType("bool",
      false, false, false) {

    @Override
    public TypeName toTypeName() {
      throw new InternalCompilerException("cannot create a 'TypeName' for 'BoolType'");
    }

    @Override
    public boolean isAssignableFrom(Type otherType) {
      return (otherType == BoolType);
    }

    @Override
    public boolean canBeCastedTo(Type targetType) {
      return (targetType == BoolType);
    }

  };

  private final String stringRepresentation;

  private PrimitiveType(final String stringRepresentation, final boolean possibleVariableType,
      final boolean possibleParameterType, final boolean possibleReturnType) {
    super(possibleVariableType, possibleParameterType, possibleReturnType);

    this.stringRepresentation = stringRepresentation;
  }

  /**
   * Returns a string representation of this primitive type.
   *
   * @return  a string representation of this primitive type
   */
  public final String getStringRepresentation() {
    return this.stringRepresentation;
  }

  @Override
  public final String toString() {
    return String.format("<%s>", this.stringRepresentation);
  }

  @Override
  public final boolean equals(final Object other) {
    // primitive type only have one instance each
    return (this == other);
  }

}

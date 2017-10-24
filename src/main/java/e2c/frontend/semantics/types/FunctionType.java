package e2c.frontend.semantics.types;

import e2c.errors.InternalCompilerException;
import e2c.frontend.ast.TypeName;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Represents types of functions.
 */
public final class FunctionType extends CompositeType {

  private final Type returnType;
  private final List<Type> parameterTypes;

  /**
   * Creates a new function type.
   *
   * @param returnType      the return type of the function
   * @param parameterTypes  the types of the function's parameters
   */
  @SuppressWarnings("unchecked")
  public FunctionType(final Type returnType, final List<? extends Type> parameterTypes) {
    super(false, false, false);
    this.returnType = returnType;
    this.parameterTypes = (List<Type>) parameterTypes;
  }

  /**
   * Creates a new function type.
   *
   * @param returnType      the return type of the function
   * @param parameterTypes  the types of the function's parameters
   */
  public FunctionType(final Type returnType, final Type... parameterTypes) {
    this(returnType, Arrays.asList(parameterTypes));
  }

  /**
   * Creates a new function type.
   *
   * @param returnType  the return type of the function
   */
  public FunctionType(final Type returnType) {
    super(false, false, false);
    this.returnType = returnType;
    this.parameterTypes = new ArrayList<Type>();
  }

  /**
   * Returns whether this type belongs to a void function.
   *
   * @return  true, if this type belongs to a void function
   */
  public final boolean isVoid() {
    return this.returnType == PrimitiveType.VoidType;
  }

  /**
   * Returns the return type of the function.
   *
   * @return  the return type of the function
   */
  public final Type getReturnType() {
    return this.returnType;
  }

  /**
   * Returns a list of all parameter types of this function (in the order of their appearance).
   *
   * @return a list of all parameter types of this function
   */
  public final List<Type> getParameterTypes() {
    return Collections.unmodifiableList(this.parameterTypes);
  }

  /**
   * Adds a new parameter type to this function type.
   *
   * @param parameterType the new parameter type to add to this function
   */
  public final void addParameterType(final Type parameterType) {
    this.parameterTypes.add(parameterType);
  }

  /**
   * Returns the number of parameters of this function type.
   *
   * @return  the number of parameters of this function type
   */
  public final int getNumberOfParameters() {
    return this.parameterTypes.size();
  }

  @Override
  public final String toString() {
    final StringBuilder builder = new StringBuilder();

    builder.append("(");

    boolean first = true;
    for (final Type parameterType : this.parameterTypes) {
      if (!first) {
        builder.append(",");
      } else {
        first = false;
      }

      builder.append(parameterType.toString());
    }

    builder.append(")");

    if (!isVoid()) {
      builder.append(":");
      builder.append(this.returnType.toString());
    }

    return builder.toString();
  }

  @Override
  public final TypeName toTypeName() {
    throw new InternalCompilerException("cannot create a 'TypeName' for 'FunctionType'");
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof FunctionType) || other == null) {
      return false;
    }

    final FunctionType otherFunctionType = (FunctionType) other;

    if (this.returnType == null) {
      if (otherFunctionType.returnType != null) {
        return false;
      }
    } else {
      if (!this.returnType.equals(otherFunctionType.returnType)) {
        return false;
      }
    }


    if (this.getNumberOfParameters() != otherFunctionType.getNumberOfParameters()) {
      return false;
    }

    final int numberOfParameters = this.parameterTypes.size();
    for (int index = 0; index < numberOfParameters; ++index) {
      if (!this.parameterTypes.get(index).equals(otherFunctionType.parameterTypes.get(index))) {
        return false;
      }
    }

    return true;
  }

}

package e2c.frontend.semantics.types;

import e2c.frontend.ast.ArrayTypeName;
import e2c.frontend.ast.Constant;
import e2c.frontend.ast.TypeName;
import e2c.frontend.semantics.values.IntValue;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents an array type of arbitrary dimensionality.
 */
public final class ArrayType extends CompositeType {

  private final PrimitiveType baseType;
  private final List<IntValue> lengths;

  /**
   * Creates a new array type.
   *
   * @param baseType  the base type of the array
   * @param lengths   the integer values denoting the size in each dimension
   */
  public ArrayType(final PrimitiveType baseType, final List<IntValue> lengths) {
    super(true, false, false);
    this.baseType = baseType;
    this.lengths = lengths;
  }

  /**
   * Creates a new array type.
   *
   * @param baseType  the base type of the array
   */
  public ArrayType(final PrimitiveType baseType) {
    super(true, false, false);
    this.baseType = baseType;
    this.lengths = new ArrayList<IntValue>();
  }

  /**
   * Returns the base type of the array.
   *
   * @return  the base type of the array
   */
  public final PrimitiveType getBaseType() {
    return this.baseType;
  }

  /**
   * Returns the integer values denoting the size in each dimension.
   *
   * @return the integer values denoting the size in each dimension
   */
  public final List<IntValue> getLengths() {
    return Collections.unmodifiableList(this.lengths);
  }

  /**
   * Adds a new dimension with the given size.
   *
   * @param length  the size of the new dimension
   */
  public final void addLength(final IntValue length) {
    this.lengths.add(length);
  }

  /**
   * Returns the number of dimensions of this array type.
   *
   * @return  the number of dimensions of this array type
   */
  public final int getDimensionality() {
    return this.lengths.size();
  }

  /**
   * Returns the size a serialized (one-dimensional) version of this array type would have.
   *
   * @return the size a serialized (one-dimensional) version of this array type would have
   */
  public final IntValue getSerializedLength() {
    IntValue serializedLength = null;
    for (final IntValue length : this.lengths) {
      serializedLength = (serializedLength == null)
          ? (length)
          : (serializedLength.mul(length));
    }

    return serializedLength;
  }

  @Override
  public final String toString() {
    final StringBuilder builder = new StringBuilder();

    builder.append(this.baseType.toString());

    for (final IntValue length : this.lengths) {
      builder.append("[");
      builder.append(length.toString());
      builder.append("]");
    }

    return builder.toString();
  }

  @Override
  public final ArrayTypeName toTypeName() {
    final TypeName baseTypeName = this.baseType.toTypeName();

    final ArrayTypeName arrayTypeName = new ArrayTypeName(SourceRange.UNKNOWN, baseTypeName);

    for (final IntValue length : this.lengths) {
      final String value = length.toString();
      final Constant lengthExpression = new Constant(SourceRange.UNKNOWN, value);

      arrayTypeName.addSizeExpression(lengthExpression);
    }

    return arrayTypeName;
  }

  @Override
  public final boolean equals(final Object other) {
    if (!(other instanceof ArrayType) || other == null) {
      return false;
    }

    final ArrayType otherArrayType = (ArrayType) other;

    if (!this.baseType.equals(otherArrayType.baseType)
        || this.getDimensionality() != otherArrayType.getDimensionality()) {
      return false;
    }

    final int dimensions = this.lengths.size();
    for (int index = 0; index < dimensions; ++index) {
      if (!this.lengths.get(index).equals(otherArrayType.lengths.get(index))) {
        return false;
      }
    }

    return true;
  }

}

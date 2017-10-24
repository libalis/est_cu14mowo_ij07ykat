package e2c.frontend.ast;

import e2c.errors.InternalCompilerException;
import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.frontend.semantics.types.PrimitiveType;
import e2c.frontend.semantics.types.Type;
import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.RealValue;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * AST node that represents a constant (e.g., '13' or '0.3').
 */
public final class Constant extends Expression {

  private final String value;

  /**
   * Creates a new AST node that represents a constant.
   *
   * @param sourceRange specifies the position in the input program
   * @param value       string representation of the constant
   */
  public Constant(final SourceRange sourceRange, final String value) {
    super(sourceRange);

    this.value = value;
  }

  /**
   * Returns the string representation of this constant.
   *
   * @return the string representation of this constant
   */
  public final String getValue() {
    return this.value;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  private static final char getCharFromCharacterLiteral(final String characterLiteral) {
    assert (characterLiteral.length() == 3
        && characterLiteral.charAt(0) == '\'' && characterLiteral.charAt(2) == '\'');
    return characterLiteral.charAt(1);
  }

  /**
   * Returns the value of this constant as an 'IntValue'. If this constant does not represent an
   * integer value, an exception is thrown.
   *
   * @return the value of this constant as an 'IntValue'
   */
  public final IntValue getIntValue() {
    try {
      if (this.value.startsWith("'")) {
        final char character = getCharFromCharacterLiteral(this.value);
        return IntValue.valueOf(character);
      }

      return IntValue.valueOf(this.value);
    } catch (final NumberFormatException exception) {
      throw new InternalCompilerException("unable to get int value from constant " + this.value);
    }
  }

  /**
   * Returns the value of this constant as a 'RealValue'. If this constant does not represent a real
   * value, an exception is thrown.
   *
   * @return the value of this constant as a 'RealValue'
   */
  public final RealValue getRealValue() {
    try {
      if (this.value.startsWith("'")) {
        final char character = getCharFromCharacterLiteral(this.value);
        return RealValue.valueOf(character);
      }

      return RealValue.valueOf(this.value);
    } catch (final NumberFormatException exception) {
      throw new InternalCompilerException("unable to get real value from constant " + this.value);
    }
  }

  /**
   * Returns the type of this constant as inferred from its string representation.
   *
   * @return the inferred type of this constant
   */
  public final Type getInferredType() {
    if (this.value.startsWith("'")) {
      // character literal -> treat as integer
      return PrimitiveType.IntType;
    }

    if (this.value.indexOf(".") == -1) {
      return PrimitiveType.IntType;
    } else {
      return PrimitiveType.RealType;
    }
  }

  @Override
  public final String toString() {
    return String.format("<%s>", this.value);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>();
    return children;
  }

}

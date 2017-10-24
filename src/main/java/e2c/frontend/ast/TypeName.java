package e2c.frontend.ast;

import e2c.frontend.semantics.types.Type;
import e2c.info.SourceRange;

/**
 * Abstract superclass for AST nodes that represent a type name (e.g., 'int' or 'real[13+3]').
 */
public abstract class TypeName extends ASTNode {

  /**
   * Represents the type name 'void'.
   */
  public static final TypeName VOID = null;

  private Type type;

  /**
   * Creates a new AST node that represents a type name.
   *
   * @param sourceRange specifies the position in the input program
   */
  public TypeName(final SourceRange sourceRange) {
    super(sourceRange);
  }

  /**
   * Returns the type that belongs to this type name (as determined by the type analysis pass).
   *
   * @return the type that belongs to this type name
   */
  public final Type getType() {
    return this.type;
  }

  /**
   * Sets the type that belongs to this type name (determined by the type analysis pass).
   *
   * @param type  the type that belongs to this type name
   */
  public final void setType(final Type type) {
    this.type = type;
  }

}

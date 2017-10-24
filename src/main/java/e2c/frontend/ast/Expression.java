package e2c.frontend.ast;

import e2c.frontend.semantics.types.Type;
import e2c.info.SourceRange;

/**
 * Abstract superclass for AST nodes that represent expressions.
 */
public abstract class Expression extends ASTNode {

  /**
   * The type of this expression (as determined by the type analysis pass).
   */
  protected Type type;

  /**
   * Creates a new AST node that represents an expression.
   *
   * @param sourceRange specifies the position in the input program
   */
  public Expression(final SourceRange sourceRange) {
    super(sourceRange);
  }

  /**
   * Returns the type of this expression (as determined by the type analysis pass).
   *
   * @return the type of this expression
   */
  public final Type getType() {
    return this.type;
  }

  /**
   * Sets the type of this expression (determined by the type analysis pass).
   *
   * @param type the type of this expression
   */
  public final void setType(final Type type) {
    this.type = type;
  }

}

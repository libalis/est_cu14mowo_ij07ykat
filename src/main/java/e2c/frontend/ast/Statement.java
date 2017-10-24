package e2c.frontend.ast;

import e2c.info.SourceRange;

/**
 * Abstract superclass for AST nodes that represent a statement.
 */
public abstract class Statement extends ASTNode {

  /**
   * Creates a new AST node that represents a statement.
   *
   * @param sourceRange specifies the position in the input program
   */
  public Statement(final SourceRange sourceRange) {
    super(sourceRange);
  }

}

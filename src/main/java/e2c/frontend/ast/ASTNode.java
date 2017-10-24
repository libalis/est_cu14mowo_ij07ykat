package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourcePosition;
import e2c.info.SourceRange;

import java.util.List;

/**
 * Abstract superclass for all AST nodes.
 */
public abstract class ASTNode {

  /**
   * Specifies the AST node's position in the source program.
   */
  protected final SourceRange sourceRange;

  /**
   * Creates a new AST node.
   *
   * @param sourceRange specifies the position in the input program
   */
  public ASTNode(final SourceRange sourceRange) {
    this.sourceRange = sourceRange;
  }

  /**
   * Returns the AST node's position in the source program.
   *
   * @return the AST node's position in the source program
   */
  public final SourceRange getSourceRange() {
    return this.sourceRange;
  }

  /**
   * Returns the AST node's position (beginning) in the source program.
   *
   * @return the AST node's position (beginning) in the source program
   */
  public final SourcePosition getSourcePosition() {
    return this.sourceRange.getBegin();
  }

  @Override
  public String toString() {
    return this.getClass().getSimpleName();
  }

  /**
   * 'accept' method for the visitor pattern (necessary for double dispatch).
   *
   * @param visitor   the visitor that visits this node
   * @param parameter parameter that should be passed to the visitor
   * @param <P>       type of the visitor's parameters
   * @param <R>       type of the vitisor's return values
   * @return          the visitor's return value for this node
   */
  public abstract <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter);

  /**
   * Returns a list of all the direct children of this AST node. This method is used to check the
   * AST's structure in several test cases.
   *
   * @return a list of all the direct children of this AST node
   */
  public abstract List<ASTNode> getChildren();

}

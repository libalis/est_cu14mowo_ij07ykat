package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceInfo;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * AST node that represents a whole program. This node is always the root of an AST.
 */
public final class Program extends ASTNode {

  private final SourceInfo sourceInfo;

  private final List<Declaration> declarations;

  /**
   * Creates a new AST node that represents a whole program.
   *
   * @param sourceRange specifies the position in the input program
   * @param sourceInfo  additional information about the input program
   */
  public Program(final SourceRange sourceRange, final SourceInfo sourceInfo) {
    super(sourceRange);

    this.sourceInfo = sourceInfo;
    this.declarations = new ArrayList<Declaration>();
  }

  /**
   * Returns additional information about the input program.
   *
   * @return additional information about the input program
   */
  public final SourceInfo getSourceInfo() {
    return this.sourceInfo;
  }

  /**
   * Adds a global declaration to this program.
   *
   * @param declaration the global declaration to add
   */
  public final void addDeclaration(final Declaration declaration) {
    this.declarations.add(declaration);
  }

  /**
   * Returns a list of all global declarations of this program.
   *
   * @return a list of all global declarations of this program
   */
  public final List<Declaration> getDeclarations() {
    return Collections.unmodifiableList(this.declarations);
  }

  /**
   * Returns an iterator for this program's global declarations. Can be used to remove declarations
   * from this program.
   *
   * @return an iterator for this program's global declarations
   */
  public final Iterator<Declaration> getDeclarationIterator() {
    return this.declarations.iterator();
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>();
    children.addAll(this.declarations);

    return children;
  }

}

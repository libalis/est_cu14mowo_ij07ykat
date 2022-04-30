package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * AST node that represents a block of variable declarations and statements.
 */
public final class Block extends ASTNode {

  private final List<VariableDeclaration> variableDeclarations;
  private final List<Statement> statements;

  /**
   * Creates a new AST node that represents a block of variable declarations and statements.
   *
   * @param sourceRange specifies the position in the input program
   */
  public Block(final SourceRange sourceRange) {
    super(sourceRange);

    this.variableDeclarations = new ArrayList<VariableDeclaration>();
    this.statements = new ArrayList<Statement>();
  }

  /**
   * Adds a new variable declaration to this block.
   *
   * @param variableDeclaration the variable declaration to add
   */
  public final void addVariableDeclaration(final VariableDeclaration variableDeclaration) {
    this.variableDeclarations.add(variableDeclaration);
  }

  /**
   * Returns whether this block contains any variable declarations (declarations in nested blocks
   * are *not* considered).
   *
   * @return true, if this block contains at least one variable declaration
   */
  public final boolean hasVariableDeclarations() {
    return !this.variableDeclarations.isEmpty();
  }

  /**
   * Returns a list of all the variable declarations of this block.
   *
   * @return a list of all the variable declarations of this block
   */
  public final List<VariableDeclaration> getVariableDeclarations() {
    return Collections.unmodifiableList(this.variableDeclarations);
  }

  /**
   * Returns an iterator for this block's variable declarations. Can be used to remove declarations
   * from this block.
   *
   * @return an iterator for this block's variable declarations
   */
  public final Iterator<VariableDeclaration> getDeclarationIterator() {
    return this.variableDeclarations.iterator();
  }

  /**
   * Adds a statement to this block.
   *
   * @param statement the statement to add
   */
  public final void addStatement(final Statement statement) {
    this.statements.add(statement);
  }

  /**
   * Returns whether this block contains any statements (statements in nested blocks * are *not*
   * considered).
   *
   * @return true, if this block contains at least one statement
   */
  public final boolean hasStatements() {
    return !this.statements.isEmpty();
  }

  /**
   * Returns a list of all the statements of this block.
   *
   * @return a list of all the statements of this block
   */
  public final Iterable<Statement> getStatements() {
    return Collections.unmodifiableList(this.statements);
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>();
    children.addAll(this.variableDeclarations);
    children.addAll(this.statements);

    return children;
  }

}

package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.frontend.semantics.symbols.Symbol;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * AST node that represents an identifier (i.e., name of a 'thing').
 */
public final class Identifier extends Expression {

  private final String name;

  private Symbol symbol;

  /**
   * Creates a new AST node that represents an identifier.
   *
   * @param sourceRange specifies the position in the input program
   * @param name        the name of the identifier as a string
   */
  public Identifier(final SourceRange sourceRange, final String name) {
    super(sourceRange);

    this.name = name;
  }

  /**
   * Returns the name of this identifier as a string.
   *
   * @return the name of this identifier as a string
   */
  public final String getName() {
    return this.name;
  }

  /**
   * Returns the symbol of this identifier (as determined by the symbol analysis pass).
   *
   * @return the symbol of this identifier
   */
  public final Symbol getSymbol() {
    return this.symbol;
  }

  /**
   * Sets the symbol of this identifier (determined by the symbol analysis pass).
   *
   * @param symbol the symbol of this identifier
   */
  public final void setSymbol(final Symbol symbol) {
    this.symbol = symbol;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final String toString() {
    return String.format("<%s>", this.name);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>();
    return children;
  }

}

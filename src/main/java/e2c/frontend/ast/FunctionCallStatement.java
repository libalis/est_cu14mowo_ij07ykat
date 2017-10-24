package e2c.frontend.ast;

import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.List;

/**
 * AST node that represents a statement that contains a single function call.
 */
public final class FunctionCallStatement extends Statement {

  private final FunctionCall functionCall;

  /**
   * Creates a new AST node that represents a statement that contains a single function call.
   *
   * @param sourceRange   specifies the position in the input program
   * @param functionCall  the function call that this statement consists of
   */
  public FunctionCallStatement(final SourceRange sourceRange, final FunctionCall functionCall) {
    super(sourceRange);

    this.functionCall = functionCall;
  }

  /**
   * Returns the function call that this statement consists of.
   *
   * @return the function call that this statement consists of
   */
  public final FunctionCall getFunctionCall() {
    return this.functionCall;
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(1);
    children.add(this.functionCall);

    return children;
  }

}

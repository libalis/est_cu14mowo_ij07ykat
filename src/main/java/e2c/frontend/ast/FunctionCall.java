package e2c.frontend.ast;

import e2c.errors.InternalCompilerException;
import e2c.frontend.ast.visitors.ASTVisitor;
import e2c.info.SourceRange;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * AST node that represents a function call.
 */
public final class FunctionCall extends Expression {

  private final Identifier functionName;
  private final List<Expression> arguments;

  /**
   * Creates a new AST node that represents a function call. The argument expressions are added
   * manually later (makes construction easier).
   *
   * @param sourceRange   specifies the position in the input program
   * @param functionName  the identifier for the name of the callee
   */
  public FunctionCall(final SourceRange sourceRange, final Identifier functionName) {
    super(sourceRange);

    this.functionName = functionName;
    this.arguments = new ArrayList<Expression>();
  }

  /**
   * Returns the identifier for the name of the callee.
   *
   * @return the identifier for the name of the callee
   */
  public final Identifier getFunctionName() {
    return this.functionName;
  }

  /**
   * Adds an argument expression to this function call.
   *
   * @param argument the argument expression to add
   */
  public final void addArgument(final Expression argument) {
    this.arguments.add(argument);
  }

  /**
   * Replaces an argument expression with a new one.
   *
   * @param index     the position of the argument expression that should be replaced
   *                  (must point to an argument expression that has already been added before)
   * @param argument  the new argument expression that replaces the old one
   */
  public final void setArgument(final int index, final Expression argument) {
    if (index < 0 || index >= this.arguments.size()) {
      throw new InternalCompilerException(
          String.format("invalid index for argument expression: %d", index));
    }

    this.arguments.set(index, argument);
  }

  /**
   * Returns a list of all argument expressions of this function call.
   *
   * @return a list of all argument expressions of this function call
   */
  public final List<Expression> getArguments() {
    return Collections.unmodifiableList(this.arguments);
  }

  /**
   * Returns the number of arguments of this function call.
   *
   * @return the number of arguments of this function call
   */
  public final int getNumberOfArguments() {
    return this.arguments.size();
  }

  @Override
  public final <P, R> R accept(final ASTVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  @Override
  public final List<ASTNode> getChildren() {
    final List<ASTNode> children = new ArrayList<ASTNode>(2);
    children.add(this.functionName);
    children.addAll(this.arguments);

    return children;
  }

}

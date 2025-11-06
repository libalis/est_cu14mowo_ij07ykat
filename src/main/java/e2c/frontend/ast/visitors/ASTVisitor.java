package e2c.frontend.ast.visitors;

import e2c.frontend.ast.*;

/**
 * Interface for the visitor pattern applied to the AST nodes.
 *
 * @param <P> the type of the visitor's parameters
 * @param <R> the type of the visitor's return values
 */
public interface ASTVisitor<P, R> {

  /**
   * Visits a program node.
   *
   * @param program   the program node that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final Program program, final P parameter);

  /**
   * Visits a block node.
   *
   * @param block     the block node that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final Block block, final P parameter);

  /**
   * Visits an array type name node.
   *
   * @param arrayTypeName the array type name node that is visited
   * @param parameter     the visitor's parameter
   * @return              the visitor's return value
   */
  public R visit(final ArrayTypeName arrayTypeName, final P parameter);

  /**
   * Visits a primitive type name node.
   *
   * @param primitiveTypeName the primitive type name node that is visited
   * @param parameter         the visitor's parameter
   * @return                  the visitor's return value
   */
  public R visit(final PrimitiveTypeName primitiveTypeName, final P parameter);

  /**
   * Visits an assign statement node.
   *
   * @param assignStatement the assign statement node that is visited
   * @param parameter       the visitor's parameter
   * @return                the visitor's return value
   */
  public R visit(final AssignStatement assignStatement, final P parameter);

  /**
   * Visits a function call statement node.
   *
   * @param functionCallStatement the function call statement node that is visited
   * @param parameter             the visitor's parameter
   * @return                      the visitor's return value
   */
  public R visit(final FunctionCallStatement functionCallStatement, final P parameter);

  /**
   * Visits an if statement node.
   *
   * @param ifStatement the if statement node that is visited
   * @param parameter   the visitor's parameter
   * @return            the visitor's return value
   */
  public R visit(final IfStatement ifStatement, final P parameter);

  /**
   * Visits a return statement node.
   *
   * @param returnStatement the return statement node that is visited
   * @param parameter       the visitor's parameter
   * @return                the visitor's return value
   */
  public R visit(final ReturnStatement returnStatement, final P parameter);

  /**
   * Visits a type cast node.
   *
   * @param typeCast  the type cast node that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final TypeCast typeCast, final P parameter);

  /**
   * Visits a constant node.
   *
   * @param constant  the constant node that is visited
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  public R visit(final Constant constant, final P parameter);

  /**
   * Visits an identifier node.
   *
   * @param identifier  the identifier node that is visited
   * @param parameter   the visitor's parameter
   * @return            the visitor's return value
   */
  public R visit(final Identifier identifier, final P parameter);

  /**
   * Visits a function call node.
   *
   * @param functionCall  the function call node that is visited
   * @param parameter     the visitor's parameter
   * @return              the visitor's return value
   */
  public R visit(final FunctionCall functionCall, final P parameter);

  /**
   * Visits a binary expression node.
   *
   * @param binaryExpression  the binary expression node that is visited
   * @param parameter         the visitor's parameter
   * @return                  the visitor's return value
   */
  public R visit(final BinaryExpression binaryExpression, final P parameter);

  /**
   * Visits a function declaration node.
   *
   * @param functionDeclaration the function declaration node that is visited
   * @param parameter           the visitor's parameter
   * @return                    the visitor's return value
   */
  public R visit(final FunctionDeclaration functionDeclaration, final P parameter);

  /**
   * Visits a parameter declaration node.
   *
   * @param parameterDeclaration  the parameter declaration node that is visited
   * @param parameter             the visitor's parameter
   * @return                      the visitor's return value
   */
  public R visit(final ParameterDeclaration parameterDeclaration, final P parameter);

  /**
   * Visits a variable declaration node.
   *
   * @param variableDeclaration the variable declaration node that is visited
   * @param parameter           the visitor's parameter
   * @return                    the visitor's return value
   */
  public R visit(final VariableDeclaration variableDeclaration, final P parameter);

  public R visit(final WhileStatement whileStatement, final P parameter);

  public R visit(final ArrayAccess arrayAccess, final P parameter);
}

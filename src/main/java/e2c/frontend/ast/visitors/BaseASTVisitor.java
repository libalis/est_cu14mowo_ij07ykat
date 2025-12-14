package e2c.frontend.ast.visitors;

import e2c.frontend.ast.*;

/**
 * Abstract base class for AST visitors. This visitor implementation traverses the AST in a depth
 * first manner and provides callback methods that are called when a node or an edge is visited.
 * Subclasses typically re-use some of the traversal logic of this base class and only override
 * the necessary methods.
 *
 * @param <P> the type of the visitor's parameters
 * @param <R> the type of the visitor's return values
 */
public abstract class BaseASTVisitor<P, R> implements ASTVisitor<P, R> {

  /**
   * Callback method for a pre-order traversal. This method is called before the visited node's
   * children are visited. The default implementation is empty and may be overridden by a subclass.
   *
   * @param astNode   the AST node that is visited in a pre-order manner
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  protected R prolog(final ASTNode astNode, final P parameter) {
    /* intentionally left blank -- may be implemented in subclass */
    return null;
  }

  /**
   * Callback method for a post-order traversal. This method is called after the visited node's
   * children are visited. The default implementation is empty and may be overridden by a subclass.
   *
   * @param astNode   the AST node that is visited in a post-order manner
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  protected R epilog(final ASTNode astNode, final P parameter) {
    /* intentionally left blank -- may be implemented in subclass */
    return null;
  }

  /**
   * Callback method that is called immediately before the traversal from a parent node to a child
   * node. The default implementation is empty and may be overridden by a subclass.
   *
   * @param parent    the parent AST node
   * @param child     the child AST node
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  protected R beforeChild(final ASTNode parent, final ASTNode child, final P parameter) {
    /* intentionally left blank -- may be implemented in subclass */
    return null;
  }

  /**
   * Callback method that is called when the traversal returns from a child node to its parent node.
   * The default implementation is empty and may be overridden by a subclass.
   *
   * @param parent    the parent AST node
   * @param child     the child AST node
   * @param parameter the visitor's parameter
   * @return          the visitor's return value
   */
  protected R afterChild(final ASTNode parent, final ASTNode child, final P parameter) {
    /* intentionally left blank -- may be implemented in subclass */
    return null;
  }


  // ============================================================


  /**
   * Helper method to visit a child node. This method simply calls
   * {@link #beforeChild(ASTNode, ASTNode, Object)}, visits the child node, and finally calls
   * {@link #afterChild(ASTNode, ASTNode, Object)}. It returns the return value of the child node's
   * visitation.
   *
   * @param parent    the parent AST node
   * @param child     the child AST node that should be visited
   * @param parameter the visitor's parameter
   * @return          the return value of the child node's visitation
   */
  protected final R visitChild(final ASTNode parent, final ASTNode child, final P parameter) {
    beforeChild(parent, child, parameter);
    final R returnValue = child.accept(this, parameter);
    afterChild(parent, child, parameter);

    return returnValue;
  }


  // ============================================================


  @Override
  public R visit(final Program program, final P parameter) {
    prolog(program, parameter);

    final Iterable<Declaration> declarations = program.getDeclarations();
    for (final Declaration declaration : declarations) {
      visitChild(program, declaration, parameter);
    }

    return epilog(program, parameter);
  }

  @Override
  public R visit(final Block block, final P parameter) {
    prolog(block, parameter);

    final Iterable<VariableDeclaration> variableDeclarations = block.getVariableDeclarations();
    for (final VariableDeclaration variableDeclaration : variableDeclarations) {
      visitChild(block, variableDeclaration, parameter);
    }

    final Iterable<Statement> statements = block.getStatements();
    for (final Statement statement : statements) {
      visitChild(block, statement, parameter);
    }

    return epilog(block, parameter);
  }

  @Override
  public R visit(final ArrayTypeName arrayTypeName, final P parameter) {
    prolog(arrayTypeName, parameter);

    final TypeName baseTypeName = arrayTypeName.getBaseTypeName();
    visitChild(arrayTypeName, baseTypeName, parameter);

    final Iterable<Expression> lengthExpressions = arrayTypeName.getSizeExpressions();
    for (final Expression lengthExpression : lengthExpressions) {
      visitChild(arrayTypeName, lengthExpression, parameter);
    }

    return epilog(arrayTypeName, parameter);
  }

  @Override
  public R visit(final PrimitiveTypeName primitiveTypeName, final P parameter) {
    prolog(primitiveTypeName, parameter);

    /* intentionally left blank -- a PrimitiveTypeName has no children */

    return epilog(primitiveTypeName, parameter);
  }

  @Override
  public R visit(final AssignStatement assignStatement, final P parameter) {
    prolog(assignStatement, parameter);

    final Expression leftHandSide = assignStatement.getLeftHandSide();
    visitChild(assignStatement, leftHandSide, parameter);

    final Expression rightHandSide = assignStatement.getRightHandSide();
    visitChild(assignStatement, rightHandSide, parameter);

    return epilog(assignStatement, parameter);
  }

  @Override
  public R visit(final FunctionCallStatement functionCallStatement, final P parameter) {
    prolog(functionCallStatement, parameter);

    final FunctionCall functionCall = functionCallStatement.getFunctionCall();
    visitChild(functionCallStatement, functionCall, parameter);

    return epilog(functionCallStatement, parameter);
  }

  @Override
  public R visit(final IfStatement ifStatement, final P parameter) {
    prolog(ifStatement, parameter);

    final Expression condition = ifStatement.getCondition();
    visitChild(ifStatement, condition, parameter);

    final Block thenBlock = ifStatement.getThenBlock();
    visitChild(ifStatement, thenBlock, parameter);

    if (ifStatement.hasElseBlock()) {
      final Block elseBlock = ifStatement.getElseBlock();
      visitChild(ifStatement, elseBlock, parameter);
    }

    return epilog(ifStatement, parameter);
  }

  @Override
  public R visit(final ReturnStatement returnStatement, final P parameter) {
    prolog(returnStatement, parameter);

    if (returnStatement.hasReturnValue()) {
      final Expression returnValue = returnStatement.getReturnValue();
      visitChild(returnStatement, returnValue, parameter);
    }

    return epilog(returnStatement, parameter);
  }

  @Override
  public R visit(final TypeCast typeCast, final P parameter) {
    prolog(typeCast, parameter);

    final TypeName targetTypeName = typeCast.getTargetTypeName();
    visitChild(typeCast, targetTypeName, parameter);

    final Expression castedExpression = typeCast.getCastedExpression();
    visitChild(typeCast, castedExpression, parameter);

    return epilog(typeCast, parameter);
  }

  @Override
  public R visit(final Constant constant, final P parameter) {
    prolog(constant, parameter);

    /* intentionally left blank -- a Constant has no children */

    return epilog(constant, parameter);
  }

  @Override
  public R visit(final Identifier identifier, final P parameter) {
    prolog(identifier, parameter);

    /* intentionally left blank -- an Identifier has no children */

    return epilog(identifier, parameter);
  }

  @Override
  public R visit(final FunctionCall functionCall, final P parameter) {
    prolog(functionCall, parameter);

    final Identifier functionName = functionCall.getFunctionName();
    visitChild(functionCall, functionName, parameter);

    final Iterable<Expression> arguments = functionCall.getArguments();
    for (final Expression argument : arguments) {
      visitChild(functionCall, argument, parameter);
    }

    return epilog(functionCall, parameter);
  }

  @Override
  public R visit(final BinaryExpression binaryExpression, final P parameter) {
    prolog(binaryExpression, parameter);

    final Expression leftOperand = binaryExpression.getLeftOperand();
    visitChild(binaryExpression, leftOperand, parameter);

    final Expression rightOperand = binaryExpression.getRightOperand();
    visitChild(binaryExpression, rightOperand, parameter);

    return epilog(binaryExpression, parameter);
  }

  @Override
  public R visit(final FunctionDeclaration functionDeclaration, final P parameter) {
    prolog(functionDeclaration, parameter);

    final Identifier functionName = functionDeclaration.getFunctionName();
    visitChild(functionDeclaration, functionName, parameter);

    final Iterable<ParameterDeclaration> parameterDeclarations =
        functionDeclaration.getParameterDeclarations();
    for (final ParameterDeclaration parameterDeclaration : parameterDeclarations) {
      visitChild(functionDeclaration, parameterDeclaration, parameter);
    }

    if (!functionDeclaration.isVoid()) {
      final TypeName returnTypeName = functionDeclaration.getReturnTypeName();
      visitChild(functionDeclaration, returnTypeName, parameter);
    }

    final Block functionBody = functionDeclaration.getFunctionBody();
    visitChild(functionDeclaration, functionBody, parameter);

    return epilog(functionDeclaration, parameter);
  }

  @Override
  public R visit(final ParameterDeclaration parameterDeclaration, final P parameter) {
    prolog(parameterDeclaration, parameter);

    final Identifier identifier = parameterDeclaration.getIdentifier();
    visitChild(parameterDeclaration, identifier, parameter);

    final TypeName typeName = parameterDeclaration.getTypeName();
    visitChild(parameterDeclaration, typeName, parameter);

    return epilog(parameterDeclaration, parameter);
  }

  @Override
  public R visit(final VariableDeclaration variableDeclaration, final P parameter) {
    prolog(variableDeclaration, parameter);

    final Identifier identifier = variableDeclaration.getIdentifier();
    visitChild(variableDeclaration, identifier, parameter);

    final TypeName typeName = variableDeclaration.getTypeName();
    visitChild(variableDeclaration, typeName, parameter);

    return epilog(variableDeclaration, parameter);
  }

  @Override
  public R visit(final WhileStatement whileStatement, final P parameter) {
    prolog(whileStatement, parameter);
    final Expression condition = whileStatement.getCondition();
    visitChild(whileStatement, condition, parameter);
    final Block block = whileStatement.getBlock();
    visitChild(whileStatement, block, parameter);
    return epilog(whileStatement, parameter);
  }

  @Override
  public R visit(final ArrayAccess arrayAccess, final P parameter) {
    prolog(arrayAccess, parameter);
    final Identifier identifier = arrayAccess.getIdentifier();
    visitChild(arrayAccess, identifier, parameter);
    final Iterable<Expression> arithmeticExpressions = arrayAccess.getArithmeticExpressions();
    for (final Expression arithmeticExpression : arithmeticExpressions) {
      visitChild(arrayAccess, arithmeticExpression, parameter);
    }
    return epilog(arrayAccess, parameter);
  }

}

package e2c.frontend.ast.visitors;

import e2c.frontend.ast.*;
import e2c.frontend.semantics.types.*;
import e2c.frontend.semantics.values.*;

public class ConstantFolding extends BaseASTVisitor<Void, ConstantFoldingReturn> {
  public final ASTNode analyze(final ASTNode node) {
    ConstantFoldingReturn constantFoldingReturn = node.accept(this, null);
    if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
      return constantFoldingReturn.expression;
    }
    return node;
  }

  @Override
  public ConstantFoldingReturn visit(final ArrayTypeName arrayTypeName, final Void parameter) {
    final TypeName baseTypeName = arrayTypeName.getBaseTypeName();
    visitChild(arrayTypeName, baseTypeName, parameter);

    final Iterable<Expression> lengthExpressions = arrayTypeName.getSizeExpressions();
    int index = 0;
    for(final Expression lengthExpression : lengthExpressions) {
      ConstantFoldingReturn constantFoldingReturn = visitChild(arrayTypeName, lengthExpression, parameter);
      if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
        arrayTypeName.setSizeExpression(index, constantFoldingReturn.expression);
      }
      index++;
    }

    return null;
  }

  @Override
  public ConstantFoldingReturn visit(final AssignStatement assignStatement, final Void parameter) {
    final Expression leftHandSide = assignStatement.getLeftHandSide();
    ConstantFoldingReturn constantFoldingReturn = visitChild(assignStatement, leftHandSide, parameter);
    if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
      assignStatement.setLeftHandSide(constantFoldingReturn.expression);
    }

    final Expression rightHandSide = assignStatement.getRightHandSide();
    constantFoldingReturn = visitChild(assignStatement, rightHandSide, parameter);
    if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
      assignStatement.setRightHandSide(constantFoldingReturn.expression);
    }

    return null;
  }

  @Override
  public ConstantFoldingReturn visit(final IfStatement ifStatement, final Void parameter) {
    final Expression condition = ifStatement.getCondition();
    ConstantFoldingReturn constantFoldingReturn = visitChild(ifStatement, condition, parameter);
    if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
      ifStatement.setCondition(constantFoldingReturn.expression);
    }

    final Block thenBlock = ifStatement.getThenBlock();
    visitChild(ifStatement, thenBlock, parameter);

    if(ifStatement.hasElseBlock()) {
      final Block elseBlock = ifStatement.getElseBlock();
      visitChild(ifStatement, elseBlock, parameter);
    }

    return null;
  }

  @Override
  public ConstantFoldingReturn visit(final ReturnStatement returnStatement, final Void parameter) {
    if(returnStatement.hasReturnValue()) {
      final Expression returnValue = returnStatement.getReturnValue();
      ConstantFoldingReturn constantFoldingReturn = visitChild(returnStatement, returnValue, parameter);
      if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
        returnStatement.setReturnValue(constantFoldingReturn.expression);
      }
    }

    return null;
  }

  @Override
  public ConstantFoldingReturn visit(final TypeCast typeCast, final Void parameter) {
    final TypeName targetTypeName = typeCast.getTargetTypeName();
    visitChild(typeCast, targetTypeName, parameter);

    final Expression castedExpression = typeCast.getCastedExpression();
    ConstantFoldingReturn constantFoldingReturn = visitChild(typeCast, castedExpression, parameter);
    if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
      typeCast.setCastedExpression(constantFoldingReturn.expression);
    }

    return null;
  }

  @Override
  public ConstantFoldingReturn visit(final Constant constant, final Void parameter) {
    ConstantFoldingReturn constantFoldingReturn = new ConstantFoldingReturn();
    if(constant.getInferredType() == PrimitiveType.IntType) {
      constantFoldingReturn.isInt = true;
      constantFoldingReturn.intValue = constant.getIntValue();
    } else {
      constantFoldingReturn.realValue = constant.getRealValue();
    }
    return constantFoldingReturn;
  }

  @Override
  public ConstantFoldingReturn visit(final FunctionCall functionCall, final Void parameter) {
    final Identifier functionName = functionCall.getFunctionName();
    visitChild(functionCall, functionName, parameter);

    final Iterable<Expression> arguments = functionCall.getArguments();
    int index = 0;
    for(final Expression argument : arguments) {
      ConstantFoldingReturn constantFoldingReturn = visitChild(functionCall, argument, parameter);
      if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
        functionCall.setArgument(index, constantFoldingReturn.expression);
      }
      index++;
    }

    return null;
  }

  @Override
  public ConstantFoldingReturn visit(final BinaryExpression binaryExpression, final Void parameter) {
    Expression leftOperand = binaryExpression.getLeftOperand();
    ConstantFoldingReturn left = visitChild(binaryExpression, leftOperand, parameter);
    if(left != null && left.expression != null) {
      binaryExpression.setLeftOperand(left.expression);
      leftOperand = binaryExpression.getLeftOperand();
    }

    Expression rightOperand = binaryExpression.getRightOperand();
    ConstantFoldingReturn right = visitChild(binaryExpression, rightOperand, parameter);
    if(right != null && right.expression != null) {
      binaryExpression.setRightOperand(right.expression);
      rightOperand = binaryExpression.getRightOperand();
    }

    ConstantFoldingReturn constantFoldingReturn = new ConstantFoldingReturn();
    if(left != null && right != null && left.isInt && right.isInt) {
      constantFoldingReturn.isInt = true;
      switch(binaryExpression.getOperator()) {
        case PLUS:
          constantFoldingReturn.intValue = left.intValue.add(right.intValue);
          constantFoldingReturn.expression = new Constant(binaryExpression.getSourceRange(), constantFoldingReturn.intValue.toString());
          return constantFoldingReturn;
        case MINUS:
          constantFoldingReturn.intValue = left.intValue.sub(right.intValue);
          constantFoldingReturn.expression = new Constant(binaryExpression.getSourceRange(), constantFoldingReturn.intValue.toString());
          return constantFoldingReturn;
        case MUL:
          constantFoldingReturn.intValue = left.intValue.mul(right.intValue);
          constantFoldingReturn.expression = new Constant(binaryExpression.getSourceRange(), constantFoldingReturn.intValue.toString());
          return constantFoldingReturn;
        case DIV:
          if(right.intValue.equals(IntValue.ZERO)) {
            return null;
          }
          constantFoldingReturn.intValue = left.intValue.div(right.intValue);
          constantFoldingReturn.expression = new Constant(binaryExpression.getSourceRange(), constantFoldingReturn.intValue.toString());
          return constantFoldingReturn;
      }
    }
    switch(binaryExpression.getOperator()) {
      case PLUS:
        if(left != null && ((left.isInt && left.intValue.equals(IntValue.ZERO)) || (left.realValue != null && left.realValue.equals(RealValue.ZERO)))) {
          constantFoldingReturn.expression = rightOperand;
          return constantFoldingReturn;
        }
        if(right != null && ((right.isInt && right.intValue.equals(IntValue.ZERO)) || (right.realValue != null && right.realValue.equals(RealValue.ZERO)))) {
          constantFoldingReturn.expression = leftOperand;
          return constantFoldingReturn;
        }
        break;
      case MINUS:
        if(right != null && ((right.isInt && right.intValue.equals(IntValue.ZERO)) || (right.realValue != null && right.realValue.equals(RealValue.ZERO)))) {
          constantFoldingReturn.expression = leftOperand;
          return constantFoldingReturn;
        }
        break;
      case MUL:
        if(left != null && ((left.isInt && left.intValue.equals(IntValue.ONE)) || (left.realValue != null && left.realValue.equals(RealValue.ONE)))) {
          constantFoldingReturn.expression = rightOperand;
          return constantFoldingReturn;
        }
        if(right != null && ((right.isInt && right.intValue.equals(IntValue.ONE)) || (right.realValue != null && right.realValue.equals(RealValue.ONE)))) {
          constantFoldingReturn.expression = leftOperand;
          return constantFoldingReturn;
        }
        break;
      case DIV:
        if(right != null && ((right.isInt && right.intValue.equals(IntValue.ONE)) || (right.realValue != null && right.realValue.equals(RealValue.ONE)))) {
          constantFoldingReturn.expression = leftOperand;
          return constantFoldingReturn;
        }
        break;
    }
    return null;
  }

  @Override
  public ConstantFoldingReturn visit(final WhileStatement whileStatement, final Void parameter) {
    final Expression condition = whileStatement.getCondition();
    ConstantFoldingReturn constantFoldingReturn = visitChild(whileStatement, condition, parameter);
    if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
      whileStatement.setCondition(constantFoldingReturn.expression);
    }
    final Block block = whileStatement.getBlock();
    visitChild(whileStatement, block, parameter);
    return null;
  }

  @Override
  public ConstantFoldingReturn visit(final ArrayAccess arrayAccess, final Void parameter) {
    final Identifier identifier = arrayAccess.getIdentifier();
    visitChild(arrayAccess, identifier, parameter);
    final Iterable<Expression> arithmeticExpressions = arrayAccess.getArithmeticExpressions();
    int index = 0;
    for(final Expression arithmeticExpression : arithmeticExpressions) {
      ConstantFoldingReturn constantFoldingReturn = visitChild(arrayAccess, arithmeticExpression, parameter);
      if(constantFoldingReturn != null && constantFoldingReturn.expression != null) {
        arrayAccess.setArithmeticExpression(index, constantFoldingReturn.expression);
      }
      index++;
    }
    return null;
  }
}

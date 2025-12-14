package e2c.frontend.ast.visitors;

import e2c.errors.frontend.types.TypeMismatchException;
import e2c.frontend.ast.*;
import e2c.frontend.semantics.types.*;
import e2c.info.SourcePosition;

public class TypeAnalysis extends BaseASTVisitor<Boolean, Type> {
  private Type expectedReturnType = null;

  public final void analyze(final ASTNode node) {
    node.accept(this, true);
    node.accept(this, false);
  }

  @Override
  public Type visit(final Block block, final Boolean parameter) {
    prolog(block, parameter);

    final Iterable<VariableDeclaration> variableDeclarations = block.getVariableDeclarations();
    for(final VariableDeclaration variableDeclaration : variableDeclarations) {
      visitChild(block, variableDeclaration, parameter);
    }

    Type blockType = null;

    final Iterable<Statement> statements = block.getStatements();
    for(final Statement statement : statements) {
      Type statementType = visitChild(block, statement, parameter);
      if(statement instanceof ReturnStatement) {
        if(blockType == null) {
          blockType = statementType;
        } else {
          if(blockType != statementType) {
            throw new TypeMismatchException(block.getSourcePosition(), "Check: return-Anweisungen müssen einheitlichen Rückgabetyp haben.");
          }
        }
      }
    }

    epilog(block, parameter);

    return blockType;
  }

  @Override
  public Type visit(final ArrayTypeName arrayTypeName, final Boolean parameter) {
    prolog(arrayTypeName, parameter);

    final TypeName baseTypeName = arrayTypeName.getBaseTypeName();
    PrimitiveType baseTypeNameType = (PrimitiveType) visitChild(arrayTypeName, baseTypeName, parameter);

    ArrayType arrayTypeNameType = new ArrayType(baseTypeNameType);

    final Iterable<Expression> lengthExpressions = arrayTypeName.getSizeExpressions();
    for(final Expression lengthExpression : lengthExpressions) {
      visitChild(arrayTypeName, lengthExpression, parameter);
    }

    epilog(arrayTypeName, parameter);

    arrayTypeName.setType(arrayTypeNameType);

    return arrayTypeNameType;
  }

  @Override
  public Type visit(final PrimitiveTypeName primitiveTypeName, final Boolean parameter) {
    prolog(primitiveTypeName, parameter);

    epilog(primitiveTypeName, parameter);

    if(primitiveTypeName.getStringRepresentation().equals(PrimitiveType.IntType.getStringRepresentation())) {
      primitiveTypeName.setType(PrimitiveType.IntType);
    } else if(primitiveTypeName.getStringRepresentation().equals(PrimitiveType.RealType.getStringRepresentation())) {
      primitiveTypeName.setType(PrimitiveType.RealType);
    } else if(primitiveTypeName.getStringRepresentation().equals(PrimitiveType.VoidType.getStringRepresentation())) {
      primitiveTypeName.setType(PrimitiveType.VoidType);
    } else {
      primitiveTypeName.setType(PrimitiveType.BoolType);
    }
    return primitiveTypeName.getType();
  }

  @Override
  public Type visit(final AssignStatement assignStatement, final Boolean parameter) {
    prolog(assignStatement, parameter);

    final Expression leftHandSide = assignStatement.getLeftHandSide();
    Type leftHandSideType = visitChild(assignStatement, leftHandSide, parameter);

    final Expression rightHandSide = assignStatement.getRightHandSide();
    Type rightHandSideType = visitChild(assignStatement, rightHandSide, parameter);

    if(leftHandSideType != rightHandSideType) {
      if(!(leftHandSideType == PrimitiveType.RealType && rightHandSideType == PrimitiveType.IntType)) {
        throw new TypeMismatchException(assignStatement.getSourcePosition(), "Check: In Zuweisungen muss Art des Symbols überprüft werden.");
      }
      PrimitiveTypeName primitiveTypeName = new PrimitiveTypeName(rightHandSide.getSourceRange(), PrimitiveType.RealType.getStringRepresentation());
      primitiveTypeName.setType(PrimitiveType.RealType);
      TypeCast typeCast = new TypeCast(rightHandSide.getSourceRange(), rightHandSide, primitiveTypeName);
      typeCast.setType(PrimitiveType.RealType);
      assignStatement.setRightHandSide(typeCast);
    }

    epilog(assignStatement, parameter);

    return leftHandSideType;
  }

  @Override
  public Type visit(final FunctionCallStatement functionCallStatement, final Boolean parameter) {
    prolog(functionCallStatement, parameter);

    final FunctionCall functionCall = functionCallStatement.getFunctionCall();
    Type functionCallType = visitChild(functionCallStatement, functionCall, parameter);

    epilog(functionCallStatement, parameter);

    return functionCallType;
  }

  @Override
  public Type visit(final IfStatement ifStatement, final Boolean parameter) {
    prolog(ifStatement, parameter);

    final Expression condition = ifStatement.getCondition();
    visitChild(ifStatement, condition, parameter);

    final Block thenBlock = ifStatement.getThenBlock();
    Type blockType = visitChild(ifStatement, thenBlock, parameter);

    if(ifStatement.hasElseBlock()) {
      final Block elseBlock = ifStatement.getElseBlock();
      visitChild(ifStatement, elseBlock, parameter);
    }

    epilog(ifStatement, parameter);

    return blockType;
  }

  @Override
  public Type visit(final ReturnStatement returnStatement, final Boolean parameter) {
    prolog(returnStatement, parameter);

    Type returnValueType = PrimitiveType.VoidType;

    if(returnStatement.hasReturnValue()) {
      final Expression returnValue = returnStatement.getReturnValue();
      returnValueType = visitChild(returnStatement, returnValue, parameter);
      if(expectedReturnType != returnValueType) {
        if(!(expectedReturnType == PrimitiveType.RealType && returnValueType == PrimitiveType.IntType)) {
          throw new TypeMismatchException(returnValue.getSourcePosition(), "Check: return-Anweisungen müssen zum Rückgabetyp passen.");
        }
        PrimitiveTypeName primitiveTypeName = new PrimitiveTypeName(returnValue.getSourceRange(), PrimitiveType.RealType.getStringRepresentation());
        primitiveTypeName.setType(PrimitiveType.RealType);
        TypeCast typeCast = new TypeCast(returnValue.getSourceRange(), returnValue, primitiveTypeName);
        typeCast.setType(PrimitiveType.RealType);
        returnStatement.setReturnValue(typeCast);
      }
    } else {
      if(expectedReturnType != returnValueType) {
        throw new TypeMismatchException(returnStatement.getSourcePosition(), "Check: return-Anweisungen müssen zum Rückgabetyp passen.");
      }
    }

    epilog(returnStatement, parameter);

    return returnValueType;
  }

  @Override
  public Type visit(final TypeCast typeCast, final Boolean parameter) {
    prolog(typeCast, parameter);

    final TypeName targetTypeName = typeCast.getTargetTypeName();
    Type targetTypeNameType = visitChild(typeCast, targetTypeName, parameter);

    final Expression castedExpression = typeCast.getCastedExpression();
    Type castedExpressionType = visitChild(typeCast, castedExpression, parameter);

    if(!(castedExpressionType.canBeCastedTo(targetTypeNameType))) {
      throw new TypeMismatchException(typeCast.getSourcePosition(), "Check: " + castedExpressionType.toString() + " kann nicht implizit in einen " + targetTypeNameType.toString() + " konvertiert werden.");
    }

    epilog(typeCast, parameter);

    typeCast.setType(targetTypeNameType);

    return typeCast.getType();
  }

  @Override
  public Type visit(final Constant constant, final Boolean parameter) {
    prolog(constant, parameter);

    epilog(constant, parameter);

    constant.setType(constant.getInferredType());

    return constant.getType();
  }

  @Override
  public Type visit(final Identifier identifier, final Boolean parameter) {
    prolog(identifier, parameter);

    identifier.setType(identifier.getSymbol().getType());

    epilog(identifier, parameter);

    return identifier.getType();
  }

  @Override
  public Type visit(final FunctionCall functionCall, final Boolean parameter) {
    prolog(functionCall, parameter);

    final Identifier functionName = functionCall.getFunctionName();
    Type functionNameType = visitChild(functionCall, functionName, parameter);

    if(!(functionNameType instanceof FunctionType)) {
      throw new TypeMismatchException(functionCall.getSourcePosition(), "Check: Funktionsaufrufe nur auf Funktionssymbole.");
    }

    FunctionType functionType = (FunctionType) functionNameType;

    if(functionType.getNumberOfParameters() != functionCall.getNumberOfArguments()) {
      throw new TypeMismatchException(functionCall.getSourcePosition(), "Check: Funktionen müssen mit der richtigen Anzahl an Argumenten aufgerufen werden.");
    }

    int index = 0;
    final Iterable<Expression> arguments = functionCall.getArguments();
    for(final Expression argument : arguments) {
      Type parameterType = functionType.getParameterTypes().get(index);
      Type argumentType = visitChild(functionCall, argument, parameter);
      if(parameterType != argumentType) {
        if(!(parameterType == PrimitiveType.RealType && argumentType == PrimitiveType.IntType)) {
          throw new TypeMismatchException(functionCall.getSourcePosition(), "Check: Funktionen müssen mit den richtigen Argumenten aufgerufen werden.");
        }
        PrimitiveTypeName primitiveTypeName = new PrimitiveTypeName(argument.getSourceRange(), PrimitiveType.RealType.getStringRepresentation());
        primitiveTypeName.setType(PrimitiveType.RealType);
        TypeCast typeCast = new TypeCast(argument.getSourceRange(), argument, primitiveTypeName);
        typeCast.setType(PrimitiveType.RealType);
        functionCall.setArgument(index, typeCast);
      }
      index++;
    }

    epilog(functionCall, parameter);

    functionCall.setType(functionType.getReturnType());

    return functionCall.getType();
  }

  @Override
  public Type visit(final BinaryExpression binaryExpression, final Boolean parameter) {
    prolog(binaryExpression, parameter);

    final Expression leftOperand = binaryExpression.getLeftOperand();
    Type leftOperandType = visitChild(binaryExpression, leftOperand, parameter);

    final Expression rightOperand = binaryExpression.getRightOperand();
    Type rightOperandType = visitChild(binaryExpression, rightOperand, parameter);

    if(!(leftOperandType instanceof PrimitiveType && rightOperandType instanceof PrimitiveType)) {
      throw new TypeMismatchException(binaryExpression.getSourcePosition(), "Check: Die beiden Operanden müssen einen primitiven Typ haben.");
    }
    if(binaryExpression.isLogicalExpression()) {
      if(!(leftOperandType == PrimitiveType.BoolType && rightOperandType == PrimitiveType.BoolType) ) {
        throw new TypeMismatchException(binaryExpression.getSourcePosition(), "Check: Die beiden Operanden eines logischen Ausdrucks müssen vom Typ Boolean sein.");
      }
    }
    if(leftOperandType != rightOperandType) {
      if(leftOperandType == PrimitiveType.RealType && rightOperandType == PrimitiveType.IntType) {
        PrimitiveTypeName primitiveTypeName = new PrimitiveTypeName(rightOperand.getSourceRange(), PrimitiveType.RealType.getStringRepresentation());
        primitiveTypeName.setType(PrimitiveType.RealType);
        TypeCast typeCast = new TypeCast(rightOperand.getSourceRange(), rightOperand, primitiveTypeName);
        typeCast.setType(PrimitiveType.RealType);
        binaryExpression.setRightOperand(typeCast);
      } else if(leftOperandType == PrimitiveType.IntType && rightOperandType == PrimitiveType.RealType) {
        PrimitiveTypeName primitiveTypeName = new PrimitiveTypeName(leftOperand.getSourceRange(), PrimitiveType.RealType.getStringRepresentation());
        primitiveTypeName.setType(PrimitiveType.RealType);
        TypeCast typeCast = new TypeCast(leftOperand.getSourceRange(), leftOperand, primitiveTypeName);
        typeCast.setType(PrimitiveType.RealType);
        binaryExpression.setLeftOperand(typeCast);
      } else {
        throw new TypeMismatchException(binaryExpression.getSourcePosition(), "Check: " + leftOperandType.toString() + " können nicht " + rightOperandType.toString() + " konvertiert werden.");
      }
    }

    epilog(binaryExpression, parameter);

    if(binaryExpression.isArithmeticExpression()) {
      binaryExpression.setType(binaryExpression.getLeftOperand().getType());
    } else {
      binaryExpression.setType(PrimitiveType.BoolType);
    }

    return binaryExpression.getType();
  }

  private Type intOrReal(SourcePosition sourcePosition, String parameter) {
    if(!(parameter.equals(PrimitiveType.IntType.toString()) || parameter.equals(PrimitiveType.RealType.toString())))
      throw new TypeMismatchException(sourcePosition, "Check: Parameter- und Rückgabetypen müssen primitiv sein!");
    return parameter.equals(PrimitiveType.IntType.toString()) ? PrimitiveType.IntType : PrimitiveType.RealType;
  }

  @Override
  public Type visit(final FunctionDeclaration functionDeclaration, final Boolean parameter) {
    if(parameter) {
      if(functionDeclaration.isVoid()) {
        functionDeclaration.getSymbol().setType(new FunctionType(PrimitiveType.VoidType));
      } else {
        assert functionDeclaration.getReturnTypeName() != null;
        functionDeclaration.getReturnTypeName().setType(
          intOrReal(functionDeclaration.getSourcePosition(), functionDeclaration.getReturnTypeName().toString())
        );
        functionDeclaration.getSymbol().setType(new FunctionType(functionDeclaration.getReturnTypeName().getType()));
      }
      final Iterable<ParameterDeclaration> parameterDeclarations = functionDeclaration.getParameterDeclarations();
      for(ParameterDeclaration parameterDeclaration : parameterDeclarations) {
        parameterDeclaration.getTypeName().setType(
          intOrReal(parameterDeclaration.getSourcePosition(), parameterDeclaration.getTypeName().toString())
        );
        parameterDeclaration.getIdentifier().getSymbol().setType(parameterDeclaration.getTypeName().getType());
        FunctionType functionType = (FunctionType) functionDeclaration.getSymbol().getType();
        functionType.addParameterType(parameterDeclaration.getIdentifier().getSymbol().getType());
      }
    } else {
      expectedReturnType = ((FunctionType) functionDeclaration.getSymbol().getType()).getReturnType();

      FunctionType functionType = (FunctionType) functionDeclaration.getSymbol().getType();

      prolog(functionDeclaration, parameter);

      final Identifier functionName = functionDeclaration.getFunctionName();
      visitChild(functionDeclaration, functionName, parameter);

      if(functionName.getName().equals("main") && functionDeclaration.getNumberOfParameters() > 0) {
        throw new TypeMismatchException(functionDeclaration.getSourcePosition(), "Check: main darf keine Parameter haben.");
      }

      final Iterable<ParameterDeclaration> parameterDeclarations = functionDeclaration.getParameterDeclarations();
      for(final ParameterDeclaration parameterDeclaration : parameterDeclarations) {
        visitChild(functionDeclaration, parameterDeclaration, parameter);
      }

      Type returnType = PrimitiveType.VoidType;

      if(!functionDeclaration.isVoid()) {
        final TypeName returnTypeName = functionDeclaration.getReturnTypeName();
        returnType = visitChild(functionDeclaration, returnTypeName, parameter);
      }

      final Block functionBody = functionDeclaration.getFunctionBody();
      Type functionBodyType = visitChild(functionDeclaration, functionBody, parameter);

      if(functionBodyType != null && returnType != functionBodyType) {
        throw new TypeMismatchException(functionDeclaration.getSourcePosition(), "Check: return-Anweisungen müssen zum Rückgabetyp passen.");
      }

      epilog(functionDeclaration, parameter);
    }
    return functionDeclaration.getSymbol().getType();
  }

  @Override
  public Type visit(final ParameterDeclaration parameterDeclaration, final Boolean parameter) {
    prolog(parameterDeclaration, parameter);

    final Identifier identifier = parameterDeclaration.getIdentifier();
    visitChild(parameterDeclaration, identifier, parameter);

    final TypeName typeName = parameterDeclaration.getTypeName();
    visitChild(parameterDeclaration, typeName, parameter);

    epilog(parameterDeclaration, parameter);

    return parameterDeclaration.getSymbol().getType();
  }

  @Override
  public Type visit(final VariableDeclaration variableDeclaration, final Boolean parameter) {
    prolog(variableDeclaration, parameter);

    final TypeName typeName = variableDeclaration.getTypeName();
    variableDeclaration.getSymbol().setType(visitChild(variableDeclaration, typeName, parameter));

    if (variableDeclaration.getTypeName() instanceof ArrayTypeName) {
      ArrayTypeName arrayTypeName = (ArrayTypeName) variableDeclaration.getTypeName();
      final Iterable<Expression> lengthExpressions = arrayTypeName.getSizeExpressions();
      for (final Expression lengthExpression : lengthExpressions) {
        if (!(lengthExpression instanceof Constant && ((Constant) lengthExpression).getInferredType() == PrimitiveType.IntType)) {
          throw new TypeMismatchException(lengthExpression.getSourcePosition(), "Check: In ’var a : <type>[<expr>]’ muss <expr> konstant sein.");
        }
        if(((Constant) lengthExpression).getIntValue().toInt() < 0) {
          throw new TypeMismatchException(lengthExpression.getSourcePosition(), "Check: Array muss positive Größe haben.");
        }
        ((ArrayType) arrayTypeName.getType()).addLength(((Constant) lengthExpression).getIntValue());
      }
    }

    final Identifier identifier = variableDeclaration.getIdentifier();
    visitChild(variableDeclaration, identifier, parameter);

    epilog(variableDeclaration, parameter);

    return variableDeclaration.getSymbol().getType();
  }

  @Override
  public Type visit(final WhileStatement whileStatement, final Boolean parameter) {
    prolog(whileStatement, parameter);
    final Expression condition = whileStatement.getCondition();
    visitChild(whileStatement, condition, parameter);
    final Block block = whileStatement.getBlock();
    Type blockType = visitChild(whileStatement, block, parameter);
    epilog(whileStatement, parameter);
    return blockType;
  }

  @Override
  public Type visit(final ArrayAccess arrayAccess, final Boolean parameter) {
    prolog(arrayAccess, parameter);
    final Identifier identifier = arrayAccess.getIdentifier();
    Type identifierType = visitChild(arrayAccess, identifier, parameter);
    if(!(identifierType instanceof ArrayType)) {
      throw new TypeMismatchException(arrayAccess.getSourcePosition(), "Check: ArrayAccess auf einen Array.");
    }
    if(((ArrayType) identifierType).getDimensionality() != arrayAccess.getNumberOfArguments()) {
      throw new TypeMismatchException(arrayAccess.getSourcePosition(), "Check: Anzahl der Index-Ausdrücke muss zur Dimensionalität passen.");
    }
    final Iterable<Expression> arithmeticExpressions = arrayAccess.getArithmeticExpressions();
    for(final Expression arithmeticExpression : arithmeticExpressions) {
      Type arithmeticExpressionType = visitChild(arrayAccess, arithmeticExpression, parameter);
      if(arithmeticExpressionType != PrimitiveType.IntType) {
        throw new TypeMismatchException(arrayAccess.getSourcePosition(), "Check: Alle Index-Ausdrücke müssen Typ int tragen.");
      }
    }
    epilog(arrayAccess, parameter);
    arrayAccess.setType(((ArrayType) identifierType).getBaseType());
    return arrayAccess.getType();
  }
}

package e2c.frontend.ast.visitors;

import e2c.frontend.ast.*;
import e2c.frontend.semantics.types.*;
import e2c.frontend.semantics.values.*;
import e2c.middleend.ir.*;

import java.util.ArrayList;
import java.util.List;

public class IRGenerator extends BaseASTVisitor<Boolean, IROperand> {
  private IRProgram irProgram;
  private IRFunction irFunction;
  private IRInstruction.LABEL T;
  private IRInstruction.LABEL F;

  public final IRProgram analyze(final ASTNode node) {
    node.accept(this, true);
    node.accept(this, false);
    return irProgram;
  }

  @Override
  public IROperand visit(final Program program, final Boolean parameter) {
    prolog(program, parameter);
    if(parameter) {
      irProgram = new IRProgram(program.getSourceInfo());
    }
    for(final Declaration declaration : program.getDeclarations()) {
      if(parameter && declaration instanceof VariableDeclaration || !parameter && declaration instanceof FunctionDeclaration) {
        visitChild(program, declaration, parameter);
      }
    }
    return epilog(program, parameter);
  }

  @Override
  public IROperand visit(final AssignStatement assignStatement, final Boolean parameter) {
    prolog(assignStatement, parameter);
    IROperand right = visitChild(assignStatement, assignStatement.getRightHandSide(), false);
    IROperand left = visitChild(assignStatement, assignStatement.getLeftHandSide(), true);
    if(assignStatement.getLeftHandSide() instanceof ArrayAccess) {
      irFunction.getInstructions().append(new IRInstruction.STORE((IRVariable)((ArrayAccess) assignStatement.getLeftHandSide()).getIdentifier().getSymbol().getIROperand(), left, right));
    } else {
      irFunction.getInstructions().append(new IRInstruction.MOV((IRVariable) left, right));
    }
    return epilog(assignStatement, parameter);
  }

  @Override
  public IROperand visit(final IfStatement ifStatement, final Boolean parameter) {
    prolog(ifStatement, parameter);
    IRInstruction.LABEL True = irProgram.createLabel();
    IRInstruction.LABEL False = irProgram.createLabel();
    IRInstruction.LABEL End = irProgram.createLabel();
    T = True;
    F = False;
    visitChild(ifStatement, ifStatement.getCondition(), parameter);
    irFunction.getInstructions().append(True);
    visitChild(ifStatement, ifStatement.getThenBlock(), parameter);
    irFunction.getInstructions().append(new IRInstruction.JMP(End));
    irFunction.getInstructions().append(False);
    if(ifStatement.hasElseBlock()) {
      visitChild(ifStatement, ifStatement.getElseBlock(), parameter);
    }
    irFunction.getInstructions().append(End);
    return epilog(ifStatement, parameter);
  }

  @Override
  public IROperand visit(final ReturnStatement returnStatement, final Boolean parameter) {
    prolog(returnStatement, parameter);
    IRInstruction.RET ret = new IRInstruction.RET();
    if(returnStatement.hasReturnValue()) {
      IROperand irOperand = visitChild(returnStatement, returnStatement.getReturnValue(), parameter);
      ret.setReturnValue(irOperand);
    }
    irFunction.getInstructions().append(ret);
    return epilog(returnStatement, parameter);
  }

  @Override
  public IROperand visit(final TypeCast typeCast, final Boolean parameter) {
    IRVariable targetVariable = irFunction.createVirtualRegister(typeCast.getType());
    prolog(typeCast, parameter);
    visitChild(typeCast, typeCast.getTargetTypeName(), parameter);
    IROperand irOperand = visitChild(typeCast, typeCast.getCastedExpression(), parameter);
    if(typeCast.getType() == PrimitiveType.IntType) {
      irFunction.getInstructions().append(new IRInstruction.R2I(targetVariable, irOperand));
    } else {
      irFunction.getInstructions().append(new IRInstruction.I2R(targetVariable, irOperand));
    }
    epilog(typeCast, parameter);
    return targetVariable;
  }

  @Override
  public IROperand visit(final Constant constant, final Boolean parameter) {
    prolog(constant, parameter);
    epilog(constant, parameter);
    if(constant.getType() == PrimitiveType.IntType) {
      return new IRIntConstant(constant.getIntValue());
    } else {
      return new IRRealConstant(constant.getRealValue());
    }
  }

  @Override
  public IROperand visit(final Identifier identifier, final Boolean parameter) {
    prolog(identifier, parameter);
    epilog(identifier, parameter);
    return identifier.getSymbol().getIROperand();
  }

  @Override
  public IROperand visit(final FunctionCall functionCall, final Boolean parameter) {
    IRVariable targetVariable = null;
    if(functionCall.getType() != PrimitiveType.VoidType) {
      targetVariable = irFunction.createVirtualRegister(functionCall.getType());
    }
    prolog(functionCall, parameter);
    visitChild(functionCall, functionCall.getFunctionName(), parameter);
    List<IROperand> arguments = new ArrayList<>();
    for(final Expression argument : functionCall.getArguments()) {
      arguments.add(visitChild(functionCall, argument, parameter));
    }
    irFunction.getInstructions().append(new IRInstruction.CALL(targetVariable, functionCall.getFunctionName().getName(), functionCall.getType(), arguments));
    epilog(functionCall, parameter);
    return targetVariable;
  }

  @Override
  public IROperand visit(final BinaryExpression binaryExpression, final Boolean parameter) {
    IRVariable targetVariable = irFunction.createVirtualRegister(binaryExpression.getType());
    IRInstruction.LABEL True = T;
    IRInstruction.LABEL False = F;
    prolog(binaryExpression, parameter);
    if(binaryExpression.getOperator() == BinaryExpression.BinaryOperator.AND) {
      T = irProgram.createLabel();
    } else if(binaryExpression.getOperator() == BinaryExpression.BinaryOperator.OR) {
      F = irProgram.createLabel();
    }
    IROperand leftOperand = visitChild(binaryExpression, binaryExpression.getLeftOperand(), parameter);
    if(binaryExpression.getOperator() == BinaryExpression.BinaryOperator.AND) {
      irFunction.getInstructions().append(T);
      T = True;
    } else if(binaryExpression.getOperator() == BinaryExpression.BinaryOperator.OR) {
      irFunction.getInstructions().append(F);
      F = False;
    }
    IROperand rightOperand = visitChild(binaryExpression, binaryExpression.getRightOperand(), parameter);
    if(binaryExpression.isArithmeticExpression()) {
      switch(binaryExpression.getOperator()) {
        case PLUS:
          irFunction.getInstructions().append(new IRInstruction.ADD(targetVariable, leftOperand, rightOperand));
          break;
        case MINUS:
          irFunction.getInstructions().append(new IRInstruction.SUB(targetVariable, leftOperand, rightOperand));
          break;
        case MUL:
          irFunction.getInstructions().append(new IRInstruction.MUL(targetVariable, leftOperand, rightOperand));
          break;
        case DIV:
          irFunction.getInstructions().append(new IRInstruction.DIV(targetVariable, leftOperand, rightOperand));
          break;
      }
    } else if(binaryExpression.isCompareExpression()){
      switch(binaryExpression.getOperator()) {
        case EQUALS:
          irFunction.getInstructions().append(new IRInstruction.JEQ(True, leftOperand, rightOperand));
          break;
        case NOT_EQUALS:
          irFunction.getInstructions().append(new IRInstruction.JNE(True, leftOperand, rightOperand));
          break;
        case LESS:
          irFunction.getInstructions().append(new IRInstruction.JLT(True, leftOperand, rightOperand));
          break;
        case LESS_EQUALS:
          irFunction.getInstructions().append(new IRInstruction.JLE(True, leftOperand, rightOperand));
          break;
        case GREATER:
          irFunction.getInstructions().append(new IRInstruction.JGT(True, leftOperand, rightOperand));
          break;
        case GREATER_EQUALS:
          irFunction.getInstructions().append(new IRInstruction.JGE(True, leftOperand, rightOperand));
          break;
      }
      irFunction.getInstructions().append(new IRInstruction.JMP(False));
    }
    epilog(binaryExpression, parameter);
    return targetVariable;
  }

  @Override
  public IROperand visit(final FunctionDeclaration functionDeclaration, final Boolean parameter) {
    prolog(functionDeclaration, parameter);
    irFunction = new IRFunction(functionDeclaration.getSymbol().getName(),((FunctionType) functionDeclaration.getSymbol().getType()).getReturnType());
    irProgram.addFunction(irFunction);
    visitChild(functionDeclaration, functionDeclaration.getFunctionName(), parameter);
    for(final ParameterDeclaration parameterDeclaration :
            functionDeclaration.getParameterDeclarations()) {
      visitChild(functionDeclaration, parameterDeclaration, parameter);
    }
    if(!functionDeclaration.isVoid()) {
      visitChild(functionDeclaration, functionDeclaration.getReturnTypeName(), parameter);
    }
    visitChild(functionDeclaration, functionDeclaration.getFunctionBody(), parameter);
    if(!(irFunction.getInstructions().getLastInstruction() instanceof IRInstruction.RET)) {
      if(((FunctionType) functionDeclaration.getSymbol().getType()).getReturnType() == PrimitiveType.IntType) {
        irFunction.getInstructions().append(new IRInstruction.RET(new IRIntConstant(IntValue.ZERO)));
      } else if(((FunctionType) functionDeclaration.getSymbol().getType()).getReturnType() == PrimitiveType.RealType) {
        irFunction.getInstructions().append(new IRInstruction.RET(new IRRealConstant(RealValue.ZERO)));
      } else {
        irFunction.getInstructions().append(new IRInstruction.RET());
      }
    }
    return epilog(functionDeclaration, parameter);
  }

  @Override
  public IROperand visit(final ParameterDeclaration parameterDeclaration, final Boolean parameter) {
    prolog(parameterDeclaration, parameter);
    parameterDeclaration.getSymbol().setIROperand(irFunction.createParameter(parameterDeclaration.getSymbol().getName(), parameterDeclaration.getSymbol().getType()));
    visitChild(parameterDeclaration, parameterDeclaration.getIdentifier(), parameter);
    visitChild(parameterDeclaration, parameterDeclaration.getTypeName(), parameter);
    return epilog(parameterDeclaration, parameter);
  }

  @Override
  public IROperand visit(final VariableDeclaration variableDeclaration, final Boolean parameter) {
    prolog(variableDeclaration, parameter);
    if(parameter) {
      variableDeclaration.getSymbol().setIROperand(new IRVariable(variableDeclaration.getSymbol().getName(), variableDeclaration.getSymbol().getType(), true));
      irProgram.addGlobalVariable((IRVariable) variableDeclaration.getSymbol().getIROperand());
    } else {
      variableDeclaration.getSymbol().setIROperand(irFunction.createLocalVariable(variableDeclaration.getSymbol().getName(), variableDeclaration.getSymbol().getType()));
    }
    visitChild(variableDeclaration, variableDeclaration.getIdentifier(), parameter);
    visitChild(variableDeclaration, variableDeclaration.getTypeName(), parameter);
    return epilog(variableDeclaration, parameter);
  }

  @Override
  public IROperand visit(final WhileStatement whileStatement, final Boolean parameter) {
    prolog(whileStatement, parameter);
    IRInstruction.LABEL True = irProgram.createLabel();
    IRInstruction.LABEL False = irProgram.createLabel();
    T = True;
    F = False;
    visitChild(whileStatement, whileStatement.getCondition(), parameter);
    irFunction.getInstructions().append(True);
    visitChild(whileStatement, whileStatement.getBlock(), parameter);
    T = True;
    F = False;
    visitChild(whileStatement, whileStatement.getCondition(), parameter);
    irFunction.getInstructions().append(False);
    return epilog(whileStatement, parameter);
  }

  @Override
  public IROperand visit(final ArrayAccess arrayAccess, final Boolean parameter) {
    IRVariable targetVariable = null;
    prolog(arrayAccess, parameter);
    visitChild(arrayAccess, arrayAccess.getIdentifier(), false);
    List<IntValue> lengths =((ArrayType) arrayAccess.getIdentifier().getSymbol().getType()).getLengths();
    int idx = 0;
    for(final Expression arithmeticExpression :
            arrayAccess.getArithmeticExpressions()) {
      IROperand irOperand = visitChild(arrayAccess, arithmeticExpression, false);
      int dim = 1;
      for(int i = idx + 1; i < lengths.size(); i++) {
        dim *= lengths.get(i).toInt();
      }
      IRIntConstant irIntConstant = new IRIntConstant(new IntValue(dim));
      IRVariable irVariable = irFunction.createVirtualRegister(PrimitiveType.IntType);
      irFunction.getInstructions().append(new IRInstruction.MUL(irVariable, irOperand, irIntConstant));
      if(idx == 0) {
        targetVariable = irVariable;
      } else {
        irFunction.getInstructions().append(new IRInstruction.ADD(targetVariable, targetVariable, irVariable));
      }
      idx++;
    }
    epilog(arrayAccess, parameter);
    if(parameter) {
      return targetVariable;
    } else {
      IRVariable irVariable = irFunction.createVirtualRegister(arrayAccess.getType());
      irFunction.getInstructions().append(new IRInstruction.LOAD(irVariable,(IRVariable) arrayAccess.getIdentifier().getSymbol().getIROperand(), targetVariable));
      return irVariable;
    }
  }
}

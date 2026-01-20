package e2c.frontend.ast.visitors;

import e2c.frontend.ast.*;
import e2c.frontend.semantics.symbols.*;

public class NameAnalysis extends BaseASTVisitor<Boolean, Void> {
  private final SymbolStack symbolStack;

  public NameAnalysis(boolean runtime) {
    symbolStack = SymbolTableFactory.createSymbolStack(runtime);
  }

  public final void analyze(final ASTNode node) {
    node.accept(this, true);
    node.accept(this, false);
  }

  @Override
  public Void visit(final Block block, final Boolean parameter) {
    symbolStack.enterScope();
    super.visit(block, false);
    symbolStack.leaveScope();
    return null;
  }

  @Override
  public Void visit(final Identifier identifier, final Boolean parameter) {
    identifier.setSymbol(symbolStack.lookupSymbol(identifier.getName(), identifier.getSourcePosition()));
    super.visit(identifier, parameter);
    return null;
  }

  @Override
  public Void visit(final FunctionDeclaration functionDeclaration, final Boolean parameter) {
    if(parameter) {
      functionDeclaration.setSymbol(new FunctionSymbol(functionDeclaration.getIdentifier().getName(), functionDeclaration));
      symbolStack.putSymbol(functionDeclaration.getSymbol());
    } else {
      symbolStack.enterScope();
      super.visit(functionDeclaration, false);
      symbolStack.leaveScope();
    }
    return null;
  }

  @Override
  public Void visit(final ParameterDeclaration parameterDeclaration, final Boolean parameter) {
    parameterDeclaration.setSymbol(new VariableSymbol(parameterDeclaration.getIdentifier().getName(), parameterDeclaration, VariableSymbol.Scope.PARAMETER_SCOPE));
    symbolStack.putSymbol(parameterDeclaration.getSymbol());
    super.visit(parameterDeclaration, false);
    return null;
  }

  @Override
  public Void visit(final VariableDeclaration variableDeclaration, final Boolean parameter) {
    if(parameter) {
      variableDeclaration.setSymbol(new VariableSymbol(variableDeclaration.getIdentifier().getName(), variableDeclaration, VariableSymbol.Scope.GLOBAL_SCOPE));
      symbolStack.putSymbol(variableDeclaration.getSymbol());
    } else {
      if(symbolStack.hasScope()) {
        variableDeclaration.setSymbol(new VariableSymbol(variableDeclaration.getIdentifier().getName(), variableDeclaration, VariableSymbol.Scope.LOCAL_SCOPE));
        symbolStack.putSymbol(variableDeclaration.getSymbol());
      }
      super.visit(variableDeclaration, false);
    }
    return null;
  }
}

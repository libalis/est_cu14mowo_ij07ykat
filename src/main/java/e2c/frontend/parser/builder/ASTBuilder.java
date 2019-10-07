package e2c.frontend.parser.builder;

import e2c.antlr.E2Lexer;
import e2c.antlr.E2Visitor;
import e2c.frontend.ast.ASTNode;
import e2c.frontend.ast.ArrayTypeName;
import e2c.frontend.ast.AssignStatement;
import e2c.frontend.ast.BinaryExpression;
import e2c.frontend.ast.Block;
import e2c.frontend.ast.Constant;
import e2c.frontend.ast.Declaration;
import e2c.frontend.ast.Expression;
import e2c.frontend.ast.FunctionCall;
import e2c.frontend.ast.FunctionCallStatement;
import e2c.frontend.ast.FunctionDeclaration;
import e2c.frontend.ast.Identifier;
import e2c.frontend.ast.IfStatement;
import e2c.frontend.ast.PrimitiveTypeName;
import e2c.frontend.ast.Program;
import e2c.frontend.ast.Statement;
import e2c.frontend.ast.TypeCast;
import e2c.frontend.ast.TypeName;
import e2c.frontend.ast.VariableDeclaration;
import e2c.info.SourceInfo;
import e2c.info.SourcePosition;
import e2c.info.SourceRange;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.List;

import static e2c.antlr.E2Parser.*;

/**
 * Converts ANTLR's concrete syntax tree to our own abstract syntax tree (AST).
 */
public final class ASTBuilder implements E2Visitor<ASTNode> {

  private final SourceInfo sourceInfo;

  /**
   * Creates a new instance.
   */
  public ASTBuilder() {
    this.sourceInfo = null;
  }

  /**
   * Creates a new instance.
   *
   * @param sourceInfo information about the input program
   */
  public ASTBuilder(final SourceInfo sourceInfo) {
    this.sourceInfo = sourceInfo;
  }

  // ================================================

  @Override
  public final ASTNode visit(final ParseTree parseTree) {
    return parseTree.accept(this);
  }

  @Override
  public final ASTNode visitTerminal(final TerminalNode terminalNode) {
    return terminalNode.accept(this);
  }

  @Override
  public final ASTNode visitChildren(final RuleNode ruleNode) {
    return ruleNode.accept(this);
  }

  @Override
  public final ASTNode visitErrorNode(final ErrorNode errorNode) {
    return errorNode.accept(this);
  }

  // ================================================

  private final BinaryExpression.BinaryOperator getBinaryOperatorFromToken(final Token token) {
    final int tokenType = token.getType();
    switch (tokenType) {
      case E2Lexer.AND:
        return BinaryExpression.BinaryOperator.AND;
      case E2Lexer.OR:
        return BinaryExpression.BinaryOperator.OR;
      case E2Lexer.PLUS:
        return BinaryExpression.BinaryOperator.PLUS;
      case E2Lexer.MINUS:
        return BinaryExpression.BinaryOperator.MINUS;
      case E2Lexer.STAR:
        return BinaryExpression.BinaryOperator.MUL;
      case E2Lexer.SLASH:
        return BinaryExpression.BinaryOperator.DIV;
      case E2Lexer.EQUALS:
        return BinaryExpression.BinaryOperator.EQUALS;
      case E2Lexer.NOT_EQUALS:
        return BinaryExpression.BinaryOperator.NOT_EQUALS;
      case E2Lexer.LESS:
        return BinaryExpression.BinaryOperator.LESS;
      case E2Lexer.LESS_EQUALS:
        return BinaryExpression.BinaryOperator.LESS_EQUALS;
      case E2Lexer.GREATER:
        return BinaryExpression.BinaryOperator.GREATER;
      case E2Lexer.GREATER_EQUALS:
        return BinaryExpression.BinaryOperator.GREATER_EQUALS;
      default:
        throw new RuntimeException("unknown binary operator: " + token.getText());
    }
  }

  private final SourceRange getSourceRange(final ParserRuleContext ruleContext) {
    final Token startToken = ruleContext.getStart();
    final Token stopToken = ruleContext.getStop();

    final SourcePosition begin = new SourcePosition(startToken.getLine(),
        startToken.getCharPositionInLine());
    final SourcePosition end = new SourcePosition(stopToken.getLine(),
        stopToken.getCharPositionInLine() + stopToken.getText().length() - 1);

    return new SourceRange(begin, end);
  }


  // ================================================

  /**
   * Converts ANTLR's concrete syntax tree to our own AST structure.
   *
   * @param context ANTLR's parsing context
   * @return        the abstract syntax tree
   */
  public final Program buildAST(final ProgramContext context) {
    return visitProgram(context);
  }

  @Override
  public final Program visitProgram(final ProgramContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Program program = new Program(sourceRange, this.sourceInfo);

    final List<GlobalDeclarationContext> globalDeclarationContexts = context.globalDeclaration();
    for (final GlobalDeclarationContext globalDeclarationContext : globalDeclarationContexts) {
      final Declaration declaration = (Declaration) visit(globalDeclarationContext);
      program.addDeclaration(declaration);
    }

    return program;
  }

  @Override
  public final VariableDeclaration visitGlobalDeclarationAlternativeVariable(
      final GlobalDeclarationAlternativeVariableContext context) {
    return (VariableDeclaration) visit(context.variableDeclaration());
  }

  @Override
  public final FunctionDeclaration visitGlobalDeclarationAlternativeFunction(
      final GlobalDeclarationAlternativeFunctionContext context) {
    return (FunctionDeclaration) visit(context.functionDeclaration());
  }

  @Override
  public final VariableDeclaration visitVariableDeclaration(
      final VariableDeclarationContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Identifier identifier = (Identifier) visit(context.identifier());
    final TypeName typeName = (TypeName) visit(context.typeName());

    return new VariableDeclaration(sourceRange, identifier, typeName);
  }

  @Override
  public final FunctionDeclaration visitFunctionDeclaration(
      final FunctionDeclarationContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Identifier functionName = (Identifier) visit(context.identifier());
    final TypeName returnType;
    {
      final TypeNameContext typeNameContext = context.typeName();
      if (typeNameContext != null) {
        returnType = (TypeName) visit(typeNameContext);
      } else {
        returnType = TypeName.VOID;
      }
    }
    final Block functionBody = (Block) visit(context.block());

    final FunctionDeclaration functionDeclaration =
        new FunctionDeclaration(sourceRange, functionName, returnType, functionBody);

    // TODO visit and add parameter declarations

    return functionDeclaration;
  }

  @Override
  public final TypeName visitTypeName(final TypeNameContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final PrimitiveTypeName baseType = (PrimitiveTypeName) visit(context.primitiveTypeName());

    final List<ArithmeticExpressionContext> lengthExpressionContexts =
        context.arithmeticExpression();

    if (lengthExpressionContexts.size() == 0) {
      return baseType;
    }

    final ArrayTypeName arrayTypeName = new ArrayTypeName(sourceRange, baseType);

    for (final ArithmeticExpressionContext lengthExpressionContext : lengthExpressionContexts) {
      final Expression lengthExpression = (Expression) visit(lengthExpressionContext);
      arrayTypeName.addSizeExpression(lengthExpression);
    }

    return arrayTypeName;
  }

  @Override
  public final PrimitiveTypeName visitPrimitiveTypeName(final PrimitiveTypeNameContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final String typeName = context.getText();

    return new PrimitiveTypeName(sourceRange, typeName);
  }

  @Override
  public final Block visitBlock(final BlockContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Block block = new Block(sourceRange);

    final List<VariableDeclarationContext> variableDeclarationContexts =
        context.variableDeclaration();
    for (final VariableDeclarationContext variableDeclarationContext
        : variableDeclarationContexts) {
      final VariableDeclaration variableDeclaration =
          (VariableDeclaration) visit(variableDeclarationContext);
      block.addVariableDeclaration(variableDeclaration);
    }

    for (final StatementContext statementContext : context.statement()) {
      final Statement statement = (Statement) visit(statementContext);
      block.addStatement(statement);
    }

    return block;
  }

  @Override
  public final FunctionCallStatement visitStatementAlternativeFunctionCall(
      final StatementAlternativeFunctionCallContext context) {
    return (FunctionCallStatement) visit(context.functionCallStatement());
  }

  @Override
  public final AssignStatement visitStatementAlternativeAssign(
      final StatementAlternativeAssignContext context) {
    return (AssignStatement) visit(context.assignStatement());
  }

  @Override
  public final IfStatement visitStatementAlternativeIf(
      final StatementAlternativeIfContext context) {
    return (IfStatement) visit(context.ifStatement());
  }

  @Override
  public final FunctionCallStatement visitFunctionCallStatement(
      final FunctionCallStatementContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final FunctionCall functionCall = (FunctionCall) visit(context.functionCall());

    return new FunctionCallStatement(sourceRange, functionCall);
  }

  @Override
  public final AssignStatement visitAssignStatement(final AssignStatementContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Expression leftHandSide = (Expression) visit(context.leftHandSide);
    final Expression rightHandSide = (Expression) visit(context.rightHandSide);

    return new AssignStatement(sourceRange, leftHandSide, rightHandSide);
  }

  @Override
  public final IfStatement visitIfStatement(final IfStatementContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Expression condition = (Expression) visit(context.condition);
    final Block thenBlock = (Block) visit(context.thenBlock);

    if (context.elseBlock == null) {
      return new IfStatement(sourceRange, condition, thenBlock);
    } else {
      final Block elseBlock = (Block) visit(context.elseBlock);

      return new IfStatement(sourceRange, condition, thenBlock, elseBlock);
    }
  }

  @Override
  public final Identifier visitIdentifier(final IdentifierContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final String name = context.getText();

    return new Identifier(sourceRange, name);
  }

  @Override
  public final Identifier visitLvalueAlternativeIdentifier(
      final LvalueAlternativeIdentifierContext context) {
    return (Identifier) visit(context.identifier());
  }

  @Override
  public final Expression visitConditionalExpression(final ConditionalExpressionContext context) {
    return (Expression) visit(context.orExpression());
  }

  @Override
  public final Expression visitOrExpression(final OrExpressionContext context) {
    Expression orExpression = (Expression) visit(context.leftOperand);

    final List<OrExpressionRestContext> orExpressionRestContexts = context.orExpressionRest();
    for (final OrExpressionRestContext orExpressionRestContext : orExpressionRestContexts) {
      final BinaryExpression rightOperand = (BinaryExpression) visit(orExpressionRestContext);

      rightOperand.setLeftOperand(orExpression);
      // the grammar 'hack' forces us to set the source range correctly afterwards
      rightOperand.getSourceRange().setBegin(orExpression.getSourceRange().getBegin());
      orExpression = rightOperand;
    }

    return orExpression;
  }

  @Override
  public final BinaryExpression visitOrExpressionRest(final OrExpressionRestContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Expression leftOperand = null; // will be set in visitOrExpression
    final Expression rightOperand = (Expression) visit(context.rightOperand);
    final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken(context.operator);

    return new BinaryExpression(sourceRange, operator, leftOperand, rightOperand);
  }

  @Override
  public final Expression visitAndExpression(final AndExpressionContext context) {
    Expression andExpression = (Expression) visit(context.leftOperand);

    final List<AndExpressionRestContext> andExpressionRestContexts = context.andExpressionRest();
    for (final AndExpressionRestContext andExpressionRestContext : andExpressionRestContexts) {
      final BinaryExpression rightOperand = (BinaryExpression) visit(andExpressionRestContext);

      rightOperand.setLeftOperand(andExpression);
      // the grammar 'hack' forces us to set the source range correctly afterwards
      rightOperand.getSourceRange().setBegin(andExpression.getSourceRange().getBegin());
      andExpression = rightOperand;
    }

    return andExpression;
  }

  @Override
  public final BinaryExpression visitAndExpressionRest(final AndExpressionRestContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Expression leftOperand = null; // will be set in visitAndExpression
    final Expression rightOperand = (Expression) visit(context.rightOperand);
    final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken(context.operator);

    return new BinaryExpression(sourceRange, operator, leftOperand, rightOperand);
  }

  @Override
  public final Expression visitCompareExpressionAlternativeCompare(
      final CompareExpressionAlternativeCompareContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Expression leftOperand = (Expression) visit(context.leftOperand);
    final Expression rightOperand = (Expression) visit(context.rightOperand);
    final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken(context.operator);

    return new BinaryExpression(sourceRange, operator, leftOperand, rightOperand);
  }

  @Override
  public final Expression visitCompareExpressionAlternativeParenthesized(
      final CompareExpressionAlternativeParenthesizedContext context) {
    return (Expression) visit(context.expression);
  }

  @Override
  public final Expression visitArithmeticExpression(final ArithmeticExpressionContext context) {
    return (Expression) visit(context.expression);
  }

  @Override
  public final Expression visitAdditiveExpression(final AdditiveExpressionContext context) {
    Expression additiveExpression = (Expression) visit(context.leftOperand);

    final List<AdditiveExpressionRestContext> additiveExpressionRestContexts =
        context.additiveExpressionRest();
    for (final AdditiveExpressionRestContext additiveExpressionRestContext
        : additiveExpressionRestContexts) {
      final BinaryExpression rightOperand = (BinaryExpression) visit(additiveExpressionRestContext);

      rightOperand.setLeftOperand(additiveExpression);
      // the grammar 'hack' forces us to set the source range correctly afterwards
      rightOperand.getSourceRange().setBegin(additiveExpression.getSourceRange().getBegin());
      additiveExpression = rightOperand;
    }

    return additiveExpression;
  }

  @Override
  public final BinaryExpression visitAdditiveExpressionRest(
      final AdditiveExpressionRestContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Expression leftOperand = null; // will be set in visitAdditiveExpression
    final Expression rightOperand = (Expression) visit(context.rightOperand);
    final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken(context.operator);

    return new BinaryExpression(sourceRange, operator, leftOperand, rightOperand);
  }

  @Override
  public final Expression visitMultiplicativeExpression(
      final MultiplicativeExpressionContext context) {
    Expression multiplicativeExpression = (Expression) visit(context.leftOperand);

    final List<MultiplicativeExpressionRestContext> multiplicativeExpressionRestContexts =
        context.multiplicativeExpressionRest();
    for (final MultiplicativeExpressionRestContext multiplicativeExpressionRestContext
        : multiplicativeExpressionRestContexts) {
      final BinaryExpression rightOperand =
          (BinaryExpression) visit(multiplicativeExpressionRestContext);

      rightOperand.setLeftOperand(multiplicativeExpression);
      // the grammar 'hack' forces us to set the source range correctly afterwards
      rightOperand.getSourceRange().setBegin(multiplicativeExpression.getSourceRange().getBegin());
      multiplicativeExpression = rightOperand;
    }

    return multiplicativeExpression;
  }

  @Override
  public final BinaryExpression visitMultiplicativeExpressionRest(
      final MultiplicativeExpressionRestContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Expression leftOperand = null; // will be set in visitMultiplicativeExpression
    final Expression rightOperand = (Expression) visit(context.rightOperand);
    final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken(context.operator);

    return new BinaryExpression(sourceRange, operator, leftOperand, rightOperand);
  }

  @Override
  public final Identifier visitFactorAlternativeVariableAccess(
      final FactorAlternativeVariableAccessContext context) {
    return (Identifier) visit(context.variableAccess());
  }

  @Override
  public final Constant visitFactorAlternativeNumberLiteral(
      final FactorAlternativeNumberLiteralContext context) {
    return (Constant) visit(context.numberLiteral());
  }

  @Override
  public final FunctionCall visitFactorAlternativeFunctionCall(
      final FactorAlternativeFunctionCallContext context) {
    return (FunctionCall) visit(context.functionCall());
  }

  @Override
  public final Expression visitFactorAlternativeParenthesized(
      final FactorAlternativeParenthesizedContext context) {
    return (Expression) visit(context.arithmeticExpression());
  }

  @Override
  public final TypeCast visitFactorAlternativeTypeCast(
      final FactorAlternativeTypeCastContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Expression castedExpression = (Expression) visit(context.arithmeticExpression());

    final PrimitiveTypeName targetType = (PrimitiveTypeName) visit(context.primitiveTypeName());

    return new TypeCast(sourceRange, castedExpression, targetType);
  }

  @Override
  public final Identifier visitVariableAccess(final VariableAccessContext context) {
    return (Identifier) visit(context.identifier());
  }

  @Override
  public final Constant visitNumberLiteral(final NumberLiteralContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final String value = context.value.getText();

    return new Constant(sourceRange, value);
  }

  @Override
  public final FunctionCall visitFunctionCall(final FunctionCallContext context) {
    final SourceRange sourceRange = getSourceRange(context);

    final Identifier functionName = (Identifier) visit(context.functionName);

    final FunctionCall functionCall = new FunctionCall(sourceRange, functionName);

    final List<ArgumentContext> argumentContexts = context.argument();
    for (final ArgumentContext argumentContext : argumentContexts) {
      final Expression argument = (Expression) visit(argumentContext);
      functionCall.addArgument(argument);
    }

    return functionCall;
  }

  @Override
  public final Expression visitArgument(final ArgumentContext context) {
    return (Expression) visit(context.expression);
  }

}

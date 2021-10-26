grammar E2;

@parser::header {
  import e2c.frontend.ast.*;
  import e2c.info.SourceInfo;
  import e2c.info.SourcePosition;
  import e2c.info.SourceRange;
}

/*
 * NOTE: The Antlr runtime system instantiates the class e2c.frontend.parser.builder.ASTBuilder that
 * implements callback methods to convert the concrete syntax tree into our own AST structure. For
 * each production 'foo' there is a callback method visitFoo() that has to be overriden.
 * If a production provides alternatives (separated by '|'), each alternative may have a unique
 * name. For example:
 *
 *   foo
 *     : ... # fooAlternativeOne
 *     | ... # fooAlternativeTwo
 *     ;
 *
 * In this case, Antlr generates a callback method for each alternative individually (e.g.,
 * visitFooAlternativeOne(), visitFooAlternativeTwo()). This makes it much easier to implement the
 * callback methods in the ASTBuilder if the alternatives differ considerably in the children they
 * have. Note that you must either name all alternatives or none.
 *
 * Each 'visit' method receives a context object as argument that is used to access the children.
 * For example, suppose we have the following production:
 *
 *   foo: bar bazz ;
 *
 * Inside visitFoo(), we can then access the children corresponding to the rules 'bar' and 'bazz' as
 * follows (where 'context' is the name of the parameter of visitFoo()):
 *
 *   ... context.bar() ...
 *   ... context.bazz() ...
 *
 * Note that bar() (resp. bazz()) returns a list if 'bar' (resp. 'bazz') appears more than once on
 * the right hand side of the production. For example:
 *
 *   foo: bar bar ;
 *
 * Here, 'context.bar().get(0)' returns the first 'bar' child and 'context.bar().get(1)' the second
 * 'bar' child of 'foo'.
 *
 * A production may also have named children, for example:
 *
 *   foo: buzz=bar bazz ;
 *
 * In this example, we can access the 'bar' child of 'foo' as follows:
 *
 *   ... context.buzz ...
 *
 * (Note that in this case 'buzz' is an attribute of the context object instead of a method.)
 *
 * If a named child appears multiple times (e.g., if it is enclosed in a '*' environment, see
 * below), make sure to use the following notation ('+=' instead of '+'):
 *
 *   foo: ... buzz+=bar ... ;
 *
 * This makes 'buzz' a List that contains one element for each child occurrence (just as above where
 * a non-terminal appeared more than once on the right hand side of a production).
 *
 * Antlr's production rules use EBNF syntax (Extended Backus-Naur Form). Thus, a '*' symbol means
 * arbitrarily many repetitions (i.e., zero or more) and a '?' symbol flags an option (i.e., zero or
 * one occurence). Consider the following example:
 *
 *   foo: ( bar )* ( bazz )? ;
 *
 * This means that 'foo' consists of arbitrarily many occurences of 'bar', optionally followed by a
 * single occurence of 'bazz'. Note that 'context.bar()' returns a (possibly empty) list since 'foo'
 * may have multiple 'bar' children (as described above).
 *
 */

@parser::members {

  private SourceInfo sourceInfo;

  public E2Parser(final TokenStream tokenStream, final SourceInfo sourceInfo) {
    this(tokenStream);
    this.sourceInfo = sourceInfo;
  }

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
    final Token stopToken =
        (ruleContext.getStop() == null) ? (ruleContext.getStart()) : (ruleContext.getStop());

    final SourcePosition begin = new SourcePosition(startToken.getLine(),
        startToken.getCharPositionInLine());
    final SourcePosition end = new SourcePosition(stopToken.getLine(),
        stopToken.getCharPositionInLine() + stopToken.getText().length() - 1);

    return new SourceRange(begin, end);
  }

}

// =====[ PARSER RULES ]=====

program returns [ Program ast ]
  : ( decls+=globalDeclaration )* EOF
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      $ast = new Program(sourceRange, this.sourceInfo);

      for (int index = 0; index < $decls.size(); ++index) {
        final Declaration declaration = $decls.get(index).ast;
        $ast.addDeclaration(declaration);
      }
    }
  ;

globalDeclaration returns [ Declaration ast ]
  : variableDeclaration
    {
      $ast = $variableDeclaration.ast;
    }
  | functionDeclaration
    {
      $ast = $functionDeclaration.ast;
    }
  ;

variableDeclaration returns [ VariableDeclaration ast ]
  : VAR identifier COLON typeName SEMICOLON
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final Identifier identifier = $identifier.ast;
      final TypeName typeName = $typeName.ast;

      $ast = new VariableDeclaration(sourceRange, identifier, typeName);
    }
  ;

// TODO parameter declarations
functionDeclaration returns [ FunctionDeclaration ast ]
  : FUNC identifier LPAREN RPAREN ( COLON returnType=typeName )? block END
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final Identifier functionName = $identifier.ast;
      final TypeName returnType;
      {
        if ($returnType.ctx != null) {
          returnType = $returnType.ast;
        } else {
          returnType = TypeName.VOID;
        }
      }
      final Block functionBody = $block.ast;

      $ast = new FunctionDeclaration(sourceRange, functionName, returnType, functionBody);
    }
  ;

typeName returns [ TypeName ast ]
  : baseType=primitiveTypeName ( LBRACK dims+=arithmeticExpression RBRACK )*
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final PrimitiveTypeName baseType = $baseType.ast;

      if ($dims.size() == 0) {
        $ast = baseType;
      } else {
        $ast = new ArrayTypeName(sourceRange, baseType);

        for (int index = 0; index < $dims.size(); ++index) {
          final Expression lengthExpression = $dims.get(index).ast;
          ((ArrayTypeName) $ast).addSizeExpression(lengthExpression);
        }
      }
    }
  ;

primitiveTypeName returns [ PrimitiveTypeName ast ]
  : ( INT | REAL )
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final String typeName = $text;

      $ast = new PrimitiveTypeName(sourceRange, typeName);
    }
  ;

block returns [ Block ast ]
  : ( vars+=variableDeclaration )* ( stmts+=statement )*
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      $ast = new Block(sourceRange);

      for (int index = 0; index < $vars.size(); ++index) {
        final VariableDeclaration variableDeclaration = $vars.get(index).ast;
        $ast.addVariableDeclaration(variableDeclaration);
      }

      for (int index = 0; index < $stmts.size(); ++index) {
        final Statement statement = $stmts.get(index).ast;
        $ast.addStatement(statement);
      }
    }
  ;

statement returns [ Statement ast ]
  : functionCallStatement
    {
      $ast = $functionCallStatement.ast;
    }
  | assignStatement
    {
      $ast = $assignStatement.ast;
    }
  | ifStatement
    {
      $ast = $ifStatement.ast;
    }
  ;

functionCallStatement returns [ FunctionCallStatement ast ]
  : functionCall SEMICOLON
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final FunctionCall functionCall = $functionCall.ast;

      $ast = new FunctionCallStatement(sourceRange, functionCall);
    }
  ;

assignStatement returns [ AssignStatement ast ]
  : leftHandSide=lvalue ASSIGN rightHandSide=arithmeticExpression SEMICOLON
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final Expression leftHandSide = $leftHandSide.ast;
      final Expression rightHandSide = $rightHandSide.ast;

      $ast = new AssignStatement(sourceRange, leftHandSide, rightHandSide);
    }
  ;

ifStatement returns [ IfStatement ast ]
  : IF condition=conditionalExpression THEN thenBlock=block ( ELSE elseBlock=block )? END
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final Expression condition = $condition.ast;
      final Block thenBlock = $thenBlock.ast;

      if ($elseBlock.ctx == null) {
        $ast = new IfStatement(sourceRange, condition, thenBlock);
      } else {
        final Block elseBlock = $elseBlock.ast;

        $ast = new IfStatement(sourceRange, condition, thenBlock, elseBlock);
      }
    }
  ;

identifier returns [ Identifier ast ]
  : IDENTIFIER
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final String name = $text;

      $ast = new Identifier(sourceRange, name);
    }
  ;

lvalue returns [ Expression ast ]
  : identifier
    {
      $ast = $identifier.ast;
    }
  ;

conditionalExpression returns [ Expression ast ]
  : orExpression
    {
      $ast = $orExpression.ast;
    }
  ;

orExpression returns [ Expression ast ]
  : operands+=andExpression ( operators+=OR operands+=andExpression )*
    {
      $ast = $operands.get(0).ast;

      assert ($operators.size() == $operands.size() - 1);

      for (int index = 1; index < $operands.size(); ++index) {
        final Token operatorToken = $operators.get(index - 1);
        final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken(operatorToken);

        final Expression rightOperand = $operands.get(index).ast;

        final SourceRange sourceRange =
            new SourceRange(
                $ast.getSourceRange().getBegin(),
                rightOperand.getSourceRange().getEnd());

        $ast = new BinaryExpression(sourceRange, operator, $ast, rightOperand);
      }
    }
  ;

andExpression returns [ Expression ast ]
  : operands+=compareExpression ( operators+=AND operands+=compareExpression )*
    {
      $ast = $operands.get(0).ast;

      assert ($operators.size() == $operands.size() - 1);

      for (int index = 1; index < $operands.size(); ++index) {
        final Token operatorToken = $operators.get(index - 1);
        final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken(operatorToken);

        final Expression rightOperand = $operands.get(index).ast;

        final SourceRange sourceRange =
            new SourceRange(
                $ast.getSourceRange().getBegin(),
                rightOperand.getSourceRange().getEnd());

        $ast = new BinaryExpression(sourceRange, operator, $ast, rightOperand);
      }
    }
  ;

compareExpression returns [ Expression ast ]
  : leftOperand=arithmeticExpression
      operator=( EQUALS | NOT_EQUALS | LESS | LESS_EQUALS | GREATER | GREATER_EQUALS )
      rightOperand=arithmeticExpression
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final Expression leftOperand = $leftOperand.ast;
      final Expression rightOperand = $rightOperand.ast;
      final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken($operator);

      $ast = new BinaryExpression(sourceRange, operator, leftOperand, rightOperand);
    }
  | LPAREN expression=conditionalExpression RPAREN
    {
      $ast = $expression.ast;
    }
  ;

arithmeticExpression returns [ Expression ast ]
  : expression=additiveExpression
    {
      $ast = $expression.ast;
    }
  ;

additiveExpression returns [ Expression ast ]
  : operands+=multiplicativeExpression
      ( operators+=( PLUS | MINUS ) operands+=multiplicativeExpression )*
    {
      $ast = $operands.get(0).ast;

      assert ($operators.size() == $operands.size() - 1);

      for (int index = 1; index < $operands.size(); ++index) {
        final Token operatorToken = $operators.get(index - 1);
        final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken(operatorToken);

        final Expression rightOperand = $operands.get(index).ast;

        final SourceRange sourceRange =
            new SourceRange(
                $ast.getSourceRange().getBegin(),
                rightOperand.getSourceRange().getEnd());

        $ast = new BinaryExpression(sourceRange, operator, $ast, rightOperand);
      }
    }
  ;

multiplicativeExpression returns [ Expression ast ]
  : operands+=factor
      ( operators+=( STAR | SLASH ) operands+=factor )*
    {
      $ast = $operands.get(0).ast;

      assert ($operators.size() == $operands.size() - 1);

      for (int index = 1; index < $operands.size(); ++index) {
        final Token operatorToken = $operators.get(index - 1);
        final BinaryExpression.BinaryOperator operator = getBinaryOperatorFromToken(operatorToken);

        final Expression rightOperand = $operands.get(index).ast;

        final SourceRange sourceRange =
            new SourceRange(
                $ast.getSourceRange().getBegin(),
                rightOperand.getSourceRange().getEnd());

        $ast = new BinaryExpression(sourceRange, operator, $ast, rightOperand);
      }
    }
  ;

factor returns [ Expression ast ]
  : variableAccess
    {
      $ast = $variableAccess.ast;
    }
  | numberLiteral
    {
      $ast = $numberLiteral.ast;
    }
  | functionCall
    {
      $ast = $functionCall.ast;
    }
  | LPAREN arithmeticExpression RPAREN
    {
    $ast = $arithmeticExpression.ast;
    }
  | LPAREN arithmeticExpression AS primitiveTypeName RPAREN
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final Expression castedExpression = $arithmeticExpression.ast;

      final PrimitiveTypeName targetType = $primitiveTypeName.ast;

      $ast = new TypeCast(sourceRange, castedExpression, targetType);
    }
  ;

variableAccess returns [ Expression ast ]
  : identifier
    {
      $ast = $identifier.ast;
    }
  ;

numberLiteral returns [ Constant ast ]
  : ( value=NUMBER | value=CHAR_LITERAL )
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final String value = $text;

      $ast = new Constant(sourceRange, value);
    }
  ;

functionCall returns [ FunctionCall ast ]
  : functionName=identifier LPAREN ( args+=argument ( COMMA args+=argument )* )? RPAREN
    {
      final SourceRange sourceRange = getSourceRange($ctx);

      final Identifier functionName = $functionName.ast;

      $ast = new FunctionCall(sourceRange, functionName);

      for (int index = 0; index < $args.size(); ++index) {
        final Expression argument = $args.get(index).ast;
        $ast.addArgument(argument);
      }
    }
  ;

argument returns [ Expression ast ]
  : expression=arithmeticExpression
    {
      $ast = $expression.ast;
    }
  ;



// =====[ LEXER RULES ]=====

WHITESPACE: (' ' | '\t' | '\r' | '\n') -> skip;
COMMENT: '#' ~('\n'|'\r')* '\r'? '\n' -> skip;

FUNC: 'func';

END: 'end';

IF: 'if';
THEN: 'then';
ELSE: 'else';

WHILE: 'while';
DO: 'do';

RETURN: 'return';

VAR: 'var';

COLON: ':';

LPAREN: '(';
RPAREN: ')';

LBRACK: '[';
RBRACK: ']';

AND: 'and';
OR: 'or';

ASSIGN: ':=';

EQUALS: '==';
NOT_EQUALS: '!=';
LESS: '<';
LESS_EQUALS: '<=';
GREATER: '>';
GREATER_EQUALS: '>=';

PLUS: '+';
MINUS: '-';
STAR: '*';
SLASH: '/';

COMMA: ',';

SEMICOLON: ';';

INT: 'int';
REAL: 'real';

AS: 'as';

NUMBER: [0-9]+ ('.' [0-9]*)? ;
CHAR_LITERAL: '\'' [ -~] '\'';

// NOTE: place this rule *at the bottom* so that keywords are not identified as identifier
IDENTIFIER: [a-zA-Z_]+[a-zA-Z0-9_]*;

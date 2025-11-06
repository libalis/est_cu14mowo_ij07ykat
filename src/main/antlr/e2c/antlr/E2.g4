grammar E2;

/*
 * An ANTLR grammar specifies both the lexical and the syntactical rules of a language. Names of
 * terminals (handled by the lexer) use upper-case letters, while names of non-terminals (handled by
 * the parser) start with a lower-case letter.
 *
 * ANTLR's production rules use EBNF syntax (Extended Backus-Naur Form). Alternatives are separated
 * by a '|' symbol:
 *
 *   foo
 *     : ... // first alternative
 *     | ... // second alternative
 *     ;
 *
 * The production rules may reference other terminals and/or non-terminals:
 *
 *   foo: bar BAZZ ;
 *
 * Here, 'foo' consists of an occurrence of the non-terminal 'bar' followed by an occurrence of
 * the terminal 'BAZZ'.
 *
 * The production rules may use so-called quantifiers: A '*' symbol denotes arbitrarily many
 * repetitions (i.e., zero or more occurrences), a '+' symbol denotes at least one occurrence (i.e.,
 * one or more occurrences), and a '?' flags optional parts (i.e., zero or one occurrence).  For
 * example, consider the following production rule:
 *
 *   foo: ( bar )* ( BAZZ )? ;
 *
 * Here, 'foo' consists of arbitrarily many occurrences of 'bar', optionally followed by a single
 * occurrence of 'BAZZ'.
 *
 * Note that quantifiers can also be applied to sub-rules with alternatives:
 *
 *   foo: ( bar | buzz )* ;
 *
 * Here, 'foo' consists of arbitrarily many occurrences of 'bar' and/or 'buzz'.
 *
 * The symbols (terminals and non-terminals) on the right hand side of a production rule can be
 * named; this often makes it easier to reference them later on (see below). Use '=' if a symbol may
 * only appear once and '+=' if the same symbol appears more than once (or if it is contained in a
 * sub-rule with a quantifier that allows repetitions):
 *
 *   foo: b+=bar ( f+=fuzz )* b+=bar q=qux BAZZ ;
 *
 * Here, 'b' denotes a list of all (two) occurrences of 'bar', 'f' denotes a (possibly empty) list
 * of all occurrences of 'fuzz', and 'q' denotes the single occurrence of `qux`; the `BAZZ` terminal
 * has no name (but it can still be referenced by the name of the symbol `BAZZ`).
 *
 * To build the AST during parsing, we use so-called parser actions. These parser actions consist of
 * Java code that should be executed if an alternative matches:
 *
 *   foo
 *     : ...
 *       {
 *         // parser action for the first alternative
 *       }
 *     | ...
 *       {
 *         // parser action for the second alternative
 *       }
 *     ;
 *
 * If the parser actions should return a value (e.g., a (partial) AST), the type and the name of the
 * return value has to be declared (henceforth called the "return variable"). To actually return a
 * value from a parser action, the code has to assign to the declared return variable (prefixed with
 * a '$' symbol). For example, if the parser actions for the non-terminal `foo` should return
 * instances of the class `FooNode`, this has to be declared as follows:
 *
 *   foo returns [ FooNode ast ]
 *     : ...
 *       {
 *         // ...
 *         $ast = ...
 *       }
 *     | ...
 *       {
 *         // parser action for the second alternative
 *         $ast = ...
 *       }
 *     ;
 *
 * The parser actions may reference occurrences of terminals and non-terminals on the right hand
 * side of the production rule via their name (see above), prefixed with a '$' symbol. This also
 * allows an easy access to the corresponding return variable:
 *
 *   foo returns [ FooNode ast ]
 *     : ( f+=fuzz )*
 *       {
 *         for (int index = 0; index < $f.size(); ++index) {
 *           ... $f.get(index).ast ...
 *         }
 *         $ast = ...
 *       }
 *     ;
 *
 *   fuzz returns [ FuzzNode ast ]
 *     : ...
 *       {
 *         ...
 *       }
 *     ;
 *
 * In addition, the parser actions may use other special variables: '$ctx' references the current
 * context (which, for example, includes the current location in the input program) and '$text'
 * contains the textual representation of the matched alternative (this can be used to retrieve the
 * textual value of terminals/tokens).
 */

@parser::header {
  import e2c.frontend.ast.*;
  import e2c.info.SourceInfo;
  import e2c.info.SourcePosition;
  import e2c.info.SourceRange;
}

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
parameterDeclaration returns [ ParameterDeclaration ast ]
  : identifier COLON typeName
    {
      final SourceRange sourceRange = getSourceRange($ctx);
      final Identifier identifier = $identifier.ast;
      final TypeName typeName = $typeName.ast;
      $ast = new ParameterDeclaration(sourceRange, identifier, typeName);
    }
  ;

functionDeclaration returns [ FunctionDeclaration ast ]
  : FUNC identifier LPAREN ( parameterDeclarations+=parameterDeclaration ( COMMA parameterDeclarations+=parameterDeclaration )* )? RPAREN ( COLON returnType=typeName )? block END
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
      for (int index = 0; index < $parameterDeclarations.size(); ++index) {
        final ParameterDeclaration parameterDeclaration = $parameterDeclarations.get(index).ast;
        $ast.addParameterDeclaration(parameterDeclaration);
      }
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
  | whileStatement
    {
      $ast = $whileStatement.ast;
    }
  | returnStatement
    {
      $ast = $returnStatement.ast;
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
  | arrayAccess
    {
      $ast = $arrayAccess.ast;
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
  | arrayAccess
    {
      $ast = $arrayAccess.ast;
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

returnStatement returns [ ReturnStatement ast ]
  : RETURN ( returnValue=arithmeticExpression )? SEMICOLON
    {
      final SourceRange sourceRange = getSourceRange($ctx);
      if ($returnValue.ctx == null) {
        $ast = new ReturnStatement(sourceRange);
      } else {
        final Expression returnValue = $returnValue.ast;
        $ast = new ReturnStatement(sourceRange, returnValue);
      }
    }
  ;

whileStatement returns [ WhileStatement ast ]
  : WHILE condition=conditionalExpression DO block END
    {
      final SourceRange sourceRange = getSourceRange($ctx);
      final Expression condition = $condition.ast;
      final Block block = $block.ast;
      $ast = new WhileStatement(sourceRange, condition, block);
    }
  ;

arrayAccess returns [ ArrayAccess ast ]
  : identifier ( LBRACK arithmeticExpressions+=arithmeticExpression RBRACK )+
    {
      final SourceRange sourceRange = getSourceRange($ctx);
      final Identifier identifier = $identifier.ast;
      $ast = new ArrayAccess(sourceRange, identifier);
      for (int index = 0; index < $arithmeticExpressions.size(); ++index) {
        final Expression arithmeticExpression = $arithmeticExpressions.get(index).ast;
        $ast.addArithmeticExpression(arithmeticExpression);
      }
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

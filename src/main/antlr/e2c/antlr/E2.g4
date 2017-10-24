grammar E2;

// =====[ PARSER RULES ]=====

program
  : ( globalDeclaration )* EOF
  ;

globalDeclaration
  : variableDeclaration   # globalDeclarationAlternativeVariable
  | functionDeclaration   # globalDeclarationAlternativeFunction
  ;

variableDeclaration
  : VAR identifier COLON typeName SEMICOLON
  ;

functionDeclaration
  : FUNC identifier LPAREN RPAREN ( COLON typeName )? block END
  ;

typeName
  : primitiveTypeName ( LBRACK arithmeticExpression RBRACK )*
  ;

primitiveTypeName
  : INT
  | REAL
  ;

block
  : ( variableDeclaration )* ( statement )*
  ;

statement
  : functionCallStatement  # statementAlternativeFunctionCall
  | assignStatement        # statementAlternativeAssign
  | ifStatement            # statementAlternativeIf
  ;

functionCallStatement
  : functionCall SEMICOLON
  ;

assignStatement
  : leftHandSide=lvalue ASSIGN rightHandSide=arithmeticExpression SEMICOLON
  ;

ifStatement
  : IF condition=conditionalExpression THEN thenBlock=block ( ELSE elseBlock=block )? END
  ;

identifier
  : IDENTIFIER
  ;

lvalue
  : identifier    # lvalueAlternativeIdentifier
  ;

conditionalExpression
  : orExpression
  ;

orExpression
  : leftOperand=andExpression ( orExpressionRest )*
  ;

orExpressionRest
  : operator=OR rightOperand=andExpression
  ;

andExpression
  : leftOperand=compareExpression ( andExpressionRest )*
  ;

andExpressionRest
  : operator=AND rightOperand=compareExpression
  ;

compareExpression
  : leftOperand=arithmeticExpression
      operator=( EQUALS | NOT_EQUALS | LESS | LESS_EQUALS | GREATER | GREATER_EQUALS )
      rightOperand=arithmeticExpression              # compareExpressionAlternativeCompare
  | LPAREN expression=conditionalExpression RPAREN   # compareExpressionAlternativeParenthesized
  ;

arithmeticExpression
  : expression=additiveExpression
  ;

additiveExpression
  : leftOperand=multiplicativeExpression ( additiveExpressionRest )*
  ;

additiveExpressionRest
  : operator=( PLUS | MINUS ) rightOperand=multiplicativeExpression
  ;

multiplicativeExpression
  : leftOperand=factor ( multiplicativeExpressionRest )*
  ;

multiplicativeExpressionRest
  : operator=( STAR | SLASH  ) rightOperand=factor
  ;

factor
  : variableAccess                                            # factorAlternativeVariableAccess
  | numberLiteral                                             # factorAlternativeNumberLiteral
  | functionCall                                              # factorAlternativeFunctionCall
  | LPAREN arithmeticExpression RPAREN                        # factorAlternativeParenthesized
  | LPAREN arithmeticExpression AS primitiveTypeName RPAREN   # factorAlternativeTypeCast
  ;

variableAccess
  : identifier
  ;

numberLiteral
  : value=NUMBER
  | value=CHAR_LITERAL
  ;

functionCall
  : functionName=identifier LPAREN RPAREN
  | functionName=identifier LPAREN argument ( COMMA argument )* RPAREN
  ;

argument
  : expression=arithmeticExpression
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

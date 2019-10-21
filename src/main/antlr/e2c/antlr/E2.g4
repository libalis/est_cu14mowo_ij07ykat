grammar E2;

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

// TODO parameter declarations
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
  : operands+=andExpression
      ( operators+=OR operands+=andExpression )*
  ;

andExpression
  : operands+=compareExpression
      ( operators+=AND operands+=compareExpression )*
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
  : operands+=multiplicativeExpression
      ( operators+=( PLUS | MINUS ) operands+=multiplicativeExpression )*
  ;

multiplicativeExpression
  : operands+=factor
      ( operators+=( STAR | SLASH ) operands+=factor )*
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
  : functionName=identifier LPAREN ( argument ( COMMA argument )* )? RPAREN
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

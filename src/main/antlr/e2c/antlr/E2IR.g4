grammar E2IR;

// =====[ PARSER RULES ]=====

program
  : ( globalVariableDeclaration )* ( functionDeclaration )* EOF
  ;

globalVariableDeclaration
  : DOT_GLOBAL ( variableName=identifier )+ COLON typeName
  ;

functionDeclaration
  : DOT_FUNC identifier ( COLON returnType=typeName )?
      ( parameterDeclaration )*
      ( localVariableDeclaration )*
      ( virtualRegisterDeclaration )*
      DOT_CODE ( instruction )*
  ;

parameterDeclaration
  : DOT_PARAM ( variableName=identifier )+ COLON typeName
  ;

localVariableDeclaration
  : DOT_LOCAL ( variableName=identifier )+ COLON typeName
  ;

virtualRegisterDeclaration
  : DOT_VIRT ( variableName=identifier )+ COLON typeName
  ;

identifier
  : IDENTIFIER
  ;

typeName
  : primitiveTypeName ( LBRACK size=ARRAY_SIZE RBRACK )*
  ;

primitiveTypeName
  : INT
  | REAL
  ;

instruction
  : nopInstruction                # instructionAlternativeNop
  | movInstruction                # instructionAlternativeMov
  | phiInstruction                # instructionAlternativePhi
  | arithmeticInstruction         # instructionAlternativeArithmetic
  | unconditionalJumpInstruction  # instructionAlternativeUnconditionalJump
  | conditionalJumpInstruction    # instructionAlternativeConditionalJump
  | callInstruction               # instructionAlternativeCall
  | retInstruction                # instructionAlternativeRet
  | loadInstruction               # instructionAlternativeLoad
  | storeInstruction              # instructionAlternativeStore
  | castInstruction               # instructionAlternativeCast
  | label                         # instructionAlternativeLabel
  ;

nopInstruction
  : NOP
  ;

movInstruction
  : targetVariable=variableOperand ASSIGN MOV sourceOperand=operand
  ;

phiInstruction
  : targetVariable=variableOperand ASSIGN PHI LPAREN operand ( COMMA operand )* RPAREN
  ;

arithmeticInstruction
  : targetVariable=variableOperand ASSIGN
      operator=( ADD | SUB | MUL | DIV )
      leftOperand=operand COMMA rightOperand=operand
  ;

unconditionalJumpInstruction
  : JMP target=LABEL
  ;

conditionalJumpInstruction
  : operator=( JEQ | JNE | JLT | JGT | JLE | JGE )
      leftOperand=operand COMMA rightOperand=operand COMMA target=LABEL
  ;

callInstruction
  : ( targetVariable=variableOperand ASSIGN )? CALL callee=identifier LPAREN RPAREN
  | ( targetVariable=variableOperand ASSIGN )? CALL callee=identifier LPAREN operand ( COMMA operand )* RPAREN
  ;

retInstruction
  : RET ( returnValue=operand )?
  ;

loadInstruction
  : targetVariable=variableOperand ASSIGN LOAD array=variableOperand LBRACK index=operand RBRACK
  ;

storeInstruction
  : array=variableOperand LBRACK index=operand RBRACK ASSIGN STORE sourceOperand=operand
  ;

castInstruction
  : targetVariable=variableOperand ASSIGN operator=( I2R | R2I ) sourceOperand=operand
  ;

label
  : name=LABEL COLON
  ;

operand
  : variableOperand  # operandAlternativeVariable
  | integerConstant  # operandAlternativeIntegerConstant
  | realConstant     # operandAlternativeRealConstant
  ;

variableOperand
  : identifier
  ;

integerConstant
  : INTEGER_CONSTANT
  ;

realConstant
  : REAL_CONSTANT
  ;



// =====[ LEXER RULES ]=====

WHITESPACE: (' ' | '\t' | '\r' | '\n') -> skip;
COMMENT: '#' ~('\n'|'\r')* '\r'? '\n' -> skip;

DOT_GLOBAL: '.global';
DOT_FUNC: '.func';
DOT_PARAM: '.param';
DOT_LOCAL: '.local';
DOT_VIRT: '.virt';
DOT_CODE: '.code';

ASSIGN: '=';
COLON: ':';
COMMA: ',';
LPAREN: '(';
RPAREN: ')';
LBRACK: '[';
RBRACK: ']';

INT: 'int';
REAL: 'real';

NOP: 'nop';

MOV: 'mov';
PHI: 'phi';

ADD: 'add';
SUB: 'sub';
MUL: 'mul';
DIV: 'div';

JMP: 'jmp';
JEQ: 'jeq';
JNE: 'jne';
JLT: 'jlt';
JGT: 'jgt';
JLE: 'jle';
JGE: 'jge';

CALL: 'call';
RET: 'ret';

LOAD: 'load';
STORE: 'store';

I2R: 'i2r';
R2I: 'r2i';

LABEL: 'L'[0-9]+;

ARRAY_SIZE: [0-9]+;

INTEGER_CONSTANT: '$''-'?[0-9]+;
REAL_CONSTANT: '$''-'?[0-9]+'.'[0-9]*;

// NOTE: place this rule *at the bottom* so that keywords are not identified as identifier
IDENTIFIER: [a-zA-Z_%]+[a-zA-Z0-9_%$]*;

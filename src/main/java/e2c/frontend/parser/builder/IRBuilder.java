package e2c.frontend.parser.builder;

import e2c.antlr.E2IRLexer;
import e2c.antlr.E2IRVisitor;
import e2c.errors.InternalCompilerException;
import e2c.errors.middleend.InvalidIRException;
import e2c.frontend.semantics.symbols.FunctionSymbol;
import e2c.frontend.semantics.symbols.SymbolTableFactory;
import e2c.frontend.semantics.types.ArrayType;
import e2c.frontend.semantics.types.PrimitiveType;
import e2c.frontend.semantics.types.Type;
import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.RealValue;
import e2c.info.SourceInfo;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRIntConstant;
import e2c.middleend.ir.IROperand;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.IRRealConstant;
import e2c.middleend.ir.IRVariable;

import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static e2c.antlr.E2IRParser.*;
import static e2c.middleend.ir.IRInstruction.ADD;
import static e2c.middleend.ir.IRInstruction.CALL;
import static e2c.middleend.ir.IRInstruction.DIV;
import static e2c.middleend.ir.IRInstruction.I2R;
import static e2c.middleend.ir.IRInstruction.JEQ;
import static e2c.middleend.ir.IRInstruction.JGE;
import static e2c.middleend.ir.IRInstruction.JGT;
import static e2c.middleend.ir.IRInstruction.JLE;
import static e2c.middleend.ir.IRInstruction.JLT;
import static e2c.middleend.ir.IRInstruction.JMP;
import static e2c.middleend.ir.IRInstruction.JNE;
import static e2c.middleend.ir.IRInstruction.LABEL;
import static e2c.middleend.ir.IRInstruction.LOAD;
import static e2c.middleend.ir.IRInstruction.MOV;
import static e2c.middleend.ir.IRInstruction.MUL;
import static e2c.middleend.ir.IRInstruction.NOP;
import static e2c.middleend.ir.IRInstruction.PHI;
import static e2c.middleend.ir.IRInstruction.R2I;
import static e2c.middleend.ir.IRInstruction.RET;
import static e2c.middleend.ir.IRInstruction.STORE;
import static e2c.middleend.ir.IRInstruction.SUB;

/**
 * Converts ANTLR's concrete syntax tree to our own IR code representation.
 */
public final class IRBuilder implements E2IRVisitor<IRBuilder.ReturnValue> {

  /**
   * Helper class that wraps different objects of different types as return value.
   */
  static final class ReturnValue {

    /**
     * An instance of {@link IRProgram} (or null if not set).
     */
    public final IRProgram program;

    /**
     * An instance of {@link IRFunction} (or null if not set).
     */
    public final IRFunction function;

    /**
     * An instance of {@link IRInstruction} (or null if not set).
     */
    public final IRInstruction instruction;

    /**
     * An instance of {@link IROperand} (or null if not set).
     */
    public final IROperand operand;

    /**
     * An instance of {@link Type} (or null if not set).
     */
    public final Type type;

    /**
     * Creates a new instance that holds an instance of {@link IRProgram}.
     *
     * @param program the instance of {@link IRProgram}
     */
    public ReturnValue(final IRProgram program) {
      this.program = program;
      this.function = null;
      this.instruction = null;
      this.operand = null;
      this.type = null;
    }

    /**
     * Creates a new instance that holds an instance of {@link IRFunction}.
     *
     * @param function the instance of {@link IRFunction}
     */
    public ReturnValue(final IRFunction function) {
      this.program = null;
      this.function = function;
      this.instruction = null;
      this.operand = null;
      this.type = null;
    }

    /**
     * Creates a new instance that holds an instance of {@link IRInstruction}.
     *
     * @param instruction the instance of {@link IRInstruction}
     */
    public ReturnValue(final IRInstruction instruction) {
      this.program = null;
      this.function = null;
      this.instruction = instruction;
      this.operand = null;
      this.type = null;
    }

    /**
     * Creates a new instance that holds an instance of {@link IROperand}.
     *
     * @param operand the instance of {@link IROperand}
     */
    public ReturnValue(final IROperand operand) {
      this.program = null;
      this.function = null;
      this.instruction = null;
      this.operand = operand;
      this.type = null;
    }

    /**
     * Creates a new instance that holds an instance of {@link Type}.
     *
     * @param type the instance of {@link Type}
     */
    public ReturnValue(final Type type) {
      this.program = null;
      this.function = null;
      this.instruction = null;
      this.operand = null;
      this.type = type;
    }

  }

  // ================================================

  private final SourceInfo sourceInfo;

  /**
   * Creates a new instance.
   */
  public IRBuilder() {
    this.sourceInfo = null;
  }

  /**
   * Creates a new instance.
   *
   * @param sourceInfo  information about the input program
   */
  public IRBuilder(final SourceInfo sourceInfo) {
    this.sourceInfo = sourceInfo;
  }

  // ================================================

  @Override
  public final ReturnValue visit(final ParseTree parseTree) {
    return parseTree.accept(this);
  }

  @Override
  public final ReturnValue visitTerminal(final TerminalNode terminalNode) {
    return terminalNode.accept(this);
  }

  @Override
  public final ReturnValue visitChildren(final RuleNode ruleNode) {
    return ruleNode.accept(this);
  }

  @Override
  public final ReturnValue visitErrorNode(final ErrorNode errorNode) {
    return errorNode.accept(this);
  }

  // ================================================


  private IRProgram currentProgram;
  private IRFunction currentFunction;

  private Map<String, LABEL> labels;
  private Map<String, IRVariable> globalVariables;
  private Map<String, IRVariable> localVariables; // and virtual registers and parameters...
  private Map<String, IRFunction> functions;

  // for call instructions without target variable, we cannot determine the type of the
  //  return value while parsing;
  // we therefore patch these call instructions after all functions have been parsed
  private List<CALL> callInstructionsToPatch;

  private final void defineVariable(final Map<String, IRVariable> variableMap,
      final IRVariable variable) {
    final String name = variable.getName();
    if (variableMap.containsKey(name)) {
      throw new InvalidIRException(this.currentProgram, "redefined variable: " + name);
    }

    variableMap.put(name, variable);
  }

  private final void defineFunction(final IRFunction function) {
    final String name = function.getName();
    if (this.functions.containsKey(name)) {
      throw new InvalidIRException(this.currentProgram, "redefined function: " + name);
    }

    this.functions.put(name, function);
  }

  private final void registerLibraryFunctions() {
    for (final FunctionSymbol libraryFunctionSymbol : SymbolTableFactory.predefinedFunctions) {
      final IRFunction stubFunction = IRFunction.createStub(libraryFunctionSymbol);
      defineFunction(stubFunction);
    }
  }

  /**
   * Converts ANTLR's concrete syntax tree to our IR code representation.
   *
   * @param context ANTLR's parsing context
   * @return        the IR code representation
   */
  public final IRProgram buildIR(final ProgramContext context) {
    return visitProgram(context).program;
  }

  @Override
  public final ReturnValue visitProgram(final ProgramContext context) {
    final IRProgram program = new IRProgram(this.sourceInfo);

    this.currentProgram = program;
    this.globalVariables = new HashMap<String, IRVariable>();

    this.functions = new HashMap<String, IRFunction>();
    registerLibraryFunctions();

    this.callInstructionsToPatch = new ArrayList<CALL>();

    for (final GlobalVariableDeclarationContext globalVariableContext :
        context.globalVariableDeclaration()) {
      visit(globalVariableContext);
    }

    for (final FunctionDeclarationContext functionContext : context.functionDeclaration()) {
      final IRFunction function = visit(functionContext).function;
      program.addFunction(function);
    }

    for (final CALL call : this.callInstructionsToPatch) {
      final String calleeName = call.getCallee();
      final IRFunction callee = this.functions.get(calleeName);

      if (callee == null) {
        throw new InvalidIRException(program, "undefined function: " + calleeName);
      }

      final Type returnType = callee.getReturnType();
      call.setReturnType(returnType);
    }

    // restore internal counter for the creation of (globally) unique label names
    program.restoreLabelCounter();

    return new ReturnValue(program);
  }

  @Override
  public final ReturnValue visitGlobalVariableDeclaration(
      final GlobalVariableDeclarationContext context) {
    assert (this.currentProgram != null);

    final Type type = visit(context.typeName()).type;

    for (final IdentifierContext identifierContext : context.identifier()) {
      final String name = identifierContext.getText();

      final IRVariable globalVariable = new IRVariable(name, type, true);
      this.currentProgram.addGlobalVariable(globalVariable);
      defineVariable(this.globalVariables, globalVariable);
    }

    return null; // we do not need to return anything here
  }

  @Override
  public final ReturnValue visitFunctionDeclaration(final FunctionDeclarationContext context) {
    final String name = context.identifier().getText();
    final Type returnType;
    {
      if (context.returnType == null) {
        returnType = PrimitiveType.VoidType;
      } else {
        returnType = visit(context.returnType).type;
      }
    }

    final IRFunction function = new IRFunction(name, returnType);

    this.currentFunction = function;
    this.localVariables = new HashMap<String, IRVariable>();

    for (final ParameterDeclarationContext parameterContext : context.parameterDeclaration()) {
      visit(parameterContext);
    }

    for (final LocalVariableDeclarationContext localVariableContext : context
        .localVariableDeclaration()) {
      visit(localVariableContext);
    }

    for (final VirtualRegisterDeclarationContext virtualRegisterContext : context
        .virtualRegisterDeclaration()) {
      visit(virtualRegisterContext);
    }

    this.labels = new HashMap<String, LABEL>(); // we do not need to save the old map
    for (final InstructionContext instructionContext : context.instruction()) {
      if (instructionContext instanceof InstructionAlternativeLabelContext) {
        final String labelName =
            ((InstructionAlternativeLabelContext) instructionContext).label().name.getText();

        if (this.labels.containsKey(labelName)) {
          throw new InvalidIRException(this.currentProgram, "redefined label: " + labelName);
        }

        assert (labelName.length() > 1);
        final int number = Integer.parseInt(labelName.substring(1));
        final LABEL label = new LABEL(number);

        this.labels.put(labelName, label);
      }
    }


    for (final InstructionContext instructionContext : context.instruction()) {
      final IRInstruction instruction = visit(instructionContext).instruction;
      function.getInstructions().append(instruction);
    }

    // restore internal counters for the creation of (locally) unique variable names
    function.restoreRenamingCounters();

    defineFunction(function);

    return new ReturnValue(function);
  }

  @Override
  public final ReturnValue visitParameterDeclaration(final ParameterDeclarationContext context) {
    assert (this.currentFunction != null);

    final Type type = visit(context.typeName()).type;

    for (final IdentifierContext identifierContext : context.identifier()) {
      final String name = identifierContext.getText();

      final IRVariable parameter = new IRVariable(name, type, false);
      this.currentFunction.addParameter(parameter);
      defineVariable(this.localVariables, parameter);
    }

    return null; // we do not need to return anything here
  }

  @Override
  public final ReturnValue visitLocalVariableDeclaration(
      final LocalVariableDeclarationContext context) {
    assert (this.currentFunction != null);

    final Type type = visit(context.typeName()).type;

    for (final IdentifierContext identifierContext : context.identifier()) {
      final String name = identifierContext.getText();

      final IRVariable localVariable = new IRVariable(name, type, false);
      this.currentFunction.addLocalVariable(localVariable);
      defineVariable(this.localVariables, localVariable);
    }

    return null; // we do not need to return anything here
  }

  @Override
  public final ReturnValue visitVirtualRegisterDeclaration(
      final VirtualRegisterDeclarationContext context) {
    assert (this.currentFunction != null);

    final Type type = visit(context.typeName()).type;

    for (final IdentifierContext identifierContext : context.identifier()) {
      final String name = identifierContext.getText();

      final IRVariable virtualRegister = new IRVariable(name, type, false, true);
      this.currentFunction.addVirtualRegister(virtualRegister);
      defineVariable(this.localVariables, virtualRegister);
    }

    return null; // we do not need to return anything here
  }

  @Override
  public final ReturnValue visitIdentifier(final IdentifierContext context) {
    // all occurrences of identifiers are handled 'on a higher level'
    throw new InternalCompilerException("identifiers should not be visited directly");
  }

  @Override
  public final ReturnValue visitTypeName(final TypeNameContext context) {
    final PrimitiveType baseType = (PrimitiveType) visit(context.primitiveTypeName()).type;

    final List<TerminalNode> arraySizeContexts = context.ARRAY_SIZE();

    if (arraySizeContexts.size() == 0) {
      return new ReturnValue(baseType);
    }

    final ArrayType arrayType = new ArrayType(baseType);

    for (final TerminalNode arraySizeContext : arraySizeContexts) {
      final IntValue length = IntValue.valueOf(Long.parseLong(arraySizeContext.getText()));
      arrayType.addLength(length);
    }

    return new ReturnValue(arrayType);
  }

  @Override
  public final ReturnValue visitPrimitiveTypeName(final PrimitiveTypeNameContext context) {
    if (context.INT() != null) {
      return new ReturnValue(PrimitiveType.IntType);
    }
    if (context.REAL() != null) {
      return new ReturnValue(PrimitiveType.RealType);
    }

    throw new InternalCompilerException("unknown primitive type: " + context.getText());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeNop(
      final InstructionAlternativeNopContext context) {
    return visit(context.nopInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeMov(
      final InstructionAlternativeMovContext context) {
    return visit(context.movInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativePhi(
      final InstructionAlternativePhiContext context) {
    return visit(context.phiInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeArithmetic(
      final InstructionAlternativeArithmeticContext context) {
    return visit(context.arithmeticInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeUnconditionalJump(
      final InstructionAlternativeUnconditionalJumpContext context) {
    return visit(context.unconditionalJumpInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeConditionalJump(
      final InstructionAlternativeConditionalJumpContext context) {
    return visit(context.conditionalJumpInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeCall(
      final InstructionAlternativeCallContext context) {
    return visit(context.callInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeRet(
      final InstructionAlternativeRetContext context) {
    return visit(context.retInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeLoad(
      final InstructionAlternativeLoadContext context) {
    return visit(context.loadInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeStore(
      final InstructionAlternativeStoreContext context) {
    return visit(context.storeInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeCast(
      final InstructionAlternativeCastContext context) {
    return visit(context.castInstruction());
  }

  @Override
  public final ReturnValue visitInstructionAlternativeLabel(
      final InstructionAlternativeLabelContext context) {
    return visit(context.label());
  }

  @Override
  public final ReturnValue visitNopInstruction(final NopInstructionContext context) {
    return new ReturnValue(new NOP());
  }

  @Override
  public final ReturnValue visitMovInstruction(final MovInstructionContext context) {
    final IRVariable targetVariable = (IRVariable) (visit(context.targetVariable).operand);
    final IROperand sourceOperand = visit(context.sourceOperand).operand;

    return new ReturnValue(new MOV(targetVariable, sourceOperand));
  }

  @Override
  public final ReturnValue visitPhiInstruction(final PhiInstructionContext context) {
    final IRVariable targetVariable = (IRVariable) (visit(context.targetVariable).operand);

    final List<IROperand> sourceOperands = new ArrayList<IROperand>();
    {
      final List<OperandContext> operandContexts = context.operand();
      for (final OperandContext operandContext : operandContexts) {
        final IROperand operand = visit(operandContext).operand;
        sourceOperands.add(operand);
      }
    }

    return new ReturnValue(new PHI(targetVariable, sourceOperands));
  }

  @Override
  public final ReturnValue visitArithmeticInstruction(final ArithmeticInstructionContext context) {
    final IRVariable targetVariable = (IRVariable) (visit(context.targetVariable).operand);
    final IROperand leftOperand = visit(context.leftOperand).operand;
    final IROperand rightOperand = visit(context.rightOperand).operand;

    final int operatorTokenType = context.operator.getType();
    switch (operatorTokenType) {
      case E2IRLexer.ADD:
        return new ReturnValue(new ADD(targetVariable, leftOperand, rightOperand));
      case E2IRLexer.SUB:
        return new ReturnValue(new SUB(targetVariable, leftOperand, rightOperand));
      case E2IRLexer.MUL:
        return new ReturnValue(new MUL(targetVariable, leftOperand, rightOperand));
      case E2IRLexer.DIV:
        return new ReturnValue(new DIV(targetVariable, leftOperand, rightOperand));
      default:
        throw new InternalCompilerException("unknown arithmetic instruction: " + context.operator
            .getText());
    }
  }

  @Override
  public final ReturnValue visitUnconditionalJumpInstruction(
      final UnconditionalJumpInstructionContext context) {
    final String labelName = context.target.getText();

    if (!this.labels.containsKey(labelName)) {
      throw new InvalidIRException(this.currentProgram, "undefined label: " + labelName);
    }

    final LABEL target = this.labels.get(labelName);

    return new ReturnValue(new JMP(target));
  }

  @Override
  public final ReturnValue visitConditionalJumpInstruction(
      final ConditionalJumpInstructionContext context) {
    final IROperand leftOperand = visit(context.leftOperand).operand;
    final IROperand rightOperand = visit(context.rightOperand).operand;

    final String labelName = context.target.getText();

    if (!this.labels.containsKey(labelName)) {
      throw new InvalidIRException(this.currentProgram, "undefined label: " + labelName);
    }

    final LABEL target = this.labels.get(labelName);

    final int operatorTokenType = context.operator.getType();
    switch (operatorTokenType) {
      case E2IRLexer.JEQ:
        return new ReturnValue(new JEQ(target, leftOperand, rightOperand));
      case E2IRLexer.JNE:
        return new ReturnValue(new JNE(target, leftOperand, rightOperand));
      case E2IRLexer.JLT:
        return new ReturnValue(new JLT(target, leftOperand, rightOperand));
      case E2IRLexer.JGT:
        return new ReturnValue(new JGT(target, leftOperand, rightOperand));
      case E2IRLexer.JLE:
        return new ReturnValue(new JLE(target, leftOperand, rightOperand));
      case E2IRLexer.JGE:
        return new ReturnValue(new JGE(target, leftOperand, rightOperand));
      default:
        throw new InternalCompilerException("unknown conditional jump: " + context.operator
            .getText());
    }
  }

  @Override
  public final ReturnValue visitCallInstruction(final CallInstructionContext context) {
    final IRVariable targetVariable;
    {
      if (context.targetVariable == null) {
        targetVariable = null;
      } else {
        targetVariable = (IRVariable) (visit(context.targetVariable).operand);
      }
    }

    final String callee = context.callee.getText();

    final List<IROperand> arguments = new ArrayList<IROperand>();
    {
      final List<OperandContext> argumentContexts = context.operand();
      for (final OperandContext argumentContext : argumentContexts) {
        final IROperand argument = visit(argumentContext).operand;
        arguments.add(argument);
      }
    }

    final CALL call;

    if (targetVariable == null) {
      // we do not have a target variable so we can not determine the type of the return value yet
      // we therefore remember this call instruction to patch it after all functions have been
      // parsed
      call = new CALL(targetVariable, callee, null, arguments);
      this.callInstructionsToPatch.add(call);
    } else {
      call = new CALL(targetVariable, callee, targetVariable.getType(), arguments);
    }

    return new ReturnValue(call);
  }

  @Override
  public final ReturnValue visitRetInstruction(final RetInstructionContext context) {
    if (context.returnValue == null) {
      return new ReturnValue(new RET());
    } else {
      final IROperand returnValue = visit(context.returnValue).operand;
      return new ReturnValue(new RET(returnValue));
    }
  }

  @Override
  public final ReturnValue visitLoadInstruction(final LoadInstructionContext context) {
    final IRVariable targetVariable = (IRVariable) (visit(context.targetVariable).operand);
    final IRVariable arrayVariable = (IRVariable) (visit(context.array).operand);
    final IROperand index = visit(context.index).operand;

    return new ReturnValue(new LOAD(targetVariable, arrayVariable, index));
  }

  @Override
  public final ReturnValue visitStoreInstruction(final StoreInstructionContext context) {
    final IRVariable arrayVariable = (IRVariable) (visit(context.array).operand);
    final IROperand index = visit(context.index).operand;
    final IROperand sourceOperand = visit(context.sourceOperand).operand;

    return new ReturnValue(new STORE(arrayVariable, index, sourceOperand));
  }

  @Override
  public final ReturnValue visitCastInstruction(final CastInstructionContext context) {
    final IRVariable targetVariable = (IRVariable) (visit(context.targetVariable).operand);
    final IROperand sourceOperand = visit(context.sourceOperand).operand;

    final int operatorTokenType = context.operator.getType();
    switch (operatorTokenType) {
      case E2IRLexer.I2R:
        return new ReturnValue(new I2R(targetVariable, sourceOperand));
      case E2IRLexer.R2I:
        return new ReturnValue(new R2I(targetVariable, sourceOperand));
      default:
        throw new InternalCompilerException("unknown cast operator: " + context.operator.getText());
    }
  }

  @Override
  public final ReturnValue visitLabel(final LabelContext context) {
    final String labelName = context.name.getText();

    if (!this.labels.containsKey(labelName)) {
      throw new InternalCompilerException("label has not been detected before: " + labelName);
    }

    return new ReturnValue(this.labels.get(labelName));
  }

  @Override
  public final ReturnValue visitOperandAlternativeIntegerConstant(
      final OperandAlternativeIntegerConstantContext context) {
    return visit(context.integerConstant());
  }

  @Override
  public final ReturnValue visitOperandAlternativeRealConstant(
      final OperandAlternativeRealConstantContext context) {
    return visit(context.realConstant());
  }

  @Override
  public final ReturnValue visitOperandAlternativeVariable(
      final OperandAlternativeVariableContext context) {
    return visit(context.variableOperand());
  }

  @Override
  public final ReturnValue visitVariableOperand(final VariableOperandContext context) {
    final String variableName = context.identifier().getText();
    final IRVariable variable;
    {
      if (this.localVariables.containsKey(variableName)) {
        variable = this.localVariables.get(variableName);
      } else if (this.globalVariables.containsKey(variableName)) {
        variable = this.globalVariables.get(variableName);
      } else {
        throw new InvalidIRException(this.currentProgram, "undefined variable: " + variableName);
      }
    }

    return new ReturnValue(variable);
  }

  @Override
  public final ReturnValue visitIntegerConstant(final IntegerConstantContext context) {
    final String literal = context.getText();

    assert (literal.length() > 1);
    final IntValue value = IntValue.valueOf(literal.substring(1));
    final IROperand operand = new IRIntConstant(value);

    return new ReturnValue(operand);
  }

  @Override
  public final ReturnValue visitRealConstant(final RealConstantContext context) {
    final String literal = context.getText();

    assert (literal.length() > 1);
    final RealValue value = RealValue.valueOf(literal.substring(1));
    final IROperand operand = new IRRealConstant(value);

    return new ReturnValue(operand);
  }

}

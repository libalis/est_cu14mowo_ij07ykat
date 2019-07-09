package e2c.middleend.ir.visitors;

import e2c.errors.middleend.InvalidIRException;
import e2c.errors.middleend.InvalidIRInstructionException;
import e2c.frontend.semantics.symbols.FunctionSymbol;
import e2c.frontend.semantics.symbols.SymbolTableFactory;
import e2c.frontend.semantics.types.ArrayType;
import e2c.frontend.semantics.types.PrimitiveType;
import e2c.frontend.semantics.types.Type;
import e2c.frontend.semantics.values.IntValue;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRInstructionList;
import e2c.middleend.ir.IROperand;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.IRVariable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static e2c.middleend.ir.IRInstruction.*;

/**
 * IR visitor that performs several sanity checks on a program's IR code. These include:
 * <ul>
 *  <li>
 *    ensure that there are no cycles in the instruction lists and that the lists are
 *    well-formed
 *  </li>
 *  <li>
 *    ensure that all variable names are (locally) unique
 *  </li>
 *  <li>
 *    ensure that all function names are unique
 *  </li>
 *  <li>
 *    ensure that all labels are (locally) unique
 *  </li>
 *  <li>
 *    ensure that the last instruction of each function is a RET instruction
 *  </li>
 *  <li>
 *    ensure that only defined variables are used and that references are set correctly
 *  </li>
 *  <li>
 *    ensure that only defined functions are called
 *  </li>
 *  <li>
 *    ensure that only defined labels are jumped to and that references are set correctly
 *  </li>
 *  <li>
 *    ensure that all parameter and return types are primitive
 *  </li>
 *  <li>
 *    ensure that all operand types match (as well as types of function calls and return
 *    instructions)
 *  </li>
 *  <li>
 *    ensure that all array lengths are non-negative
 *  </li>
 * </ul>
 * It should be used by creating a new instance and calling {@link #sanitize(IRProgram)} on it.
 */
public final class IRSanitizer extends BaseIRVisitor<IRSanitizer.Context, Void> {

  /**
   * Bundles all data that is gathered by the IR code sanitizer.
   */
  static final class Context {

    /**
     * The IR program that is sanitized.
     */
    public IRProgram program;

    /**
     * The IR function that is currently sanitized.
     */
    public IRFunction function;

    /**
     * Maps defined variable names to instances of {@link IRVariable}.
     */
    public Map<String, IRVariable> definedVariables;

    /**
     * Maps defined function names to instances of {@link IRFunction}.
     */
    public Map<String, IRFunction> definedFunctions;

    /**
     * Maps defined label names to instances of {@link LABEL}.
     */
    public Map<String, LABEL> definedLabels;

    /**
     * Creates a new context.
     */
    public Context() {
      this.definedVariables = new HashMap<String, IRVariable>();
      this.definedFunctions = new HashMap<String, IRFunction>();
      this.definedLabels = new HashMap<String, LABEL>();
    }

    /**
     * Creates and initializes a new context.
     *
     * @param program           the IR program that is sanitized
     * @param function          the IR function that is currently sanitized
     * @param definedVariables  defined variables
     * @param definedFunctions  defined functions
     * @param definedLabels     defined labels
     */
    public Context(final IRProgram program, final IRFunction function,
        final Map<String, IRVariable> definedVariables,
        final Map<String, IRFunction> definedFunctions,
        final Map<String, LABEL> definedLabels) {
      this.program = program;
      this.function = function;
      this.definedVariables = definedVariables;
      this.definedFunctions = definedFunctions;
      this.definedLabels = definedLabels;
    }

    /**
     * Creates a copy of the given context.
     *
     * @param other the context that should by copied
     * @return      a copy of the given context
     */
    public static final Context copy(final Context other) {
      if (other == null) {
        return new Context();
      }

      final Map<String, IRVariable> definedVariablesCopy =
          new HashMap<String, IRVariable>(other.definedVariables);

      final Map<String, IRFunction> definedFunctionsCopy =
          new HashMap<String, IRFunction>(other.definedFunctions);

      final Map<String, LABEL> definedLabelsCopy =
          new HashMap<String, LABEL>(other.definedLabels);

      return new Context(other.program, other.function,
          definedVariablesCopy, definedFunctionsCopy, definedLabelsCopy);
    }

  }


  // ============================================================


  /**
   * Performs several sanity checks on the program's IR code.
   *
   * @param program the program on which the sanity checks should be performed
   */
  public final void sanitize(final IRProgram program) {
    final Context context = new Context();
    context.program = program;

    program.accept(this, context);
  }


  // ============================================================


  private static final boolean allowedAsOperandType(final Type type) {
    if ((PrimitiveType.IntType.equals(type)) || (PrimitiveType.RealType.equals(type))) {
      return true;
    }

    return false;
  }

  private final void checkVariableUsage(final IRVariable variable,
      final IRInstruction instruction, final Context context) {
    final String variableName = variable.getName();

    if (!context.definedVariables.containsKey(variableName)) {
      throw new InvalidIRInstructionException(context.program, instruction, String.format(
          "undefined variable: '%s'", variableName));
    }

    if (context.definedVariables.get(variableName) != variable) {
      throw new InvalidIRInstructionException(context.program, instruction, String.format(
          "reference for variable '%s' does not match", variableName));
    }
  }

  private final void assertWellFormedList(final IRInstructionList instructions,
      final Context context) {
    final IRInstruction firstInstruction = instructions.getFirstInstruction();
    final IRInstruction lastInstruction = instructions.getLastInstruction();

    IRInstruction fastPointer = firstInstruction;
    IRInstruction slowPointer = firstInstruction;

    assert (fastPointer != null); // sentinel

    boolean slowStep = false;

    while (fastPointer != lastInstruction) {
      // check references for next instruction
      {
        if (fastPointer.getNext() == null) {
          throw new InvalidIRException(context.program,
              "unexpected end of instruction list");
        }
        if (fastPointer.getNext().getPrevious() != fastPointer) {
          throw new InvalidIRException(context.program,
              "invalid backward reference in next instruction");
        }
      }

      fastPointer = fastPointer.getNext();

      if (slowStep) {
        slowPointer = slowPointer.getNext();
      }
      slowStep = !slowStep;

      if (fastPointer == slowPointer) {
        // cycle detected
        throw new InvalidIRException(context.program, "loop in instruction list");
      }
    }
  }

  private final void checkAndRegisterLabels(final IRInstructionList instructions,
      final Context context) {
    final Map<String, LABEL> definedLabels = context.definedLabels;

    for (final IRInstruction instruction : instructions) {
      if (instruction instanceof LABEL) {
        final LABEL label = (LABEL) instruction;
        final String labelName = label.mnemonic();

        if (definedLabels.containsKey(labelName)) {
          throw new InvalidIRException(context.program, String.format(
              "redefined label '%s'", labelName));
        }

        definedLabels.put(labelName, label);
      }
    }
  }

  private final void checkArrayAccess(final IRVariable arrayVariable, final IROperand index,
      final IRInstruction instruction, final Context context) {
    final Type arrayVariableType = arrayVariable.getType();

    if (!(arrayVariableType instanceof ArrayType)) {
      throw new InvalidIRInstructionException(context.program, instruction, String.format(
          "variable '%s' is not an array", arrayVariable.getName()));
    }

    final Type indexType = index.getType();

    if (!PrimitiveType.IntType.equals(indexType)) {
      throw new InvalidIRInstructionException(context.program, instruction,
          "index operand must be of type 'int'");
    }
  }

  @Override
  protected final Void instruction(final IRInstruction instruction, final Context context) {
    final IROperand[][] operandSets =
        new IROperand[][] {instruction.getReadOperands(), instruction.getWrittenOperands()};

    for (final IROperand[] operandSet : operandSets) {
      for (final IROperand operand : operandSet) {
        if (operand instanceof IRVariable) {
          final IRVariable variable = (IRVariable) operand;
          checkVariableUsage(variable, instruction, context);
        }
      }
    }

    return null;
  }

  @Override
  protected final Void assignment(final Assignment assignment, final Context context) {
    final IRVariable targetVariable = assignment.getTargetVariable();
    if (targetVariable != null) {
      final Type targetType = targetVariable.getType();

      if (!allowedAsOperandType(targetType)) {
        throw new InvalidIRInstructionException(context.program, assignment, String.format(
            "invalid target type: '%s'", targetType));
      }
    }

    return instruction(assignment, context);
  }

  @Override
  protected final Void binaryOperation(final BinaryOperation binaryOperation, final Context
      context) {
    final IROperand leftOperand = binaryOperation.getLeftOperand();
    final IROperand rightOperand = binaryOperation.getRightOperand();

    final Type leftType = leftOperand.getType();
    final Type rightType = rightOperand.getType();

    if (!leftType.equals(rightType)) {
      throw new InvalidIRInstructionException(context.program, binaryOperation,
          "operand types do not match");
    }

    if (!allowedAsOperandType(leftType)) {
      throw new InvalidIRInstructionException(context.program, binaryOperation,
          String.format("invalid operand type '%s'", leftType));
    }

    // NOTE: rightType is implicitly checked by the 'equals' check above

    final IRVariable targetVariable = binaryOperation.getTargetVariable();

    final Type targetType = targetVariable.getType();

    if (!targetType.equals(leftType)) {
      throw new InvalidIRInstructionException(context.program, binaryOperation,
          "target type does not match operand types");
    }

    return assignment(binaryOperation, context);
  }

  @Override
  protected final Void jump(final Jump jump, final Context context) {
    final LABEL target = jump.getTarget();
    final String targetName = target.mnemonic();

    if (!context.definedLabels.containsKey(targetName)) {
      throw new InvalidIRInstructionException(context.program, jump, String.format(
          "undefined target label: '%s'", targetName));
    }

    if (context.definedLabels.get(targetName) != target) {
      throw new InvalidIRInstructionException(context.program, jump, String.format(
          "reference for target label '%s' does not match", targetName));
    }

    return instruction(jump, context);
  }

  @Override
  protected final Void conditionalJump(final ConditionalJump conditionalJump, final Context
      context) {
    final IROperand leftOperand = conditionalJump.getLeftOperand();
    final IROperand rightOperand = conditionalJump.getRightOperand();

    final Type leftType = leftOperand.getType();
    final Type rightType = rightOperand.getType();

    if (!leftType.equals(rightType)) {
      throw new InvalidIRInstructionException(context.program, conditionalJump,
          "operand types do not match");
    }

    if (!allowedAsOperandType(leftType)) {
      throw new InvalidIRInstructionException(context.program, conditionalJump,
          String.format("invalid operand type '%s'", leftType));
    }

    return jump(conditionalJump, context);
  }

  @Override
  protected final Void castOperation(final CastOperation castOperation, final Context context) {
    final Type declaredSourceType = castOperation.getSourceType();
    final Type declaredTargetType = castOperation.getTargetType();

    final Type actualSourceType = castOperation.getCastedOperand().getType();
    final Type actualTargetType = castOperation.getTargetVariable().getType();

    if (!actualSourceType.equals(declaredSourceType)) {
      throw new InvalidIRInstructionException(context.program, castOperation, String.format(
          "source type should be '%s'", declaredSourceType));
    }

    if (!actualTargetType.equals(declaredTargetType)) {
      throw new InvalidIRInstructionException(context.program, castOperation, String.format(
          "target type should be '%s'", declaredTargetType));
    }

    return instruction(castOperation, context);
  }


  // ============================================================


  private final void checkAndRegisterVariables(final List<IRVariable> newlyDefinedVariables,
      final Context context) {
    final Map<String, IRVariable> definedVariables = context.definedVariables;

    for (final IRVariable newlyDefinedVariable : newlyDefinedVariables) {
      final String variableName = newlyDefinedVariable.getName();

      if (definedVariables.containsKey(variableName)) {
        throw new InvalidIRException(context.program, String.format(
            "redefined variable '%s'", variableName));
      }

      definedVariables.put(variableName, newlyDefinedVariable);

      final Type variableType = newlyDefinedVariable.getType();
      if (variableType instanceof ArrayType) {
        final ArrayType arrayType = (ArrayType) variableType;

        for (final IntValue length : arrayType.getLengths()) {
          if (length.compareTo(IntValue.ZERO) < 0) {
            throw new InvalidIRException(context.program, "negative array length");
          }
        }
      }
    }
  }

  private final void checkAndRegisterFunctions(final List<IRFunction> functions,
      final Context context) {
    final Map<String, IRFunction> definedFunctions = context.definedFunctions;

    for (final IRFunction function : functions) {
      final String functionName = function.getName();

      if (definedFunctions.containsKey(functionName)) {
        throw new InvalidIRException(context.program, String.format(
            "redefined function '%s'", functionName));
      }

      definedFunctions.put(functionName, function);
    }
  }

  private final void registerLibraryFunctions(final Context context) {
    for (final FunctionSymbol libraryFunction : SymbolTableFactory.predefinedFunctions) {
      context.definedFunctions.put(libraryFunction.getName(),
          IRFunction.createStub(libraryFunction));
    }
  }

  @Override
  public final Void visit(final IRProgram program, final Context context) {
    // check that variable names are unique
    checkAndRegisterVariables(program.getGlobalVariables(), context);

    // check that function names are unique
    registerLibraryFunctions(context);
    checkAndRegisterFunctions(program.getFunctions(), context);

    final List<IRFunction> functions = program.getFunctions();
    for (final IRFunction function : functions) {
      function.accept(this, context);
    }

    return null;
  }

  @Override
  public final Void visit(final IRFunction function, final Context context) {
    final Context newContext = Context.copy(context);
    newContext.function = function;

    // check return type
    final Type declaredReturnType = function.getReturnType();
    if (!(PrimitiveType.VoidType.equals(declaredReturnType)
        || allowedAsOperandType(declaredReturnType))) {
      throw new InvalidIRException(newContext.program, String.format(
          "invalid return type: '%s'", declaredReturnType));
    }

    // check parameter types
    for (final IRVariable parameter : function.getParameters()) {
      final Type parameterType = parameter.getType();
      if (!allowedAsOperandType(parameterType)) {
        throw new InvalidIRException(context.program, String.format(
            "invalid parameter type: '%s'", parameterType));
      }
    }

    // check that variable names are unique
    checkAndRegisterVariables(function.getParameters(), newContext);
    checkAndRegisterVariables(function.getLocalVariables(), newContext);
    checkAndRegisterVariables(function.getVirtualRegisters(), newContext);

    // check instructions
    final IRInstructionList instructions = function.getInstructions();
    instructions.accept(this, newContext);

    // check that last instruction is RET
    final IRInstruction lastInstruction = instructions.getLastInstruction();
    if (lastInstruction == null || !(lastInstruction instanceof RET)) {
      throw new InvalidIRException(newContext.program, String.format(
          "function '%s' does not end with a RET instruction",
          function.getName()));
    }

    return null;
  }

  @Override
  public final Void visit(final IRInstructionList instructions, final Context context) {
    assertWellFormedList(instructions, context);
    checkAndRegisterLabels(instructions, context);

    for (final IRInstruction instruction : instructions) {
      instruction.accept(this, context);
    }

    return null;
  }

  @Override
  public final Void visit(final MOV mov, final Context context) {
    final Type operandType = mov.getSourceOperand().getType();

    if (!allowedAsOperandType(operandType)) {
      throw new InvalidIRInstructionException(context.program, mov, String.format(
          "invalid operand type '%s'", operandType));
    }

    final Type targetType = mov.getTargetVariable().getType();

    if (!operandType.equals(targetType)) {
      throw new InvalidIRInstructionException(context.program, mov,
          "target type does not match operand type");
    }

    return assignment(mov, context);
  }

  @Override
  public final Void visit(final PHI phi, final Context context) {
    final List<IROperand> sourceOperands = phi.getSourceOperands();
    if (sourceOperands.isEmpty()) {
      throw new InvalidIRInstructionException(context.program, phi,
          "a phi instruction needs at least one source operand");
    }

    final Type sourceOperandsType = sourceOperands.get(0).getType();

    if (!allowedAsOperandType(sourceOperandsType)) {
      throw new InvalidIRInstructionException(context.program, phi, String.format(
          "invalid source operand type '%s'", sourceOperandsType));
    }

    for (final IROperand sourceOperand : sourceOperands) {
      final Type sourceOperandType = sourceOperand.getType();
      if (!sourceOperandsType.equals(sourceOperandType)) {
        throw new InvalidIRInstructionException(context.program, phi,
            "types of source operands do not match");
      }
    }

    final Type targetType = phi.getTargetVariable().getType();

    if (!sourceOperandsType.equals(targetType)) {
      throw new InvalidIRInstructionException(context.program, phi,
          "target type does not match operand type");
    }

    return assignment(phi, context);
  }

  @Override
  public final Void visit(final LOAD load, final Context context) {
    final IRVariable arrayVariable = load.getArrayVariable();
    final IROperand index = load.getIndex();

    checkArrayAccess(arrayVariable, index, load, context);

    final Type baseType = ((ArrayType) load.getArrayVariable().getType()).getBaseType();
    final Type targetType = load.getTargetVariable().getType();

    if (!baseType.equals(targetType)) {
      throw new InvalidIRInstructionException(context.program, load,
          "target type does not match operand type");
    }

    return assignment(load, context);
  }

  @Override
  public final Void visit(final STORE store, final Context context) {
    final IRVariable arrayVariable = store.getArrayVariable();
    final IROperand index = store.getIndex();

    checkArrayAccess(arrayVariable, index, store, context);

    final Type baseType = ((ArrayType) store.getArrayVariable().getType()).getBaseType();
    final Type sourceType = store.getSourceOperand().getType();

    if (!baseType.equals(sourceType)) {
      throw new InvalidIRInstructionException(context.program, store,
          "target type does not match operand type");
    }

    return instruction(store, context);
  }

  @Override
  public final Void visit(final CALL call, final Context context) {
    final String functionName = call.getCallee();
    if (!context.definedFunctions.containsKey(functionName)) {
      throw new InvalidIRInstructionException(context.program, call, String.format(
          "unknown function: '%s'", functionName));
    }

    final IRFunction callee = context.definedFunctions.get(functionName);

    final List<IROperand> arguments = call.getArguments();
    final List<IRVariable> parameters = callee.getParameters();

    if (arguments.size() != parameters.size()) {
      throw new InvalidIRInstructionException(context.program, call,
          "wrong number of arguments");
    }

    final int numberOfArguments = arguments.size();
    for (int index = 0; index < numberOfArguments; ++index) {
      final IROperand argument = arguments.get(index);
      final IRVariable parameter = parameters.get(index);

      final Type argumentType = argument.getType();
      final Type parameterType = parameter.getType();

      if (!argumentType.equals(parameterType)) {
        throw new InvalidIRInstructionException(context.program, call, String.format(
            "wrong type of argument at position %d", index));
      }
    }

    final IRVariable targetVariable = call.getTargetVariable();
    final Type returnType = callee.getReturnType();

    if (PrimitiveType.VoidType.equals(returnType)) {
      if (targetVariable != null) {
        throw new InvalidIRInstructionException(context.program, call, String.format(
            "function '%s' does not return a value", functionName));
      }
    } else {
      if (targetVariable != null) {
        final Type targetType = targetVariable.getType();

        if (!returnType.equals(targetType)) {
          throw new InvalidIRInstructionException(context.program, call,
              "target type does not match return type");
        }
      }
    }

    return assignment(call, context);
  }

  @Override
  public final Void visit(final RET ret, final Context context) {
    final Type declaredReturnType = context.function.getReturnType();
    if (PrimitiveType.VoidType.equals(declaredReturnType)) {
      if (ret.hasReturnValue()) {
        throw new InvalidIRInstructionException(context.program, ret, "unexpected return value");
      }
    } else {
      if (!ret.hasReturnValue()) {
        throw new InvalidIRInstructionException(context.program, ret, "missing return value");
      }

      final Type actualReturnType = ret.getReturnValue().getType();

      if (!declaredReturnType.equals(actualReturnType)) {
        throw new InvalidIRInstructionException(context.program, ret,
            "return value's type does not match return type");
      }
    }

    return instruction(ret, context);
  }

}

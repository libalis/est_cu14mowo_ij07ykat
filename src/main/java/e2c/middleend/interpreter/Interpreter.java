package e2c.middleend.interpreter;

import e2c.errors.InternalCompilerException;
import e2c.frontend.semantics.types.ArrayType;
import e2c.frontend.semantics.types.Type;
import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.NumericValue;
import e2c.frontend.semantics.values.RealValue;
import e2c.middleend.ir.IRConstant;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRIntConstant;
import e2c.middleend.ir.IROperand;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.IRRealConstant;
import e2c.middleend.ir.IRVariable;
import e2c.middleend.ir.visitors.BaseIRVisitor;

import java.util.ArrayList;
import java.util.List;

import static e2c.frontend.semantics.types.PrimitiveType.IntType;
import static e2c.frontend.semantics.types.PrimitiveType.RealType;
import static e2c.middleend.ir.IRInstruction.*;

/**
 * A (very slow) interpreter of IR programs. Can be used to test the correctness of the generated
 * IR for a given E2 program. Create a new instance and call {@link #interpret(IRProgram)} or
 * {@link #interpret(IRProgram, LibraryImplementation)} on it to interpret an IR program.
 */
public final class Interpreter extends BaseIRVisitor<Interpreter.ProgramState, Void> {

  /**
   * Specifies how the interpreter deals with undefined behavior.
   */
  public static enum UndefinedHandler {

    IGNORE {

      @Override
      public final void handle(final String format, final Object... objects) {
        // do nothing
      }

    },

    WARN {

      @Override
      public final void handle(final String format, final Object... objects) {
        System.err.format("[!] " + format + "\n", objects);
      }

    },

    ERROR {

      @Override
      public final void handle(final String format, final Object... objects) {
        throw new InterpreterAbortedException(format, objects);
      }

    };

    /**
     * Callback method that the interpreter calls when it encounters undefined behavior.
     *
     * @param format  format string for the error message that describes the undefined behavior
     * @param objects arguments referenced in the format string
     */
    public abstract void handle(final String format, final Object... objects);

  }

  private static class InterpreterArray {

    private final Interpreter.ProgramState programState;

    private final IRVariable arrayVariable;
    private final IntValue length;

    private final NumericValue<?> DEFAULT_VALUE;

    private final NumericValue<?>[] arrayValues;

    private final UndefinedHandler undefinedHandler;

    public InterpreterArray(final Interpreter.ProgramState programState,
        final IRVariable arrayVariable, final IntValue length,
        final UndefinedHandler undefinedHandler) {
      this.programState = programState;

      this.arrayVariable = arrayVariable;

      // check if size fits into an int
      if (length.toInt() != length.toLong()) {
        throw new InternalCompilerException("array too large for interpreter");
      }

      this.arrayValues = (NumericValue<?>[])(new NumericValue[length.toInt()]);
      this.length = length;

      final Type baseType = ((ArrayType) this.arrayVariable.getType()).getBaseType();

      if (IntType.equals(baseType)) {
        this.DEFAULT_VALUE = IntValue.valueOf(0);
      } else {
        assert (RealType.equals(baseType));
        this.DEFAULT_VALUE = RealValue.valueOf(0.0);
      }

      this.undefinedHandler = undefinedHandler;
    }

    public final IRVariable getArrayVariable() {
      return this.arrayVariable;
    }

    public final IntValue getLength() {
      return this.length;
    }

    private final boolean inBounds(final IntValue index) {
      if (index.compareTo(IntValue.ZERO) < 0) {
        return false;
      }

      return index.compareTo(this.length) < 0;
    }

    public final NumericValue<?> get(final IntValue index) {
      if (inBounds(index)) {
        assert (index.toInt() == index.toLong());
        final int intIndex = index.toInt();

        if (this.arrayValues[intIndex] != null) {
          return this.arrayValues[intIndex];
        } else {
          if (!this.arrayVariable.isGlobal()) {
            this.undefinedHandler.handle(
                "element at index '%d' of local array '%s' uninitialized (at instruction '%s')",
                index.toLong(), this.arrayVariable, this.programState.currentInstruction);
          }

          return this.DEFAULT_VALUE;
        }
      } else {
        this.undefinedHandler.handle(
            "index '%d' is out of bounds (read in '%s' at instruction '%s')",
            index.toLong(), this.arrayVariable, this.programState.currentInstruction);

        return this.DEFAULT_VALUE;
      }
    }

    public final void set(final IntValue index, final NumericValue<?> value) {
      if (inBounds(index)) {
        assert (index.toInt() == index.toLong());
        final int intIndex = index.toInt();

        this.arrayValues[intIndex] = value;
      } else {
        this.undefinedHandler.handle(
            "index '%d' is out of bounds (write in '%s' at instruction '%s')",
            index.toLong(), this.arrayVariable, this.programState.currentInstruction);
      }
    }

  }

  private static class VariableValues {

    protected final Interpreter.ProgramState programState;

    protected final Object[] values;

    protected final UndefinedHandler undefinedHandler;

    public VariableValues(final int numberOfValues,
        final Interpreter.ProgramState programState,
        final UndefinedHandler undefinedHandler) {
      this.values = new Object[numberOfValues];

      this.programState = programState;
      this.undefinedHandler = undefinedHandler;
    }

    public final void registerArray(final InterpreterArray array) {
      final IRVariable arrayVariable = array.getArrayVariable();

      assert (arrayVariable.interpreterIndex < this.values.length);
      assert (this.values[arrayVariable.interpreterIndex] == null);

      this.values[arrayVariable.interpreterIndex] = array;
    }

    public final NumericValue<?> getValue(final IRVariable variable) {
      final Type type = variable.getType();

      assert (variable.interpreterIndex < this.values.length);

      if (this.values[variable.interpreterIndex] == null) {
        this.undefinedHandler.handle(
            "access of uninitialized variable '%s' at instruction '%s'",
            variable, this.programState.currentInstruction);

        if (IntType.equals(type)) {
          return IntValue.ZERO;
        } else if (RealType.equals(type)) {
          return RealValue.ZERO;
        } else {
          throw new InternalCompilerException(String.format("unknown variable type: '%s'", type));
        }
      }

      assert (this.values[variable.interpreterIndex] instanceof NumericValue<?>);
      return (NumericValue<?>)(this.values[variable.interpreterIndex]);
    }

    public final NumericValue<?> getValue(final IRVariable arrayVariable, final IntValue index) {
      assert (arrayVariable.getType() instanceof ArrayType);
      assert (arrayVariable.interpreterIndex < this.values.length);

      if (!(this.values[arrayVariable.interpreterIndex] instanceof InterpreterArray)) {
        throw new InternalCompilerException(String.format(
            "array '%s' has not been registered", arrayVariable));
      }

      return ((InterpreterArray) this.values[arrayVariable.interpreterIndex]).get(index);
    }

    public final void setValue(final IRVariable variable, final NumericValue<?> value) {
      assert (variable.interpreterIndex < this.values.length);
      this.values[variable.interpreterIndex] = value;
    }

    public final void setValue(final IRVariable arrayVariable, final IntValue index,
        final NumericValue<?> value) {
      assert (arrayVariable.getType() instanceof ArrayType);
      assert (arrayVariable.interpreterIndex < this.values.length);

      if (!(this.values[arrayVariable.interpreterIndex] instanceof InterpreterArray)) {
        throw new InternalCompilerException(String.format(
            "array '%s' has not been registered", arrayVariable));
      }

      ((InterpreterArray) this.values[arrayVariable.interpreterIndex]).set(index, value);
    }

  }

  private static final class StackFrame extends VariableValues {

    private final IRFunction function;

    private final CALL returnAddress;

    public StackFrame(final int numberOfValues,
        final Interpreter.ProgramState programState,
        final UndefinedHandler undefinedHandler, final IRFunction function,
        final CALL returnAddress) {
      super(numberOfValues, programState, undefinedHandler);

      this.function = function;
      this.returnAddress = returnAddress;
    }

    public final IRFunction getFunction() {
      return this.function;
    }

    public final CALL getReturnAddress() {
      return this.returnAddress;
    }

  }

  /**
   * Represents the state of a program that is currently executed by the interpreter.
   */
  static final class ProgramState {

    private final IRProgram program;

    private final LibraryImplementation libraryImplementation;

    private IntValue exitCode;

    private final VariableValues globalVariables;
    private final List<StackFrame> stackFrames;

    private IRInstruction currentInstruction;

    /**
     * Creates a new program state instance.
     *
     * @param program               the IR program
     * @param undefinedHandler      specifies how the interpreter should act upon undefined
     *                              behavior during execution
     * @param libraryImplementation the library implementation that is used by the interpreter
     */
    public ProgramState(final IRProgram program, final UndefinedHandler undefinedHandler,
        final LibraryImplementation libraryImplementation) {
      this.program = program;
      this.globalVariables =
          new VariableValues(program.getGlobalVariables().size(), this, undefinedHandler);
      this.stackFrames = new ArrayList<StackFrame>();
      this.libraryImplementation = libraryImplementation;
    }

    /**
     * Returns the IR program that this program state belongs to.
     *
     * @return the IR program that this program state belongs to
     */
    public final IRProgram getProgram() {
      return this.program;
    }

    /**
     * Returns the library implementation that is used.
     *
     * @return the library implementation that is used
     */
    public final LibraryImplementation getLibraryImplementation() {
      return this.libraryImplementation;
    }

    /**
     * Returns the exit code after the program's execution has finished.
     *
     * @return the exit code after the program's execution has finished
     */
    public final IntValue getExitCode() {
      return this.exitCode;
    }

    /**
     * Sets the exit code of the program after its execution has finished.
     *
     * @param exitCode the exit code of the program
     */
    public final void setExitCode(final IntValue exitCode) {
      this.exitCode = exitCode;
    }

    private final VariableValues getGlobalVariables() {
      return this.globalVariables;
    }

    /**
     * Returns the current stack frame.
     *
     * @return the current stack frame
     */
    public final StackFrame getCurrentStackFrame() {
      return this.stackFrames.get(this.stackFrames.size() - 1);
    }

    /**
     * Pushes a stack frame to the top of the execution stack.
     *
     * @param stackFrame the stack frame that should be pushed
     */
    public final void pushStackFrame(final StackFrame stackFrame) {
      this.stackFrames.add(stackFrame);
    }

    /**
     * Pushes the top-most stack frame from the execution stack.
     */
    public final void popStackFrame() {
      this.stackFrames.remove(this.stackFrames.size() - 1);
    }

    /**
     * Returns the IR instruction that the interpreter executes next.
     *
     * @return the IR instruction that the interpreter executes next
     */
    public final IRInstruction getCurrentInstruction() {
      return this.currentInstruction;
    }

    /**
     * Sets the IR instruction that the interpreter executes next.
     *
     * @param currentInstruction the IR instruction that the interpreter executes next
     */
    public final void setCurrentInstruction(final IRInstruction currentInstruction) {
      this.currentInstruction = currentInstruction;
    }

    /**
     * Returns the current value of an IR operand. In case of a constant, its value is returned. In
     * case of a variable, its current value (as defined by the current program state) is determined
     * and returned.
     *
     * @param operand the operand whose value should be determined
     * @return        the value of the operand
     */
    public final NumericValue<?> getValue(final IROperand operand) {
      if (operand instanceof IRConstant) {
        if (IntType.equals(operand.getType())) {
          return ((IRIntConstant) operand).getValue();
        } else {
          assert (RealType.equals(operand.getType()));
          return ((IRRealConstant) operand).getValue();
        }
      } else {
        assert (operand instanceof IRVariable);

        final IRVariable variable = (IRVariable) operand;

        if (variable.isGlobal()) {
          return this.globalVariables.getValue(variable);
        } else {
          return getCurrentStackFrame().getValue(variable);
        }
      }
    }

    /**
     * Returns the value of an array element as defined by the current program state.
     *
     * @param arrayVariable the array variable
     * @param index         the index of the array element
     * @return              the element's current value
     */
    public final NumericValue<?> getValue(final IRVariable arrayVariable, final IntValue index) {
      assert (arrayVariable.getType() instanceof ArrayType);

      if (arrayVariable.isGlobal()) {
        return this.globalVariables.getValue(arrayVariable, index);
      } else {
        return getCurrentStackFrame().getValue(arrayVariable, index);
      }
    }

    /**
     * Sets the value of a variable.
     *
     * @param variable  the variable whose value should be set
     * @param value     the new value of the variable
     */
    public final void setValue(final IRVariable variable, final NumericValue<?> value) {
      if (variable.isGlobal()) {
        this.globalVariables.setValue(variable, value);
      } else {
        getCurrentStackFrame().setValue(variable, value);
      }
    }

    /**
     * Sets the value of an array element.
     *
     * @param arrayVariable the array variable
     * @param index         the index of the array element whose value should be set
     * @param value         the new value of the array element
     */
    public final void setValue(final IRVariable arrayVariable, final IntValue index,
        final NumericValue<?> value) {
      assert (arrayVariable.getType() instanceof ArrayType);

      if (arrayVariable.isGlobal()) {
        this.globalVariables.setValue(arrayVariable, index, value);
      } else {
        getCurrentStackFrame().setValue(arrayVariable, index, value);
      }
    }

  }


  // ***********************************************************************************************


  private final UndefinedHandler undefinedHandler;


  /**
   * Creates a new instance of the interpreter that warns if uninitialized variables are accessed.
   */
  public Interpreter() {
    this(UndefinedHandler.WARN);
  }

  /**
   * Creates a new instance of the interpreter.
   *
 * @param undefinedHandler      specifies how the interpreter should act upon undefined behavior
                                during execution
   */
  public Interpreter(final UndefinedHandler undefinedHandler) {
    this.undefinedHandler = undefinedHandler;
  }

  private final IRFunction findFunction(final String functionName, final ProgramState
      programState) {
    for (final IRFunction function : programState.getProgram().getFunctions()) {
      if (functionName.equals(function.getName())) {
        return function;
      }
    }

    throw new InternalCompilerException(String.format(
        "unknown function '%s'", functionName));
  }

  private final IntValue getSerializedLength(final IRVariable arrayVariable) {
    final ArrayType type = (ArrayType) arrayVariable.getType();
    return type.getSerializedLength();
  }

  private final StackFrame createStackFrame(final ProgramState programState,
      final IRFunction function, final CALL call) {
    final int numberOfValues =
        function.getParameters().size()
        + function.getLocalVariables().size()
        + function.getVirtualRegisters().size();

    final StackFrame stackFrame =
        new StackFrame(numberOfValues, programState, this.undefinedHandler, function, call);

    final List<IRVariable> localVariables = function.getLocalVariables();
    for (final IRVariable localVariable : localVariables) {
      if (localVariable.getType() instanceof ArrayType) {
        final IntValue length = getSerializedLength(localVariable);
        final InterpreterArray array =
            new InterpreterArray(programState, localVariable, length, this.undefinedHandler);

        stackFrame.registerArray(array);
      }
    }

    return stackFrame;
  }

  private final StackFrame createAndInitializeStackFrame(final CALL call, final ProgramState
      programState) {
    final IRFunction callee = findFunction(call.getCallee(), programState);
    final StackFrame stackFrame = createStackFrame(programState, callee, call);

    final List<IRVariable> parameters = callee.getParameters();
    final List<IROperand> arguments = call.getArguments();

    assert (parameters.size() == arguments.size());

    final int numberOfParameters = parameters.size();
    for (int parameterIndex = 0; parameterIndex < numberOfParameters; ++parameterIndex) {
      final IRVariable parameter = parameters.get(parameterIndex);
      final NumericValue<?> argumentValue = programState.getValue(arguments.get(parameterIndex));

      stackFrame.setValue(parameter, argumentValue);
    }

    return stackFrame;
  }

  private final int compare(final ConditionalJump conditionalJump,
      final ProgramState programState) {
    final NumericValue<?> leftValue = programState.getValue(conditionalJump.getLeftOperand());
    final NumericValue<?> rightValue = programState.getValue(conditionalJump.getRightOperand());

    if (leftValue instanceof IntValue) {
      return ((IntValue) leftValue).compareTo((IntValue) rightValue);
    } else {
      assert (leftValue instanceof RealValue);
      return ((RealValue) leftValue).compareTo((RealValue) rightValue);
    }
  }

  private static final NOP END_OF_PROGRAM = new NOP();


  // ===============================================================


  /**
   * Interpret the given IR program using the default library implementation.
   *
   * @param program the IR program that should be interpreted
   * @return        the program's exit code
   */
  public final IntValue interpret(final IRProgram program) {
    return interpret(program, new DefaultLibraryImplementation(this.undefinedHandler));
  }

  /**
   * Interpret the given IR program using an arbitrary library implementation.
   *
   * @param program               the program that should be interpreted
   * @param libraryImplementation the library implementation that should be used
   * @return                      the program's exit code
   */
  public final IntValue interpret(final IRProgram program,
      final LibraryImplementation libraryImplementation) {
    final ProgramState programState =
        new ProgramState(program, this.undefinedHandler, libraryImplementation);
    program.accept(this, programState);

    return programState.getExitCode();
  }


  // ===============================================================


  @Override
  public final Void visit(final IRProgram program, final ProgramState programState) {
    assignVariableIndices(program);

    final List<IRVariable> globalVariables = program.getGlobalVariables();
    for (final IRVariable globalVariable : globalVariables) {
      final Type globalVariableType = globalVariable.getType();

      if (globalVariableType instanceof ArrayType) {
        final IntValue length = getSerializedLength(globalVariable);
        final InterpreterArray array =
            new InterpreterArray(programState, globalVariable, length, this.undefinedHandler);

        programState.getGlobalVariables().registerArray(array);
      } else {
        if (IntType.equals(globalVariableType)) {
          programState.setValue(globalVariable, IntValue.ZERO);
        } else {
          assert (RealType.equals(globalVariableType));
          programState.setValue(globalVariable, RealValue.ZERO);
        }
      }
    }

    final IRFunction main = findFunction("main", programState);
    final StackFrame stackFrame = createStackFrame(programState, main, null);

    programState.pushStackFrame(stackFrame);
    programState.setCurrentInstruction(main.getInstructions().getFirstInstruction());

    IRInstruction instruction;
    while ((instruction = programState.getCurrentInstruction()) != END_OF_PROGRAM) {
      if (instruction == null) {
        throw new InternalCompilerException("reached end of instruction list");
      }

      instruction.accept(this, programState);

      // for recursive functions, the next instruction to execute may be the same instruction
      // as the last one (RET -> RET); the next instruction pointer is already set correctly
      // when the RET instruction is executed; thus, we do not need to do here anything
      // in case of a RET instruction
      if (instruction == programState.getCurrentInstruction()
          && !(instruction instanceof RET) && !(instruction instanceof CALL)) {
        programState.setCurrentInstruction(instruction.getNext());
      }
    }

    return null;
  }

  @Override
  public final Void visit(final IRFunction function, final ProgramState programState) {
    throw new InternalCompilerException(
        "Interpreter.visit(IRFunction) should not be called from outside");
  }

  @Override
  public Void visit(final NOP nop, final ProgramState programState) {
    // NOP: do nothing
    return null;
  }

  @Override
  public Void visit(final LABEL label, final ProgramState programState) {
    // LABEL: do nothing
    return null;
  }

  @Override
  public Void visit(final MOV mov, final ProgramState programState) {
    final NumericValue<?> sourceValue = programState.getValue(mov.getSourceOperand());
    final IRVariable targetVariable = mov.getTargetVariable();

    programState.setValue(targetVariable, sourceValue);

    return null;
  }

  @Override
  public Void visit(final PHI phi, final ProgramState programState) {
    throw new InternalCompilerException("cannot interpret PHI instruction");
  }

  @Override
  public Void visit(final LOAD load, final ProgramState programState) {
    final IntValue indexValue = (IntValue) programState.getValue(load.getIndex());
    final IRVariable arrayVariable = load.getArrayVariable();
    final IRVariable targetVariable = load.getTargetVariable();

    programState.setValue(targetVariable, programState.getValue(arrayVariable, indexValue));

    return null;
  }

  @Override
  public Void visit(final STORE store, final ProgramState programState) {
    final IntValue indexValue = (IntValue) programState.getValue(store.getIndex());
    final IRVariable arrayVariable = store.getArrayVariable();
    final NumericValue<?> sourceValue = programState.getValue(store.getSourceOperand());

    programState.setValue(arrayVariable, indexValue, sourceValue);

    return null;
  }

  @Override
  public Void visit(final ADD add, final ProgramState programState) {
    final NumericValue<?> leftValue = programState.getValue(add.getLeftOperand());
    final NumericValue<?> rightValue = programState.getValue(add.getRightOperand());
    final IRVariable targetVariable = add.getTargetVariable();

    if (IntType.equals(targetVariable.getType())) {
      programState.setValue(targetVariable, ((IntValue) leftValue).add((IntValue) rightValue));
    } else {
      assert (RealType.equals(targetVariable.getType()));
      programState.setValue(targetVariable, ((RealValue) leftValue).add((RealValue) rightValue));
    }

    return null;
  }

  @Override
  public Void visit(final SUB sub, final ProgramState programState) {
    final NumericValue<?> leftValue = programState.getValue(sub.getLeftOperand());
    final NumericValue<?> rightValue = programState.getValue(sub.getRightOperand());
    final IRVariable targetVariable = sub.getTargetVariable();

    if (IntType.equals(targetVariable.getType())) {
      programState.setValue(targetVariable, ((IntValue) leftValue).sub((IntValue) rightValue));
    } else {
      assert (RealType.equals(targetVariable.getType()));
      programState.setValue(targetVariable, ((RealValue) leftValue).sub((RealValue) rightValue));
    }

    return null;
  }

  @Override
  public Void visit(final MUL mul, final ProgramState programState) {
    final NumericValue<?> leftValue = programState.getValue(mul.getLeftOperand());
    final NumericValue<?> rightValue = programState.getValue(mul.getRightOperand());
    final IRVariable targetVariable = mul.getTargetVariable();

    if (IntType.equals(targetVariable.getType())) {
      programState.setValue(targetVariable, ((IntValue) leftValue).mul((IntValue) rightValue));
    } else {
      assert (RealType.equals(targetVariable.getType()));
      programState.setValue(targetVariable, ((RealValue) leftValue).mul((RealValue) rightValue));
    }

    return null;
  }

  @Override
  public Void visit(final DIV div, final ProgramState programState) {
    final NumericValue<?> leftValue = programState.getValue(div.getLeftOperand());
    final NumericValue<?> rightValue = programState.getValue(div.getRightOperand());
    final IRVariable targetVariable = div.getTargetVariable();

    if (IntType.equals(targetVariable.getType())) {
      final IntValue dividend = (IntValue) leftValue;
      final IntValue divisor = (IntValue) rightValue;

      if (divisor.equals(IntValue.ZERO)) {
        this.undefinedHandler.handle(
            "integer division by 0 at instruction '%s'",
            programState.currentInstruction);

        programState.setValue(targetVariable, IntValue.ZERO);
      } else if (dividend.equals(IntValue.MIN_VALUE) && divisor.equals(IntValue.MINUS_ONE)) {
        this.undefinedHandler.handle(
            "overflow in integer division",
            programState.currentInstruction);

        programState.setValue(targetVariable, IntValue.MIN_VALUE);
      } else {
        programState.setValue(targetVariable, ((IntValue) leftValue).div((IntValue) rightValue));
      }
    } else {
      programState.setValue(targetVariable, ((RealValue) leftValue).div((RealValue) rightValue));
    }

    return null;
  }

  @Override
  public Void visit(final JMP jmp, final ProgramState programState) {
    programState.setCurrentInstruction(jmp.getTarget());

    return null;
  }

  @Override
  public Void visit(final JEQ jeq, final ProgramState programState) {
    final LABEL target = jeq.getTarget();

    final int compareResult = compare(jeq, programState);
    if (compareResult == 0) {
      programState.setCurrentInstruction(target);
    }

    return null;
  }

  @Override
  public Void visit(final JNE jne, final ProgramState programState) {
    final LABEL target = jne.getTarget();

    final int compareResult = compare(jne, programState);
    if (compareResult != 0) {
      programState.setCurrentInstruction(target);
    }

    return null;
  }

  @Override
  public Void visit(final JLT jlt, final ProgramState programState) {
    final LABEL target = jlt.getTarget();

    final int compareResult = compare(jlt, programState);
    if (compareResult < 0) {
      programState.setCurrentInstruction(target);
    }

    return null;
  }

  @Override
  public Void visit(final JLE jle, final ProgramState programState) {
    final LABEL target = jle.getTarget();

    final int compareResult = compare(jle, programState);
    if (compareResult <= 0) {
      programState.setCurrentInstruction(target);
    }

    return null;
  }

  @Override
  public Void visit(final JGT jgt, final ProgramState programState) {
    final LABEL target = jgt.getTarget();

    final int compareResult = compare(jgt, programState);
    if (compareResult > 0) {
      programState.setCurrentInstruction(target);
    }

    return null;
  }

  @Override
  public Void visit(final JGE jge, final ProgramState programState) {
    final LABEL target = jge.getTarget();

    final int compareResult = compare(jge, programState);
    if (compareResult >= 0) {
      programState.setCurrentInstruction(target);
    }

    return null;
  }

  @Override
  public Void visit(final CALL call, final ProgramState programState) {
    final String callee = call.getCallee();

    final IRVariable targetVariable = call.getTargetVariable();
    final List<IROperand> arguments = call.getArguments();

    final NumericValue<?> resultValue;

    switch (callee) {
      case "writeChar": {
        assert (arguments.size() == 1);

        final IntValue parameterValue = (IntValue) programState.getValue(arguments.get(0));
        resultValue = programState.libraryImplementation.writeChar(parameterValue);

        programState.setCurrentInstruction(call.getNext());

        break;
      }
      case "readChar": {
        assert (arguments.size() == 0);

        resultValue = programState.libraryImplementation.readChar();

        programState.setCurrentInstruction(call.getNext());

        break;
      }
      case "writeInt": {
        assert (arguments.size() == 1);

        final IntValue parameterValue = (IntValue) programState.getValue(arguments.get(0));
        resultValue = programState.libraryImplementation.writeInt(parameterValue);

        programState.setCurrentInstruction(call.getNext());

        break;
      }
      case "readInt": {
        assert (arguments.size() == 0);

        resultValue = programState.libraryImplementation.readInt();

        programState.setCurrentInstruction(call.getNext());

        break;
      }
      case "writeReal": {
        assert (arguments.size() == 1);

        final RealValue parameterValue = (RealValue) programState.getValue(arguments.get(0));
        resultValue = programState.libraryImplementation.writeReal(parameterValue);

        programState.setCurrentInstruction(call.getNext());

        break;
      }
      case "readReal": {
        assert (arguments.size() == 0);

        resultValue = programState.libraryImplementation.readReal();

        programState.setCurrentInstruction(call.getNext());

        break;
      }
      case "exit": {
        assert (arguments.size() == 1);

        final IntValue parameterValue = (IntValue) programState.getValue(arguments.get(0));
        resultValue = programState.libraryImplementation.exit(parameterValue);

        programState.setExitCode((IntValue) resultValue);
        programState.setCurrentInstruction(END_OF_PROGRAM);

        break;
      }
      case "time": {
        assert (arguments.size() == 0);

        resultValue = programState.libraryImplementation.time();

        programState.setCurrentInstruction(call.getNext());

        break;
      }
      default: {
        // not a library function
        final StackFrame newStackFrame = createAndInitializeStackFrame(call, programState);
        programState.pushStackFrame(newStackFrame);

        programState.setCurrentInstruction(
            newStackFrame.getFunction().getInstructions().getFirstInstruction());

        resultValue = null; // result will be set when RET instruction is interpreted
      }
    }

    if (targetVariable != null && resultValue != null) {
      programState.setValue(targetVariable, resultValue);
    }

    return null;
  }

  @Override
  public Void visit(final RET ret, final ProgramState programState) {
    final CALL returnAddress = programState.getCurrentStackFrame().getReturnAddress();

    if (ret.hasReturnValue()) {
      final NumericValue<?> returnValue = programState.getValue(ret.getReturnValue());

      programState.popStackFrame();

      if (returnAddress == null) {
        // return from main function -> set exit code
        programState.setExitCode((IntValue) returnValue);
      } else {
        final IRVariable targetVariable = returnAddress.getTargetVariable();
        if (targetVariable != null) {
          programState.setValue(targetVariable, returnValue);
        }
      }
    } else {
      programState.popStackFrame();
    }

    if (returnAddress == null) {
      programState.setCurrentInstruction(END_OF_PROGRAM);
    } else {
      programState.setCurrentInstruction(returnAddress.getNext());
    }

    return null;
  }

  @Override
  public Void visit(final I2R i2r, final ProgramState programState) {
    final IntValue castedValue = (IntValue) programState.getValue(i2r.getCastedOperand());
    final IRVariable targetVariable = i2r.getTargetVariable();

    programState.setValue(targetVariable, RealValue.valueOf(castedValue.toLong()));

    return null;
  }

  @Override
  public Void visit(final R2I r2i, final ProgramState programState) {
    final RealValue castedValue = (RealValue) programState.getValue(r2i.getCastedOperand());
    final IRVariable targetVariable = r2i.getTargetVariable();

    programState.setValue(targetVariable, IntValue.valueOf((long) castedValue.toDouble()));

    return null;
  }

  @SuppressWarnings("unchecked")
  private final void assignVariableIndices(final IRProgram program) {
    // assign indices for the global variables
    {
      int interpreterIndex = 0;
      for (final IRVariable globalVariable : program.getGlobalVariables()) {
        globalVariable.interpreterIndex = interpreterIndex;
        ++interpreterIndex;
      }
    }

    // assign indices for the local variables
    {
      for (final IRFunction function : program.getFunctions()) {
        final List<IRVariable>[] variableSets =
            (List<IRVariable>[])(new List[] {
                function.getParameters(),
                function.getLocalVariables(),
                function.getVirtualRegisters()
            });

        int interpreterIndex = 0;
        for (final List<IRVariable> variableSet : variableSets) {
          for (final IRVariable variable : variableSet) {
            variable.interpreterIndex = interpreterIndex;
            ++interpreterIndex;
          }
        }
      }
    }
  }

}

package e2c.middleend.ir;

import e2c.backend.memory.HardwareRegister;
import e2c.frontend.semantics.symbols.FunctionSymbol;
import e2c.frontend.semantics.symbols.VariableSymbol;
import e2c.frontend.semantics.types.FunctionType;
import e2c.frontend.semantics.types.Type;
import e2c.middleend.ir.visitors.IRVisitor;
import e2c.middleend.optimizer.data.ControlFlowGraph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a single IR function. This class also offers methods for creating and adding
 * parameters ({@link #createParameter(VariableSymbol)}), local variables
 * ({@link #createLocalVariable(VariableSymbol)}) and virtual registers
 * ({@link #createVirtualRegister(Type)}). Additionally, this class offers helper methods for
 * creating function 'stubs' ({@link #createStub(FunctionSymbol)} et al.) which simplify the
 * handling of library functions that are not defined in the IR program itself.
 */
public final class IRFunction {

  private final String name;

  private final Type returnType;

  private final IRInstructionList instructions;

  private final List<IRVariable> parameters;
  private final List<IRVariable> localVariables;
  private final List<IRVariable> virtualRegisters;

  // used to create (locally) unique variable names
  private final Map<String, Integer> variableNumbering;
  private static int virtualRegisterCounter;

  private int stackFrameSize;
  private final Set<HardwareRegister> usedCalleeSaveRegisters;
  private final Set<HardwareRegister> usedCallerSaveRegisters;

  private ControlFlowGraph controlFlowGraph;

  /**
   * Creates a new IR function. Parameters, local variables, virtual registers and instructions are
   * added manually later (makes construction easier).
   *
   * @param name        the name of the new function
   * @param returnType  the return type of the new function
   */
  public IRFunction(final String name, final Type returnType) {
    this.name = name;

    this.returnType = returnType;

    this.instructions = new IRInstructionList();

    this.parameters = new ArrayList<IRVariable>();
    this.localVariables = new ArrayList<IRVariable>();
    this.virtualRegisters = new ArrayList<IRVariable>();

    this.variableNumbering = new HashMap<String, Integer>();

    this.usedCalleeSaveRegisters = new LinkedHashSet<HardwareRegister>();
    this.usedCallerSaveRegisters = new LinkedHashSet<HardwareRegister>();
  }

  /**
   * Returns the name of this function.
   *
   * @return the name of this function
   */
  public final String getName() {
    return this.name;
  }

  /**
   * Returns the return type of this function.
   *
   * @return the return type of this function
   */
  public final Type getReturnType() {
    return this.returnType;
  }

  /**
   * Returns the list of IR instructions this function consists of.
   *
   * @return the list of IR instructions this function consists of
   */
  public final IRInstructionList getInstructions() {
    return this.instructions;
  }

  private final IRVariable createIRVariable(final String name, final Type type) {
    final int nextNumberForVariableName = (this.variableNumbering.containsKey(name))
        ? (this.variableNumbering.get(name) + 1)
        : (0);
    this.variableNumbering.put(name, nextNumberForVariableName);

    final String numberedName = String.format("%s$%d", name, nextNumberForVariableName);
    return new IRVariable(numberedName, type, false);
  }

  /**
   * Adds a local variable to this IR function. The local variable has to have a unique name. In
   * case of doubt, use {@link #createLocalVariable(VariableSymbol)} instead.
   *
   * @param localVariable the local variable to add to this function
   */
  public final void addLocalVariable(final IRVariable localVariable) {
    this.localVariables.add(localVariable);
  }

  /**
   * Creates a new local variable for a given variable symbol. This method automatically handles
   * the renaming of the variable if multiple variables with the same name occur. The new variable
   * is automatically added to the list of local variables of this function.
   *
   * @param variableSymbol  the variable symbol for which a new local variable should be created
   * @return                the newly created local variable
   */
  public final IRVariable createLocalVariable(final VariableSymbol variableSymbol) {
    final IRVariable localVariable =
        createIRVariable(variableSymbol.getName(), variableSymbol.getType());
    this.localVariables.add(localVariable);

    return localVariable;
  }

  /**
   * Creates a new local variable with the given name and type. This method automatically handles
   * the renaming of the variable if multiple variables with the same name occur. The new variable
   * is automatically added to the list of local variables of this function.
   *
   * @param name  the name of the new local variable
   * @param type  the type of the new local variable
   * @return      the newly created local variable
   */
  public final IRVariable createLocalVariable(final String name, final Type type) {
    final IRVariable localVariable = createIRVariable(name, type);
    this.localVariables.add(localVariable);

    return localVariable;
  }

  /**
   * Adds a parameter to this IR function. The parameter has to have a unique name. In case of
   * doubt, use {@link #createParameter(VariableSymbol)} instead.
   *
   * @param parameter the parameter to add to this function
   */
  public final void addParameter(final IRVariable parameter) {
    this.parameters.add(parameter);
  }

  /**
   * Creates a new parameter for a given variable symbol. This method automatically handles
   * the renaming of the parameter if multiple variables with the same name occur. The new parameter
   * is automatically added to the list of parameters of this function.
   *
   * @param variableSymbol  the variable symbol for which a new parameter should be created
   * @return                the newly created parameter
   */
  public final IRVariable createParameter(final VariableSymbol variableSymbol) {
    final IRVariable parameter =
        createIRVariable(variableSymbol.getName(), variableSymbol.getType());
    this.parameters.add(parameter);

    return parameter;
  }

  /**
   * Creates a new parameter with the given name and type. This method automatically handles the
   * renaming of the parameter if multiple variables with the same name occur. The new parameter is
   * automatically added to the list of parameters of this function.
   *
   * @param name  the name of the new parameter
   * @param type  the type of the new parameter
   * @return      the newly created parameter
   */
  public final IRVariable createParameter(final String name, final Type type) {
    final IRVariable parameter = createIRVariable(name, type);
    this.parameters.add(parameter);

    return parameter;
  }

  /**
   * Adds a virtual register to this IR function. The virtual register has to have a unique name. In
   * case of doubt, use {@link #createVirtualRegister(Type)}} instead.
   *
   * @param virtualRegister the virtual register to add to this function
   */
  public final void addVirtualRegister(final IRVariable virtualRegister) {
    this.virtualRegisters.add(virtualRegister);
  }

  /**
   * Creates a new virtual register for this function and adds it to the list of virtual registers.
   * This method automatically handles the numbering of the virtual registers.
   *
   * @param type  the type of the virtual register
   * @return      the newly created virtual register
   */
  public final IRVariable createVirtualRegister(final Type type) {
    final String name = String.format("%%v%d", this.virtualRegisterCounter);
    ++this.virtualRegisterCounter;

    final IRVariable virtualRegister = new IRVariable(name, type, false, true);
    this.virtualRegisters.add(virtualRegister);

    return virtualRegister;
  }

  /**
   * Removes a variable from this function's list of local variables.
   *
   * @param variable  the variable that should be removed
   */
  public final void removeLocalVariable(final IRVariable variable) {
    this.localVariables.remove(variable);
  }

  /**
   * Removes a virtual register from this function's list of virtual registers.
   *
   * @param virtualRegister the virtual register that should be removed
   */
  public final void removeVirtualRegister(final IRVariable virtualRegister) {
    this.virtualRegisters.remove(virtualRegister);
  }

  /**
   * Returns the list of parameters of this IR function.
   *
   * @return the list of parameters of this IR function
   */
  public final List<IRVariable> getParameters() {
    return Collections.unmodifiableList(this.parameters);
  }

  /**
   * Returns the list of local variables of this IR function.
   *
   * @return the list of local variables of this IR function
   */
  public final List<IRVariable> getLocalVariables() {
    return Collections.unmodifiableList(this.localVariables);
  }

  /**
   * Returns the list of virtual registers of this function.
   *
   * @return the list of virtual registers of this function
   */
  public final List<IRVariable> getVirtualRegisters() {
    return Collections.unmodifiableList(this.virtualRegisters);
  }

  /**
   * Returns the stack frame size that has been computed for this IR function.
   *
   * @return the stack frame size of this IR function
   */
  public final int getStackFrameSize() {
    return this.stackFrameSize;
  }

  /**
   * Returns a set of the callee save registers that this function uses.
   *
   * @return  a set of the callee save registers that this function uses
   */
  public final Set<HardwareRegister> getUsedCalleeSaveRegisters() {
    return Collections.unmodifiableSet(this.usedCalleeSaveRegisters);
  }

  /**
   * Clears the set of callee save registers that this function uses.
   */
  public final void clearUsedCalleeSaveRegisters() {
    this.usedCalleeSaveRegisters.clear();
  }

  /**
   *  Adds a register to the set of callee save registers that this function uses.
   *
   *  @param register the register to add to the set of callee save registers this function uses
   */
  public final void addUsedCalleeSaveRegister(final HardwareRegister register) {
    this.usedCalleeSaveRegisters.add(register);
  }

  /**
   * Returns a set of the caller save registers that this function uses.
   *
   * @return  a set of the caller save registers that this function uses
   */
  public final Set<HardwareRegister> getUsedCallerSaveRegisters() {
    return Collections.unmodifiableSet(this.usedCallerSaveRegisters);
  }

  /**
   * Clears the set of caller save registers that this function uses.
   */
  public final void clearUsedCallerSaveRegisters() {
    this.usedCallerSaveRegisters.clear();
  }

  /**
   *  Adds a register to the set of caller save registers that this function uses.
   *
   *  @param register the register to add to the set of caller save registers this function uses
   */
  public final void addUsedCallerSaveRegister(final HardwareRegister register) {
    this.usedCallerSaveRegisters.add(register);
  }

  /**
   * Sets the required stack frame size of this IR function.
   *
   * @param stackFrameSize  the required stack frame size of this IR function
   */
  public final void setStackFrameSize(final int stackFrameSize) {
    this.stackFrameSize = stackFrameSize;
  }

  /**
   * Returns the control flow graph of this IR function (or null if the control flow graph has not
   * been computed yet).
   *
   * @return  the control flow graph this IR function (of null if the control flow graph has not
   *          been computed yet)
   */
  public final ControlFlowGraph getControlFlowGraph() {
    return this.controlFlowGraph;
  }

  /**
   * Sets the control flow graph of this IR function.
   *
   * @param controlFlowGraph  the new control flow graph of this IR function
   */
  public final void setControlFlowGraph(final ControlFlowGraph controlFlowGraph) {
    this.controlFlowGraph = controlFlowGraph;
  }

  /**
   * Creates a 'stub' IR function. Such a stub simplifies the handling of library functions which
   * are not defined inside the IR program itself (using stubs avoid some special cases).
   *
   * @param callee          the name of the stub function
   * @param returnType      the return type of the stub function
   * @param parameterTypes  the types of the parameters of the stub function
   * @return                a new IRFunction that represents the stub
   */
  public static final IRFunction createStub(final String callee, final Type returnType,
      final Type... parameterTypes) {
    final IRFunction stub = new IRFunction(callee, returnType);

    for (final Type parameterType : parameterTypes) {
      final IRVariable parameter = stub.createVirtualRegister(parameterType);
      stub.parameters.add(parameter);
    }

    return stub;
  }

  /**
   * Creates a 'stub' IR function. Such a stub simplifies the handling of library functions which
   * are not defined inside the IR program itself (using stubs avoid some special cases).
   *
   * @param callee        the name of the stub function
   * @param functionType  the type of the stub function
   * @return              a new IRFunction that represents the stub
   */
  public static final IRFunction createStub(final String callee, final FunctionType functionType) {
    final List<Type> parameterTypes = functionType.getParameterTypes();

    return createStub(callee, functionType.getReturnType(),
        parameterTypes.toArray(new Type[parameterTypes.size()]));
  }

  /**
   * Creates a 'stub' IR function. Such a stub simplifies the handling of library functions which
   * are not defined inside the IR program itself (using stubs avoid some special cases).
   *
   * @param functionSymbol  the function symbol for which a stub should be created
   * @return                a new IRFunction that represents the stub
   */
  public static final IRFunction createStub(final FunctionSymbol functionSymbol) {
    return createStub(functionSymbol.getName(), (FunctionType) (functionSymbol.getType()));
  }

  /**
   * 'accept' method for the visitor pattern (necessary for double dispatch).
   *
   * @param visitor   the visitor that visits this function
   * @param parameter parameter that should be passed to the visitor
   * @param <P>       type of the visitor's parameters
   * @param <R>       type of the visitor's return values
   * @return          the visitor's return value for this function
   */
  public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  /**
   * Restores the internal counters that are used to create (locally) unique names for local
   * variables and virtual registers. This method is only needed after the deserialization of an IR
   * program since in this case all counters are not initialized.
   */
  public final void restoreRenamingCounters() {
    // restore counters for local variables and parameters
    {
      final Pattern pattern = Pattern.compile("^([a-z]*)\\$([0-9]*)$");

      @SuppressWarnings("unchecked")
      final List<IRVariable>[] variableSets = (List<IRVariable>[])
          (new List[] {this.parameters, this.localVariables});
      for (final List<IRVariable> variableSet : variableSets) {
        for (final IRVariable variable : variableSet) {
          final String name = variable.getName();
          final Matcher matcher = pattern.matcher(name);

          if (matcher.find()) {
            final String baseName = matcher.group(1);
            assert (baseName != null);
            final String numberString = matcher.group(2);
            assert (numberString != null);

            final int number = Integer.parseInt(numberString);

            if (this.variableNumbering.containsKey(baseName)) {
              this.variableNumbering.put(
                  baseName, Math.max(number, this.variableNumbering.get(baseName)));
            } else {
              this.variableNumbering.put(baseName, number);
            }
          }
        }
      }
    }

    // restore counters for virtual registers
    {
      final Pattern pattern = Pattern.compile("^%v([0-9]*)$");

      for (final IRVariable virtualRegister : this.virtualRegisters) {
        final String name = virtualRegister.getName();
        final Matcher matcher = pattern.matcher(name);

        if (matcher.find()) {
          final String numberString = matcher.group(1);
          assert (numberString != null);

          final int number = Integer.parseInt(numberString);
          this.virtualRegisterCounter = Math.max(this.virtualRegisterCounter, number);
        }
      }
    }
  }

}

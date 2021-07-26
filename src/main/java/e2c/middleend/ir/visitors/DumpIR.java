package e2c.middleend.ir.visitors;

import e2c.frontend.semantics.types.PrimitiveType;
import e2c.frontend.semantics.types.Type;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.IRVariable;
import e2c.util.io.SafeWriter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * IR visitor that prints a textual representation of the program's IR. It should be used by
 * creating a new instance and calling {@link #dump(IRProgram, SafeWriter)}) on it.
 */
public final class DumpIR extends BaseIRVisitor<SafeWriter, Void> {

  private static final String INDENTATION_FUNCTION_INFO = "  ";
  private static final String INDENTATION_INSTRUCTION = "      ";
  private static final String INDENTATION_LABEL = "    ";

  /**
   * Prints a textual representation of a program's IR.
   *
   * @param program the program for which the textual representation should be printed
   * @param writer  the writer that the textual representation should be written to
   */
  public final void dump(final IRProgram program, final SafeWriter writer) {
    visit(program, writer);
  }

  @Override
  protected final Void instruction(final IRInstruction instruction, final SafeWriter writer) {
    writer.write("%s%s\n", INDENTATION_INSTRUCTION, instruction.toString());

    return null;
  }

  private final void printVariableDeclarations(final List<IRVariable> variables,
      final String indentation, final String key, final SafeWriter writer) {
    // we use a tree map to ensure a deterministic ordering in the output;
    // this allows us to compare the results more easily
    final Map<Type, List<IRVariable>> variablesByType =
        new TreeMap<Type, List<IRVariable>>(Comparator.comparing(Type::toString));
    {
      for (final IRVariable variable : variables) {
        final Type type = variable.getType();

        if (variablesByType.containsKey(type)) {
          variablesByType.get(type).add(variable);
        } else {
          final List<IRVariable> variableList = new ArrayList<IRVariable>();
          variableList.add(variable);
          variablesByType.put(type, variableList);
        }
      }
    }

    for (final Map.Entry<Type, List<IRVariable>> typeAndVariables : variablesByType.entrySet()) {
      final Type type = typeAndVariables.getKey();

      writer.write("%s%s ", indentation, key);

      for (final IRVariable variable : typeAndVariables.getValue()) {
        writer.write("%s ", variable.getName());
      }

      writer.write(": %s\n", type);
    }
  }

  @Override
  public final Void visit(final IRProgram program, final SafeWriter writer) {
    writer.write("# source program: %s\n\n", program.getSourceInfo().getFileName());

    final List<IRVariable> globalVariables = program.getGlobalVariables();
    printVariableDeclarations(globalVariables, "", ".global", writer);

    if (!globalVariables.isEmpty()) {
      writer.write("\n");
    }

    // visit functions
    super.visit(program, writer);

    writer.flush();

    return null;
  }

  @Override
  public final Void visit(final IRFunction function, final SafeWriter writer) {
    writer.write(".func %s", function.getName());

    final Type returnType = function.getReturnType();
    if (returnType != null && !PrimitiveType.VoidType.equals(returnType)) {
      writer.write(" : %s", returnType);
    }

    writer.write("\n");

    // parameters
    {
      // NOTE: do _NOT_ use printVariableDeclarations here as we have to ensure the correct
      // ordering!
      final List<IRVariable> parameters = function.getParameters();
      for (final IRVariable parameter : parameters) {
        writer.write("%s.param %s : %s\n",
            INDENTATION_FUNCTION_INFO, parameter.getName(), parameter.getType());
      }
    }

    // locals
    printVariableDeclarations(
        function.getLocalVariables(), INDENTATION_FUNCTION_INFO, ".local", writer);

    // virtual registers
    printVariableDeclarations(
        function.getVirtualRegisters(), INDENTATION_FUNCTION_INFO, ".virt", writer);

    writer.write("%s.code\n", INDENTATION_FUNCTION_INFO);

    super.visit(function, writer);

    writer.write("\n");

    return null;
  }

  @Override
  public final Void visit(final IRInstruction.LABEL label, final SafeWriter writer) {
    writer.write("%s%s\n", INDENTATION_LABEL, label.toString());

    return null;
  }

}

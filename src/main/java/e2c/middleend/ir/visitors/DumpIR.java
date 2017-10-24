package e2c.middleend.ir.visitors;

import e2c.frontend.semantics.types.PrimitiveType;
import e2c.frontend.semantics.types.Type;
import e2c.middleend.ir.IRFunction;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRProgram;
import e2c.middleend.ir.IRVariable;
import e2c.util.FileUtil;

import java.io.BufferedWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * IR visitor that prints a textual representation of the program's IR. It should be used by
 * creating a new instance and calling {@link #dump(IRProgram, BufferedWriter)}) on it.
 */
public final class DumpIR extends BaseIRVisitor<BufferedWriter, Void> {

  private static final String INDENTATION_FUNCTION_INFO = "  ";
  private static final String INDENTATION_INSTRUCTION = "      ";
  private static final String INDENTATION_LABEL = "    ";

  /**
   * Prints a textual representation of a program's IR.
   *
   * @param program the program for which the textual representation should be printed
   * @param writer  the writer that the textual representation should be written to
   */
  public final void dump(final IRProgram program, final BufferedWriter writer) {
    visit(program, writer);
  }

  @Override
  protected final Void instruction(final IRInstruction instruction, final BufferedWriter writer) {
    FileUtil.write(INDENTATION_INSTRUCTION, writer);
    FileUtil.write(instruction.toString(), writer);
    FileUtil.write("\n", writer);

    return null;
  }

  private final void printVariableDeclarations(final List<IRVariable> variables,
      final String indentation, final String key, final BufferedWriter writer) {
    // we use a tree map to ensure a deterministic ordering in the output;
    // this allows us to compare the results more easily
    final Map<Type, List<IRVariable>> variablesByType =
        new TreeMap<Type, List<IRVariable>>(new Comparator<Type>() {

          @Override
          public final int compare(final Type type1, final Type type2) {
            return type1.toString().compareTo(type2.toString());
          }

        });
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

      FileUtil.write(indentation + key + " ", writer);

      for (final IRVariable variable : typeAndVariables.getValue()) {
        FileUtil.write(variable.getName(), writer);
        FileUtil.write(" ", writer);
      }

      FileUtil.write(": ", writer);

      FileUtil.write(type, writer);

      FileUtil.write("\n", writer);
    }
  }

  @Override
  public final Void visit(final IRProgram program, final BufferedWriter writer) {
    FileUtil.write(
        String.format("# source program: %s\n\n", program.getSourceInfo().getFileName()), writer);

    final List<IRVariable> globalVariables = program.getGlobalVariables();
    printVariableDeclarations(globalVariables, "", ".global", writer);

    if (!globalVariables.isEmpty()) {
      FileUtil.write("\n", writer);
    }

    // visit functions
    super.visit(program, writer);

    FileUtil.flushWriter(writer);

    return null;
  }

  @Override
  public final Void visit(final IRFunction function, final BufferedWriter writer) {
    FileUtil.write(".func ", writer);
    FileUtil.write(function.getName(), writer);

    final Type returnType = function.getReturnType();
    if (returnType != null && !PrimitiveType.VoidType.equals(returnType)) {
      FileUtil.write(" : ", writer);
      FileUtil.write(returnType, writer);
    }

    FileUtil.write("\n", writer);

    // parameters
    {
      // NOTE: do _NOT_ use printVariableDeclarations here as we have to ensure the correct
      // ordering!
      final List<IRVariable> parameters = function.getParameters();
      for (final IRVariable parameter : parameters) {
        FileUtil.write(INDENTATION_FUNCTION_INFO + ".param ", writer);

        FileUtil.write(parameter.getName(), writer);
        FileUtil.write(" : ", writer);
        FileUtil.write(parameter.getType(), writer);

        FileUtil.write("\n", writer);
      }
    }

    // locals
    printVariableDeclarations(
        function.getLocalVariables(), INDENTATION_FUNCTION_INFO, ".local", writer);

    // virtual registers
    printVariableDeclarations(
        function.getVirtualRegisters(), INDENTATION_FUNCTION_INFO, ".virt", writer);

    FileUtil.write(INDENTATION_FUNCTION_INFO + ".code\n", writer);

    super.visit(function, writer);

    FileUtil.write("\n", writer);

    return null;
  }

  @Override
  public final Void visit(final IRInstruction.LABEL label, final BufferedWriter writer) {
    FileUtil.write(INDENTATION_LABEL, writer);
    FileUtil.write(label.toString(), writer);
    FileUtil.write("\n", writer);

    return null;
  }

}

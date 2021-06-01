package e2c.middleend.ir;

import e2c.info.SourceInfo;
import e2c.middleend.ir.visitors.IRVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static e2c.middleend.ir.IRInstruction.LABEL;

/**
 * Represents a whole program as IR code. This class also offers a method for creating unique labels
 * in the generated program ({@link #createLabel()}).
 */
public final class IRProgram {

  private final SourceInfo sourceInfo;

  private final List<IRVariable> globalVariables;
  private final List<IRFunction> functions;

  private int labelCounter = 0;

  /**
   * Creates a new IR program.
   *
   * @param sourceInfo  additional information about the input program
   */
  public IRProgram(final SourceInfo sourceInfo) {
    this.sourceInfo = sourceInfo;

    this.globalVariables = new ArrayList<IRVariable>();
    this.functions = new ArrayList<IRFunction>();
  }

  /**
   * Returns additional information about the input program.
   *
   * @return additional information about the input program
   */
  public final SourceInfo getSourceInfo() {
    return this.sourceInfo;
  }

  /**
   * Adds a global variable to this program.
   *
   * @param globalVariable  the global variable to add to this program
   */
  public final void addGlobalVariable(final IRVariable globalVariable) {
    this.globalVariables.add(globalVariable);
  }

  /**
   * Adds an IR function to this program.
   *
   * @param function the IR function to add to this program
   */
  public final void addFunction(final IRFunction function) {
    this.functions.add(function);
  }

  /**
   * Removes an IR function from this program.
   *
   * @param function  the IR function that should be removed
   */
  public final void removeFunction(final IRFunction function) {
    this.functions.remove(function);
  }

  /**
   * Returns a list of all the global variables of this program.
   *
   * @return a list of all the global variables of this program
   */
  public final List<IRVariable> getGlobalVariables() {
    return Collections.unmodifiableList(this.globalVariables);
  }

  /**
   * Returns a list of all functions of this program.
   *
   * @return a list of all functions of this program
   */
  public final List<IRFunction> getFunctions() {
    return Collections.unmodifiableList(this.functions);
  }

  /**
   * Creates a new and unique label for this program.
   *
   * @return a new and unique label for this program
   */
  public final LABEL createLabel() {
    final LABEL label = new LABEL(this.labelCounter);
    ++this.labelCounter;

    return label;
  }

  /**
   * 'accept' method for the visitor pattern (necessary for double dispatch).
   *
   * @param visitor   the visitor that visits this program
   * @param parameter parameter that should be passed to the visitor
   * @param <P>       type of the visitor's parameters
   * @param <R>       type of the visitor's return values
   * @return          the visitor's return value for this program
   */
  public final <P, R> R accept(final IRVisitor<P, R> visitor, final P parameter) {
    return visitor.visit(this, parameter);
  }

  /**
   * Restores the internal counter that is used to create (globally) unique names for labels. This
   * method is only needed after the deserialization of an IR program since in this case the counter
   * is not initialized.
   */
  public final void restoreLabelCounter() {
    for (final IRFunction function : this.functions) {
      for (final IRInstruction instruction : function.getInstructions()) {
        if (instruction instanceof LABEL) {
          final LABEL label = (LABEL) instruction;
          if (label.getNumber() >= this.labelCounter) {
            this.labelCounter = label.getNumber() + 1;
          }
        }
      }
    }
  }

}

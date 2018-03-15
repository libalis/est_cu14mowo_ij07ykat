package e2c.middleend.optimizer.misc;

import e2c.errors.InternalCompilerException;
import e2c.middleend.ir.IRInstruction;
import e2c.middleend.ir.IRInstruction.*;
import e2c.middleend.ir.IROperand;
import e2c.middleend.ir.IRVariable;
import e2c.middleend.ir.visitors.BaseIRVisitor;

import java.util.List;

/**
 * Helper class that provides a simple interface for the replacement of certain operands in
 * arbitrary instructions. For example, assume that all (reading) usages of a variable 'x' should
 * be replaced by the constant value '13' (as performed during constant propagation) and that the
 * program contains the following instructions:
 *
 *   a = CALL foo(x, b)
 *   c = ADD x, d
 *   RET x
 *
 * Iterate over all instructions and use {@link #getReadOperands(IRInstruction)} to get all operands
 * that are read in the given instruction as instances of {@link ReplaceableOperand}. Iterate over
 * these instances to find operands that match the variable 'x' that should be replaced
 * ({@link ReplaceableOperand#get()}) and perform the actual replacement for all matches
 * ({@link ReplaceableOperand#set(IROperand)}). Note that the replacement is independent of the
 * concrete instructions (i.e., the CALL, ADD, and RET instructions of the example are handled in
 * the exact same way). This yields the following instructions for the example above:
 *
 *   a = CALL foo(13, b)
 *   c = ADD 13, d
 *   RET 13
 */
public final class OperandReplacer {

  /**
   * Represents a single (target or source) operand that can be replaced.
   */
  public abstract static class ReplaceableOperand {

    private final boolean isWritten;

    private ReplaceableOperand(final boolean isWritten) {
      this.isWritten = isWritten;
    }

    /**
     * Returns whether the operand is written in the instruction it is used in (i.e., whether the
     * operand is a target variable).
     *
     * @return  true, if the operand is written in the instruction it is used in
     */
    public final boolean isWritten() {
      return this.isWritten;
    }

    /**
     * Returns whether the operand is read in the instruction it is used in (i.e., whether the
     * operand is a source operand).
     *
     * @return  true, if the operand is read in the instruction it is used in
     */
    public final boolean isRead() {
      return !this.isWritten;
    }

    /**
     * Returns the actual, underlying IR operand.
     *
     * @return  the actual, underlying IR operand
     */
    public abstract IROperand get();

    /**
     * Replaces the original operand with a new IR operand.
     *
     * @param newOperand  the new IR operand that the original operand should be replaced with
     */
    public abstract void set(final IROperand newOperand);

  }

  private abstract static class IndexedReplaceableOperand extends ReplaceableOperand {

    protected final int index;

    private IndexedReplaceableOperand(final int index, final boolean isWritten) {
      super(isWritten);
      this.index = index;
    }

  }

  private OperandReplacer() {
    /* intentionally left blank */
  }

  /**
   * Returns all operands that are read in the given IR instruction as instances of
   * {@link ReplaceableOperand}.
   *
   * @param instruction the IR instruction for which the read operands should be returned
   * @return            the operands that are read in the given IR instruction
   */
  public static final ReplaceableOperand[] getReadOperands(final IRInstruction instruction) {
    return instruction.accept(new BaseIRVisitor<Void, ReplaceableOperand[]>() {

        @Override
        public final ReplaceableOperand[] instruction(final IRInstruction instruction,
            final Void parameter) {
          // if this method is reached, no other case was triggered
          // -> instruction does not read any operands
          return new ReplaceableOperand[0];
        }

        @Override
        public final ReplaceableOperand[] conditionalJump(final ConditionalJump jump,
            final Void parameter) {
          return new ReplaceableOperand[] {
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return jump.getLeftOperand();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  jump.setLeftOperand(newOperand);
                }

              },
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return jump.getRightOperand();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  jump.setRightOperand(newOperand);
                }

              }
          };
        }

        @Override
        public final ReplaceableOperand[] binaryOperation(final BinaryOperation binaryOperation,
            final Void parameter) {
          return new ReplaceableOperand[] {
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return binaryOperation.getLeftOperand();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  binaryOperation.setLeftOperand(newOperand);
                }

              },
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return binaryOperation.getRightOperand();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  binaryOperation.setRightOperand(newOperand);
                }

              }
          };
        }

        @Override
        public final ReplaceableOperand[] castOperation(final CastOperation castOperation,
            final Void parameter) {
          return new ReplaceableOperand[] {
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return castOperation.getCastedOperand();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  castOperation.setCastedOperand(newOperand);
                }

              }
          };
        }

        @Override
        public final ReplaceableOperand[] visit(final MOV mov, final Void parameter) {
          return new ReplaceableOperand[] {
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return mov.getSourceOperand();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  mov.setSourceOperand(newOperand);
                }

              }
          };
        }

        @Override
        public final ReplaceableOperand[] visit(final PHI phi, final Void parameter) {
          final List<IROperand> sourceOperands = phi.getSourceOperands();
          final int numberOfOperands = sourceOperands.size();

          final ReplaceableOperand[] operands = new ReplaceableOperand[numberOfOperands];

          for (int index = 0; index < numberOfOperands; ++index) {
            final IROperand operand = sourceOperands.get(index);

            operands[index] = new IndexedReplaceableOperand(index, false) {

                @Override
                public final IROperand get() {
                  return phi.getSourceOperands().get(this.index);
                }

                @Override
                public final void set(final IROperand newOperand) {
                  phi.setSourceOperand(this.index, newOperand);
                }

            };
          }

          return operands;
        }

        @Override
        public final ReplaceableOperand[] visit(final LOAD load, final Void parameter) {
          return new ReplaceableOperand[] {
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return load.getArrayVariable();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  if (!(newOperand instanceof IRVariable)) {
                    throw new InternalCompilerException("array must be a variable");
                  }
                  load.setArrayVariable((IRVariable) newOperand);
                }

              },
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return load.getIndex();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  load.setIndex(newOperand);
                }

              }
          };
        }

        @Override
        public final ReplaceableOperand[] visit(final CALL call, final Void parameter) {
          final List<IROperand> arguments = call.getArguments();
          final int numberOfOperands = arguments.size();

          final ReplaceableOperand[] operands = new ReplaceableOperand[numberOfOperands];

          for (int index = 0; index < numberOfOperands; ++index) {
            final IROperand operand = arguments.get(index);

            operands[index] = new IndexedReplaceableOperand(index, false) {

                @Override
                public final IROperand get() {
                  return call.getArguments().get(this.index);
                }

                @Override
                public final void set(final IROperand newOperand) {
                  call.setArgument(this.index, newOperand);
                }

            };
          }

          return operands;
        }

        @Override
        public final ReplaceableOperand[] visit(final STORE store, final Void parameter) {
          return new ReplaceableOperand[] {
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return store.getArrayVariable();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  if (!(newOperand instanceof IRVariable)) {
                    throw new InternalCompilerException("array must be a variable");
                  }
                  store.setArrayVariable((IRVariable) newOperand);
                }

              },
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return store.getIndex();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  store.setIndex(newOperand);
                }

              },
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return store.getSourceOperand();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  store.setSourceOperand(newOperand);
                }

              }
          };
        }

        @Override
        public final ReplaceableOperand[] visit(final RET ret, final Void parameter) {
          if (!ret.hasReturnValue()) {
            return new ReplaceableOperand[0];
          }

          return new ReplaceableOperand[] {
              new ReplaceableOperand(false) {

                @Override
                public final IROperand get() {
                  return ret.getReturnValue();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  ret.setReturnValue(newOperand);
                }

              }
          };
        }

    }, null);
  }

  /**
   * Returns all operands that are written in the given IR instruction as instances of
   * {@link ReplaceableOperand}.
   *
   * @param instruction the IR instruction for which the written operands should be returned
   * @return            the operands that are written in the given IR instruction
   */
  public static final ReplaceableOperand[] getWrittenOperands(final IRInstruction instruction) {
    return instruction.accept(new BaseIRVisitor<Void, ReplaceableOperand[]>() {

        @Override
        public final ReplaceableOperand[] instruction(final IRInstruction instruction,
            final Void parameter) {
          // if this method is reached, no other case was triggered
          // -> instruction does not write any operands
          return new ReplaceableOperand[0];
        }

        @Override
        public final ReplaceableOperand[] assignment(final Assignment assignment,
            final Void parameter) {
          return new ReplaceableOperand[] {
              new ReplaceableOperand(true) {

                @Override
                public final IROperand get() {
                  return assignment.getTargetVariable();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  if (!(newOperand instanceof IRVariable)) {
                    throw new InternalCompilerException("target operand has to be a variable");
                  }

                  assignment.setTargetVariable((IRVariable) newOperand);
                }

              }
          };
        }

        @Override
        public final ReplaceableOperand[] visit(final CALL call, final Void parameter) {
          if (call.getTargetVariable() == null) {
            // the target variable of a call instruction is optional
            return new ReplaceableOperand[0];
          }

          return new ReplaceableOperand[] {
              new ReplaceableOperand(true) {

                @Override
                public final IROperand get() {
                  return call.getTargetVariable();
                }

                @Override
                public final void set(final IROperand newOperand) {
                  if (newOperand == null) {
                    call.setTargetVariable(null);
                  } else {
                    if (!(newOperand instanceof IRVariable)) {
                      throw new InternalCompilerException("target operand has to be a variable");
                    }

                    call.setTargetVariable((IRVariable) newOperand);
                  }
                }

              }
          };
        }

    }, null);
  }

  /**
   * Return all operands that are used (read or written) in the given IR instruction as instances of
   * {@link ReplaceableOperand}.
   *
   * @param instruction the IR instruction for which the used operands should be returned
   * @return            the operands that are used in the given IR instruction
   */
  public static final ReplaceableOperand[] getOperands(final IRInstruction instruction) {
    final ReplaceableOperand[] writtenOperands = getWrittenOperands(instruction);
    final ReplaceableOperand[] readOperands = getReadOperands(instruction);

    final int numberOfWrittenOperands = writtenOperands.length;
    final int numberOfReadOperands = readOperands.length;

    final ReplaceableOperand[] allOperands =
        new ReplaceableOperand[numberOfWrittenOperands + numberOfReadOperands];

    int index = 0;

    // copy written operands
    while (index < numberOfWrittenOperands) {
      allOperands[index] = writtenOperands[index];
      ++index;
    }

    // copy read operands
    while (index < numberOfWrittenOperands + numberOfReadOperands) {
      allOperands[index] = readOperands[index - numberOfWrittenOperands];
      ++index;
    }

    return allOperands;
  }

  /**
   * Replaces all occurrences (reads and writes) of a given IR operand by a new IR operand in the
   * given IR instruction.
   *
   * @param instruction     the IR instruction that the replacement should be performed on
   * @param originalOperand the original IR operand
   * @param newOperand      the new IR operand
   */
  public static final void replaceAll(final IRInstruction instruction,
      final IROperand originalOperand, final IROperand newOperand) {
    final ReplaceableOperand[] operands = getOperands(instruction);
    for (final ReplaceableOperand operand : operands) {
      if (operand.get().equals(originalOperand)) {
        operand.set(newOperand);
      }
    }
  }

}

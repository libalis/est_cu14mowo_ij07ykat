package e2c.frontend.ast.visitors;

import e2c.frontend.ast.*;
import e2c.util.FileUtil;

import java.io.BufferedWriter;

/**
 * Example visitor. This visitor implementation collects some statistics about the AST and prints
 * the results to a {@link BufferedWriter}. The parameter of the visit methods is used to
 * propagate the code level. The return value of the visit methods is unused.
 */
public class StatisticVisitor extends BaseASTVisitor<Integer, Void> {

  private final BufferedWriter writer;

  private int functionNumberOfLevels;
  private long functionNumberOfLoops;

  private long numberOfASTNodes;

  /**
   * Creates a new instance of the AST visitor.
   *
   * @param writer  a {@link BufferedWriter} that the statistics should be written to
   */
  public StatisticVisitor(final BufferedWriter writer) {
    this.writer = writer;
  }

  /**
   * Runs the visitor.
   *
   * @param node  the root node of the AST
   */
  public final void analyze(final ASTNode node) {
    node.accept(this, 0);
  }

  /**
   * Counts the number of AST nodes.
   *
   * @param astNode       the AST node that is visited in a pre-order manner
   * @param currentLevel  the current level
   * @return              not used
   */
  @Override
  protected Void prolog(final ASTNode astNode, final Integer currentLevel) {
    this.numberOfASTNodes++;

    return null;
  }

  /**
   * Prints the number of AST nodes.
   *
   * @param program       the program node that is visited
   * @param currentLevel  the current level
   * @return              not used
   */
  @Override
  public Void visit(final Program program, final Integer currentLevel) {
    this.numberOfASTNodes = 0;

    super.visit(program, currentLevel);

    FileUtil.format(this.writer, "%nNumber of AST nodes: %d%n%n%n%n",
        this.numberOfASTNodes);

    return null;
  }

  /**
   * Collects and prints information about loops, arithmetic expressions and levels.
   *
   * @param functionDeclaration the function declaration node that is visited
   * @param currentLevel        the current level
   * @return                    not used
   */
  @Override
  public Void visit(final FunctionDeclaration functionDeclaration, final Integer currentLevel) {
    FileUtil.format(this.writer, "-------------[ %s ]-------------%n",
        functionDeclaration.getFunctionName());

    this.functionNumberOfLevels = 0;
    this.functionNumberOfLoops = 0;

    FileUtil.format(this.writer, "Arithmetic Expressions: ");

    // Call visit method from BaseASTVisitor which traverses the subtree.
    super.visit(functionDeclaration, 0);

    FileUtil.format(this.writer, "%n");
    FileUtil.format(this.writer, "Number of Loops: %d%n",
        this.functionNumberOfLoops);
    FileUtil.format(this.writer, "Maximum number of levels: %d%n",
        this.functionNumberOfLevels);
    FileUtil.format(this.writer, "%n");

    return null;
  }

  /**
   * Gets the maximum level.
   *
   * @param block         the block node that is visited
   * @param currentLevel  the current level
   * @return              not used
   */
  @Override
  public Void visit(final Block block, final Integer currentLevel) {
    final int nextLevel = currentLevel + 1;

    this.functionNumberOfLevels = Math.max(this.functionNumberOfLevels, nextLevel);

    return super.visit(block, nextLevel);
  }

  /**
   * Counts the number of loops.
   *
   * @param whileStatement  the while statement node that is visited
   * @param currentLevel    the current level
   * @return                not used
   */
  /** TODO: Uncomment this after project exercise 1c
  @Override
  public Void visit(final WhileStatement whileStatement, final Integer currentLevel) {
    this.functionNumberOfLoops++;

    return super.visit(whileStatement, currentLevel);
  }
  */

  /**
   * Prints the operator of arithmetic expressions inorder.
   *
   * @param binaryExpression  the binary expression node that is visited
   * @param currentLevel      the current level
   * @return                  not used
   */
  @Override
  public Void visit(final BinaryExpression binaryExpression, final Integer currentLevel) {
    // Traversal code is copied from BaseASTVisitor
    // because the operator needs to be printed inorder.
    prolog(binaryExpression, currentLevel);

    final Expression leftOperand = binaryExpression.getLeftOperand();
    visitChild(binaryExpression, leftOperand, currentLevel);

    if (binaryExpression.isArithmeticExpression()) {
      FileUtil.write(binaryExpression.getOperator().toString(), this.writer);
    }

    final Expression rightOperand = binaryExpression.getRightOperand();
    visitChild(binaryExpression, rightOperand, currentLevel);

    return epilog(binaryExpression, currentLevel);
  }

}

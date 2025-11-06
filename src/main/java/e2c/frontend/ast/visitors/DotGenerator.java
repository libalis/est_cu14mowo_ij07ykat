package e2c.frontend.ast.visitors;

import e2c.frontend.ast.*;
import e2c.util.io.SafeWriter;

public class DotGenerator extends BaseASTVisitor<Long, Void> {
  private final SafeWriter writer;
  private long counter;

  public DotGenerator(final SafeWriter writer) {
    this.writer = writer;
    this.counter = 0;
  }

  public final void analyze(final ASTNode node) {
    this.writer.write("digraph G {\n");
    this.writer.write("  graph [ordering=\"out\"];\n");
    node.accept(this, this.counter);
    this.writer.write("}");
  }

  @Override
  protected Void prolog(ASTNode astNode, Long parameter) {
    this.counter++;
    return null;
  }

  @Override
  public Void visit(final Program program, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, program.toString());
    super.visit(program, currentCounter);
    return null;
  }

  @Override
  public Void visit(final Block block, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, block.toString());
    super.visit(block, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final ArrayTypeName arrayTypeName, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, arrayTypeName.toString());
    super.visit(arrayTypeName, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final PrimitiveTypeName primitiveTypeName, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, primitiveTypeName.toString());
    super.visit(primitiveTypeName, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final AssignStatement assignStatement, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, assignStatement.toString());
    super.visit(assignStatement, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final FunctionCallStatement functionCallStatement, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, functionCallStatement.toString());
    super.visit(functionCallStatement, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final IfStatement ifStatement, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, ifStatement.toString());
    super.visit(ifStatement, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final ReturnStatement returnStatement, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, returnStatement.toString());
    super.visit(returnStatement, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final TypeCast typeCast, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, typeCast.toString());
    super.visit(typeCast, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final Constant constant, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, constant.toString());
    super.visit(constant, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final Identifier identifier, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, identifier.toString());
    super.visit(identifier, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final FunctionCall functionCall, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, functionCall.toString());
    super.visit(functionCall, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final BinaryExpression binaryExpression, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, binaryExpression.toString());
    super.visit(binaryExpression, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final FunctionDeclaration functionDeclaration, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, functionDeclaration.toString());
    super.visit(functionDeclaration, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final ParameterDeclaration parameterDeclaration, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, parameterDeclaration.toString());
    super.visit(parameterDeclaration, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final VariableDeclaration variableDeclaration, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, variableDeclaration.toString());
    super.visit(variableDeclaration, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final WhileStatement whileStatement, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, whileStatement.toString());
    super.visit(whileStatement, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }

  @Override
  public Void visit(final ArrayAccess arrayAccess, final Long parameter) {
    long currentCounter = this.counter;
    this.writer.write("  node_%d [label=\"%s\"];\n", currentCounter, arrayAccess.toString());
    super.visit(arrayAccess, currentCounter);
    this.writer.write("  node_%d -> node_%d;\n", parameter, currentCounter);
    return null;
  }
}

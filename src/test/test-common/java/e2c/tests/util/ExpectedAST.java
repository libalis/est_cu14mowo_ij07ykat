package e2c.tests.util;

import e2c.frontend.ast.ASTNode;
import e2c.frontend.ast.Declaration;
import e2c.frontend.ast.Identifier;
import e2c.frontend.ast.ParameterDeclaration;
import e2c.frontend.ast.VariableDeclaration;
import e2c.frontend.semantics.symbols.Symbol;
import e2c.frontend.semantics.symbols.VariableSymbol;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Represents an AST as expected by a test case. Used to check if the actually generated AST has the
 * expected structure.
 */
public final class ExpectedAST {

  private static final String JSON_NODE = "node";
  private static final String JSON_VALUE = "value";
  private static final String JSON_SCOPE = "scope";
  private static final String JSON_CHILDREN = "children";

  private String node;
  private String value;
  private VariableSymbol.Scope scope;
  private List<ExpectedAST> children;

  private ExpectedAST() {
    /* intentionally left blank -- needed for deserialization */
  }

  /**
   * Creates a new instance with the given node and the given children (convenience constructor
   * to create an expected AST).
   *
   * @param node      the expected 'class' of the root AST node
   * @param children  the expected children of the root AST node
   */
  public ExpectedAST(final String node, final List<ExpectedAST> children) {
    this.node = node;
    this.children = children;
  }

  /**
   * Returns the expected 'class' of the root AST node.
   *
   * @return  the expected 'class' of the root AST node
   */
  @JsonProperty(JSON_NODE)
  public final String getNode() {
    return this.node;
  }

  /**
   * Sets the expected 'class' of the root AST node.
   *
   * @param node  the expected 'class' of the root AST node
   */
  @JsonProperty(JSON_NODE)
  public final void setNode(final String node) {
    this.node = node;
  }

  /**
   * Returns the expected value that is associated with the root AST node (e.g., the value of a
   * constant).
   *
   * @return  the expected value that is associated with the root AST node
   */
  @JsonProperty(JSON_VALUE)
  public final String getValue() {
    return this.value;
  }

  /**
   * Sets the expected value that is associated with the root AST node (e.g., the value of a
   * constant).
   *
   * @param value the expected value that is associated with the root AST node
   */
  @JsonProperty(JSON_VALUE)
  public final void setValue(final String value) {
    this.value = value;
  }

  /**
   * Returns whether there is a value associated with the root AST node.
   *
   * @return  true, if there is a value associated with the root AST node
   */
  @JsonIgnore
  public final boolean hasValue() {
    return (this.value != null);
  }

  /**
   * Returns the expected scope that is associated with the root AST node (e.g., LOCAL_SCOPE).
   *
   * @return  the expected scope that is associated with the root AST node
   */
  @JsonProperty(JSON_SCOPE)
  public final String getScope() {
    return this.scope.toString();
  }

  /**
   * Sets the expected scope that is associated with the root AST node (e.g., LOCAL_SCOPE).
   *
   * @param scope the expected scope that is associated with the root AST node
   */
  @JsonProperty(JSON_SCOPE)
  public final void setScope(final String scope) {
    this.scope = VariableSymbol.Scope.valueOf(scope);
  }

  /**
   * Returns whether there is a scope associated with the root AST node.
   *
   * @return  true, if there is a scope associated with the root AST node
   */
  @JsonIgnore
  public final boolean hasScope() {
    return (this.scope != null);
  }

  /**
   * Returns the list of expected children of the root AST node.
   *
   * @return  the list of expected children of the root AST node
   */
  @JsonProperty(JSON_CHILDREN)
  public final List<ExpectedAST> getChildren() {
    return this.children;
  }

  /**
   * Sets the list of expected children of the root AST node.
   *
   * @param children  the list of expected children of the root AST node
   */
  @JsonProperty(JSON_CHILDREN)
  public final void setChildren(final List<ExpectedAST> children) {
    this.children = children;
  }

  private static final int getNumberOfElements(final List<?> list) {
    return (list != null) ? list.size() : 0;
  }

  /**
   * Compares the expected AST with an actual AST and fails the currently running test if they do
   * not match.
   *
   * @param astNode the root node of the actual AST that the expected AST should be matched against
   */
  public final void assertMatch(final ASTNode astNode) {
    // node type
    final String actualNode = astNode.getClass().getSimpleName();
    assertEquals(
        String.format("node types do not match @[%s]", astNode.getSourcePosition()),
        this.node, actualNode);

    // value
    if (hasValue()) {
      final String actualValue = astNode.toString();

      assertEquals(
          String.format("node values differ @[%s]", astNode.getSourcePosition()),
          this.value, actualValue);
    }

    // children
    {
      final List<ASTNode> actualChildren = astNode.getChildren();

      final int numberOfExpectedChildren = getNumberOfElements(this.children);
      final int numberOfActualChildren = getNumberOfElements(actualChildren);

      assertEquals(
          String.format("number of children of " + actualNode + " does not match @[%s]",
              astNode.getSourcePosition()),
          numberOfExpectedChildren, numberOfActualChildren);

      for (int index = 0; index < numberOfExpectedChildren; ++index) {
        final ExpectedAST expectedChild = this.children.get(index);
        final ASTNode actualChild = actualChildren.get(index);

        expectedChild.assertMatch(actualChild);
      }
    }
  }

  /**
   * Compares the expected AST with an actual AST and fails the currently running test if the scopes
   * at Identifier nodes do not match.
   *
   * @param astNode the root node of the actual AST that the scopes of the expected AST should be
   *                matched against
   */
  public final void assertScopes(final ASTNode astNode) {
    // scope
    if (hasScope()) {
      final Symbol actualSymbol;
      if (astNode instanceof Identifier) {
        actualSymbol = ((Identifier) astNode).getSymbol();
      } else if (astNode instanceof ParameterDeclaration
          || astNode instanceof VariableDeclaration) {
        actualSymbol = ((Declaration) astNode).getSymbol();
      } else {
        fail("wrong node for a VariableSymbol");
        return;
      }

      assertTrue(
          String.format("node symbol is no VariableSymbol @[%s]", astNode.getSourcePosition()),
          actualSymbol instanceof VariableSymbol);
      final VariableSymbol.Scope actualScope = ((VariableSymbol) actualSymbol).getScope();

      assertEquals(
          String.format("node symbol scopes differ @[%s]", astNode.getSourcePosition()),
          this.scope, actualScope);
    }

    // traverse children
    {
      final List<ASTNode> actualChildren = astNode.getChildren();

      final int numberOfExpectedChildren = getNumberOfElements(this.children);
      final int numberOfActualChildren = getNumberOfElements(actualChildren);

      // do not traverse further if children do not match
      if (numberOfExpectedChildren != numberOfActualChildren) {
        return;
      }

      for (int index = 0; index < numberOfExpectedChildren; ++index) {
        final ExpectedAST expectedChild = this.children.get(index);
        final ASTNode actualChild = actualChildren.get(index);

        expectedChild.assertScopes(actualChild);
      }
    }
  }

}

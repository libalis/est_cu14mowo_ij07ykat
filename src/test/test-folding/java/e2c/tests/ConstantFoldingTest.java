package e2c.tests;

import e2c.E2Compiler;
import e2c.frontend.ast.ASTNode;
import e2c.frontend.parser.builder.ASTBuilder;
import e2c.tests.util.ExpectedAST;
import e2c.tests.util.TestData;
import e2c.tests.util.TestParser;
import e2c.tests.util.TestUtil;

import org.antlr.v4.runtime.ParserRuleContext;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.fail;

/**
 * Executes the test cases for the constant folding pass.
 */
@RunWith(Parameterized.class)
public final class ConstantFoldingTest {

  private static final String[] resourcePaths = {
      "/folding",
  };

  /**
   * Generates the list of test cases that should be executed.
   *
   * @return              the list of test cases that should be executed
   * @throws IOException  if some IO operation fails
   */
  @Parameters(name = "{0}")
  public static final List<String[]> testData() throws IOException {
    final List<String[]> testParameters = new ArrayList<String[]>();

    for (final String resourcePath : resourcePaths) {
      TestUtil.findTestResources(resourcePath, testParameters);
    }

    return testParameters;
  }

  // ==========================================================

  private final String resourceNameInputFile;
  private final String resourceNameTestData;

  /**
   * Creates a new instance that represents a single test case.
   *
   * @param resourceNameInputFile the file name of the input program
   * @param resourceNameTestData  the file name of the test data file
   */
  public ConstantFoldingTest(final String resourceNameInputFile,
      final String resourceNameTestData) {
    this.resourceNameInputFile = resourceNameInputFile;
    this.resourceNameTestData = resourceNameTestData;
  }

  /**
   * Executes a single test case for the constant folding pass.
   *
   * @throws Throwable  if something fails
   */
  @Test
  public final void testConstantFolding() throws Throwable {
    final File fileCode = TestUtil.getResourceFile(this.resourceNameInputFile);
    final File fileTestData = TestUtil.getResourceFile(this.resourceNameTestData);

    final TestData testData = TestUtil.readTestData(fileTestData);

    final ExpectedAST expectedAST = testData.getExpectedAST();

    final TestParser parser = TestParser.constructParser(fileCode);
    final ParserRuleContext ruleContext = parser.parse(testData.getParserRule());

    if (!parser.successful()) {
      fail("parser failed (invalid test case, should not happen)");
    }

    final ASTBuilder astBuilder = new ASTBuilder();
    final ASTNode astNode = astBuilder.visit(ruleContext);

    final ASTNode foldedResult = E2Compiler.performConstantFolding(astNode);

    if (foldedResult != null) {
      expectedAST.assertMatch(foldedResult);
    } else {
      expectedAST.assertMatch(astNode);
    }
  }

}

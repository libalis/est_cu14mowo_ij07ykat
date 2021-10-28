package e2c.tests;

import e2c.frontend.ast.ASTNode;
import e2c.frontend.parser.builder.ASTBuilder;
import e2c.info.SourcePosition;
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

/**
 * Executes the test cases for the syntax analysis pass (a.k.a. milestone 1).
 */
@RunWith(Parameterized.class)
public final class ParserTest {

  /**
   * Generates the list of test cases that should be executed.
   *
   * @return              the list of test cases that should be executed
   * @throws IOException  if some IO operation fails
   */
  @Parameters(name = "{0}")
  public static final List<String[]> testData() throws IOException {
    final String[] propertyNames = {"positiveTestCases", "negativeTestCases"};

    final List<String[]> testParameters = new ArrayList<String[]>();

    for (final String propertyName : propertyNames) {
      final String resourcePath = System.getProperty(propertyName, null);

      if (resourcePath != null) {
        TestUtil.findTestResources(resourcePath, testParameters);
      }
    }

    return testParameters;
  }


  // ==========================================================


  private final String resourceNameInputFile;
  private final String resourceNameTestData;

  /**
   * Creates a new instance that represents a single test case.
   *
   * @param resourceNameInputFile the name of the input program
   * @param resourceNameTestData  the file name of the test data file
   */
  public ParserTest(final String resourceNameInputFile, final String resourceNameTestData) {
    this.resourceNameInputFile = resourceNameInputFile;
    this.resourceNameTestData = resourceNameTestData;
  }

  /**
   * Executes a single test case for the syntax analysis pass.
   *
   * @throws Throwable  if something fails
   */
  @Test
  public final void testParser() throws Throwable {
    final File fileCode = TestUtil.getResourceFile(this.resourceNameInputFile);
    final File fileTestData = TestUtil.getResourceFile(this.resourceNameTestData);

    final TestData testData = TestUtil.readTestData(fileTestData);

    final ExpectedAST expectedAST = testData.getExpectedAST();

    final TestParser parser = TestParser.constructParser(fileCode);
    final ParserRuleContext ruleContext = parser.parse(testData.getParserRule());

    final SourcePosition[] expectedErrorPositions = testData.getExpectedErrorPositions();
    final SourcePosition[] actualErrorPositions = parser.getErrorPositions();

    TestUtil.checkErrorPositions(expectedErrorPositions, actualErrorPositions);

    if (expectedAST != null) {
      final ASTBuilder astBuilder = new ASTBuilder();
      final ASTNode astNode = astBuilder.visit(ruleContext);
      expectedAST.assertMatch(astNode);
    }
  }

}

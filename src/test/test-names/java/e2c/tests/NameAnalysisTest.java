package e2c.tests;

import e2c.E2Compiler;
import e2c.errors.CompilationError;
import e2c.errors.frontend.symbols.SymbolTableException;
import e2c.frontend.ast.ASTNode;
import e2c.frontend.ast.Declaration;
import e2c.frontend.ast.Identifier;
import e2c.frontend.ast.Program;
import e2c.frontend.ast.visitors.BaseASTVisitor;
import e2c.frontend.parser.E2Parser;
import e2c.info.SourceInfo;
import e2c.info.SourcePosition;
import e2c.tests.util.ExpectedAST;
import e2c.tests.util.TestData;
import e2c.tests.util.TestUtil;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Executes the test cases for the name analysis pass (a.k.a. milestone 2).
 */
@RunWith(Parameterized.class)
public final class NameAnalysisTest {

  private static final String[] resourcePaths = {
      "/names/positive",
      "/names/negative",
      "/types/positive",
      "/programs",
      "/programs_real",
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
   * @param resourceNameInputFile the name of the input program
   * @param resourceNameTestData  the file name of the test data file
   */
  public NameAnalysisTest(final String resourceNameInputFile, final String resourceNameTestData) {
    this.resourceNameInputFile = resourceNameInputFile;
    this.resourceNameTestData = resourceNameTestData;
  }

  /**
   * Executes a single test case for the name analysis pass.
   *
   * @throws Throwable  if something fails
   */
  @Test
  public final void testNameAnalysis() throws Throwable {
    final File fileCode = TestUtil.getResourceFile(this.resourceNameInputFile);
    final SourceInfo sourceInfo = new SourceInfo(fileCode.getAbsolutePath());

    final File fileTestData = TestUtil.getResourceFile(this.resourceNameTestData);
    final TestData testData = TestUtil.readTestData(fileTestData);

    final E2Parser parser = E2Parser.constructParser(fileCode, sourceInfo);
    final Program program = parser.parseProgram();

    SourcePosition[] actualErrorPositions = null;

    try {
      E2Compiler.performNameAnalysis(program);
    } catch (final SymbolTableException exception) {
      final List<CompilationError> compilationErrors = exception.getCompilationErrors();
      actualErrorPositions = TestUtil.getErrorPositions(compilationErrors);
    }

    // check error positions
    final SourcePosition[] expectedErrorPositions = testData.getExpectedErrorPositions();
    TestUtil.checkErrorPositions(expectedErrorPositions, actualErrorPositions);

    if (actualErrorPositions != null && actualErrorPositions.length > 0) {
      // do not check remaining properties as they may be violated in case of an error
      return;
    }

    // check that all declarations have a symbol
    program.accept(new BaseASTVisitor<Void, Void>() {

      @Override
      public final Void prolog(final ASTNode astNode, final Void parameter) {
        if (astNode instanceof Declaration) {
          final Declaration declaration = (Declaration) astNode;
          assertTrue(
              String.format("declaration \"%s\" without symbol @[%s]",
                  declaration.getIdentifier().getName(),
                  declaration.getSourcePosition()),
              declaration.getSymbol() != null);
        }

        return null;
      }

    }, null);

    // check that all identifiers have a symbol
    program.accept(new BaseASTVisitor<Void, Void>() {

      @Override
      public final Void visit(final Identifier identifier, final Void parameter) {
        assertTrue(
            String.format("identifier \"%s\"without symbol @[%s]",
                identifier.getName(),
                identifier.getSourcePosition()),
            identifier.getSymbol() != null);
        super.visit(identifier, parameter);

        return null;
      }

    }, null);

    // check scopes
    {
      final ExpectedAST expectedAST = testData.getExpectedAST();

      if (expectedAST != null) {
        expectedAST.assertScopes(program);
      }
    }
  }

}

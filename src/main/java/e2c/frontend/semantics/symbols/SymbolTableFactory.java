package e2c.frontend.semantics.symbols;

import e2c.frontend.ast.FunctionDeclaration;
import e2c.frontend.semantics.types.*;

import java.util.List;

/**
 * A simple factory for symbol tables. This decouples the creation of a new symbol table from the
 * actual implementation such that the implementation can easily be replaced.
 */
public final class SymbolTableFactory {

  private SymbolTableFactory() {
    /* intentionally left blank; no instances should be created */
  }

  private static final FunctionDeclaration NO_DECLARATION = null;

  /**
   * Array containing unique symbols for all predefined functions (i.e., E2 library functions).
   */
  public static final FunctionSymbol[] predefinedFunctions =
      {
        new FunctionSymbol("writeChar", new FunctionType(PrimitiveType.IntType, List.of(PrimitiveType.IntType)), NO_DECLARATION),
        new FunctionSymbol("readChar", new FunctionType(PrimitiveType.IntType, List.of()), NO_DECLARATION),
        new FunctionSymbol("writeInt", new FunctionType(PrimitiveType.IntType, List.of(PrimitiveType.IntType)), NO_DECLARATION),
        new FunctionSymbol("readInt", new FunctionType(PrimitiveType.IntType, List.of()), NO_DECLARATION),
        new FunctionSymbol("writeReal", new FunctionType(PrimitiveType.IntType, List.of(PrimitiveType.RealType)), NO_DECLARATION),
        new FunctionSymbol("readReal", new FunctionType(PrimitiveType.RealType, List.of()), NO_DECLARATION),
        new FunctionSymbol("exit", new FunctionType(PrimitiveType.IntType, List.of(PrimitiveType.IntType)), NO_DECLARATION)
      };

  public static SymbolStack createSymbolStack(boolean runtime) {
    SymbolStack symbolStack = new SymbolStack(runtime);
    symbolStack.enterScope();
    for(FunctionSymbol functionSymbol : predefinedFunctions) {
      symbolStack.putSymbol(functionSymbol);
    }
    return symbolStack;
  }

}

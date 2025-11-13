package e2c.frontend.semantics.symbols;

import e2c.errors.frontend.symbols.SymbolAlreadyDefinedException;
import e2c.errors.frontend.symbols.SymbolNotDefinedException;
import e2c.info.SourcePosition;

import java.util.Stack;
import java.util.HashMap;

public class SymbolStack implements SymbolTable {
  private final Stack<HashMap<String, Symbol>> symbolStack;

  public SymbolStack() {
    symbolStack = new Stack<>();
  }

  public void enterScope() {
    symbolStack.push(new HashMap<>());
  }

  public void leaveScope() {
    symbolStack.pop();
  }

  public boolean hasScope() {
    return symbolStack.size() > 1;
  }

  public void putSymbol(final Symbol symbol) throws SymbolAlreadyDefinedException {
    Symbol originalSymbol = symbolStack.peek().put(symbol.name, symbol);
    if(originalSymbol != null) {
      throw SymbolAlreadyDefinedException.buildFor(originalSymbol, symbol);
    }
  }

  public Symbol lookupSymbol(final String name, final SourcePosition position) throws SymbolNotDefinedException {
    for(int i = symbolStack.size() - 1; i >= 0; i--) {
      Symbol symbol = symbolStack.get(i).get(name);
      if(symbol != null) {
        return symbol;
      }
    }
    throw SymbolNotDefinedException.buildFor(name, position);
  }
}

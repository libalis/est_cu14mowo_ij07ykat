package e2c.frontend.semantics.symbols;

import e2c.frontend.ast.Declaration;
import e2c.frontend.semantics.types.Type;
import e2c.middleend.ir.IROperand;

/**
 * Represents a symbol as computed by the name analysis pass, (either a variable symbol (see
 * {@link e2c.frontend.semantics.symbols.VariableSymbol}) or a function symbol (see
 * {@link e2c.frontend.semantics.symbols.FunctionSymbol})). Each symbol is identified by its name.
 * Additionally, each symbol has an associated type (that is computed by the type analysis pass).
 */
public abstract class Symbol {

  /**
   * Name of the symbol.
   */
  protected final String name;

  /**
   * Type that is associated with the symbol (as computed by the type analysis pass).
   */
  protected Type type;

  /**
   * The declaration AST node that defined this symbol.
   */
  protected final Declaration declaration;

  /**
   * Creates a new symbol with the given name.
   *
   * @param name        the name of the symbol
   * @param declaration the declaration AST node that defined this symbol
   */
  public Symbol(final String name, final Declaration declaration) {
    this.name = name;
    this.declaration = declaration;
  }

  /**
   * Returns the name of the symbol.
   *
   * @return  the name of the symbol.
   */
  public final String getName() {
    return this.name;
  }

  /**
   * Returns the type that is associated with the symbol (as computed by the type analysis pass).
   *
   * @return  the type that is associated with the symbol
   */
  public final Type getType() {
    return this.type;
  }

  /**
   * Sets the type that is associated with the symbol (computed by the type analysis pass).
   * May be overridden in subclasses to introduce additional sanity checks.
   *
   * @param type  the type that is associated with the symbol
   */
  public void setType(final Type type) {
    this.type = type;
  }

  @Override
  public String toString() {
    return String.format("Symbol(%s)", this.name);
  }

  /**
   * Returns the declaration AST node that defined this symbol.
   *
   * @return  the declaration AST node that defined this symbol
   */
  public final Declaration getDeclaration() {
    return this.declaration;
  }

  protected IROperand irOperand;

  public void setIROperand(IROperand irOperand) {
    this.irOperand = irOperand;
  }

  public IROperand getIROperand() {
    return this.irOperand;
  }

}

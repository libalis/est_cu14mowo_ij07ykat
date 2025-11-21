package e2c.frontend.ast.visitors;

import e2c.frontend.ast.Expression;
import e2c.frontend.semantics.values.IntValue;
import e2c.frontend.semantics.values.RealValue;

public class ConstantFoldingReturn {
  public boolean isInt = false;
  public IntValue intValue = null;
  public RealValue realValue = null;
  public Expression expression = null;
}

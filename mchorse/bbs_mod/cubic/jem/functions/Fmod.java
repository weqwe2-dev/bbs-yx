package mchorse.bbs_mod.cubic.jem.functions;

import mchorse.bbs_mod.math.IExpression;
import mchorse.bbs_mod.math.MathBuilder;
import mchorse.bbs_mod.math.functions.NNFunction;

public class Fmod extends NNFunction {
   public Fmod(MathBuilder builder, IExpression[] expressions, String name) throws Exception {
      super(builder, expressions, name);
   }

   @Override
   public int getRequiredArguments() {
      return 2;
   }

   @Override
   public double doubleValue() {
      double x = this.getArg(0).doubleValue();
      double y = this.getArg(1).doubleValue();
      return y == 0.0 ? 0.0 : x - y * Math.floor(x / y);
   }
}

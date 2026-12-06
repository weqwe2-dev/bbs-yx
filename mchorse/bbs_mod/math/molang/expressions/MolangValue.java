package mchorse.bbs_mod.math.molang.expressions;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.DoubleType;
import mchorse.bbs_mod.math.Constant;
import mchorse.bbs_mod.math.IExpression;
import mchorse.bbs_mod.math.molang.MolangParser;

public class MolangValue extends MolangExpression {
   public IExpression expression;
   public boolean returns;

   public MolangValue(MolangParser context, IExpression expression) {
      super(context);
      this.expression = expression;
   }

   public MolangExpression addReturn() {
      this.returns = true;
      return this;
   }

   @Override
   public double get() {
      return this.expression.get().doubleValue();
   }

   @Override
   public String toString() {
      return (this.returns ? "return " : "") + this.expression.toString();
   }

   @Override
   public BaseType toData() {
      return (BaseType)(this.expression instanceof Constant ? new DoubleType(this.expression.get().doubleValue()) : super.toData());
   }
}

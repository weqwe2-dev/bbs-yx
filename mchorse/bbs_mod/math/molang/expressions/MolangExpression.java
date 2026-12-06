package mchorse.bbs_mod.math.molang.expressions;

import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.StringType;
import mchorse.bbs_mod.math.Constant;
import mchorse.bbs_mod.math.Operation;
import mchorse.bbs_mod.math.molang.MolangParser;

public abstract class MolangExpression {
   public MolangParser context;

   public static boolean isZero(MolangExpression expression) {
      return isConstant(expression, 0.0);
   }

   public static boolean isOne(MolangExpression expression) {
      return isConstant(expression, 1.0);
   }

   public static boolean isConstant(MolangExpression expression, double x) {
      return !(expression instanceof MolangValue value)
         ? false
         : value.expression instanceof Constant && Operation.equals(value.expression.get().doubleValue(), x);
   }

   public static boolean isExpressionConstant(MolangExpression expression) {
      return expression instanceof MolangValue value ? value.expression instanceof Constant : false;
   }

   public MolangExpression(MolangParser context) {
      this.context = context;
   }

   public abstract double get();

   public BaseType toData() {
      return new StringType(this.toString());
   }
}

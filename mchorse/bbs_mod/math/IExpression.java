package mchorse.bbs_mod.math;

public interface IExpression {
   IExpression get();

   boolean isNumber();

   void set(double var1);

   void set(String var1);

   double doubleValue();

   boolean booleanValue();

   String stringValue();
}

package mchorse.bbs_mod.math;

public class Constant implements IExpression {
   private double doubleValue;
   private String stringValue;

   public Constant(double doubleValue) {
      this.doubleValue = doubleValue;
   }

   public Constant(String stringValue) {
      this.stringValue = stringValue;
   }

   @Override
   public IExpression get() {
      return this;
   }

   @Override
   public boolean isNumber() {
      return this.stringValue == null;
   }

   @Override
   public void set(double value) {
      this.doubleValue = value;
      this.stringValue = null;
   }

   @Override
   public void set(String value) {
      this.doubleValue = 0.0;
      this.stringValue = value;
   }

   @Override
   public double doubleValue() {
      return this.doubleValue;
   }

   @Override
   public boolean booleanValue() {
      return this.isNumber() ? Operation.isTrue(this.doubleValue) : this.stringValue.equalsIgnoreCase("true");
   }

   @Override
   public String stringValue() {
      return this.stringValue;
   }

   @Override
   public String toString() {
      return this.stringValue == null ? String.valueOf(this.doubleValue) : "\"" + this.stringValue + "\"";
   }
}

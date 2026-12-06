package mchorse.bbs_mod.math;

public class Operator implements IExpression {
   public static boolean DEBUG = false;
   public Operation operation;
   public IExpression a;
   public IExpression b;
   private IExpression result = new Constant(0.0);

   public Operator(Operation op, IExpression a, IExpression b) {
      this.operation = op;
      this.a = a;
      this.b = b;
   }

   @Override
   public IExpression get() {
      if (!this.isNumber() && this.operation == Operation.ADD) {
         this.result.set(this.stringValue());
      } else {
         this.result.set(this.doubleValue());
      }

      return this.result;
   }

   @Override
   public boolean isNumber() {
      return this.a.isNumber() || this.b.isNumber();
   }

   @Override
   public void set(double value) {
   }

   @Override
   public void set(String value) {
   }

   @Override
   public double doubleValue() {
      if (!this.isNumber() && this.operation == Operation.EQUALS) {
         return this.a.stringValue().equals(this.b.stringValue()) ? 1.0 : 0.0;
      } else {
         return this.operation.calculate(this.a.doubleValue(), this.b.doubleValue());
      }
   }

   @Override
   public boolean booleanValue() {
      return Operation.isTrue(this.doubleValue());
   }

   @Override
   public String stringValue() {
      return this.operation == Operation.ADD ? this.a.stringValue() + this.b.stringValue() : this.a.stringValue();
   }

   @Override
   public String toString() {
      return DEBUG
         ? "(" + this.a.toString() + " " + this.operation.sign + " " + this.b.toString() + ")"
         : this.a.toString() + " " + this.operation.sign + " " + this.b.toString();
   }
}

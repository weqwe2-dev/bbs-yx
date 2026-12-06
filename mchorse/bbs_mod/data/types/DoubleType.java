package mchorse.bbs_mod.data.types;

import java.io.IOException;
import mchorse.bbs_mod.data.DataStorageContext;

public class DoubleType extends NumericType {
   public double value;

   public DoubleType() {
   }

   public DoubleType(double value) {
      this.value = value;
   }

   @Override
   public int intValue() {
      return (int)this.value;
   }

   @Override
   public float floatValue() {
      return (float)this.value;
   }

   @Override
   public long longValue() {
      return (long)this.value;
   }

   @Override
   public double doubleValue() {
      return this.value;
   }

   @Override
   public byte getTypeId() {
      return 8;
   }

   @Override
   public BaseType copy() {
      return new DoubleType(this.value);
   }

   @Override
   public void read(DataStorageContext context) throws IOException {
      this.value = context.in.readDouble();
   }

   @Override
   public void write(DataStorageContext context) throws IOException {
      context.out.writeDouble(this.value);
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof DoubleType ? this.value == ((DoubleType)obj).value : super.equals(obj);
   }

   @Override
   public String toString() {
      return this.value + "d";
   }
}

package mchorse.bbs_mod.data.types;

import java.io.IOException;
import mchorse.bbs_mod.data.DataStorageContext;

public class IntType extends NumericType {
   public int value;

   public IntType() {
   }

   public IntType(int value) {
      this.value = value;
   }

   @Override
   public int intValue() {
      return this.value;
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
      return (double)this.value;
   }

   @Override
   public byte getTypeId() {
      return 5;
   }

   @Override
   public BaseType copy() {
      return new IntType(this.value);
   }

   @Override
   public void read(DataStorageContext context) throws IOException {
      this.value = context.in.readInt();
   }

   @Override
   public void write(DataStorageContext context) throws IOException {
      context.out.writeInt(this.value);
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof IntType ? this.value == ((IntType)obj).value : super.equals(obj);
   }

   @Override
   public String toString() {
      return String.valueOf(this.value);
   }
}

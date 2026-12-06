package mchorse.bbs_mod.data.types;

import java.io.IOException;
import mchorse.bbs_mod.data.DataStorageContext;

public class LongType extends NumericType {
   public long value;

   public LongType() {
   }

   public LongType(long value) {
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
      return this.value;
   }

   @Override
   public double doubleValue() {
      return (double)this.value;
   }

   @Override
   public byte getTypeId() {
      return 7;
   }

   @Override
   public BaseType copy() {
      return new LongType(this.value);
   }

   @Override
   public void read(DataStorageContext context) throws IOException {
      this.value = context.in.readLong();
   }

   @Override
   public void write(DataStorageContext context) throws IOException {
      context.out.writeLong(this.value);
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof LongType ? this.value == ((LongType)obj).value : super.equals(obj);
   }

   @Override
   public String toString() {
      return this.value + "l";
   }
}

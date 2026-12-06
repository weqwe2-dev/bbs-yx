package mchorse.bbs_mod.data.types;

import java.io.IOException;
import mchorse.bbs_mod.data.DataStorageContext;

public class ShortType extends NumericType {
   public short value;

   public ShortType() {
   }

   public ShortType(short value) {
      this.value = value;
   }

   @Override
   public short shortValue() {
      return this.value;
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
      return 4;
   }

   @Override
   public BaseType copy() {
      return new ShortType(this.value);
   }

   @Override
   public void read(DataStorageContext context) throws IOException {
      this.value = context.in.readShort();
   }

   @Override
   public void write(DataStorageContext context) throws IOException {
      context.out.writeShort(this.value);
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof ShortType ? this.value == ((ShortType)obj).value : super.equals(obj);
   }

   @Override
   public String toString() {
      return this.value + "s";
   }
}

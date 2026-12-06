package mchorse.bbs_mod.data.types;

import java.io.IOException;
import mchorse.bbs_mod.data.DataStorageContext;

public class ByteType extends NumericType {
   public byte value;

   public ByteType() {
   }

   public ByteType(boolean value) {
      this.value = (byte)(value ? 1 : 0);
   }

   public ByteType(byte value) {
      this.value = value;
   }

   @Override
   public byte byteValue() {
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
      return 3;
   }

   @Override
   public BaseType copy() {
      return new ByteType(this.value);
   }

   @Override
   public void read(DataStorageContext context) throws IOException {
      this.value = context.in.readByte();
   }

   @Override
   public void write(DataStorageContext context) throws IOException {
      context.out.writeByte(this.value);
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof ByteType ? this.value == ((ByteType)obj).value : super.equals(obj);
   }

   @Override
   public String toString() {
      return this.value + "b";
   }
}

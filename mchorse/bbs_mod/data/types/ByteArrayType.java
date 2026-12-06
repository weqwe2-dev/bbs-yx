package mchorse.bbs_mod.data.types;

import java.io.IOException;
import java.util.Arrays;
import java.util.StringJoiner;
import mchorse.bbs_mod.data.DataStorageContext;

public class ByteArrayType extends BaseType {
   public static byte[] DEFAULT = new byte[0];
   public byte[] value = DEFAULT;

   public ByteArrayType() {
   }

   public ByteArrayType(byte[] value) {
      this.value = value;
   }

   @Override
   public byte getTypeId() {
      return 9;
   }

   @Override
   public BaseType copy() {
      return new ByteArrayType(Arrays.copyOf(this.value, this.value.length));
   }

   @Override
   public void read(DataStorageContext context) throws IOException {
      int c = context.in.readInt();
      this.value = new byte[c];
      int counter = 0;

      while (counter < this.value.length) {
         counter += context.in.read(this.value, counter, this.value.length - counter);
      }
   }

   @Override
   public void write(DataStorageContext context) throws IOException {
      context.out.writeInt(this.value.length);
      context.out.write(this.value);
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof ByteArrayType array) {
         if (array.value.length != this.value.length) {
            return false;
         } else {
            for (int i = 0; i < this.value.length; i++) {
               if (this.value[i] != array.value[i]) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return super.equals(obj);
      }
   }

   @Override
   public String toString() {
      StringJoiner joiner = new StringJoiner(",");

      for (byte value : this.value) {
         joiner.add(value + "b");
      }

      return "[b;" + joiner.toString() + "]";
   }
}

package mchorse.bbs_mod.data.types;

import java.io.IOException;
import java.util.Arrays;
import java.util.StringJoiner;
import mchorse.bbs_mod.data.DataStorageContext;

public class IntArrayType extends BaseType {
   public static int[] DEFAULT = new int[0];
   public int[] value = DEFAULT;

   public IntArrayType() {
   }

   public IntArrayType(int[] value) {
      this.value = value;
   }

   @Override
   public byte getTypeId() {
      return 11;
   }

   @Override
   public BaseType copy() {
      return new IntArrayType(Arrays.copyOf(this.value, this.value.length));
   }

   @Override
   public void read(DataStorageContext context) throws IOException {
      int c = context.in.readInt();
      this.value = new int[c];
      byte[] bytes = new byte[c * 4];
      int counter = 0;

      while (counter < bytes.length) {
         counter += context.in.read(bytes, counter, bytes.length - counter);
      }

      for (int i = 0; i < c; i++) {
         int b1 = bytes[i * 4] & 255;
         int b2 = bytes[i * 4 + 1] & 255;
         int b3 = bytes[i * 4 + 2] & 255;
         int b4 = bytes[i * 4 + 3] & 255;
         this.value[i] = b1 + (b2 << 8) + (b3 << 16) + (b4 << 24);
      }
   }

   @Override
   public void write(DataStorageContext context) throws IOException {
      int c = this.value.length;
      byte[] bytes = new byte[c * 4];
      context.out.writeInt(c);

      for (int i = 0; i < c; i++) {
         int value = this.value[i];
         bytes[i * 4] = (byte)(value & 0xFF);
         bytes[i * 4 + 1] = (byte)(value >> 8 & 0xFF);
         bytes[i * 4 + 2] = (byte)(value >> 16 & 0xFF);
         bytes[i * 4 + 3] = (byte)(value >> 24 & 0xFF);
      }

      context.out.write(bytes);
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof IntArrayType array) {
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

      for (int value : this.value) {
         joiner.add(String.valueOf(value));
      }

      return "[i;" + joiner.toString() + "]";
   }
}

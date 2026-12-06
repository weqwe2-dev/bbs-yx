package mchorse.bbs_mod.data.storage;

import java.io.IOException;
import mchorse.bbs_mod.data.types.BaseType;

public interface IDataStorage {
   BaseType read() throws IOException;

   default BaseType readSilently() {
      try {
         return this.read();
      } catch (IOException var2) {
         var2.printStackTrace();
         return null;
      }
   }

   void write(BaseType var1) throws IOException;

   default boolean writeSilently(BaseType type) {
      try {
         this.write(type);
         return true;
      } catch (IOException var3) {
         var3.printStackTrace();
         return false;
      }
   }
}

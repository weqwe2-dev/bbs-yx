package mchorse.bbs_mod.data.migration;

import mchorse.bbs_mod.data.types.MapType;

public class SaveVersion {
   public static final String KEY = "bbs_version";
   public static final int CURRENT = 2;
   public static final int LEGACY = 0;

   public static int read(MapType data) {
      return data == null ? 0 : data.getInt("bbs_version", 0);
   }

   public static void stamp(MapType data) {
      if (data != null) {
         data.putInt("bbs_version", 2);
      }
   }
}

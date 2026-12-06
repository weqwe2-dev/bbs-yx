package mchorse.bbs_mod.settings.values.core;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class StableIds {
   public static final String KEY = "id";
   private static final int LENGTH = 8;

   private StableIds() {
   }

   public static String generate() {
      String id;
      do {
         id = String.format("%08x", ThreadLocalRandom.current().nextInt());
      } while (!hasLetter(id));

      return id;
   }

   public static boolean isStableId(String id) {
      if (id != null && id.length() == 8 && hasLetter(id)) {
         for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if ((c < '0' || c > '9') && (c < 'a' || c > 'f')) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static String fromLegacyIndex(int index, Collection<String> taken) {
      int attempt = 0;

      while (true) {
         String seed = "bbs:legacy-list:" + index + ":" + attempt;
         String id = UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8)).toString().substring(0, 8);
         if (isStableId(id) && !taken.contains(id)) {
            return id;
         }

         attempt++;
      }
   }

   private static boolean hasLetter(String id) {
      for (int i = 0; i < id.length(); i++) {
         char c = id.charAt(i);
         if (c >= 'a' && c <= 'f') {
            return true;
         }
      }

      return false;
   }
}

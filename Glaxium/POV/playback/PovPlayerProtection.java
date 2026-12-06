package Glaxium.POV.playback;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.class_3222;

public final class PovPlayerProtection {
   private static final Map<class_3222, Integer> PLAYERS = new IdentityHashMap<>();

   private PovPlayerProtection() {
   }

   public static synchronized void acquire(class_3222 var0) {
      PLAYERS.merge(var0, 1, Integer::sum);
   }

   public static synchronized void release(class_3222 var0) {
      Integer var1 = PLAYERS.get(var0);
      if (var1 != null && var1 > 1) {
         PLAYERS.put(var0, var1 - 1);
      } else {
         PLAYERS.remove(var0);
      }
   }

   public static synchronized boolean contains(class_3222 var0) {
      return PLAYERS.containsKey(var0);
   }
}

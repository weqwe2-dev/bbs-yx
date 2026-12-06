package mchorse.bbs_mod.data;

import com.mojang.serialization.DynamicOps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_2509;
import net.minecraft.class_2520;
import net.minecraft.class_6903;
import net.minecraft.class_7225.class_7874;

public class GameRegistries {
   private static final List<GameRegistries.Source> SOURCES = new ArrayList<>();
   private static final Map<class_7874, DynamicOps<class_2520>> OPS = Collections.synchronizedMap(new WeakHashMap<>());

   public static void addSource(GameRegistries.Source source) {
      if (source != null) {
         SOURCES.add(source);
      }
   }

   public static void addPreferredSource(GameRegistries.Source source) {
      if (source != null) {
         SOURCES.add(0, source);
      }
   }

   public static class_7874 lookup() {
      class_7874 fallback = null;

      for (GameRegistries.Source source : SOURCES) {
         class_7874 lookup = source.lookup();
         if (lookup != null) {
            if (source.isOwnThread()) {
               return lookup;
            }

            if (fallback == null) {
               fallback = lookup;
            }
         }
      }

      return fallback;
   }

   public static DynamicOps<class_2520> nbtOps() {
      class_7874 lookup = lookup();
      return (DynamicOps<class_2520>)(lookup == null
         ? class_2509.field_11560
         : OPS.computeIfAbsent(lookup, key -> class_6903.method_46632(class_2509.field_11560, key)));
   }

   public interface Source {
      class_7874 lookup();

      boolean isOwnThread();
   }
}

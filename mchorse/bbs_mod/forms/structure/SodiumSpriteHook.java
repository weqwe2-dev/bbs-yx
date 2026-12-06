package mchorse.bbs_mod.forms.structure;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1058;

@Environment(EnvType.CLIENT)
public class SodiumSpriteHook {
   private static MethodHandle markSpriteActive;
   private static Object instance;
   private static boolean resolved;

   private static void resolve() {
      resolved = true;
      Lookup lookup = MethodHandles.lookup();

      try {
         Class<?> util = Class.forName("me.jellysquid.mods.sodium.client.render.texture.SpriteUtil");
         markSpriteActive = lookup.findStatic(util, "markSpriteActive", MethodType.methodType(void.class, class_1058.class));
      } catch (Throwable var3) {
         try {
            Class<?> utilx = Class.forName("net.caffeinemc.mods.sodium.api.texture.SpriteUtil");
            instance = utilx.getField("INSTANCE").get(null);
            markSpriteActive = lookup.findVirtual(utilx, "markSpriteActive", MethodType.methodType(void.class, class_1058.class));
         } catch (Throwable var2) {
         }
      }
   }

   public static void markActive(Iterable<class_1058> sprites) {
      if (!resolved) {
         resolve();
      }

      if (markSpriteActive != null) {
         try {
            if (instance == null) {
               for (class_1058 sprite : sprites) {
                  markSpriteActive.invoke((class_1058)sprite);
               }
            } else {
               for (class_1058 sprite : sprites) {
                  markSpriteActive.invoke((Object)instance, (class_1058)sprite);
               }
            }
         } catch (Throwable var3) {
            markSpriteActive = null;
         }
      }
   }
}

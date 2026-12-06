package mchorse.bbs_mod.utils;

import java.io.File;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.actions.ActionManager;
import net.minecraft.class_1263;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2507;
import net.minecraft.class_2512;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3499;
import net.minecraft.class_2338.class_2339;

public class StructureSaver {
   public static final String ASSETS_FOLDER = "structures";

   public static boolean save(class_3218 world, String path, class_2338 from, class_2338 to) {
      File folder = BBSMod.getAssetsPath("structures");
      File file = new File(folder, path + ".nbt");
      if (!file.toPath().normalize().startsWith(folder.toPath().normalize())) {
         return false;
      } else {
         try {
            class_3499 template = new class_3499();
            class_2487 nbt = new class_2487();
            template.method_15174(world, min(from, to), size(from, to), true, class_2246.field_10369);
            template.method_15175(nbt);
            class_2512.method_48310(nbt);
            file.getParentFile().mkdirs();
            class_2507.method_30614(nbt, file.toPath());
            return true;
         } catch (Exception var8) {
            var8.printStackTrace();
            return false;
         }
      }
   }

   private static class_2338 min(class_2338 from, class_2338 to) {
      return new class_2338(
         Math.min(from.method_10263(), to.method_10263()), Math.min(from.method_10264(), to.method_10264()), Math.min(from.method_10260(), to.method_10260())
      );
   }

   private static class_2338 size(class_2338 from, class_2338 to) {
      class_2338 min = min(from, to);
      class_2338 max = new class_2338(
         Math.max(from.method_10263(), to.method_10263()), Math.max(from.method_10264(), to.method_10264()), Math.max(from.method_10260(), to.method_10260())
      );
      return max.method_10059(min).method_10069(1, 1, 1);
   }

   public static int clear(class_3218 world, class_2338 from, class_2338 to) {
      class_2680 air = class_2246.field_10124.method_9564();
      class_2339 pos = new class_2339();
      int flags = 50;
      int cleared = 0;
      int minX = Math.min(from.method_10263(), to.method_10263());
      int minY = Math.min(from.method_10264(), to.method_10264());
      int minZ = Math.min(from.method_10260(), to.method_10260());
      int maxX = Math.max(from.method_10263(), to.method_10263());
      int maxY = Math.max(from.method_10264(), to.method_10264());
      int maxZ = Math.max(from.method_10260(), to.method_10260());

      for (int y = maxY; y >= minY; y--) {
         for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
               pos.method_10103(x, y, z);
               if (!world.method_8320(pos).method_26215()) {
                  if (world.method_8321(pos) instanceof class_1263 inventory) {
                     inventory.method_5448();
                  }

                  world.method_8652(pos, air, flags);
                  cleared++;
               }
            }
         }
      }

      ActionManager actions = BBSMod.getActions();
      if (actions != null) {
         actions.forgetBlocks(new class_2338(minX, minY, minZ), new class_2338(maxX, maxY, maxZ));
      }

      return cleared;
   }
}

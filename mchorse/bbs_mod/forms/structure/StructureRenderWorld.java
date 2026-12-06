package mchorse.bbs_mod.forms.structure;

import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1920;
import net.minecraft.class_1922;
import net.minecraft.class_1944;
import net.minecraft.class_1959;
import net.minecraft.class_1972;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2378;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2823;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3568;
import net.minecraft.class_3610;
import net.minecraft.class_6539;
import net.minecraft.class_7924;
import net.minecraft.class_8527;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class StructureRenderWorld implements class_1920 {
   private final StructureRenderData data;
   private final class_1959 biome;
   private final class_3568 lighting;

   public StructureRenderWorld(StructureRenderData data, String biomeId) {
      this.data = data;
      this.biome = resolveBiome(biomeId);
      this.lighting = new class_3568(new class_2823() {
         @Nullable
         public class_8527 method_12246(int chunkX, int chunkZ) {
            return null;
         }

         public class_1922 method_16399() {
            return StructureRenderWorld.this;
         }
      }, false, false);
   }

   private static class_1959 resolveBiome(String id) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 == null) {
         return null;
      } else {
         class_2378<class_1959> registry = mc.field_1687.method_30349().method_30530(class_7924.field_41236);
         class_2960 identifier = class_2960.method_12829(id == null ? "" : id);
         class_1959 biome = identifier == null ? null : (class_1959)registry.method_10223(identifier);
         if (biome == null) {
            biome = (class_1959)registry.method_29107(class_1972.field_9451);
         }

         if (biome == null) {
            Iterator var5 = registry.iterator();
            if (var5.hasNext()) {
               return (class_1959)var5.next();
            }
         }

         return biome;
      }
   }

   public float method_24852(class_2350 direction, boolean shaded) {
      return StructureLighting.getBrightness(direction, shaded);
   }

   public class_3568 method_22336() {
      return this.lighting;
   }

   public int method_23752(class_2338 pos, class_6539 colorResolver) {
      return this.biome == null ? -1 : colorResolver.getColor(this.biome, (double)pos.method_10263(), (double)pos.method_10260());
   }

   public int method_8314(class_1944 type, class_2338 pos) {
      return this.data.getLighting().getLightLevel(type, pos);
   }

   @Nullable
   public class_2586 method_8321(class_2338 pos) {
      return null;
   }

   public class_2680 method_8320(class_2338 pos) {
      return this.data.getBlockState(pos);
   }

   public class_3610 method_8316(class_2338 pos) {
      return this.method_8320(pos).method_26227();
   }

   public int method_31605() {
      return Math.max(this.data.size.method_10264(), 16);
   }

   public int method_31607() {
      return 0;
   }
}

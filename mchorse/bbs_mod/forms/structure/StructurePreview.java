package mchorse.bbs_mod.forms.structure;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_2487;
import net.minecraft.class_310;
import net.minecraft.class_3499;
import net.minecraft.class_638;

@Environment(EnvType.CLIENT)
public class StructurePreview {
   public static final long LIMIT = 200000L;

   public static StructureRenderData capture(String id, class_2338 min, class_2382 size) {
      class_638 world = class_310.method_1551().field_1687;
      if (world == null) {
         return null;
      } else {
         class_3499 template = new class_3499();
         template.method_15174(world, min, size, false, class_2246.field_10369);
         return StructureRenderData.parse(id, template.method_15175(new class_2487()));
      }
   }
}

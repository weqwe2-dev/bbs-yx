package mchorse.bbs_mod.client.renderer;

import mchorse.bbs_mod.cubic.animation.ItemUsePose;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class ItemPredicateDonor {
   private static class_1531 donor;

   public static class_1309 get(class_1799 stack, ItemUsePose.Use use) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 != null && !stack.method_7960()) {
         if (donor == null || donor.method_37908() != mc.field_1687) {
            donor = new class_1531(mc.field_1687, 0.0, 0.0, 0.0);
            donor.method_6122(class_1268.field_5808, new class_1799(class_1802.field_8102));
            donor.method_6019(class_1268.field_5808);
            donor.method_6085(1, true);
         }

         donor.field_6277 = stack;
         donor.field_6222 = Math.max(0, Math.round((float)ItemUsePose.maxUseTime(stack, use.user()) - use.elapsed()));
         return donor;
      } else {
         return null;
      }
   }
}

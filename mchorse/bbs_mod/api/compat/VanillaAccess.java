package mchorse.bbs_mod.api.compat;

import net.minecraft.class_1309;
import net.minecraft.class_1799;

public final class VanillaAccess {
   private VanillaAccess() {
   }

   public static class_1799 getActiveItemStack(class_1309 entity) {
      return entity.field_6277;
   }

   public static void setActiveItemStack(class_1309 entity, class_1799 stack) {
      entity.field_6277 = stack;
   }

   public static int getItemUseTimeLeft(class_1309 entity) {
      return entity.field_6222;
   }

   public static void setItemUseTimeLeft(class_1309 entity, int ticks) {
      entity.field_6222 = ticks;
   }

   public static void setLivingFlag(class_1309 entity, int index, boolean value) {
      entity.method_6085(index, value);
   }

   public static int getRiptideTicks(class_1309 entity) {
      return entity.field_6261;
   }

   public static void setRiptideTicks(class_1309 entity, int ticks) {
      entity.field_6261 = ticks;
   }
}

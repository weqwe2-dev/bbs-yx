package mchorse.bbs_mod.forms.renderers.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1920;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3568;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import net.minecraft.class_638;
import net.minecraft.class_6539;

@Environment(EnvType.CLIENT)
public class SingleBlockRenderView implements class_1920 {
   private static final int DEFAULT_TINT = 4159204;
   private class_2680 state = class_2246.field_10124.method_9564();
   private class_3610 fluidState = class_3612.field_15906.method_15785();
   private int light;

   public SingleBlockRenderView set(class_2680 state, int light) {
      this.state = state;
      this.fluidState = state.method_26227();
      this.light = light;
      return this;
   }

   public class_2680 method_8320(class_2338 pos) {
      return pos.equals(class_2338.field_10980) ? this.state : class_2246.field_10124.method_9564();
   }

   public class_3610 method_8316(class_2338 pos) {
      return pos.equals(class_2338.field_10980) ? this.fluidState : class_3612.field_15906.method_15785();
   }

   public class_2586 method_8321(class_2338 pos) {
      return null;
   }

   public float method_24852(class_2350 direction, boolean shaded) {
      if (!shaded) {
         return 1.0F;
      } else {
         return switch (direction) {
            case field_11033 -> 0.5F;
            case field_11043, field_11035 -> 0.8F;
            case field_11039, field_11034 -> 0.6F;
            default -> 1.0F;
         };
      }
   }

   public class_3568 method_22336() {
      return null;
   }

   public int method_8314(class_1944 type, class_2338 pos) {
      return type == class_1944.field_9284 ? this.light >> 20 & 15 : this.light >> 4 & 15;
   }

   public int method_22335(class_2338 pos, int ambientDarkness) {
      return Math.max(this.method_8314(class_1944.field_9284, pos) - ambientDarkness, this.method_8314(class_1944.field_9282, pos));
   }

   public int method_23752(class_2338 pos, class_6539 colorResolver) {
      class_638 world = class_310.method_1551().field_1687;
      return world != null
         ? world.method_23752(class_2338.method_49638(class_310.method_1551().field_1773.method_19418().method_19326()), colorResolver)
         : 4159204;
   }

   public int method_31605() {
      return 384;
   }

   public int method_31607() {
      return -64;
   }
}

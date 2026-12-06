package Glaxium.POV.hud.render;

import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hud.RecordedHudData;
import java.util.List;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4061;
import net.minecraft.class_5134;

public final class AttackIndicatorRenderer {
   private AttackIndicatorRenderer() {
   }

   public static boolean shouldDraw() {
      class_4061 var0 = (class_4061)class_310.method_1551().field_1690.method_42565().method_41753();
      return var0 == class_4061.field_18152;
   }

   public static float progress(ReplayKeyframes var0, RecordedHudData var1, RecordedHandData var2, float var3) {
      return var1 != null && !var1.attackCooldown.isEmpty() ? sampleCooldown(var1.attackCooldown, var3) : reconstruct(var0, var2, var3);
   }

   public static float sampleCooldown(KeyframeChannel<Float> var0, float var1) {
      if (var0 != null && !var0.isEmpty()) {
         List var2 = var0.getKeyframes();
         int var3 = var2.size();
         if (var1 < ((Keyframe)var2.get(0)).getTick()) {
            return 1.0F;
         } else if (var1 >= ((Keyframe)var2.get(var3 - 1)).getTick()) {
            return class_3532.method_15363((Float)((Keyframe)var2.get(var3 - 1)).getValue(), 0.0F, 1.0F);
         } else {
            int var4 = 0;
            int var5 = 0;

            while (var5 < var3 && ((Keyframe)var2.get(var5)).getTick() <= var1) {
               var4 = var5++;
            }

            Keyframe var6 = (Keyframe)var2.get(var4);
            Keyframe var7 = (Keyframe)var2.get(var4 + 1);
            float var8 = (Float)var6.getValue();
            float var9 = (Float)var7.getValue();
            if (var8 >= 0.999F && var9 < var8) {
               return 1.0F;
            } else if (var9 < var8) {
               return 1.0F;
            } else {
               float var10 = var6.getTick();
               float var11 = var7.getTick();
               if (var11 <= var10) {
                  return class_3532.method_15363(var9, 0.0F, 1.0F);
               } else {
                  float var12 = (var1 - var10) / (var11 - var10);
                  float var13 = var8 + (var9 - var8) * var12;
                  return class_3532.method_15363(var13, 0.0F, 1.0F);
               }
            }
         }
      } else {
         return 1.0F;
      }
   }

   public static float liveProgress() {
      class_310 var0 = class_310.method_1551();
      return var0.field_1724 == null ? 1.0F : class_3532.method_15363(var0.field_1724.method_7261(0.0F), 0.0F, 1.0F);
   }

   private static float reconstruct(ReplayKeyframes var0, RecordedHandData var1, float var2) {
      if (var0 != null && !(var2 < 0.0F)) {
         int var3 = class_3532.method_15340(var0.getSelectedSlot(var2), 0, 8);
         class_1799 var4 = var0.hotbar.get(var3).interpolate(var2, class_1799.field_8037);
         float var5 = cooldownPeriod(var4);
         int var6 = Math.max(2, (int)Math.ceil((double)var5) + 1);

         for (int var7 = 0; var7 <= var6; var7++) {
            float var8 = var2 - (float)var7;
            if (var8 < 0.0F) {
               return 1.0F;
            }

            if (resetAt(var0, var1, var8)) {
               return class_3532.method_15363((float)var7 / var5, 0.0F, 1.0F);
            }
         }

         return 1.0F;
      } else {
         return 1.0F;
      }
   }

   private static boolean resetAt(ReplayKeyframes var0, RecordedHandData var1, float var2) {
      float var6 = var2 - 1.0F;
      if (var6 < 0.0F) {
         return false;
      } else {
         int var7 = class_3532.method_15340(var0.getSelectedSlot(var2), 0, 8);
         int var5;
         if (var7 != (var5 = class_3532.method_15340(var0.getSelectedSlot(var6), 0, 8))) {
            return true;
         } else {
            class_1799 var8 = var0.hotbar.get(var7).interpolate(var2, class_1799.field_8037);
            if (!class_1799.method_7984(var8, var0.hotbar.get(var5).interpolate(var6, class_1799.field_8037))) {
               return true;
            } else {
               class_1799 var9 = var0.offHand.interpolate(var2, class_1799.field_8037);
               return !class_1799.method_7984(var9, var0.offHand.interpolate(var6, class_1799.field_8037));
            }
         }
      }
   }

   private static float cooldownPeriod(class_1799 var0) {
      double var1 = 4.0;
      double[] var3 = new double[]{0.0};
      double[] var4 = new double[]{1.0};
      double[] var5 = new double[]{1.0};
      if (var0 != null && !var0.method_7960()) {
         var0.method_57354(class_1304.field_6173, (var3x, var4x) -> {
            if (var3x.method_55838(class_5134.field_23723)) {
               switch (var4x.comp_2450()) {
                  case field_6328:
                     var3[0] += var4x.comp_2449();
                     break;
                  case field_6330:
                     var4[0] += var4x.comp_2449();
                     break;
                  case field_6331:
                     var5[0] *= 1.0 + var4x.comp_2449();
               }
            }
         });
      }

      double var6 = Math.max(1.0E-4, (var1 + var3[0]) * var4[0] * var5[0]);
      return (float)(1.0 / var6 * 20.0);
   }
}

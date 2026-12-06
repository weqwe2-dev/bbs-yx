package Glaxium.POV.hud.playback;

import Glaxium.POV.hud.HudState;
import Glaxium.POV.hud.RecordedHudData;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1799;

public final class HudSampler {
   private static final float MAX_HEALTH_CONTAINER = 1200.0F;
   private static final int ABSORPTION_FLASH_WINDOW_TICKS = 10;
   private static final int HEALTH_STABLE_TICKS = 20;

   private HudSampler() {
   }

   public static HudState sample(RecordedHudData var0, ReplayKeyframes var1, float var2) {
      if (var0 == null) {
         return null;
      } else {
         HudState var3 = new HudState();
         var3.visible = var0.visible.interpolate(var2, true);
         var3.statusBarsVisible = var0.statusBarsVisible.interpolate(var2, true);
         var3.crosshair = var0.crosshair.interpolate(var2, true);
         var3.selectedSlot = clamp(var1.getSelectedSlot(var2), 0, 8);

         for (int var4 = 0; var4 < 9; var4++) {
            var3.items[var4] = copyItem(var1.hotbar.get(var4).interpolate(var2, class_1799.field_8037));
         }

         var3.offhandItem = copyItem(var1.offHand.interpolate(var2, class_1799.field_8037));
         var3.healthContainer = clamp((float)var0.healthContainer.interpolate(var2, 20).intValue(), 0.0F, 1200.0F);
         var3.health = clamp((float)var0.health.interpolate(var2, 20).intValue(), 0.0F, var3.healthContainer);
         var3.lastHealth = sampleHealth(var0, var2 - 1.0F, var3.health);
         float[] var7 = recentRange(var0.health, var0.healthContainer, var2, var3.health, 20);
         var3.recentHealthLow = var7[0];
         var3.recentHealthHigh = var7[1];
         var3.previousHealth = var0.previousHealth.isEmpty()
            ? clamp(var3.recentHealthHigh, 0.0F, var3.healthContainer)
            : clamp((float)var0.previousHealth.interpolate(var2, Math.round(var3.recentHealthHigh)).intValue(), 0.0F, var3.healthContainer);
         var3.absorptionContainer = clamp((float)var0.absorptionContainer.interpolate(var2, 0).intValue(), 0.0F, 1200.0F);
         var3.absorption = clamp((float)var0.absorption.interpolate(var2, 0).intValue(), 0.0F, var3.absorptionContainer);
         float[] var5 = recentRange(var0.absorption, var0.absorptionContainer, var2, var3.absorption, 10);
         var3.recentAbsorptionLow = var5[0];
         var3.recentAbsorptionHigh = var5[1];
         var3.heartType = clamp(var0.heartType.interpolate(var2, 0), 0, 4);
         var3.hardcore = var0.hardcore.interpolate(var2, false);
         var3.heartRegeneration = var0.regeneration.interpolate(var2, false);
         var3.armor = clamp((float)var0.armor.interpolate(var2, 0).intValue(), 0.0F, 20.0F);
         var3.hunger = clamp((float)var0.hunger.interpolate(var2, 20).intValue(), 0.0F, 20.0F);
         var3.hungerEffect = var0.hungerEffect.interpolate(var2, false);
         var3.mountHealthContainer = clamp((float)var0.mountHealthContainer.interpolate(var2, 0).intValue(), 0.0F, 60.0F);
         var3.mountHealth = var3.mountHealthContainer <= 0.0F
            ? 0.0F
            : clamp((float)var0.mountHealth.interpolate(var2, 0).intValue(), 0.0F, var3.mountHealthContainer);
         var3.air = clamp((float)var0.air.interpolate(var2, 300).intValue(), 0.0F, 300.0F);
         var3.experience = clamp(var0.experience.interpolate(var2, 0.0).floatValue(), 0.0F, 1.0F);
         var3.experienceLevel = clamp(var0.experienceLevel.interpolate(var2, 0), 0, 9999);
         var3.heartFlash = var0.heartFlash.interpolate(var2, false);
         var3.absorptionFlash = var0.absorptionFlash.interpolate(var2, false);
         var3.healthFlashAge = var3.heartFlash ? getTrueRunAge(var0.heartFlash, var2) : 0.0F;
         Transform var6 = var0.layout.interpolate(var2, new Transform());
         var3.layout.copy(var6);
         var3.slotsLayout.copy(var0.slotsLayout.interpolate(var2, new Transform()));
         var3.heartsLayout.copy(var0.heartsLayout.interpolate(var2, new Transform()));
         var3.foodLayout.copy(var0.foodLayout.interpolate(var2, new Transform()));
         var3.expLayout.copy(var0.expLayout.interpolate(var2, new Transform()));
         var3.cursorVisible = var0.cursorVisible.interpolate(var2, false);
         var3.cursorLayout.copy(var0.cursorLayout.interpolate(var2, new Transform()));
         var3.cursorItem = copyItem(var0.cursorItem.interpolate(var2, class_1799.field_8037));
         var3.alpha = 1.0F;
         return var3;
      }
   }

   private static float sampleHealth(RecordedHudData var0, float var1, float var2) {
      float var3 = clamp((float)var0.healthContainer.interpolate(var1, 20).intValue(), 0.0F, 1200.0F);
      return clamp((float)var0.health.interpolate(var1, Math.round(var2)).intValue(), 0.0F, var3);
   }

   private static float[] recentRange(KeyframeChannel<Integer> var0, KeyframeChannel<Integer> var1, float var2, float var3, int var4) {
      float var5 = var3;
      float var6 = var3;

      for (int var7 = 1; var7 <= var4; var7++) {
         float var8 = clamp((float)var1.interpolate(var2 - (float)var7, 0).intValue(), 0.0F, 1200.0F);
         float var9 = clamp((float)var0.interpolate(var2 - (float)var7, 0).intValue(), 0.0F, var8);
         var5 = Math.min(var5, var9);
         var6 = Math.max(var6, var9);
      }

      return new float[]{var5, var6};
   }

   private static float getTrueRunAge(KeyframeChannel<Boolean> var0, float var1) {
      boolean var2 = false;
      float var3 = var1;

      for (Keyframe var5 : var0.getKeyframes()) {
         if (var5.getTick() > var1) {
            break;
         }

         boolean var6 = Boolean.TRUE.equals(var5.getValue());
         if (var6 && !var2) {
            var3 = var5.getTick();
         }

         var2 = var6;
      }

      return var2 ? Math.max(0.0F, var1 - var3) : 0.0F;
   }

   private static class_1799 copyItem(class_1799 var0) {
      return var0 == null ? class_1799.field_8037 : var0.method_7972();
   }

   private static int clamp(int var0, int var1, int var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }
}

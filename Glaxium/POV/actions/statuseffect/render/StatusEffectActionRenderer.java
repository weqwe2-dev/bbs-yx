package Glaxium.POV.actions.statuseffect.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.clip.StatusEffectsPovActionClip;
import Glaxium.POV.actions.statuseffect.StatusEffectEntry;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_1058;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4074;

public final class StatusEffectActionRenderer {
   private static final class_2960 EFFECT_BACKGROUND_TEXTURE = class_2960.method_60654("hud/effect_background");
   private static final class_2960 EFFECT_BACKGROUND_LARGE_TEXTURE = class_2960.method_60654("container/inventory/effect_background_large");

   private StatusEffectActionRenderer() {
   }

   public static void renderHUD(Batcher2D var0, RecordedPovActions var1, float var2, int var3, int var4) {
      if (var1 != null) {
         GuiPovActionClip var6 = var1.getActiveGui(var2);
         if (var6 != null) {
            String var7 = var6.state.isEmpty() ? "inventory" : var6.state.interpolate(var6.getLocalTick(var2), "inventory");
            if ("inventory".equals(var7) || "creative_inventory".equals(var7)) {
               return;
            }
         }

         StatusEffectsPovActionClip var5;
         if ((var5 = var1.getActiveStatusEffects(var2)) != null && !var5.getEffects().isEmpty()) {
            class_332 var9 = var0.getContext();
            if (var9 != null) {
               float var8 = var5.getLocalTick(var2);
               renderHudEffects(var9, var5.getEffects(), var8, var3);
            }
         }
      }
   }

   public static void renderLiveHUD(Batcher2D var0, int var1, int var2) {
      class_310 var3 = class_310.method_1551();
      if (var3.field_1724 != null) {
         ;
      }
   }

   private static void renderHudEffects(class_332 var0, List<StatusEffectEntry> var1, float var2, int var3) {
      class_310 var4 = class_310.method_1551();
      class_4074 var5 = var4.method_18505();
      int var6 = var3 - 25;
      byte var7 = 1;
      int var8 = 0;

      for (StatusEffectEntry var10 : var1) {
         class_1058 var12;
         if (!var10.isExpired(var2) && (var12 = var5.method_18663(var10.getStatusEffectEntry())) != null) {
            float var13 = 1.0F;
            int var11;
            if (!var10.isUnlimited() && (var11 = (int)((float)var10.getDurationSeconds() * 20.0F - var2)) <= 200) {
               int var14 = Math.max(0, var11);
               int var15 = 10 - var14 / 20;
               var13 = class_3532.method_15363((float)var14 / 10.0F / 20.0F * 0.5F, 0.0F, 0.5F)
                  + class_3532.method_15362((float)var14 * (float) Math.PI / 5.0F) * class_3532.method_15363((float)var15 / 10.0F * 0.25F, 0.0F, 0.25F);
               var13 = class_3532.method_15363(var13, 0.0F, 1.0F);
            }

            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            try {
               var0.method_52706(EFFECT_BACKGROUND_TEXTURE, var6, var7, 24, 24);
            } catch (Exception var16) {
               var0.method_25294(var6, var7, var6 + 24, var7 + 24, -2009910477);
            }

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var13);
            var0.method_25298(var6 + 3, var7 + 3, 0, 18, 18, var12);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            var6 -= 25;
            if (++var8 % 10 == 0) {
               var6 = var3 - 25;
               var7 += 26;
            }
         }
      }
   }

   public static void renderInventorySidebar(class_332 var0, RecordedPovActions var1, float var2, int var3, int var4, int var5, int var6) {
      if (var1 != null) {
         StatusEffectsPovActionClip var7 = var1.getActiveStatusEffects(var2);
         if (var7 != null && !var7.getEffects().isEmpty()) {
            float var8 = var7.getLocalTick(var2);
            if (!(var8 < 0.0F)) {
               List var9 = var7.getEffects();
               class_310 var10 = class_310.method_1551();
               class_4074 var11 = var10.method_18505();
               class_327 var12 = var10.field_1772;
               int var13 = var3 + var5 + 2;
               int var14 = var4;
               byte var15 = 120;
               byte var16 = 32;

               for (StatusEffectEntry var18 : var9) {
                  if (!var18.isExpired(var8)) {
                     try {
                        var0.method_52706(EFFECT_BACKGROUND_LARGE_TEXTURE, var13, var14, var15, var16);
                     } catch (Exception var22) {
                        var0.method_25294(var13, var14, var13 + var15, var14 + var16, -534897122);
                        var0.method_49601(var13, var14, var15, var16, -13158601);
                     }

                     class_1058 var19 = var11.method_18663(var18.getStatusEffectEntry());
                     if (var19 != null) {
                        RenderSystem.enableBlend();
                        var0.method_25298(var13 + 6, var14 + 7, 0, 18, 18, var19);
                     }

                     String var20 = var18.getDisplayName();
                     if (var18.getAmplifier() > 0) {
                        var20 = var20 + " " + toRoman(var18.getAmplifier() + 1);
                     }

                     var0.method_25303(var12, var20, var13 + 28, var14 + 6, 16777215);
                     String var21 = var18.formatDuration(var8);
                     var0.method_25303(var12, var21, var13 + 28, var14 + 16, 8355711);
                     var14 += var16 + 2;
                  }
               }
            }
         }
      }
   }

   private static String toRoman(int var0) {
      return switch (var0) {
         case 1 -> "I";
         case 2 -> "II";
         case 3 -> "III";
         case 4 -> "IV";
         case 5 -> "V";
         case 6 -> "VI";
         case 7 -> "VII";
         case 8 -> "VIII";
         case 9 -> "IX";
         case 10 -> "X";
         default -> String.valueOf(var0);
      };
   }
}

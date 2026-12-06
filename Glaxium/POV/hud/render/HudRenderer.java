package Glaxium.POV.hud.render;

import Glaxium.POV.hud.HudState;
import Glaxium.POV.render.PovViewportMetrics;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Random;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1058;
import net.minecraft.class_1799;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_7833;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class HudRenderer {
   private static final int HUD_GREEN = 8453920;
   private static final int BAR_ICON_Y = -17;
   private static final int EXPERIENCE_BAR_Y = -7;
   private static final int EXPERIENCE_TEXT_Y = -13;
   private static final float SCALE_PIVOT_X = 91.0F;
   private static final float SCALE_PIVOT_Y = 0.5F;
   private static final int MAX_HEALTH_ROWS = 60;
   private static final float MAX_HEALTH_CONTAINER = 1200.0F;
   private static final class_2960 HOTBAR = class_2960.method_60655("minecraft", "hud/hotbar");
   private static final class_2960 HOTBAR_SELECTION = class_2960.method_60655("minecraft", "hud/hotbar_selection");
   private static final class_2960 HOTBAR_OFFHAND_LEFT = class_2960.method_60655("minecraft", "hud/hotbar_offhand_left");
   private static final class_2960 HEART_CONTAINER = class_2960.method_60655("minecraft", "hud/heart/container");
   private static final class_2960 HEART_HARDCORE_CONTAINER = class_2960.method_60655("minecraft", "hud/heart/container_hardcore");
   private static final class_2960 HEART_CONTAINER_BLINKING = class_2960.method_60655("minecraft", "hud/heart/container_blinking");
   private static final class_2960 HEART_HARDCORE_CONTAINER_BLINKING = class_2960.method_60655("minecraft", "hud/heart/container_hardcore_blinking");
   private static final class_2960[][] HEART_HALVES = new class_2960[][]{
      {class_2960.method_60655("minecraft", "hud/heart/half"), class_2960.method_60655("minecraft", "hud/heart/hardcore_half")},
      {class_2960.method_60655("minecraft", "hud/heart/poisoned_half"), class_2960.method_60655("minecraft", "hud/heart/poisoned_hardcore_half")},
      {class_2960.method_60655("minecraft", "hud/heart/withered_half"), class_2960.method_60655("minecraft", "hud/heart/withered_hardcore_half")},
      {class_2960.method_60655("minecraft", "hud/heart/absorbing_half"), class_2960.method_60655("minecraft", "hud/heart/absorbing_hardcore_half")},
      {class_2960.method_60655("minecraft", "hud/heart/frozen_half"), class_2960.method_60655("minecraft", "hud/heart/frozen_hardcore_half")}
   };
   private static final class_2960[][] HEART_FULLS = new class_2960[][]{
      {class_2960.method_60655("minecraft", "hud/heart/full"), class_2960.method_60655("minecraft", "hud/heart/hardcore_full")},
      {class_2960.method_60655("minecraft", "hud/heart/poisoned_full"), class_2960.method_60655("minecraft", "hud/heart/poisoned_hardcore_full")},
      {class_2960.method_60655("minecraft", "hud/heart/withered_full"), class_2960.method_60655("minecraft", "hud/heart/withered_hardcore_full")},
      {class_2960.method_60655("minecraft", "hud/heart/absorbing_full"), class_2960.method_60655("minecraft", "hud/heart/absorbing_hardcore_full")},
      {class_2960.method_60655("minecraft", "hud/heart/frozen_full"), class_2960.method_60655("minecraft", "hud/heart/frozen_hardcore_full")}
   };
   private static final class_2960[][] HEART_HALVES_BLINKING = new class_2960[][]{
      {class_2960.method_60655("minecraft", "hud/heart/half_blinking"), class_2960.method_60655("minecraft", "hud/heart/hardcore_half_blinking")},
      {
            class_2960.method_60655("minecraft", "hud/heart/poisoned_half_blinking"),
            class_2960.method_60655("minecraft", "hud/heart/poisoned_hardcore_half_blinking")
      },
      {
            class_2960.method_60655("minecraft", "hud/heart/withered_half_blinking"),
            class_2960.method_60655("minecraft", "hud/heart/withered_hardcore_half_blinking")
      },
      {
            class_2960.method_60655("minecraft", "hud/heart/absorbing_half_blinking"),
            class_2960.method_60655("minecraft", "hud/heart/absorbing_hardcore_half_blinking")
      },
      {class_2960.method_60655("minecraft", "hud/heart/frozen_half_blinking"), class_2960.method_60655("minecraft", "hud/heart/frozen_hardcore_half_blinking")}
   };
   private static final class_2960[][] HEART_FULLS_BLINKING = new class_2960[][]{
      {class_2960.method_60655("minecraft", "hud/heart/full_blinking"), class_2960.method_60655("minecraft", "hud/heart/hardcore_full_blinking")},
      {
            class_2960.method_60655("minecraft", "hud/heart/poisoned_full_blinking"),
            class_2960.method_60655("minecraft", "hud/heart/poisoned_hardcore_full_blinking")
      },
      {
            class_2960.method_60655("minecraft", "hud/heart/withered_full_blinking"),
            class_2960.method_60655("minecraft", "hud/heart/withered_hardcore_full_blinking")
      },
      {
            class_2960.method_60655("minecraft", "hud/heart/absorbing_full_blinking"),
            class_2960.method_60655("minecraft", "hud/heart/absorbing_hardcore_full_blinking")
      },
      {class_2960.method_60655("minecraft", "hud/heart/frozen_full_blinking"), class_2960.method_60655("minecraft", "hud/heart/frozen_hardcore_full_blinking")}
   };
   private static final class_2960 ARMOR_EMPTY = class_2960.method_60655("minecraft", "hud/armor_empty");
   private static final class_2960 ARMOR_FULL = class_2960.method_60655("minecraft", "hud/armor_full");
   private static final class_2960 ARMOR_HALF = class_2960.method_60655("minecraft", "hud/armor_half");
   private static final class_2960 FOOD_EMPTY = class_2960.method_60655("minecraft", "hud/food_empty");
   private static final class_2960 FOOD_FULL = class_2960.method_60655("minecraft", "hud/food_full");
   private static final class_2960 FOOD_HALF = class_2960.method_60655("minecraft", "hud/food_half");
   private static final class_2960 FOOD_EMPTY_HUNGER = class_2960.method_60655("minecraft", "hud/food_empty_hunger");
   private static final class_2960 FOOD_FULL_HUNGER = class_2960.method_60655("minecraft", "hud/food_full_hunger");
   private static final class_2960 FOOD_HALF_HUNGER = class_2960.method_60655("minecraft", "hud/food_half_hunger");
   private static final class_2960 VEHICLE_CONTAINER = class_2960.method_60655("minecraft", "hud/heart/vehicle_container");
   private static final class_2960 VEHICLE_FULL = class_2960.method_60655("minecraft", "hud/heart/vehicle_full");
   private static final class_2960 VEHICLE_HALF = class_2960.method_60655("minecraft", "hud/heart/vehicle_half");
   private static final class_2960 AIR = class_2960.method_60655("minecraft", "hud/air");
   private static final class_2960 AIR_BURSTING = class_2960.method_60655("minecraft", "hud/air_bursting");
   private static final class_2960 EXPERIENCE_BAR_BACKGROUND_TEXTURE = class_2960.method_60655(
      "minecraft", "textures/gui/sprites/hud/experience_bar_background.png"
   );
   private static final class_2960 EXPERIENCE_BAR_PROGRESS_TEXTURE = class_2960.method_60655(
      "minecraft", "textures/gui/sprites/hud/experience_bar_progress.png"
   );
   private static boolean wasHeartRegenerationEnabled;
   private static long heartRegenerationStartTick;

   public static void renderHotbars(class_4587 var0, Batcher2D var1, List<HudState> var2) {
      if (var2 != null && !var2.isEmpty()) {
         int var3 = PovViewportMetrics.getFilmScaledWidth();
         int var4 = PovViewportMetrics.getFilmScaledHeight();
         renderHotbars(var0, var1, var2, 0, 0, var3, var4);
      }
   }

   public static void renderHotbars(class_4587 var0, Batcher2D var1, List<HudState> var2, int var3, int var4, int var5, int var6) {
      if (var2 != null && !var2.isEmpty()) {
         for (HudState var8 : var2) {
            renderHotbar(var0, var1, var8, var3, var4, var5, var6);
         }
      }
   }

   public static void renderHotbar(class_4587 var0, Batcher2D var1, HudState var2, int var3, int var4, int var5, int var6) {
      float var8 = class_3532.method_15363(var2.alpha, 0.0F, 1.0F);
      if (!(var8 <= 0.0F)) {
         Transform var9 = var2.layout;
         float var10 = safeScale(var9.scale.x);
         float var11 = safeScale(var9.scale.y);
         short var12 = 182;
         float var13 = (float)var3 + (float)var5 / 2.0F + var9.translate.x * 2.0F - (float)var12 / 2.0F;
         float var14 = (float)(var4 + var6) - var9.translate.y * 2.0F;
         float var15 = var14 - 0.5F - 21.5F * var11;
         var1.flush();
         var0.method_22903();
         var0.method_46416(var13, var15, 0.0F);
         var0.method_46416(91.0F, 0.5F, 0.0F);
         if (var9.rotate.z != 0.0F) {
            var0.method_22907(class_7833.field_40718.rotation(var9.rotate.z));
         }

         var0.method_22905(var10, var11, 1.0F);
         var0.method_46416(-91.0F, -0.5F, 0.0F);
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         var1.getContext().method_51422(1.0F, 1.0F, 1.0F, var8);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var8);
         var0.method_22903();
         applyLayoutTransform(var0, var2.slotsLayout, 91.0F, 11.0F);
         drawGuiSprite(var1.getContext(), HOTBAR, 0, 0, 182, 22);
         boolean var7 = var2.offhandItem != null && !var2.offhandItem.method_7960();
         if (var7) {
            drawGuiSprite(var1.getContext(), HOTBAR_OFFHAND_LEFT, -29, -1, 29, 24);
         }

         int var17 = class_3532.method_15340(var2.selectedSlot, 0, 8);
         drawGuiSprite(var1.getContext(), HOTBAR_SELECTION, var17 * 20 - 1, -1, 24, 23);
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         Vector3f var18 = new Vector3f(0.85F, 0.85F, -1.0F).normalize();
         Vector3f var19 = new Vector3f(-0.85F, 0.85F, 1.0F).normalize();
         RenderSystem.setupGui3DDiffuseLighting(var18, var19);

         for (int var20 = 0; var20 < 9; var20++) {
            class_1799 var21 = var2.items[var20];
            if (var21 != null && !var21.method_7960()) {
               int var22 = 3 + var20 * 20;
               byte var23 = 3;
               var1.getContext().method_51427(var21, var22, var23);
               var1.getContext().method_51431(var1.getFont().getRenderer(), var21, var22, var23);
            }
         }

         if (var7) {
            byte var57 = -26;
            byte var59 = 3;
            var1.getContext().method_51427(var2.offhandItem, var57, var59);
            var1.getContext().method_51431(var1.getFont().getRenderer(), var2.offhandItem, var57, var59);
         }

         var1.getContext().method_51452();
         class_308.method_24210();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         var1.getContext().method_51422(1.0F, 1.0F, 1.0F, var8);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var8);
         var0.method_22909();
         if (var2.statusBarsVisible) {
            byte var60 = -17;
            int var61 = class_3532.method_15340(var2.heartType, 0, 4);
            int var62 = var2.hardcore ? 1 : 0;
            class_2960 var24 = var2.hardcore ? HEART_HARDCORE_CONTAINER : HEART_CONTAINER;
            class_2960 var25 = HEART_HALVES[var61][var62];
            class_2960 var26 = HEART_FULLS[var61][var62];
            class_2960 var27 = var2.hardcore ? HEART_HARDCORE_CONTAINER_BLINKING : HEART_CONTAINER_BLINKING;
            class_2960 var28 = HEART_HALVES_BLINKING[var61][var62];
            class_2960 var29 = HEART_FULLS_BLINKING[var61][var62];
            int var30 = var61 == 2 ? 2 : 3;
            class_2960 var31 = HEART_HALVES[var30][var62];
            class_2960 var32 = HEART_FULLS[var30][var62];
            class_2960 var33 = HEART_HALVES_BLINKING[var30][var62];
            class_2960 var34 = HEART_FULLS_BLINKING[var30][var62];
            int var35 = class_3532.method_15386(class_3532.method_15363(var2.healthContainer, 0.0F, 1200.0F) / 2.0F);
            var35 = class_3532.method_15340(var35, 0, 600);
            int var36 = Math.max(1, Math.min(60, (var35 + 9) / 10));
            int var37 = class_3532.method_15386(class_3532.method_15363(var2.absorptionContainer, 0.0F, 1200.0F) / 2.0F);
            var37 = class_3532.method_15340(var37, 0, 600);
            int var38 = var37 <= 0 ? 0 : Math.max(1, Math.min(60, (var37 + 9) / 10));
            Random var39 = var2.health <= 4.0F ? new Random(thisTickSeed()) : null;
            Random var40 = var2.hunger <= 6.0F ? new Random(thisTickSeed() + 17L) : null;
            int var41 = -1;
            long var42 = currentHudTick();
            long var44 = (long)Math.floor((double)var2.healthFlashAge);
            boolean var58 = var2.heartFlash && Math.floorMod(var44 / 3L, 2L) == 0L;
            if (var2.heartRegeneration && var35 > 0 && var2.health > 0.0F) {
               if (!wasHeartRegenerationEnabled) {
                  heartRegenerationStartTick = var42;
               }

               wasHeartRegenerationEnabled = true;
               int var47 = var35 + 5;
               int var48 = var47 <= 0 ? 0 : Math.floorMod(var42 - heartRegenerationStartTick, var47);
               var41 = var48 < var35 ? var48 : -1;
            } else if (wasHeartRegenerationEnabled) {
               wasHeartRegenerationEnabled = false;
            }

            var0.method_22903();
            applyLayoutTransform(var0, var2.heartsLayout, 40.5F, (float)var60 + 4.5F);
            renderHealthBar(
               var1, var2.health, var2.previousHealth, var2.heartFlash, var24, var27, var25, var26, var28, var29, 0, var60, var35, var39, var41, var44
            );
            if (var37 > 0) {
               renderBar(
                  var1,
                  var2.absorption,
                  var2.recentAbsorptionLow,
                  var2.recentAbsorptionHigh,
                  var2.absorptionFlash,
                  var58,
                  var24,
                  var31,
                  var32,
                  var27,
                  var33,
                  var34,
                  0,
                  var60 - var36 * 10,
                  var37,
                  var39,
                  -1,
                  var42
               );
            }

            if (var2.armor > 0.0F) {
               renderBar(var1, var2.armor, ARMOR_EMPTY, ARMOR_HALF, ARMOR_FULL, 0, var60 - (var36 + var38) * 10, 10, null, -1);
            }

            var0.method_22909();
            var0.method_22903();
            applyLayoutTransform(var0, var2.foodLayout, 141.5F, (float)var60 + 4.5F);
            class_2960 var65 = var2.hungerEffect ? FOOD_EMPTY_HUNGER : FOOD_EMPTY;
            class_2960 var66 = var2.hungerEffect ? FOOD_HALF_HUNGER : FOOD_HALF;
            class_2960 var49 = var2.hungerEffect ? FOOD_FULL_HUNGER : FOOD_FULL;
            int var50 = class_3532.method_15386(class_3532.method_15363(var2.mountHealthContainer, 0.0F, 60.0F) / 2.0F);
            if (var50 > 0) {
               renderBarReverse(var1, var2.mountHealth, VEHICLE_CONTAINER, VEHICLE_HALF, VEHICLE_FULL, 173, var60, var50, null);
            } else {
               renderBarReverse(var1, var2.hunger, var65, var66, var49, 173, var60, 10, var40);
            }

            renderAirBar(var1, var2.air, 173, var60 - 10);
            var0.method_22909();
            var0.method_22903();
            applyLayoutTransform(var0, var2.expLayout, 91.0F, -4.5F);
            float var51 = class_3532.method_15363(var2.experience, 0.0F, 1.0F);
            int var52 = class_3532.method_15386(var51 * 182.0F);
            var1.getContext().method_25290(EXPERIENCE_BAR_BACKGROUND_TEXTURE, 0, -7, 0.0F, 0.0F, 182, 5, 182, 5);
            if (var52 > 0) {
               var1.getContext().method_25290(EXPERIENCE_BAR_PROGRESS_TEXTURE, 0, -7, 0.0F, 0.0F, var52, 5, 182, 5);
            }

            if (var2.experienceLevel > 0) {
               String var53 = Integer.toString(var2.experienceLevel);
               int var54 = (182 - var1.getFont().getWidth(var53)) / 2;
               int var55 = applyAlpha(0, var8);
               int var56 = applyAlpha(8453920, var8);
               var1.text(var53, (float)(var54 - 1), -13.0F, var55, false);
               var1.text(var53, (float)(var54 + 1), -13.0F, var55, false);
               var1.text(var53, (float)var54, -14.0F, var55, false);
               var1.text(var53, (float)var54, -12.0F, var55, false);
               var1.text(var53, (float)var54, -13.0F, var56, false);
            }

            var0.method_22909();
         }

         var1.getContext().method_51422(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         var0.method_22909();
         var1.flush();
      }
   }

   private static void applyLayoutTransform(class_4587 var0, Transform var1, float var2, float var3) {
      if (var1 != null) {
         float var4 = var1.translate.x * 2.0F;
         float var5 = -var1.translate.y * 2.0F;
         float var6 = safeScale(var1.scale.x);
         float var7 = safeScale(var1.scale.y);
         float var8 = var1.rotate.z;
         var0.method_46416(var4, var5, 0.0F);
         if (var6 != 1.0F || var7 != 1.0F || var8 != 0.0F) {
            var0.method_46416(var2, var3, 0.0F);
            if (var8 != 0.0F) {
               var0.method_22907(class_7833.field_40718.rotation(var8));
            }

            if (var6 != 1.0F || var7 != 1.0F) {
               var0.method_22905(var6, var7, 1.0F);
            }

            var0.method_46416(-var2, -var3, 0.0F);
         }
      }
   }

   private static float safeScale(float var0) {
      if (!Float.isFinite(var0)) {
         return 1.0F;
      } else if (Math.abs(var0) < 0.05F) {
         return var0 < 0.0F ? -0.05F : 0.05F;
      } else {
         return var0;
      }
   }

   private static void renderHealthBar(
      Batcher2D var0,
      float var1,
      float var2,
      boolean var3,
      class_2960 var4,
      class_2960 var5,
      class_2960 var6,
      class_2960 var7,
      class_2960 var8,
      class_2960 var9,
      int var10,
      int var11,
      int var12,
      Random var13,
      int var14,
      long var15
   ) {
      if (var12 > 0) {
         byte var17 = 3;
         float var18 = class_3532.method_15363(var1, 0.0F, (float)var12 * 2.0F) / 2.0F;
         float var19 = class_3532.method_15363(var2, 0.0F, (float)var12 * 2.0F) / 2.0F;
         boolean var20 = var3 && Math.floorMod(var15 / 3L, 2L) == 0L;
         boolean var21 = var20 && var18 < var19;

         for (int var22 = 0; var22 < var12; var22++) {
            int var23 = var22 / 10;
            int var24 = var22 % 10;
            int var25 = var10 + var24 * 8;
            int var26 = var11 - var23 * 10;
            if (var13 != null) {
               var26 += var13.nextInt(2);
            }

            if (var22 == var14) {
               var26 -= 2;
            }

            class_2960 var27 = var20 ? var5 : var4;
            drawGuiSprite(var0.getContext(), var27, var25, var26, 9, 9);
            if (var21) {
               drawHeartFill(var0, var19 - (float)var22, var8, var9, var25, var26);
            }

            drawHeartFill(var0, var18 - (float)var22, var6, var7, var25, var26);
         }
      }
   }

   private static void drawHeartFill(Batcher2D var0, float var1, class_2960 var2, class_2960 var3, int var4, int var5) {
      if (var1 >= 1.0F) {
         drawGuiSprite(var0.getContext(), var3, var4, var5, 9, 9);
      } else if (var1 >= 0.5F) {
         drawGuiSprite(var0.getContext(), var2, var4, var5, 9, 9);
      }
   }

   private static void renderBar(
      Batcher2D var0, float var1, class_2960 var2, class_2960 var3, class_2960 var4, int var5, int var6, int var7, Random var8, int var9
   ) {
      renderBar(var0, var1, var1, var1, false, false, var2, var3, var4, var2, var3, var4, var5, var6, var7, var8, var9, 0L);
   }

   private static void renderBar(
      Batcher2D var0,
      float var1,
      float var2,
      float var3,
      boolean var4,
      boolean var5,
      class_2960 var6,
      class_2960 var7,
      class_2960 var8,
      class_2960 var9,
      class_2960 var10,
      class_2960 var11,
      int var12,
      int var13,
      int var14,
      Random var15,
      int var16,
      long var17
   ) {
      if (var14 > 0) {
         byte var19 = 3;
         float var20 = class_3532.method_15363(var1, 0.0F, (float)var14 * 2.0F) / 2.0F;
         boolean var21 = var3 - var2 > 0.05F && var1 >= var3 - 0.05F;
         boolean var22 = var4 || var21;
         boolean var23 = var17 / 3L % 2L == 0L;
         boolean var24 = var5 || var22 && !var23;

         for (int var25 = 0; var25 < var14; var25++) {
            int var26 = var25 / 10;
            int var27 = var25 % 10;
            int var28 = var12 + var27 * 8;
            int var29 = var13 - var26 * 10;
            if (var15 != null) {
               var29 += var15.nextInt(2);
            }

            if (var25 == var16) {
               var29 -= 2;
            }

            class_2960 var30 = var24 ? var9 : var6;
            drawGuiSprite(var0.getContext(), var30, var28, var29, 9, 9);
            float var33 = var20 - (float)var25;
            if (var33 >= 1.0F) {
               drawGuiSprite(var0.getContext(), var8, var28, var29, 9, 9);
            } else if (var33 >= 0.5F) {
               drawGuiSprite(var0.getContext(), var7, var28, var29, 9, 9);
            }
         }
      }
   }

   private static long thisTickSeed() {
      return currentHudTick() * 312871L;
   }

   private static long currentHudTick() {
      class_310 var0 = class_310.method_1551();
      return var0.field_1687 != null ? var0.field_1687.method_8510() : System.currentTimeMillis() / 50L;
   }

   private static void renderBarReverse(
      Batcher2D var0, float var1, class_2960 var2, class_2960 var3, class_2960 var4, int var5, int var6, int var7, Random var8
   ) {
      if (var7 > 0) {
         float var9 = class_3532.method_15363(var1, 0.0F, (float)var7 * 2.0F) / 2.0F;

         for (int var10 = 0; var10 < var7; var10++) {
            int var11 = var10 / 10;
            int var12 = var10 % 10;
            int var13 = var5 - var12 * 8;
            int var14 = var6 - var11 * 10;
            if (var8 != null) {
               var14 += var8.nextInt(2);
            }

            drawGuiSprite(var0.getContext(), var2, var13, var14, 9, 9);
            float var15 = var9 - (float)var10;
            if (var15 >= 1.0F) {
               drawGuiSprite(var0.getContext(), var4, var13, var14, 9, 9);
            } else if (var15 >= 0.5F) {
               drawGuiSprite(var0.getContext(), var3, var13, var14, 9, 9);
            }
         }
      }
   }

   private static int applyAlpha(int var0, float var1) {
      int var2 = class_3532.method_15340(Math.round(class_3532.method_15363(var1, 0.0F, 1.0F) * 255.0F), 0, 255);
      return var2 << 24 | var0 & 16777215;
   }

   private static void renderAirBar(Batcher2D var0, float var1, int var2, int var3) {
      if (!(var1 >= 300.0F)) {
         int var4 = class_3532.method_15386((var1 - 2.0F) * 10.0F / 300.0F);
         int var5 = class_3532.method_15386(var1 * 10.0F / 300.0F) - var4;
         var4 = class_3532.method_15340(var4, 0, 10);
         var5 = class_3532.method_15340(var5, 0, 10 - var4);

         for (int var6 = 0; var6 < var4 + var5; var6++) {
            int var7 = var2 - var6 * 8;
            class_2960 var8 = var6 < var4 ? AIR : AIR_BURSTING;
            drawGuiSprite(var0.getContext(), var8, var7, var3, 9, 9);
         }
      }
   }

   public static void drawGuiSprite(class_332 var0, class_2960 var1, int var2, int var3, int var4, int var5) {
      class_1058 var6 = class_310.method_1551().method_52699().method_18667(var1);
      if (var6 != null) {
         float var7 = var6.method_4594();
         float var8 = var6.method_4577();
         float var9 = var6.method_4593();
         float var10 = var6.method_4575();
         float var11 = var8 - var7;
         float var12 = var10 - var9;
         int var13 = var6.method_45851() != null ? var6.method_45851().method_45807() : 0;
         int var14 = var6.method_45851() != null ? var6.method_45851().method_45815() : 0;
         float var15 = var13 > 0 ? var11 / (float)var13 * 0.05F : 0.0F;
         float var16 = var14 > 0 ? var12 / (float)var14 * 0.05F : 0.0F;
         float var17 = var7 + var15;
         float var18 = var8 - var15;
         float var19 = var9 + var16;
         float var20 = var10 - var16;
         RenderSystem.setShaderTexture(0, var6.method_45852());
         RenderSystem.setShader(class_757::method_34542);
         Matrix4f var21 = var0.method_51448().method_23760().method_23761();
         class_287 var22 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1585);
         var22.method_22918(var21, (float)var2, (float)var3, 0.0F).method_22913(var17, var19);
         var22.method_22918(var21, (float)var2, (float)(var3 + var5), 0.0F).method_22913(var17, var20);
         var22.method_22918(var21, (float)(var2 + var4), (float)(var3 + var5), 0.0F).method_22913(var18, var20);
         var22.method_22918(var21, (float)(var2 + var4), (float)var3, 0.0F).method_22913(var18, var19);
         class_286.method_43433(var22.method_60800());
      }
   }
}

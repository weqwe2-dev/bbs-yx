package Glaxium.POV.actions.screeneffect.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.PovActionClip;
import Glaxium.POV.actions.clip.ScreenEffectPovActionClip;
import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Comparator;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.colors.Color;
import net.minecraft.class_1058;
import net.minecraft.class_1088;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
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
import net.minecraft.class_4608;
import net.minecraft.class_5636;
import net.minecraft.class_757;
import net.minecraft.class_758;
import net.minecraft.class_7833;
import net.minecraft.class_7923;
import net.minecraft.class_811;
import net.minecraft.class_8251;
import net.minecraft.class_293.class_5596;
import net.minecraft.class_4597.class_4598;
import org.joml.Matrix4f;

public final class ScreenEffectActionRenderer {
   private static final class_2960 VIGNETTE_TEX = class_2960.method_60654("textures/misc/vignette.png");
   private static final class_2960 SPYGLASS_TEX = class_2960.method_60654("textures/misc/spyglass_scope.png");
   private static final class_2960 FROST_TEX = class_2960.method_60654("textures/misc/powder_snow_outline.png");
   private static final class_2960 PUMPKIN_TEX = class_2960.method_60654("textures/misc/pumpkinblur.png");
   private static final class_2960 UNDERWATER_TEX = class_2960.method_60654("textures/misc/underwater.png");

   private ScreenEffectActionRenderer() {
   }

   public static void render(class_4587 var0, Batcher2D var1, RecordedPovActions var2, float var3, int var4, int var5) {
      if (var2 != null) {
         class_332 var6 = var1.getContext();
         if (var6 != null) {
            ArrayList var7 = new ArrayList();

            for (PovActionClip var9 : var2.getClips(ScreenEffectPovActionClip.class)) {
               ScreenEffectPovActionClip var10;
               if (var9 instanceof ScreenEffectPovActionClip && (var10 = (ScreenEffectPovActionClip)var9).isActive(var3)) {
                  var7.add(var10);
               }
            }

            if (!var7.isEmpty()) {
               var1.flush();
               var6.method_51452();
               class_310 var16 = class_310.method_1551();
               if (var16.field_1773 == null
                  || var16.field_1773.method_19418() == null
                  || var16.field_1773.method_19418().method_19334() != class_5636.field_27885) {
                  class_758.method_23792();
               }

               ArrayList var17 = new ArrayList();

               for (ScreenEffectPovActionClip var11 : var7) {
                  float var12 = var3 - (float)var11.tick.get().intValue();
                  int var13 = var11.duration.get();
                  if (!(var12 < 0.0F) && !(var12 > (float)var13)) {
                     for (String var15 : var11.getActiveEffectList()) {
                        var17.add(new ScreenEffectActionRenderer.ActiveEffect(var11, var15, var12));
                     }
                  }
               }

               var17.sort(Comparator.comparingInt(var0x -> getEffectLayer(var0x.effectId())));

               for (ScreenEffectActionRenderer.ActiveEffect var20 : var17) {
                  renderEffect(var6, var20.clip(), var20.effectId(), var20.elapsed(), var4, var5);
               }

               var6.method_51452();
               var1.flush();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               var6.method_51422(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.defaultBlendFunc();
            }
         }
      }
   }

   private static int getEffectLayer(String var0) {
      String var1 = var0.toLowerCase();

      return switch (var1) {
         case "suffocation" -> 10;
         case "underwater" -> 15;
         case "pumpkin" -> 20;
         case "spyglass" -> 25;
         case "frost" -> 30;
         case "portal" -> 40;
         case "fire" -> 50;
         case "vignette" -> 60;
         case "totem" -> 80;
         default -> 100;
      };
   }

   private static void renderEffect(class_332 var0, ScreenEffectPovActionClip var1, String var2, float var3, int var4, int var5) {
      String var6 = var2.toLowerCase();
      switch (var6) {
         case "vignette":
            renderVignette(var0, var1, var3, var4, var5);
            break;
         case "underwater":
            renderUnderwater(var0, var1, var3, var4, var5);
            break;
         case "night_vision":
            renderNightVision(var0, var1, var3, var4, var5);
            break;
         case "blindness":
            renderBlindness(var0, var1, var3, var4, var5);
            break;
         case "darkness":
            renderDarkness(var0, var1, var3, var4, var5);
            break;
         case "spyglass":
            renderSpyglass(var0, var1, var3, var4, var5);
            break;
         case "frost":
            renderFrost(var0, var1, var3, var4, var5);
            break;
         case "portal":
            renderPortal(var0, var1, var3, var4, var5);
            break;
         case "fire":
            renderFire(var0, var1, var3, var4, var5);
            break;
         case "pumpkin":
            renderPumpkin(var0, var1, var3, var4, var5);
            break;
         case "suffocation":
            renderSuffocation(var0, var1, var3, var4, var5);
            break;
         case "totem":
            renderTotem(var0, var1, var3, var4, var5);
      }
   }

   private static void renderVignette(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      boolean var6 = var1.vignetteVisible.isEmpty() ? true : var1.vignetteVisible.interpolate(var2);
      if (var6) {
         float var5 = var1.vignetteOpacity.isEmpty() ? 0.5F : var1.vignetteOpacity.interpolate(var2);
         if (!(var5 <= 0.001F)) {
            Color var9 = var1.vignetteColor.isEmpty() ? null : var1.vignetteColor.interpolate(var2);
            float var10 = var9 != null ? var9.r : 0.0F;
            float var11 = var9 != null ? var9.g : 0.0F;
            float var12 = var9 != null ? var9.b : 0.0F;
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(class_4535.ZERO, class_4534.ONE_MINUS_SRC_COLOR, class_4535.SRC_ALPHA, class_4534.ZERO);
            if (var10 == 0.0F && var11 == 0.0F && var12 == 0.0F) {
               RenderSystem.setShaderColor(var5, var5, var5, 1.0F);
            } else {
               RenderSystem.setShaderColor(var10 * var5, var11 * var5, var12 * var5, 1.0F);
            }

            var0.method_25293(VIGNETTE_TEX, 0, 0, var3, var4, 0.0F, 0.0F, 256, 256, 256, 256);
            var0.method_51452();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.defaultBlendFunc();
         }
      }
   }

   private static void renderUnderwater(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      if (isFirstPerson()) {
         boolean var6 = var1.underwaterVisible.isEmpty() ? true : var1.underwaterVisible.interpolate(var2);
         if (var6) {
            float var5 = var1.underwaterOpacity.isEmpty() ? 0.1F : var1.underwaterOpacity.interpolate(var2);
            if (!(var5 <= 0.001F)) {
               Color var9 = var1.underwaterColor.get();
               float var10 = var9 != null ? var9.r : 1.0F;
               float var11 = var9 != null ? var9.g : 1.0F;
               float var12 = var9 != null ? var9.b : 1.0F;
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.setShaderColor(var10, var11, var12, var5);
               var0.method_25293(UNDERWATER_TEX, 0, 0, var3, var4, 0.0F, 0.0F, 256, 256, 256, 256);
               var0.method_51452();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.depthMask(true);
               RenderSystem.enableDepthTest();
            }
         }
      }
   }

   private static void renderSpyglass(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      if (isFirstPerson()) {
         boolean var5 = var1.spyglassVisible.isEmpty() ? true : var1.spyglassVisible.interpolate(var2);
         if (var5) {
            float var7 = var1.spyglassScale.isEmpty() ? 1.12F : var1.spyglassScale.interpolate(var2);
            float var8 = (float)Math.min(var3, var4);
            float var9 = Math.min((float)var3 / var8, (float)var4 / var8) * var7;
            int var10 = class_3532.method_15375(var8 * var9);
            int var11 = class_3532.method_15375(var8 * var9);
            int var12 = (var3 - var10) / 2;
            int var13 = (var4 - var11) / 2;
            int var14 = var12 + var10;
            int var15 = var13 + var11;
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            var0.method_25291(SPYGLASS_TEX, var12, var13, 0, 0.0F, 0.0F, var10, var11, var10, var11);
            var0.method_25294(0, var15, var3, var4, -16777216);
            var0.method_25294(0, 0, var3, var13, -16777216);
            var0.method_25294(0, var13, var12, var15, -16777216);
            var0.method_25294(var14, var13, var3, var15, -16777216);
            var0.method_51452();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
         }
      }
   }

   private static void renderFrost(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      boolean var6 = var1.frostVisible.isEmpty() ? true : var1.frostVisible.interpolate(var2);
      if (var6) {
         float var5 = var1.frostProgress.isEmpty() ? 1.0F : var1.frostProgress.interpolate(var2);
         if (!(var5 <= 0.001F)) {
            Color var9 = var1.frostColor.get();
            float var10 = var9 != null ? var9.r : 1.0F;
            float var11 = var9 != null ? var9.g : 1.0F;
            float var12 = var9 != null ? var9.b : 1.0F;
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(var10, var11, var12, var5);
            var0.method_25293(FROST_TEX, 0, 0, var3, var4, 0.0F, 0.0F, 256, 256, 256, 256);
            var0.method_51452();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
         }
      }
   }

   private static void renderPortal(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      boolean var6 = var1.portalVisible.isEmpty() ? true : var1.portalVisible.interpolate(var2);
      if (var6) {
         float var5 = var1.portalOpacity.isEmpty() ? 1.0F : var1.portalOpacity.interpolate(var2);
         if (!(var5 <= 0.001F)) {
            class_1058 var9 = class_310.method_1551().method_1541().method_3351().method_3339(class_2246.field_10316.method_9564());
            if (var9 != null) {
               Color var10 = var1.portalColor.get();
               float var11 = var10 != null ? var10.r : 1.0F;
               float var12 = var10 != null ? var10.g : 1.0F;
               float var13 = var10 != null ? var10.b : 1.0F;
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               var0.method_51422(var11, var12, var13, var5);
               var0.method_25298(0, 0, 0, var3, var4, var9);
               var0.method_51452();
               var0.method_51422(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.depthMask(true);
               RenderSystem.enableDepthTest();
            }
         }
      }
   }

   private static void renderFire(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      if (isFirstPerson()) {
         boolean var5 = var1.fireVisible.isEmpty() ? true : var1.fireVisible.interpolate(var2);
         if (var5) {
            class_1058 var7 = class_1088.field_5370.method_24148();
            if (var7 != null) {
               Color var8 = var1.fireColor.get();
               float var9 = var8 != null ? var8.r : 1.0F;
               float var10 = var8 != null ? var8.g : 1.0F;
               float var11 = var8 != null ? var8.b : 1.0F;
               Matrix4f var12 = new Matrix4f(RenderSystem.getProjectionMatrix());
               float var13 = (float)var3 / (float)Math.max(1, var4);
               Matrix4f var14 = new Matrix4f().setPerspective((float)Math.toRadians(70.0), var13, 0.05F, 100.0F);
               RenderSystem.setProjectionMatrix(var14, class_8251.field_43361);
               class_4587 var15 = new class_4587();
               var15.method_34426();
               RenderSystem.setShader(class_757::method_34543);
               RenderSystem.depthFunc(519);
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.setShaderTexture(0, var7.method_45852());
               float var16 = var7.method_4594();
               float var17 = var7.method_4577();
               float var18 = (var16 + var17) / 2.0F;
               float var19 = var7.method_4593();
               float var20 = var7.method_4575();
               float var21 = (var19 + var20) / 2.0F;
               float var22 = var7.method_23842();
               float var23 = class_3532.method_16439(var22, var16, var18);
               float var24 = class_3532.method_16439(var22, var17, var18);
               float var25 = class_3532.method_16439(var22, var19, var21);
               float var26 = class_3532.method_16439(var22, var20, var21);
               float var27 = 0.9F;

               for (int var28 = 0; var28 < 2; var28++) {
                  var15.method_22903();
                  float var29 = -((float)(var28 * 2 - 1)) * 0.24F;
                  float var30 = -0.3F;
                  float var31 = 0.0F;
                  var15.method_46416(var29, var30, var31);
                  var15.method_22907(class_7833.field_40716.rotationDegrees((float)(var28 * 2 - 1) * 10.0F));
                  Matrix4f var32 = var15.method_23760().method_23761();
                  class_287 var33 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
                  var33.method_22918(var32, -0.5F, -0.5F, -0.5F).method_22913(var24, var26).method_22915(var9, var10, var11, var27);
                  var33.method_22918(var32, 0.5F, -0.5F, -0.5F).method_22913(var23, var26).method_22915(var9, var10, var11, var27);
                  var33.method_22918(var32, 0.5F, 0.5F, -0.5F).method_22913(var23, var25).method_22915(var9, var10, var11, var27);
                  var33.method_22918(var32, -0.5F, 0.5F, -0.5F).method_22913(var24, var25).method_22915(var9, var10, var11, var27);
                  class_286.method_43433(var33.method_60800());
                  var15.method_22909();
               }

               RenderSystem.depthMask(true);
               RenderSystem.depthFunc(515);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.setProjectionMatrix(var12, class_8251.field_43361);
            }
         }
      }
   }

   private static void renderPumpkin(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      boolean var6 = var1.pumpkinVisible.isEmpty() ? true : var1.pumpkinVisible.interpolate(var2);
      if (var6) {
         float var5 = var1.pumpkinOpacity.isEmpty() ? 1.0F : var1.pumpkinOpacity.interpolate(var2);
         if (!(var5 <= 0.001F)) {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, var5);
            var0.method_25293(PUMPKIN_TEX, 0, 0, var3, var4, 0.0F, 0.0F, 256, 256, 256, 256);
            var0.method_51452();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
         }
      }
   }

   private static void renderSuffocation(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      boolean var7 = var1.suffocationVisible.isEmpty() ? true : var1.suffocationVisible.interpolate(var2);
      if (var7) {
         String var9 = var1.suffocationBlock.isEmpty() ? "minecraft:stone" : var1.suffocationBlock.interpolate(var2);
         class_2248 var10 = class_2246.field_10340;
         class_2960 var6;
         if (var9 != null && !var9.trim().isEmpty() && (var6 = class_2960.method_12829(var9.contains(":") ? var9 : "minecraft:" + var9)) != null) {
            if (class_7923.field_41175.method_10250(var6)) {
               var10 = (class_2248)class_7923.field_41175.method_10223(var6);
            } else {
               class_1792 var11;
               if (class_7923.field_41178.method_10250(var6) && (var11 = (class_1792)class_7923.field_41178.method_10223(var6)) instanceof class_1747) {
                  class_1747 var12 = (class_1747)var11;
                  var10 = var12.method_7711();
               }
            }
         }

         class_1058 var5;
         if ((var5 = class_310.method_1551().method_1541().method_3351().method_3339(var10.method_9564())) != null) {
            Matrix4f var25 = new Matrix4f(RenderSystem.getProjectionMatrix());
            float var26 = (float)var3 / (float)Math.max(1, var4);
            Matrix4f var13 = new Matrix4f().setPerspective((float)Math.toRadians(70.0), var26, 0.05F, 100.0F);
            RenderSystem.setProjectionMatrix(var13, class_8251.field_43361);
            class_4587 var14 = new class_4587();
            var14.method_34426();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(class_757::method_34543);
            RenderSystem.setShaderTexture(0, var5.method_45852());
            float var15 = var5.method_4594();
            float var16 = var5.method_4577();
            float var17 = var5.method_4593();
            float var18 = var5.method_4575();
            float var19 = 0.1F;
            float var20 = 0.1F;
            float var21 = 0.1F;
            float var22 = 1.0F;
            Matrix4f var23 = var14.method_23760().method_23761();
            class_287 var24 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1575);
            var24.method_22918(var23, -1.0F, -1.0F, -0.5F).method_22913(var16, var18).method_22915(var19, var20, var21, var22);
            var24.method_22918(var23, 1.0F, -1.0F, -0.5F).method_22913(var15, var18).method_22915(var19, var20, var21, var22);
            var24.method_22918(var23, 1.0F, 1.0F, -0.5F).method_22913(var15, var17).method_22915(var19, var20, var21, var22);
            var24.method_22918(var23, -1.0F, 1.0F, -0.5F).method_22913(var16, var17).method_22915(var19, var20, var21, var22);
            class_286.method_43433(var24.method_60800());
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setProjectionMatrix(var25, class_8251.field_43361);
         }
      }
   }

   private static void renderTotem(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      boolean var6 = var1.totemVisible.isEmpty() ? true : var1.totemVisible.interpolate(var2);
      if (var6) {
         float var5 = var1.totemProgress.isEmpty() ? 0.0F : var1.totemProgress.interpolate(var2);
         if (!(var5 <= 1.0E-4F) && !(var5 >= 1.0F)) {
            class_310 var9 = class_310.method_1551();
            String var10 = var1.totemItem.get();
            if (var10 == null || var10.isEmpty()) {
               var10 = "minecraft:totem_of_undying";
            }

            class_1799 var11 = createItemStack(var10);
            float var12 = class_3532.method_15363(var5, 0.0F, 1.0F);
            float var13 = var12 * var12;
            float var14 = var12 * var13;
            float var15 = 10.25F * var14 * var13 - 24.95F * var13 * var13 + 25.5F * var14 - 13.8F * var13 + 4.0F * var12;
            float var16 = var15 * (float) Math.PI;
            boolean var17 = var1.totemFlipped.isEmpty() ? false : var1.totemFlipped.interpolate(var2);
            float var18 = (var17 ? 0.5F : -0.5F) * ((float)var3 / 4.0F);
            float var19 = 0.5F * ((float)var4 / 4.0F);
            class_4587 var20 = var0.method_51448();
            var20.method_22903();
            var20.method_46416(
               (float)(var3 / 2) + var18 * class_3532.method_15379(class_3532.method_15374(var16 * 2.0F)),
               (float)(var4 / 2) + var19 * class_3532.method_15379(class_3532.method_15374(var16 * 2.0F)),
               -50.0F
            );
            float var21 = 50.0F + 175.0F * class_3532.method_15374(var16);
            var20.method_22905(var21, -var21, var21);
            var20.method_22907(class_7833.field_40716.rotationDegrees((var17 ? -900.0F : 900.0F) * class_3532.method_15379(class_3532.method_15374(var16))));
            var20.method_22907(class_7833.field_40714.rotationDegrees(6.0F * class_3532.method_15362(var12 * 8.0F)));
            var20.method_22907(class_7833.field_40718.rotationDegrees((var17 ? -6.0F : 6.0F) * class_3532.method_15362(var12 * 8.0F)));
            class_308.method_24211();
            RenderSystem.enableDepthTest();
            RenderSystem.disableCull();
            class_4598 var22 = var9.method_22940().method_23000();
            var9.method_1480().method_23178(var11, class_811.field_4319, 15728880, class_4608.field_21444, var20, var22, var9.field_1687, 0);
            var22.method_22993();
            var20.method_22909();
            RenderSystem.enableCull();
            RenderSystem.disableDepthTest();
            class_308.method_24210();
         }
      }
   }

   private static void renderNightVision(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
   }

   private static void renderBlindness(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
      if (isFirstPerson()) {
         boolean var6 = var1.blindnessVisible.isEmpty() ? true : var1.blindnessVisible.interpolate(var2);
         if (var6) {
            float var5 = var1.blindnessOpacity.isEmpty() ? 1.0F : var1.blindnessOpacity.interpolate(var2);
            if (!(var5 <= 0.001F)) {
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
               RenderSystem.enableBlend();
               RenderSystem.blendFuncSeparate(class_4535.ZERO, class_4534.ONE_MINUS_SRC_COLOR, class_4535.SRC_ALPHA, class_4534.ZERO);
               RenderSystem.setShaderColor(var5 * 0.9F, var5 * 0.9F, var5 * 0.9F, 1.0F);
               var0.method_25293(VIGNETTE_TEX, 0, 0, var3, var4, 0.0F, 0.0F, 256, 256, 256, 256);
               var0.method_51452();
               RenderSystem.depthMask(true);
               RenderSystem.enableDepthTest();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.defaultBlendFunc();
            }
         }
      }
   }

   private static void renderDarkness(class_332 var0, ScreenEffectPovActionClip var1, float var2, int var3, int var4) {
   }

   public static boolean isFirstPerson() {
      class_310 var0 = class_310.method_1551();
      float var1 = var0.method_60646() != null ? var0.method_60646().method_60637(false) : 0.0F;
      PovPlaybackContext.Frame var2 = PovPlaybackContext.getActive(var1);
      if (var2 != null) {
         return var2.clip() != null ? var2.clip().isFirstPerson() : var0.field_1690.method_31044().method_31034();
      } else {
         UIFilmPanel var3 = PovReplaySettings.getFilmPanel();
         if (var3 != null && var3.getData() != null) {
            int var4 = var3.getController().getPovMode();
            if (var4 == 6 || var4 == 3) {
               return true;
            }

            if (var4 == 4 || var4 == 5 || var4 == 1 || var4 == 2) {
               return false;
            }

            float var5 = var3.getRunner() != null && var3.getRunner().isRunning() ? (float)var3.getRunner().ticks + var1 : (float)var3.getCursor();
            PovCameraClip var6 = PovCameraClips.resolve(var3.getData(), var5);
            if (var6 != null) {
               return var6.isFirstPerson();
            }
         }

         return var0.field_1690.method_31044().method_31034();
      }
   }

   private static class_1799 createItemStack(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         try {
            class_1792 var1 = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60654(var0));
            if (var1 != null && var1 != class_1802.field_8162) {
               return new class_1799(var1);
            }
         } catch (Exception var2) {
         }
      }

      return new class_1799(class_1802.field_8288);
   }

   private static record ActiveEffect(ScreenEffectPovActionClip clip, String effectId, float elapsed) {
   }
}

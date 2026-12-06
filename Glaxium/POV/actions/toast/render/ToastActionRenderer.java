package Glaxium.POV.actions.toast.render;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.PovActionClip;
import Glaxium.POV.actions.clip.ToastPovActionClip;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_757;
import net.minecraft.class_7923;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

public final class ToastActionRenderer {
   private static final class_2960 ADVANCEMENT_TEXTURE = class_2960.method_60654("toast/advancement");
   private static final class_2960 RECIPE_TEXTURE = class_2960.method_60654("toast/recipe");
   private static final class_2960 SYSTEM_TEXTURE = class_2960.method_60654("toast/system");
   private static final class_2960 TUTORIAL_TEXTURE = class_2960.method_60654("toast/tutorial");

   private ToastActionRenderer() {
   }

   public static void renderHUD(Batcher2D var0, RecordedPovActions var1, float var2, int var3, int var4) {
      if (var1 != null) {
         class_332 var5 = var0.getContext();
         if (var5 != null) {
            ArrayList var6 = new ArrayList();

            for (PovActionClip var8 : var1.getClips(ToastPovActionClip.class)) {
               ToastPovActionClip var9;
               if (var8 instanceof ToastPovActionClip && (var9 = (ToastPovActionClip)var8).isActive(var2)) {
                  var6.add(var9);
               }
            }

            if (!var6.isEmpty()) {
               class_327 var19 = class_310.method_1551().field_1772;
               int var20 = PovActionType.TOASTS.seedLayer();

               for (ToastPovActionClip var10 : var6) {
                  float var12 = var2 - (float)var10.tick.get().intValue();
                  int var13 = var10.duration.get();
                  float var11;
                  if (!(var12 < 0.0F) && !(var12 > (float)var13) && !((var11 = calculateSlideProgress(var12, var13)) <= 0.001F)) {
                     short var14 = 160;
                     byte var15 = 32;
                     int var16 = var3 - (int)((float)var14 * var11);
                     int var17 = Math.max(0, Math.min(4, var10.layer.get() - var20));
                     int var18 = 4 + var17 * 34;
                     renderSingleToast(var5, var19, var10, var16, var18);
                  }
               }
            }
         }
      }
   }

   public static float calculateSlideProgress(float var0, int var1) {
      if (var1 <= 0) {
         return 0.0F;
      } else {
         int var3 = Math.max(4, Math.min(15, Math.round((float)var1 * 0.15F)));
         int var2;
         if (var1 < var3 + (var2 = Math.max(4, Math.min(15, Math.round((float)var1 * 0.15F))))) {
            var3 = var1 / 2;
            var2 = var1 - var3;
         }

         if (var0 < (float)var3) {
            float var5 = var0 / (float)Math.max(1, var3);
            return class_3532.method_15363(var5 * var5, 0.0F, 1.0F);
         } else if (var0 > (float)(var1 - var2)) {
            float var4 = ((float)var1 - var0) / (float)Math.max(1, var2);
            return class_3532.method_15363(var4 * var4, 0.0F, 1.0F);
         } else {
            return 1.0F;
         }
      }
   }

   public static void renderSingleToast(class_332 var0, class_327 var1, ToastPovActionClip var2, int var3, int var4) {
      String var5 = var2.getEffectiveFrameType();
      class_2960 var6 = getTextureForFrameType(var5);
      RenderSystem.enableBlend();
      var0.method_52706(var6, var3, var4, 160, 32);
      Link var7 = var2.getCustomTexture();
      if (var7 != null) {
         Texture var8 = BBSModClient.getTextures().getTexture(var7);
         if (var8 != null && var8.isValid() && var8.id > 0) {
            RenderSystem.enableBlend();
            RenderSystem.setShader(class_757::method_34542);
            RenderSystem.setShaderTexture(0, var8.id);
            Matrix4f var9 = var0.method_51448().method_23760().method_23761();
            class_287 var10 = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1585);
            var10.method_22918(var9, (float)(var3 + 8), (float)(var4 + 8 + 16), 0.0F).method_22913(0.0F, 1.0F);
            var10.method_22918(var9, (float)(var3 + 8 + 16), (float)(var4 + 8 + 16), 0.0F).method_22913(1.0F, 1.0F);
            var10.method_22918(var9, (float)(var3 + 8 + 16), (float)(var4 + 8), 0.0F).method_22913(1.0F, 0.0F);
            var10.method_22918(var9, (float)(var3 + 8), (float)(var4 + 8), 0.0F).method_22913(0.0F, 0.0F);
            class_286.method_43433(var10.method_60800());
         }
      } else {
         String var12 = var2.getEffectiveIcon();
         class_1799 var14 = createItemStack(var12);
         if ("recipe".equalsIgnoreCase(var5)) {
            var0.method_51448().method_22903();
            var0.method_51448().method_46416((float)var3, (float)var4, 0.0F);
            var0.method_51448().method_22905(0.6F, 0.6F, 1.0F);
            renderItem(var0, new class_1799(class_1802.field_8465), 3, 3);
            var0.method_51448().method_22909();
         }

         renderItem(var0, var14, var3 + 8, var4 + 8);
      }

      String var13 = var2.getEffectiveTitle();
      String var15 = var2.getEffectiveDescription();
      int var16 = getTitleColor(var5);
      int var11 = "recipe".equalsIgnoreCase(var5) ? -16777216 : -1;
      var0.method_51433(var1, var13, var3 + 30, var4 + 7, var16, false);
      var0.method_51433(var1, var15, var3 + 30, var4 + 18, var11, false);
   }

   private static void renderItem(class_332 var0, class_1799 var1, int var2, int var3) {
      if (var1 != null && !var1.method_7960()) {
         RenderSystem.enableDepthTest();
         RenderSystem.depthFunc(515);
         RenderSystem.depthMask(true);
         var0.method_51427(var1, var2, var3);
         RenderSystem.disableDepthTest();
      }
   }

   private static class_2960 getTextureForFrameType(String var0) {
      if ("recipe".equalsIgnoreCase(var0)) {
         return RECIPE_TEXTURE;
      } else if ("tutorial".equalsIgnoreCase(var0)) {
         return TUTORIAL_TEXTURE;
      } else {
         return "system".equalsIgnoreCase(var0) ? SYSTEM_TEXTURE : ADVANCEMENT_TEXTURE;
      }
   }

   private static int getTitleColor(String var0) {
      if ("challenge".equalsIgnoreCase(var0)) {
         return -43521;
      } else if ("goal".equalsIgnoreCase(var0)) {
         return -11141121;
      } else if ("recipe".equalsIgnoreCase(var0)) {
         return -11534256;
      } else {
         return "system".equalsIgnoreCase(var0) ? -1 : -171;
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

      return new class_1799(class_1802.field_8477);
   }
}

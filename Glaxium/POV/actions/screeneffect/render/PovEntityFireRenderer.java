package Glaxium.POV.actions.screeneffect.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.ScreenEffectPovActionClip;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.FilmControllerContext;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.utils.clips.Clip;
import net.minecraft.class_1058;
import net.minecraft.class_1088;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_4722;
import net.minecraft.class_7833;
import net.minecraft.class_4587.class_4665;

public final class PovEntityFireRenderer {
   private PovEntityFireRenderer() {
   }

   public static float resolveFireIntensity(FilmControllerContext var0) {
      if (var0 != null && var0.replay != null) {
         if (!(var0.replay.keyframes instanceof ReplayKeyframesPovAccess var2)) {
            return 0.0F;
         } else {
            RecordedPovActions var3 = var2.bbsPov$getActions();
            if (var3 == null) {
               return 0.0F;
            } else {
               float var4 = resolveReplayTick(var0);

               for (Clip var6 : var3.get()) {
                  ScreenEffectPovActionClip var7;
                  if (var6 instanceof ScreenEffectPovActionClip && (var7 = (ScreenEffectPovActionClip)var6).isActive(var4) && var7.hasEffect("fire")) {
                     float var8 = var7.getLocalTick(var4);
                     boolean var9 = var7.fireVisible.isEmpty() ? true : var7.fireVisible.interpolate(var8);
                     return var9 ? 1.0F : 0.0F;
                  }
               }

               return 0.0F;
            }
         }
      } else {
         return 0.0F;
      }
   }

   private static float resolveReplayTick(FilmControllerContext var0) {
      PovPlaybackContext.Frame var1 = PovPlaybackContext.getActive(var0.transition);
      if (var1 != null && var1.replay() == var0.replay) {
         return var1.replayTick();
      } else {
         UIFilmPanel var2 = PovReplaySettings.getFilmPanel();
         if (var2 != null && var2.getData() instanceof Film) {
            int var3 = var2.getCursor();
            boolean var4 = var2.getRunner() != null && var2.getRunner().isRunning();
            float var5 = var4 ? Math.max(0.0F, Math.min(1.0F, var0.transition)) : 0.0F;
            return (float)var0.replay.getTick(var3) + var5;
         } else {
            return (float)var0.replay.getTick(0) + var0.transition;
         }
      }
   }

   public static void render(class_4587 var0, class_4597 var1, class_4184 var2, float var3, float var4, float var5) {
      if (!(var5 <= 0.001F) && var1 != null && var2 != null) {
         class_1058 var6 = class_1088.field_5397.method_24148();
         class_1058 var7 = class_1088.field_5370.method_24148();
         if (var6 != null && var7 != null) {
            var0.method_22903();
            float var8 = var3 * 1.4F;
            var0.method_22905(var8, var8, var8);
            float var9 = 0.5F;
            float var10 = var4 / var8;
            float var11 = 0.0F;
            var0.method_22907(class_7833.field_40716.rotationDegrees(-var2.method_19330()));
            var0.method_46416(0.0F, 0.0F, -0.3F + (float)((int)var10) * 0.02F);
            float var12 = 0.0F;
            int var13 = 0;
            class_4588 var14 = var1.getBuffer(class_4722.method_24074());

            for (class_4665 var15 = var0.method_23760(); var10 > 0.0F; var13++) {
               class_1058 var16 = var13 % 2 == 0 ? var6 : var7;
               float var17 = var16.method_4594();
               float var18 = var16.method_4593();
               float var19 = var16.method_4577();
               float var20 = var16.method_4575();
               if (var13 / 2 % 2 == 0) {
                  float var21 = var19;
                  var19 = var17;
                  var17 = var21;
               }

               drawFireVertex(var15, var14, var9 - 0.0F, 0.0F - var11, var12, var19, var20, var5);
               drawFireVertex(var15, var14, -var9 - 0.0F, 0.0F - var11, var12, var17, var20, var5);
               drawFireVertex(var15, var14, -var9 - 0.0F, 1.4F - var11, var12, var17, var18, var5);
               drawFireVertex(var15, var14, var9 - 0.0F, 1.4F - var11, var12, var19, var18, var5);
               var10 -= 0.45F;
               var11 -= 0.45F;
               var9 *= 0.9F;
               var12 += 0.03F;
            }

            var0.method_22909();
         }
      }
   }

   private static void drawFireVertex(class_4665 var0, class_4588 var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      var1.method_56824(var0, var2, var3, var4)
         .method_22915(1.0F, 1.0F, 1.0F, var7)
         .method_22913(var5, var6)
         .method_22922(class_4608.field_21444)
         .method_60803(15728880)
         .method_60831(var0, 0.0F, 1.0F, 0.0F);
   }
}

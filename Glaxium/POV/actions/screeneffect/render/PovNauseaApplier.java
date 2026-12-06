package Glaxium.POV.actions.screeneffect.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.ScreenEffectPovActionClip;
import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.utils.clips.Clip;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Vector3f;

public final class PovNauseaApplier {
   private PovNauseaApplier() {
   }

   public static void apply(class_4587 var0, float var1, int var2) {
      PovNauseaApplier.Sample var3 = resolve(var1, var2);
      if (var3 != null && !(var3.intensity <= 0.001F)) {
         float var4 = var3.intensity;
         float var5 = 5.0F / (var4 * var4 + 5.0F) - var4 * 0.04F;
         var5 *= var5;
         float var6 = var3.time * (float)var3.speed;
         class_7833 var7 = class_7833.method_46356(new Vector3f(0.0F, class_3532.field_15724 / 2.0F, class_3532.field_15724 / 2.0F));
         var0.method_22907(var7.rotationDegrees(var6));
         var0.method_22905(1.0F / var5, 1.0F, 1.0F);
         var0.method_22907(var7.rotationDegrees(-var6));
      }
   }

   private static PovNauseaApplier.Sample resolve(float var0, int var1) {
      PovPlaybackContext.Frame var3 = PovPlaybackContext.getActive(var0);
      if (var3 != null) {
         return sampleFromReplay(var3.replay(), var3.replayTick(), var3.replayTick());
      } else {
         UIFilmPanel var4 = PovReplaySettings.getFilmPanel();
         if (var4 != null && var4.getData() != null) {
            int var5 = var4.getController().getPovMode();
            if (var5 != 1 && var5 != 2) {
               Film var6 = var4.getData();
               int var7 = var4.getCursor();
               boolean var8 = var4.getRunner() != null && var4.getRunner().isRunning();
               float var9 = var8 ? Math.max(0.0F, Math.min(1.0F, var0)) : 0.0F;
               float var10 = (float)var7 + var9;
               boolean var2 = var5 == 6;
               if (var2) {
                  Replay var15 = var4.replayEditor != null ? var4.replayEditor.getReplay() : null;
                  if (var15 == null) {
                     var15 = var6.getFirstPersonReplay();
                  }

                  float var18 = var15 != null ? (float)var15.getTick(var7) + var9 : var10;
                  return sampleFromReplay(var15, var18, var10);
               } else {
                  PovCameraClip var12 = PovCameraClips.resolve(var6, var10);
                  if (var12 != null) {
                     if (!var12.actions.get()) {
                        return null;
                     } else {
                        Replay var16 = PovCameraClips.resolveReplay(var6, var12);
                        float var17 = var16 != null ? (float)var16.getTick(var7) + var9 : var10;
                        return sampleFromReplay(var16, var17, var10);
                     }
                  } else if (var5 != 0 && var5 != 3) {
                     return null;
                  } else {
                     Replay var13 = var6.getFirstPersonReplay();
                     float var14 = var13 != null ? (float)var13.getTick(var7) + var9 : var10;
                     return sampleFromReplay(var13, var14, var10);
                  }
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   private static PovNauseaApplier.Sample sampleFromReplay(Replay var0, float var1, float var2) {
      if (var0 != null) {
         ReplayKeyframes var3 = var0.keyframes;
         if (var0.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var4 = (ReplayKeyframesPovAccess)var3;
            RecordedPovActions var5 = var4.bbsPov$getActions();
            if (var5 == null) {
               return null;
            }

            for (Clip var7 : var5.get()) {
               ScreenEffectPovActionClip var8;
               if (var7 instanceof ScreenEffectPovActionClip && (var8 = (ScreenEffectPovActionClip)var7).isActive(var1)) {
                  float var9 = var8.getLocalTick(var1);
                  boolean var10 = var8.hasEffect("nausea");
                  boolean var11 = var8.hasEffect("portal");
                  if (var10 || var11) {
                     float var12 = 0.0F;
                     if (var10) {
                        float var13 = var8.nauseaDistortion.isEmpty() ? 1.0F : var8.nauseaDistortion.interpolate(var9);
                        float var14 = var8.nauseaOpacity.isEmpty() ? 1.0F : var8.nauseaOpacity.interpolate(var9);
                        var12 = Math.max(var12, var13 * var14);
                     }

                     if (var11) {
                        float var15 = var8.portalOpacity.isEmpty() ? 1.0F : var8.portalOpacity.interpolate(var9);
                        var12 = Math.max(var12, var15);
                     }

                     if (var12 > 0.001F) {
                        int var16 = var11 ? 20 : 7;
                        return new PovNauseaApplier.Sample(var12, var2, var16);
                     }
                  }
               }
            }

            return null;
         }
      }

      return null;
   }

   private static record Sample(float intensity, float time, int speed) {
   }
}

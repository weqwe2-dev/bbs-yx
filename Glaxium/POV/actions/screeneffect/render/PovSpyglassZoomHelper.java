package Glaxium.POV.actions.screeneffect.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.ScreenEffectPovActionClip;
import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import Glaxium.POV.utils.PovEffectSuppression;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.utils.clips.Clip;
import net.minecraft.class_3532;

public final class PovSpyglassZoomHelper {
   private PovSpyglassZoomHelper() {
   }

   public static float resolveZoomMultiplier(float var0) {
      if (PovPlaybackContext.getActive(var0) == null && !PovEffectSuppression.isBbsActive()) {
         return 1.0F;
      } else {
         PovPlaybackContext.Frame var2 = PovPlaybackContext.getActive(var0);
         if (var2 != null) {
            return sampleFromReplay(var2.replay(), var2.replayTick());
         } else {
            UIFilmPanel var3 = PovReplaySettings.getFilmPanel();
            if (var3 != null && var3.hasParent() && var3.isVisible() && var3.getData() != null) {
               int var4 = var3.getController().getPovMode();
               if (var4 != 1 && var4 != 2) {
                  Film var5 = var3.getData();
                  int var6 = var3.getCursor();
                  boolean var7 = var3.getRunner() != null && var3.getRunner().isRunning();
                  float var8 = var7 ? Math.max(0.0F, Math.min(1.0F, var0)) : 0.0F;
                  float var9 = (float)var6 + var8;
                  boolean var1 = var4 == 6;
                  if (var1) {
                     Replay var14 = var3.replayEditor != null ? var3.replayEditor.getReplay() : null;
                     if (var14 == null) {
                        var14 = var5.getFirstPersonReplay();
                     }

                     float var17 = var14 != null ? (float)var14.getTick(var6) + var8 : var9;
                     return sampleFromReplay(var14, var17);
                  } else {
                     PovCameraClip var11 = PovCameraClips.resolve(var5, var9);
                     if (var11 != null) {
                        if (var11.isFirstPerson() && var11.actions.get() && var11.screenEffects.get()) {
                           Replay var15 = PovCameraClips.resolveReplay(var5, var11);
                           float var16 = var15 != null ? (float)var15.getTick(var6) + var8 : var9;
                           return sampleFromReplay(var15, var16);
                        } else {
                           return 1.0F;
                        }
                     } else if (var4 != 0 && var4 != 3) {
                        return 1.0F;
                     } else {
                        Replay var12 = var5.getFirstPersonReplay();
                        float var13 = var12 != null ? (float)var12.getTick(var6) + var8 : var9;
                        return sampleFromReplay(var12, var13);
                     }
                  }
               } else {
                  return 1.0F;
               }
            } else {
               return 1.0F;
            }
         }
      }
   }

   public static float sampleFromReplay(Replay var0, float var1) {
      if (var0 != null) {
         ReplayKeyframes var2 = var0.keyframes;
         if (var0.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var3 = (ReplayKeyframesPovAccess)var2;
            RecordedPovActions var4 = var3.bbsPov$getActions();
            if (var4 == null) {
               return 1.0F;
            }

            float var5 = 1.0F;

            for (Clip var7 : var4.get()) {
               ScreenEffectPovActionClip var9;
               if (var7 instanceof ScreenEffectPovActionClip && (var9 = (ScreenEffectPovActionClip)var7).isActive(var1)) {
                  float var10 = var9.getLocalTick(var1);
                  boolean var11 = false;
                  float var8;
                  if (var9.hasEffect("spyglass")
                     && !var9.spyglassZoom.isEmpty()
                     && (var8 = var9.spyglassZoom.interpolate(var10)) > 1.0E-4F
                     && Math.abs(var8 - 1.0F) > 0.001F) {
                     var5 *= convertZoomToMultiplier(var8);
                     var11 = true;
                  }

                  if (!var11 && var9.hasEffect("frost") && !var9.frostZoom.isEmpty() && (var8 = var9.frostZoom.interpolate(var10)) > 0.001F) {
                     var5 *= class_3532.method_15363(var8, 0.1F, 2.0F);
                  }
               }
            }

            return var5;
         }
      }

      return 1.0F;
   }

   public static float convertZoomToMultiplier(float var0) {
      if (var0 <= 1.0E-4F) {
         return 1.0F;
      } else {
         return var0 <= 1.0F ? class_3532.method_15363(var0, 0.005F, 1.0F) : class_3532.method_15363(1.0F / var0, 0.005F, 1.0F);
      }
   }
}

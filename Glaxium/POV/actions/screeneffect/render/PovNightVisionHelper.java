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

public final class PovNightVisionHelper {
   private PovNightVisionHelper() {
   }

   public static float resolveNightVisionStrength(float var0) {
      PovPlaybackContext.Frame var2 = PovPlaybackContext.getActive(var0);
      if (var2 != null) {
         return sampleFromReplay(var2.replay(), var2.replayTick());
      } else {
         UIFilmPanel var3 = PovReplaySettings.getFilmPanel();
         if (var3 != null && var3.getData() != null) {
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
                     if (!var11.actions.get()) {
                        return -1.0F;
                     } else {
                        Replay var15 = PovCameraClips.resolveReplay(var5, var11);
                        float var16 = var15 != null ? (float)var15.getTick(var6) + var8 : var9;
                        return sampleFromReplay(var15, var16);
                     }
                  } else if (var4 != 0 && var4 != 3) {
                     return -1.0F;
                  } else {
                     Replay var12 = var5.getFirstPersonReplay();
                     float var13 = var12 != null ? (float)var12.getTick(var6) + var8 : var9;
                     return sampleFromReplay(var12, var13);
                  }
               }
            } else {
               return -1.0F;
            }
         } else {
            return -1.0F;
         }
      }
   }

   private static float sampleFromReplay(Replay var0, float var1) {
      if (var0 != null) {
         ReplayKeyframes var2 = var0.keyframes;
         if (var0.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var3 = (ReplayKeyframesPovAccess)var2;
            RecordedPovActions var4 = var3.bbsPov$getActions();
            if (var4 == null) {
               return -1.0F;
            }

            for (Clip var6 : var4.get()) {
               ScreenEffectPovActionClip var8;
               if (var6 instanceof ScreenEffectPovActionClip && (var8 = (ScreenEffectPovActionClip)var6).isActive(var1) && var8.hasEffect("night_vision")) {
                  float var9 = var8.getLocalTick(var1);
                  boolean var7 = var8.nightVisionVisible.isEmpty() ? true : var8.nightVisionVisible.interpolate(var9);
                  if (!var7) {
                     return 0.0F;
                  }

                  float var11 = var8.nightVisionOpacity.isEmpty() ? 1.0F : var8.nightVisionOpacity.interpolate(var9);
                  return class_3532.method_15363(var11, 0.0F, 1.0F);
               }
            }

            return -1.0F;
         }
      }

      return -1.0F;
   }
}

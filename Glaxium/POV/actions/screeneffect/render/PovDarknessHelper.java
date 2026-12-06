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

public final class PovDarknessHelper {
   public static final float DEFAULT_RADIUS = 15.0F;

   private PovDarknessHelper() {
   }

   public static float resolveDarknessFactor(float var0) {
      PovDarknessHelper.Sample var1 = resolve(var0);
      return var1 != null ? var1.fogFactor : -1.0F;
   }

   public static float resolveDarknessLightFactor(float var0) {
      PovDarknessHelper.Sample var1 = resolve(var0);
      return var1 != null ? var1.lightFactor : -1.0F;
   }

   public static float resolveDarknessRadius(float var0) {
      PovDarknessHelper.Sample var1 = resolve(var0);
      return var1 != null ? var1.radius : 15.0F;
   }

   private static PovDarknessHelper.Sample resolve(float var0) {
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
                        return null;
                     } else {
                        Replay var15 = PovCameraClips.resolveReplay(var5, var11);
                        float var16 = var15 != null ? (float)var15.getTick(var6) + var8 : var9;
                        return sampleFromReplay(var15, var16);
                     }
                  } else if (var4 != 0 && var4 != 3) {
                     return null;
                  } else {
                     Replay var12 = var5.getFirstPersonReplay();
                     float var13 = var12 != null ? (float)var12.getTick(var6) + var8 : var9;
                     return sampleFromReplay(var12, var13);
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

   private static PovDarknessHelper.Sample sampleFromReplay(Replay var0, float var1) {
      if (var0 != null) {
         ReplayKeyframes var2 = var0.keyframes;
         if (var0.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var3 = (ReplayKeyframesPovAccess)var2;
            RecordedPovActions var4 = var3.bbsPov$getActions();
            if (var4 == null) {
               return null;
            }

            for (Clip var6 : var4.get()) {
               ScreenEffectPovActionClip var7;
               if (var6 instanceof ScreenEffectPovActionClip && (var7 = (ScreenEffectPovActionClip)var6).isActive(var1) && var7.hasEffect("darkness")) {
                  float var8 = var7.getLocalTick(var1);
                  float var9 = var7.darknessOpacity.isEmpty() ? 1.0F : var7.darknessOpacity.interpolate(var8);
                  float var10 = var7.darknessRadius.isEmpty() ? 15.0F : var7.darknessRadius.interpolate(var8);
                  float var11 = class_3532.method_15363(var9, 0.0F, 1.0F);
                  float var12 = 0.2F + 0.2F * (float)Math.sin((double)var8 * 0.05235987755982988);
                  float var13 = class_3532.method_15363(var11 * var12, 0.0F, 0.4F);
                  return new PovDarknessHelper.Sample(var11, var13, Math.max(1.0F, var10));
               }
            }

            return null;
         }
      }

      return null;
   }

   private static record Sample(float fogFactor, float lightFactor, float radius) {
   }
}

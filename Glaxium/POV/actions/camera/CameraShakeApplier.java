package Glaxium.POV.actions.camera;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.CameraShakePovActionClip;
import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7172;
import net.minecraft.class_7833;

public final class CameraShakeApplier {
   private static CameraShakeApplier.Sample cachedSample;
   private static float cachedTickDelta = Float.NaN;

   private CameraShakeApplier() {
   }

   public static boolean shouldApply(float var0) {
      return resolve(var0) != null;
   }

   public static boolean shouldCancelVanilla(float var0) {
      cachedSample = resolve(var0);
      cachedTickDelta = var0;
      return PovPlaybackContext.getActive(var0) != null || cachedSample != null;
   }

   public static void apply(class_4587 var0, float var1) {
      CameraShakeApplier.Sample var2 = var1 == cachedTickDelta ? cachedSample : resolve(var1);
      cachedSample = null;
      cachedTickDelta = Float.NaN;
      if (var2 != null) {
         applySample(var0, var2, frozenDelta(var1));
      }
   }

   private static float frozenDelta(float var0) {
      PovPlaybackContext.Frame var1 = PovPlaybackContext.getActive(var0);
      if (var1 != null) {
         return var1.controller().paused ? 0.0F : var0;
      } else {
         UIFilmPanel var2 = PovReplaySettings.getFilmPanel();
         return var2 == null || var2.getRunner() != null && var2.getRunner().isRunning() ? var0 : 0.0F;
      }
   }

   private static CameraShakeApplier.Sample resolve(float var0) {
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
                  Replay var13 = var3.replayEditor != null ? var3.replayEditor.getReplay() : null;
                  if (var13 == null) {
                     var13 = var5.getFirstPersonReplay();
                  }

                  return !PovReplaySettings.isCameraShakeEnabled(var13) ? null : sampleFromReplay(var13, replayTick(var13, var6, var8));
               } else {
                  PovCameraClip var11 = PovCameraClips.resolve(var5, var9);
                  if (var11 != null) {
                     if (!var11.cameraShake.get()) {
                        return null;
                     } else {
                        Replay var14 = PovCameraClips.resolveReplay(var5, var11);
                        return sampleFromReplay(var14, replayTick(var14, var6, var8));
                     }
                  } else if (var4 != 0 && var4 != 3) {
                     return null;
                  } else {
                     Replay var12 = var5.getFirstPersonReplay();
                     return sampleFromReplay(var12, replayTick(var12, var6, var8));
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

   private static float replayTick(Replay var0, int var1, float var2) {
      return var0 == null ? (float)var1 + var2 : (float)var0.getTick(var1) + var2;
   }

   private static CameraShakeApplier.Sample sampleFromReplay(Replay var0, float var1) {
      if (var0 != null && PovReplaySettings.isCameraShakeEnabled(var0)) {
         ReplayKeyframes var2 = var0.keyframes;
         if (var0.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var3 = (ReplayKeyframesPovAccess)var2;
            RecordedPovActions var4 = var3.bbsPov$getActions();
            if (var4 == null) {
               return null;
            }

            CameraShakePovActionClip var5 = var4.getActiveCameraShake(var1);
            if (var5 == null) {
               return null;
            }

            float var6 = var5.getLocalTick(var1);
            boolean var7 = Boolean.TRUE.equals(var5.active.interpolate(var6, false));
            if (!var7) {
               return null;
            }

            int var8 = var5.hurtTime.interpolate(var6, 0);
            int var9 = Math.max(1, var5.maxHurtTime.interpolate(var6, 10));
            float var10 = var5.damageTiltYaw.interpolate(var6, 0.0F);
            int var11 = var5.deathTime.interpolate(var6, 0);
            return new CameraShakeApplier.Sample(var8, var9, var10, var11);
         }
      }

      return null;
   }

   private static void applySample(class_4587 var0, CameraShakeApplier.Sample var1, float var2) {
      if (var1.deathTime > 0) {
         float var4 = Math.min((float)var1.deathTime + var2, 20.0F);
         var0.method_22907(class_7833.field_40718.rotationDegrees(40.0F - 8000.0F / (var4 + 200.0F)));
      }

      float var3;
      if (!((var3 = (float)var1.hurtTime - var2) < 0.0F)) {
         float var8 = var3 / (float)var1.maxHurtTime;
         var8 = class_3532.method_15374(var8 * var8 * var8 * var8 * (float) Math.PI);
         float var5 = 1.0F;
         class_7172 var6 = class_310.method_1551().field_1690.method_48974();
         if (var6 != null) {
            var5 = ((Double)var6.method_41753()).floatValue();
         }

         float var7 = -var8 * 14.0F * var5;
         var0.method_22907(class_7833.field_40716.rotationDegrees(-var1.damageTiltYaw));
         var0.method_22907(class_7833.field_40718.rotationDegrees(var7));
         var0.method_22907(class_7833.field_40716.rotationDegrees(var1.damageTiltYaw));
      }
   }

   private static record Sample(int hurtTime, int maxHurtTime, float damageTiltYaw, int deathTime) {
   }
}

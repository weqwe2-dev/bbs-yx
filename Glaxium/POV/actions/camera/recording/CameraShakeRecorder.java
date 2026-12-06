package Glaxium.POV.actions.camera.recording;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.clip.CameraShakePovActionClip;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import java.util.List;
import java.util.Objects;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_746;

public final class CameraShakeRecorder {
   private CameraShakePovActionClip recordingClip;
   private int previousHurtTime;
   private int previousDeathTime;

   public void reset() {
      this.recordingClip = null;
      this.previousHurtTime = 0;
      this.previousDeathTime = 0;
   }

   public void finish(ReplayKeyframesPovAccess var1, int var2) {
      this.finalizeClip(var2);
   }

   public void record(ReplayKeyframesPovAccess var1, Recorder var2, class_746 var3) {
      if (PovSettings.isBakeCameraShake() && var3 != null) {
         if (!var2.hasNotStarted() && var2.tick >= 0) {
            int var5 = var3.field_6235;
            int var6 = Math.max(1, var3.field_6254);
            float var7 = var3.method_48157();
            int var8 = var3.field_6213;
            boolean var4 = var5 > 0 || var8 > 0;
            if (this.recordingClip == null) {
               boolean var11 = var5 > 0 && this.previousHurtTime <= 0;
               boolean var10 = var8 > 0 && this.previousDeathTime <= 0;
               if (var11 || var10) {
                  this.openClip(var1, var2.tick, var5, var6, var7, var8);
               }
            } else {
               int var13 = Math.max(0, var2.tick - this.recordingClip.tick.get());
               this.recordingClip.duration.set(Integer.valueOf(Math.max(1, var13 + 1)));
               this.recordValue(this.recordingClip.active, var4, (float)var13);
               this.recordValue(this.recordingClip.hurtTime, var5, (float)var13);
               this.recordValue(this.recordingClip.maxHurtTime, var6, (float)var13);
               this.recordValue(this.recordingClip.damageTiltYaw, var7, (float)var13);
               this.recordValue(this.recordingClip.deathTime, var8, (float)var13);
               if (!var4) {
                  this.finalizeClip(var2.tick);
               }
            }

            this.previousHurtTime = var5;
            this.previousDeathTime = var8;
         }
      }
   }

   private void openClip(ReplayKeyframesPovAccess var1, int var2, int var3, int var4, float var5, int var6) {
      this.recordingClip = (CameraShakePovActionClip)var1.bbsPov$getActions().add(PovActionType.CAMERA_SHAKE, var2, 1);
      this.recordValue(this.recordingClip.active, true, 0.0F);
      this.recordValue(this.recordingClip.hurtTime, var3, 0.0F);
      this.recordValue(this.recordingClip.maxHurtTime, var4, 0.0F);
      this.recordValue(this.recordingClip.damageTiltYaw, var5, 0.0F);
      this.recordValue(this.recordingClip.deathTime, var6, 0.0F);
   }

   private void finalizeClip(int var1) {
      if (this.recordingClip != null) {
         int var2 = Math.max(0, var1 - this.recordingClip.tick.get());
         this.recordingClip.duration.set(Integer.valueOf(Math.max(1, var2 + 1)));
         this.recordValue(this.recordingClip.active, false, (float)var2);
         this.recordingClip.ensureBakingBounds();
         this.recordingClip = null;
      }
   }

   private <T> void recordValue(KeyframeChannel<T> var1, T var2, float var3) {
      if (var1 != null) {
         if (var1.isEmpty()) {
            var1.insert(0.0F, var2);
         } else {
            List var4 = var1.getKeyframes();
            Keyframe var5 = (Keyframe)var4.get(var4.size() - 1);
            Object var6 = var5.getValue();
            if (!Objects.equals(var6, var2)) {
               if (var3 - var5.getTick() > 1.0F) {
                  var1.insert(var3 - 1.0F, var6);
               }

               var1.insert(var3, var2);
            }
         }
      }
   }
}

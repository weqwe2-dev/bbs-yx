package Glaxium.POV.actions.clip;

import Glaxium.POV.actions.PovActionType;
import java.util.List;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

public final class CameraShakePovActionClip extends PovActionClip {
   public final KeyframeChannel<Boolean> active = this.channel("active", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Integer> hurtTime = this.channel("hurt_time", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> maxHurtTime = this.channel("max_hurt_time", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Float> damageTiltYaw = this.channel("damage_tilt_yaw", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Integer> deathTime = this.channel("death_time", KeyframeFactories.INTEGER);

   @Override
   public PovActionType getActionType() {
      return PovActionType.CAMERA_SHAKE;
   }

   @Override
   public void normalize() {
      super.normalize();
      clamp(this.hurtTime, 0, 200);
      clamp(this.maxHurtTime, 0, 200);
      clamp(this.deathTime, 0, 200);
   }

   public void ensureBakingBounds() {
      float var1 = (float)this.duration.get().intValue();
      padChannel(this.active, var1);
      padChannel(this.hurtTime, var1);
      padChannel(this.maxHurtTime, var1);
      padChannel(this.damageTiltYaw, var1);
      padChannel(this.deathTime, var1);
   }

   private static <T> void padChannel(KeyframeChannel<T> var0, float var1) {
      if (var0 != null && !var0.isEmpty() && !(var1 <= 0.0F)) {
         List var2 = var0.getKeyframes();
         Keyframe var3 = (Keyframe)var2.get(0);
         Keyframe var4 = (Keyframe)var2.get(var2.size() - 1);
         if (var3.getTick() > 0.0F) {
            var0.insert(0.0F, var3.getValue());
         }

         if (var4.getTick() < var1) {
            var0.insert(var1, var4.getValue());
         }

         constant(var0);
      }
   }

   @Override
   protected Clip create() {
      return new CameraShakePovActionClip();
   }
}

package mchorse.bbs_mod.camera.clips.overwrite;

import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import org.joml.Vector3f;

public class KeyframeClip extends CameraClip {
   public final KeyframeChannel<Double> x = new KeyframeChannel<>("x", KeyframeFactories.DOUBLE);
   public final KeyframeChannel<Double> y = new KeyframeChannel<>("y", KeyframeFactories.DOUBLE);
   public final KeyframeChannel<Double> z = new KeyframeChannel<>("z", KeyframeFactories.DOUBLE);
   public final KeyframeChannel<Double> yaw = new KeyframeChannel<>("yaw", KeyframeFactories.DOUBLE);
   public final KeyframeChannel<Double> pitch = new KeyframeChannel<>("pitch", KeyframeFactories.DOUBLE);
   public final KeyframeChannel<Double> roll = new KeyframeChannel<>("roll", KeyframeFactories.DOUBLE);
   public final KeyframeChannel<Double> fov = new KeyframeChannel<>("fov", KeyframeFactories.DOUBLE);
   public final KeyframeChannel<Double> distance = new KeyframeChannel<>("distance", KeyframeFactories.DOUBLE);
   public final ValueBoolean additive = new ValueBoolean("additive", false);
   public KeyframeChannel<Double>[] channels;
   private final Position underneath = new Position();
   private boolean evaluated;

   public Position getUnderneath() {
      return this.evaluated ? this.underneath : null;
   }

   public KeyframeClip() {
      this.channels = new KeyframeChannel[]{this.x, this.y, this.z, this.yaw, this.pitch, this.roll, this.fov, this.distance};

      for (KeyframeChannel<Double> channel : this.channels) {
         this.add(channel);
      }

      this.add(this.additive);
   }

   @Override
   public void fromCamera(Camera camera) {
      Position pos = new Position(camera);
      this.x.insert(0.0F, pos.point.x);
      this.y.insert(0.0F, pos.point.y);
      this.z.insert(0.0F, pos.point.z);
      this.yaw.insert(0.0F, (double)pos.angle.yaw);
      this.pitch.insert(0.0F, (double)pos.angle.pitch);
      this.roll.insert(0.0F, (double)pos.angle.roll);
      this.fov.insert(0.0F, (double)pos.angle.fov);
   }

   @Override
   public void applyClip(ClipContext context, Position position) {
      this.underneath.set(position);
      this.evaluated = true;
      float t = (float)context.relativeTick + context.transition;
      if (this.additive.get()) {
         if (!this.x.isEmpty()) {
            position.point.x = position.point.x + (this.x.interpolate(0.0F) - this.x.interpolate(t));
         }

         if (!this.y.isEmpty()) {
            position.point.y = position.point.y + (this.y.interpolate(0.0F) - this.y.interpolate(t));
         }

         if (!this.z.isEmpty()) {
            position.point.z = position.point.z + (this.z.interpolate(0.0F) - this.z.interpolate(t));
         }

         if (!this.yaw.isEmpty()) {
            position.angle.yaw = position.angle.yaw + (this.yaw.interpolate(0.0F).floatValue() - this.yaw.interpolate(t).floatValue());
         }

         if (!this.pitch.isEmpty()) {
            position.angle.pitch = position.angle.pitch + (this.pitch.interpolate(0.0F).floatValue() - this.pitch.interpolate(t).floatValue());
         }

         if (!this.roll.isEmpty()) {
            position.angle.roll = position.angle.roll + (this.roll.interpolate(0.0F).floatValue() - this.roll.interpolate(t).floatValue());
         }

         if (!this.fov.isEmpty()) {
            position.angle.fov = position.angle.fov + (this.fov.interpolate(0.0F).floatValue() - this.fov.interpolate(t).floatValue());
         }
      } else {
         if (!this.x.isEmpty()) {
            position.point.x = this.x.interpolate(t);
         }

         if (!this.y.isEmpty()) {
            position.point.y = this.y.interpolate(t);
         }

         if (!this.z.isEmpty()) {
            position.point.z = this.z.interpolate(t);
         }

         if (!this.yaw.isEmpty()) {
            position.angle.yaw = this.yaw.interpolate(t).floatValue();
         }

         if (!this.pitch.isEmpty()) {
            position.angle.pitch = this.pitch.interpolate(t).floatValue();
         }

         if (!this.roll.isEmpty()) {
            position.angle.roll = this.roll.interpolate(t).floatValue();
         }

         if (!this.fov.isEmpty()) {
            position.angle.fov = this.fov.interpolate(t).floatValue();
         }

         if (!this.distance.isEmpty()) {
            double distance = this.distance.interpolate(t);
            if (distance != 0.0) {
               Vector3f rotation = Matrices.rotation(MathUtils.toRad(position.angle.pitch), MathUtils.toRad(-position.angle.yaw - 180.0F));
               position.point.x = position.point.x + (double)rotation.x * distance;
               position.point.y = position.point.y + (double)rotation.y * distance;
               position.point.z = position.point.z + (double)rotation.z * distance;
            }
         }
      }
   }

   @Override
   public Clip create() {
      return new KeyframeClip();
   }

   @Override
   protected void breakDownClip(Clip original, int offset) {
      super.breakDownClip(original, offset);

      for (KeyframeChannel<Double> channel : this.channels) {
         channel.moveX((float)(-offset));
         KeyframeSegment<Double> segment = channel.find(0.0F);
         if (segment != null) {
            while (segment.a != channel.get(0)) {
               channel.remove(0);
            }
         }
      }

      KeyframeClip keyframeClip = (KeyframeClip)original;

      for (KeyframeChannel<Double> channelx : keyframeClip.channels) {
         KeyframeSegment<Double> segment = channelx.find((float)offset);
         if (segment != null) {
            while (segment.b != channelx.get(channelx.getKeyframes().size() - 1)) {
               channelx.remove(channelx.getKeyframes().size() - 1);
            }
         }
      }
   }
}

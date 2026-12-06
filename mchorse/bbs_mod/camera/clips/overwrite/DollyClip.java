package mchorse.bbs_mod.camera.clips.overwrite;

import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.clips.CameraClipContext;
import mchorse.bbs_mod.camera.data.Point;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolation;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.joml.Matrices;
import org.joml.Vector3f;

public class DollyClip extends IdleClip {
   public final ValueFloat distance = new ValueFloat("distance", 0.1F);
   public final Interpolation interp = new Interpolation("interp", Interpolations.MAP);
   public final ValueFloat yaw = new ValueFloat("yaw", 0.0F);
   public final ValueFloat pitch = new ValueFloat("pitch", 0.0F);

   public DollyClip() {
      this.add(this.distance);
      this.add(this.interp);
      this.add(this.yaw);
      this.add(this.pitch);
   }

   @Override
   public void fromCamera(Camera camera) {
      super.fromCamera(camera);
      this.yaw.set(Float.valueOf(this.position.get().angle.yaw));
      this.pitch.set(Float.valueOf(this.position.get().angle.pitch));
   }

   @Override
   public void applyClip(ClipContext context, Position position) {
      super.applyClip(context, position);
      Point point = this.position.get().point;
      double x = point.x;
      double y = point.y;
      double z = point.z;
      float yaw = this.yaw.get();
      float pitch = this.pitch.get();
      Vector3f look = Matrices.rotation(MathUtils.toRad(pitch), MathUtils.toRad(180.0F - yaw)).normalize().mul(this.distance.get());
      float transition = ((float)context.relativeTick + context.transition) / (float)this.duration.get().intValue();
      x = this.interp.interpolate(IInterp.context.set(x, x + (double)look.x, (double)transition));
      y = this.interp.interpolate(IInterp.context.set(y, y + (double)look.y, (double)transition));
      z = this.interp.interpolate(IInterp.context.set(z, z + (double)look.z, (double)transition));
      position.point.set(x, y, z);
   }

   @Override
   public Clip create() {
      return new DollyClip();
   }

   @Override
   protected void breakDownClip(Clip original, int offset) {
      super.breakDownClip(original, offset);
      DollyClip dolly = (DollyClip)original;
      Position position = new Position();
      dolly.apply(new CameraClipContext().setup(offset, 0.0F), position);
      Point point = dolly.position.get().point;
      double dx = point.x - position.point.x;
      double dy = point.y - position.point.y;
      double dz = point.z - position.point.z;
      float distance = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
      this.position.set(position);
      this.distance.set(Float.valueOf(dolly.distance.get() - distance));
      dolly.distance.set(Float.valueOf(distance));
   }
}

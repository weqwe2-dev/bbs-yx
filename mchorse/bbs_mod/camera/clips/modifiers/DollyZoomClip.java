package mchorse.bbs_mod.camera.clips.modifiers;

import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.utils.clips.ClipContext;

public class DollyZoomClip extends CameraClip {
   public Position position = new Position(0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   public final ValueFloat focus = new ValueFloat("focus", 0.0F);

   public DollyZoomClip() {
      this.add(this.focus);
   }

   @Override
   protected void applyClip(ClipContext context, Position position) {
      if (!context.applyUnderneath(this.tick.get(), 0.0F, this.position)) {
         this.position.copy(position);
      }

      float focus = -this.focus.get();
      double dist = (double)focus
         - (double)focus
            * Math.tan(Math.toRadians((double)Math.max(this.position.angle.fov, 0.01F) / 2.0))
            / Math.tan(Math.toRadians((double)Math.max(position.angle.fov, 0.01F) / 2.0));
      position.point.x = position.point.x
         + dist * Math.cos(Math.toRadians((double)position.angle.pitch)) * Math.sin(Math.toRadians((double)(-position.angle.yaw)));
      position.point.y = position.point.y + dist * Math.sin(Math.toRadians((double)position.angle.pitch));
      position.point.z = position.point.z
         + dist * Math.cos(Math.toRadians((double)position.angle.pitch)) * Math.cos(Math.toRadians((double)(-position.angle.yaw)));
   }

   public CameraClip create() {
      return new DollyZoomClip();
   }
}

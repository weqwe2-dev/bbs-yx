package mchorse.bbs_mod.camera.clips.overwrite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.clips.CameraClipContext;
import mchorse.bbs_mod.camera.data.Angle;
import mchorse.bbs_mod.camera.data.Point;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.camera.values.ValuePositions;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolation;
import mchorse.bbs_mod.utils.interps.Interpolations;

public class PathClip extends CameraClip {
   public final ValuePositions points = new ValuePositions("points");
   public final Interpolation interpolationPoint = new Interpolation("interpPoint", Interpolations.MAP, Interpolations.HERMITE);
   public final Interpolation interpolationAngle = new Interpolation("interpAngle", Interpolations.MAP, Interpolations.HERMITE);

   public PathClip() {
      this.add(this.points);
      this.add(this.interpolationPoint);
      this.add(this.interpolationAngle);
   }

   public Position getPoint(int index) {
      int size = this.size();
      if (size == 0) {
         return new Position(0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
      } else if (index >= size) {
         return this.points.get(size - 1);
      } else {
         return index < 0 ? this.points.get(0) : this.points.get(index);
      }
   }

   public int size() {
      return this.points.size();
   }

   public int getTickForPoint(int index) {
      return (int)((float)index / (float)(this.size() - 1) * (float)this.duration.get().intValue());
   }

   @Override
   public void fromCamera(Camera camera) {
      this.points.add(new Position(camera));
   }

   @Override
   public void applyClip(ClipContext context, Position position) {
      int duration = this.duration.get();
      if (this.points.size() != 0 && duration != 0) {
         int length = this.size() - 1;
         float x = ((float)context.relativeTick + context.transition) / (float)duration;
         x = MathUtils.clamp(x * (float)length, 0.0F, (float)length);
         int index = (int)Math.floor((double)x);
         x -= (float)index;
         this.applyAngle(position.angle, index, x);
         this.applyPoint(position.point, index, x);
      }
   }

   private void applyPoint(Point point, int index, float progress) {
      Position p0 = this.getPoint(index - 1);
      Position p1 = this.getPoint(index);
      Position p2 = this.getPoint(index + 1);
      Position p3 = this.getPoint(index + 2);
      double x = this.interpolationPoint.interpolate(IInterp.context.set(p0.point.x, p1.point.x, p2.point.x, p3.point.x, (double)progress));
      double y = this.interpolationPoint.interpolate(IInterp.context.set(p0.point.y, p1.point.y, p2.point.y, p3.point.y, (double)progress));
      double z = this.interpolationPoint.interpolate(IInterp.context.set(p0.point.z, p1.point.z, p2.point.z, p3.point.z, (double)progress));
      point.set(x, y, z);
   }

   private void applyAngle(Angle angle, int index, float progress) {
      Position p0 = this.getPoint(index - 1);
      Position p1 = this.getPoint(index);
      Position p2 = this.getPoint(index + 1);
      Position p3 = this.getPoint(index + 2);
      float yaw = (float)this.interpolationAngle
         .interpolate(IInterp.context.set((double)p0.angle.yaw, (double)p1.angle.yaw, (double)p2.angle.yaw, (double)p3.angle.yaw, (double)progress));
      float pitch = (float)this.interpolationAngle
         .interpolate(IInterp.context.set((double)p0.angle.pitch, (double)p1.angle.pitch, (double)p2.angle.pitch, (double)p3.angle.pitch, (double)progress));
      float roll = (float)this.interpolationAngle
         .interpolate(IInterp.context.set((double)p0.angle.roll, (double)p1.angle.roll, (double)p2.angle.roll, (double)p3.angle.roll, (double)progress));
      float fov = (float)this.interpolationAngle
         .interpolate(IInterp.context.set((double)p0.angle.fov, (double)p1.angle.fov, (double)p2.angle.fov, (double)p3.angle.fov, (double)progress));
      angle.set(yaw, pitch, roll, fov);
   }

   @Override
   public Clip create() {
      return new PathClip();
   }

   @Override
   protected void breakDownClip(Clip original, int offset) {
      super.breakDownClip(original, offset);
      if (this.points.size() >= 2) {
         PathClip path = (PathClip)original;
         Position position = new Position();
         path.apply(new CameraClipContext().setup(offset, 0.0F), position);
         float factor = (float)offset / (float)original.duration.get().intValue() * (float)(this.size() - 1);
         int originalPoints = (int)Math.ceil((double)factor);
         int thisPoints = (int)Math.floor((double)factor);
         List<Position> oP = new ArrayList<>();
         List<Position> tP = new ArrayList<>();

         for (int i = 0; i < originalPoints; i++) {
            oP.add(path.points.get(i).copy());
         }

         oP.add(position.copy());

         for (int i = this.points.size() - 1; i > thisPoints; i--) {
            tP.add(this.points.get(i).copy());
         }

         tP.add(position.copy());
         Collections.reverse(tP);
         path.points.set(oP);
         this.points.set(tP);
      }
   }
}

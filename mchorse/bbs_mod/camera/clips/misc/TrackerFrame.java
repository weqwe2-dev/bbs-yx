package mchorse.bbs_mod.camera.clips.misc;

import java.util.Map;
import mchorse.bbs_mod.camera.data.Angle;
import mchorse.bbs_mod.camera.data.Point;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.film.FilmMatrices;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.renderers.utils.MatrixCache;
import mchorse.bbs_mod.utils.MatrixUtils;
import mchorse.bbs_mod.utils.Pair;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3d;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class TrackerFrame {
   private static final MatrixUtils.RotationOrder ORDER = MatrixUtils.RotationOrder.YXZ;
   private static final int REFINEMENTS = 8;
   private static final int BACKOFFS = 6;
   private static final double DERIVATIVE = 0.05;
   private static final double TOLERANCE = 1.0E-5;
   private final Vector3d origin = new Vector3d();
   private final Vector3f bone = new Vector3f();
   private final Matrix3d rotation = new Matrix3d();
   private final Matrix3d rotationOnly = new Matrix3d();
   private final Vector3d positionDelta = new Vector3d();
   private final Matrix3d angleDelta = new Matrix3d();

   public static TrackerFrame resolve(Map<String, IEntity> entities, IEntity entity, String group, double cx, double cy, double cz, float transition) {
      Form form = entity == null ? null : entity.getForm();
      if (form == null) {
         return null;
      } else {
         MatrixCache map = FormUtilsClient.getRenderer(form).collectMatrices(entity, transition);
         if (!map.has(group)) {
            return null;
         } else {
            Matrix4f formTransform = FilmMatrices.getMatrixForRenderWithRotation(entity, cx, cy, cz, transition);
            Pair<Matrix4f, Float> totalMatrix = FilmMatrices.getTotalMatrix(entities, form.anchor.get(), formTransform, cx, cy, cz, transition, 0);
            if (totalMatrix.a != null) {
               formTransform = totalMatrix.a;
            }

            formTransform.mul(map.get(group).matrix());
            return new TrackerFrame(cx, cy, cz, formTransform);
         }
      }
   }

   private TrackerFrame(double cx, double cy, double cz, Matrix4f boneTransform) {
      this.origin.set(cx, cy, cz);
      boneTransform.getTranslation(this.bone);
      this.rotation.set(new Matrix3d(boneTransform));
      this.rotationOnly.set(this.rotation);
      normalize(this.rotationOnly);
      this.angleDelta.identity();
   }

   public TrackerFrame relative(Position current, Position first) {
      this.positionDelta.set(current.point.x - first.point.x, current.point.y - first.point.y, current.point.z - first.point.z);
      this.rotation.transform(this.positionDelta);
      this.angleDelta
         .set(
            ORDER.getRotationMatrix(
               Math.toRadians((double)(current.angle.yaw - first.angle.yaw)),
               Math.toRadians((double)(current.angle.pitch - first.angle.pitch)),
               Math.toRadians((double)(current.angle.roll - first.angle.roll))
            )
         );
      return this;
   }

   public Vector3d track(Point offset) {
      Vector3d point = new Vector3d(offset.x, offset.y, offset.z);
      this.rotation.transform(point);
      return point.add((double)this.bone.x, (double)this.bone.y, (double)this.bone.z);
   }

   public Vector3d position(Point offset) {
      return this.track(offset).add(this.origin).add(this.positionDelta);
   }

   public Angle angles(Point angle) {
      Matrix3d matrix = new Matrix3d(this.rotation)
         .mul(ORDER.getRotationMatrix(Math.toRadians(angle.y), Math.toRadians(angle.x), Math.toRadians(angle.z)))
         .mul(this.angleDelta);
      Vector3d euler = ORDER.getEulerAngles(matrix);
      return angle((float)(Math.toDegrees(-euler.y) - 180.0), (float)Math.toDegrees(euler.x), (float)Math.toDegrees(euler.z));
   }

   public Angle lookAtAngles(Point offset, Point angle) {
      Vector3d track = this.track(offset);
      Angle lookAt = Angle.angle(track.x, track.y, track.z);
      return angle(lookAt.yaw + (float)angle.y, lookAt.pitch + (float)angle.x, lookAt.roll + (float)angle.z);
   }

   public Point solveOffset(double x, double y, double z) {
      Matrix3d inverse = new Matrix3d(this.rotation);
      if (Math.abs(inverse.determinant()) < 1.0E-8) {
         return null;
      } else {
         Vector3d point = new Vector3d(x, y, z).sub(this.origin).sub(this.positionDelta).sub((double)this.bone.x, (double)this.bone.y, (double)this.bone.z);
         inverse.invert().transform(point);
         return new Point(point.x, point.y, point.z);
      }
   }

   public Point solveAngles(float yaw, float pitch, float roll) {
      Matrix3d target = orientation(yaw, pitch, roll);
      Matrix3d matrix = new Matrix3d(this.rotationOnly).transpose().mul(target).mul(new Matrix3d(this.angleDelta).transpose());
      Vector3d euler = ORDER.getEulerAngles(matrix);
      Vector3d angle = new Vector3d(Math.toDegrees(euler.x), Math.toDegrees(euler.y), Math.toDegrees(euler.z));
      this.refineAngles(angle, target);
      return new Point(angle.x, angle.y, angle.z);
   }

   private void refineAngles(Vector3d angle, Matrix3d target) {
      Vector3d residual = this.residual(angle, target);
      Vector3d shifted = new Vector3d();

      for (int i = 0; i < 8 && residual.length() > 1.0E-5; i++) {
         Matrix3d jacobian = new Matrix3d();

         for (int c = 0; c < 3; c++) {
            shifted.set(angle).setComponent(c, angle.get(c) + 0.05);
            jacobian.setColumn(c, this.residual(shifted, target).sub(residual).div(0.05));
         }

         if (Math.abs(jacobian.determinant()) < 1.0E-6) {
            return;
         }

         Vector3d step = jacobian.invert().transform(new Vector3d(residual).negate());
         boolean improved = false;
         int k = 0;

         while (true) {
            if (k < 6) {
               Vector3d candidate = new Vector3d(angle).add(step);
               Vector3d error = this.residual(candidate, target);
               if (!(error.length() < residual.length())) {
                  step.mul(0.5);
                  k++;
                  continue;
               }

               angle.set(candidate);
               residual = error;
               improved = true;
            }

            if (!improved) {
               return;
            }
            break;
         }
      }
   }

   private Vector3d residual(Vector3d angle, Matrix3d target) {
      Angle produced = this.angles(new Point(angle.x, angle.y, angle.z));
      Matrix3d delta = orientation(produced.yaw, produced.pitch, produced.roll).transpose().mul(target);
      double cos = Math.max(-1.0, Math.min(1.0, (delta.m00 + delta.m11 + delta.m22 - 1.0) / 2.0));
      double turn = Math.acos(cos);
      double sin = Math.sin(turn);
      Vector3d axis = new Vector3d(delta.m12 - delta.m21, delta.m20 - delta.m02, delta.m01 - delta.m10);
      return axis.mul(Math.toDegrees(sin < 1.0E-9 ? 0.5 : turn / (2.0 * sin)));
   }

   public Point solveLookAtAngles(Point offset, float yaw, float pitch, float roll) {
      Vector3d track = this.track(offset);
      Angle lookAt = Angle.angle(track.x, track.y, track.z);
      return new Point(wrap((double)(pitch - lookAt.pitch)), wrap((double)(yaw - lookAt.yaw)), wrap((double)(roll - lookAt.roll)));
   }

   private static Matrix3d orientation(float yaw, float pitch, float roll) {
      return ORDER.getRotationMatrix(-Math.toRadians((double)yaw + 180.0), Math.toRadians((double)pitch), Math.toRadians((double)roll));
   }

   private static Angle angle(float yaw, float pitch, float roll) {
      Angle angle = new Angle(yaw, pitch);
      angle.roll = roll;
      return angle;
   }

   private static void normalize(Matrix3d matrix) {
      Vector3d column = new Vector3d();

      for (int i = 0; i < 3; i++) {
         matrix.getColumn(i, column);
         double length = column.length();
         if (length < 1.0E-8) {
            matrix.identity();
            return;
         }

         matrix.setColumn(i, column.div(length));
      }
   }

   private static double wrap(double degrees) {
      return degrees - 360.0 * (double)Math.round(degrees / 360.0);
   }
}

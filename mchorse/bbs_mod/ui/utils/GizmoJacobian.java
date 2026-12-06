package mchorse.bbs_mod.ui.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3d;
import org.joml.Matrix3f;

@Environment(EnvType.CLIENT)
public class GizmoJacobian {
   public static Matrix3f inverse(Matrix3f jacobian) {
      double scale = 0.0;

      for (int column = 0; column < 3; column++) {
         for (int row = 0; row < 3; row++) {
            scale = Math.max(scale, (double)Math.abs(jacobian.get(column, row)));
         }
      }

      if (scale != 0.0 && Double.isFinite(scale)) {
         Matrix3d normalized = new Matrix3d(jacobian).scale(1.0 / scale);
         if (Math.abs(normalized.determinant()) > 1.0E-6) {
            return new Matrix3f().set(normalized.invert().scale(1.0 / scale).get(new float[9]));
         } else {
            Matrix3d transpose = new Matrix3d(normalized).transpose();
            Matrix3d normal = new Matrix3d(transpose).mul(normalized);
            normal.m00(normal.m00() + 1.0E-8);
            normal.m11(normal.m11() + 1.0E-8);
            normal.m22(normal.m22() + 1.0E-8);
            return new Matrix3f().set(normal.invert().mul(transpose).scale(1.0 / scale).get(new float[9]));
         }
      } else {
         return new Matrix3f().zero();
      }
   }
}

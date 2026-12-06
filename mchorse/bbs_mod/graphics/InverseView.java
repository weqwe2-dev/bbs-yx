package mchorse.bbs_mod.graphics;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3f;

@Environment(EnvType.CLIENT)
public class InverseView {
   private static final Matrix3f matrix = new Matrix3f();

   public static Matrix3f get() {
      return matrix;
   }

   public static void set(Matrix3f value) {
      matrix.set(value);
   }
}

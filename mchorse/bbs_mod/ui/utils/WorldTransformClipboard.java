package mchorse.bbs_mod.ui.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class WorldTransformClipboard {
   private static Matrix4f matrix;

   public static void set(Matrix4f matrix) {
      WorldTransformClipboard.matrix = matrix == null ? null : new Matrix4f(matrix);
   }

   public static boolean has() {
      return matrix != null;
   }

   public static Matrix4f get() {
      return matrix == null ? null : new Matrix4f(matrix);
   }
}

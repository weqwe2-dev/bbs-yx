package mchorse.bbs_mod.forms.renderers.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public record MatrixCacheEntry(Matrix4f matrix, Matrix4f origin, Vector3f evaluatedRotation) {
   public MatrixCacheEntry(Matrix4f matrix, Matrix4f origin) {
      this(matrix, origin, null);
   }
}

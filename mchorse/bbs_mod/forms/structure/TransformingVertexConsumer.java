package mchorse.bbs_mod.forms.structure;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4588;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class TransformingVertexConsumer implements class_4588 {
   private final Matrix4f positionMatrix;
   private final Matrix3f normalMatrix;
   private final Vector4f position = new Vector4f();
   private final Vector3f normal = new Vector3f();
   private class_4588 delegate;
   private float offsetX;
   private float offsetY;
   private float offsetZ;

   public TransformingVertexConsumer(Matrix4f positionMatrix, Matrix3f normalMatrix) {
      this.positionMatrix = positionMatrix;
      this.normalMatrix = normalMatrix;
   }

   public TransformingVertexConsumer target(class_4588 delegate, float offsetX, float offsetY, float offsetZ) {
      this.delegate = delegate;
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.offsetZ = offsetZ;
      return this;
   }

   public class_4588 method_22912(float x, float y, float z) {
      this.position.set(x + this.offsetX, y + this.offsetY, z + this.offsetZ, 1.0F);
      this.positionMatrix.transform(this.position);
      this.delegate.method_22912(this.position.x, this.position.y, this.position.z);
      return this;
   }

   public class_4588 method_1336(int red, int green, int blue, int alpha) {
      this.delegate.method_1336(red, green, blue, alpha);
      return this;
   }

   public class_4588 method_22913(float u, float v) {
      this.delegate.method_22913(u, v);
      return this;
   }

   public class_4588 method_60796(int u, int v) {
      this.delegate.method_60796(u, v);
      return this;
   }

   public class_4588 method_22921(int u, int v) {
      this.delegate.method_22921(u, v);
      return this;
   }

   public class_4588 method_22914(float x, float y, float z) {
      this.normal.set(x, y, z);
      this.normalMatrix.transform(this.normal);
      this.delegate.method_22914(this.normal.x, this.normal.y, this.normal.z);
      return this;
   }
}

package mchorse.bbs_mod.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.graphics.InverseView;
import mchorse.bbs_mod.utils.joml.Vectors;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_8251;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class MatrixStackUtils {
   private static Matrix3f normal = new Matrix3f();
   private static Matrix3f billboardView = new Matrix3f();
   private static Matrix4f oldProjection = new Matrix4f();
   private static Matrix4f oldMV = new Matrix4f();
   private static Matrix3f oldInverse = new Matrix3f();

   public static void scaleStack(class_4587 stack, float x, float y, float z) {
      stack.method_23760().method_23761().scale(x, y, z);
      stack.method_23760().method_23762().scale(x < 0.0F ? -1.0F : 1.0F, y < 0.0F ? -1.0F : 1.0F, z < 0.0F ? -1.0F : 1.0F);
   }

   public static void billboard(class_4587 stack) {
      Matrix4f position = stack.method_23760().method_23761();
      Vector3f scale = Vectors.TEMP_3F;
      position.getScale(scale);
      RenderSystem.getModelViewMatrix().get3x3(billboardView);
      billboardView.invert();
      position.m00(billboardView.m00()).m01(billboardView.m01()).m02(billboardView.m02());
      position.m10(billboardView.m10()).m11(billboardView.m11()).m12(billboardView.m12());
      position.m20(billboardView.m20()).m21(billboardView.m21()).m22(billboardView.m22());
      position.scale(scale);
      stack.method_23760().method_23762().identity();
   }

   public static void cacheMatrices() {
      oldProjection.set(RenderSystem.getProjectionMatrix());
      oldMV.set(RenderSystem.getModelViewMatrix());
      oldInverse.set(InverseView.get());
      Matrix4fStack renderStack = RenderSystem.getModelViewStack();
      renderStack.pushMatrix();
      renderStack.identity();
      RenderSystem.applyModelViewMatrix();
   }

   public static void restoreMatrices() {
      RenderSystem.setProjectionMatrix(oldProjection, class_8251.field_43361);
      InverseView.set(oldInverse);
      Matrix4fStack renderStack = RenderSystem.getModelViewStack();
      renderStack.popMatrix();
      renderStack.pushMatrix();
      renderStack.identity();
      renderStack.mul(oldMV);
      RenderSystem.applyModelViewMatrix();
      renderStack.popMatrix();
   }

   public static void applyTransform(class_4587 stack, Transform transform) {
      stack.method_46416(transform.translate.x, transform.translate.y, transform.translate.z);
      stack.method_22907(transform.createRotation());
      scaleStack(stack, transform.scale.x, transform.scale.y, transform.scale.z);
   }

   public static void multiply(class_4587 stack, Matrix4f matrix) {
      normal.set(matrix);
      normal.getScale(Vectors.TEMP_3F);
      Vectors.TEMP_3F.x = Vectors.TEMP_3F.x == 0.0F ? 0.0F : 1.0F / Vectors.TEMP_3F.x;
      Vectors.TEMP_3F.y = Vectors.TEMP_3F.y == 0.0F ? 0.0F : 1.0F / Vectors.TEMP_3F.y;
      Vectors.TEMP_3F.z = Vectors.TEMP_3F.z == 0.0F ? 0.0F : 1.0F / Vectors.TEMP_3F.z;
      normal.scale(Vectors.TEMP_3F);
      stack.method_23760().method_23761().mul(matrix);
      stack.method_23760().method_23762().mul(normal);
   }

   public static void scaleBack(class_4587 matrices) {
      Matrix4f position = matrices.method_23760().method_23761();
      float scaleX = (float)Math.sqrt((double)(position.m00() * position.m00() + position.m10() * position.m10() + position.m20() * position.m20()));
      float scaleY = (float)Math.sqrt((double)(position.m01() * position.m01() + position.m11() * position.m11() + position.m21() * position.m21()));
      float scaleZ = (float)Math.sqrt((double)(position.m02() * position.m02() + position.m12() * position.m12() + position.m22() * position.m22()));
      float max = Math.max(scaleX, Math.max(scaleY, scaleZ));
      position.m00(position.m00() / max);
      position.m10(position.m10() / max);
      position.m20(position.m20() / max);
      position.m01(position.m01() / max);
      position.m11(position.m11() / max);
      position.m21(position.m21() / max);
      position.m02(position.m02() / max);
      position.m12(position.m12() / max);
      position.m22(position.m22() / max);
   }

   public static Matrix4f stripScale(Matrix4f matrix) {
      Matrix4f m = new Matrix4f(matrix);
      float sx = (float)Math.sqrt((double)(m.m00() * m.m00() + m.m01() * m.m01() + m.m02() * m.m02()));
      float sy = (float)Math.sqrt((double)(m.m10() * m.m10() + m.m11() * m.m11() + m.m12() * m.m12()));
      float sz = (float)Math.sqrt((double)(m.m20() * m.m20() + m.m21() * m.m21() + m.m22() * m.m22()));
      if (sx != 0.0F) {
         m.m00(m.m00() / sx);
         m.m01(m.m01() / sx);
         m.m02(m.m02() / sx);
      }

      if (sy != 0.0F) {
         m.m10(m.m10() / sy);
         m.m11(m.m11() / sy);
         m.m12(m.m12() / sy);
      }

      if (sz != 0.0F) {
         m.m20(m.m20() / sz);
         m.m21(m.m21() / sz);
         m.m22(m.m22() / sz);
      }

      return m;
   }
}

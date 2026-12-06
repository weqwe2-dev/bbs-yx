package mchorse.bbs_mod.ui.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.Draw;
import mchorse.bbs_mod.utils.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_291;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_291.class_8555;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class GizmoRings {
   public static final float VIEW_RING_SCALE = 1.2F;
   private static final float RING_FACE_ON_BIAS = 0.18F;
   private static final float RING_TAPER_DEGREES = 22.0F;
   private class_291 ringVbo;
   private class_291 sphereVbo;
   private float lastScale = -1.0F;
   private float lastThickness = -1.0F;
   private final GizmoRings.ArcSlot[] arcSlots = new GizmoRings.ArcSlot[]{new GizmoRings.ArcSlot(), new GizmoRings.ArcSlot(), new GizmoRings.ArcSlot()};
   private final Vector2f arcScratch = new Vector2f();
   private static final class_4587 IDENTITY = new class_4587();

   private void update() {
      float scale = BBSSettings.axesScale.get();
      float thickness = BBSSettings.axesThickness.get();
      if (this.ringVbo == null || scale != this.lastScale || thickness != this.lastThickness) {
         if (this.ringVbo != null) {
            this.ringVbo.close();
            this.sphereVbo.close();
         }

         this.ringVbo = new class_291(class_8555.field_44793);
         this.sphereVbo = new class_291(class_8555.field_44793);
         float radius = 0.22F * scale;
         float thicknessRing = 0.02F * scale * thickness;
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         Draw.arc3D(builder, new class_4587(), Axis.Y, radius, thicknessRing, 1.0F, 1.0F, 1.0F, 0.0F, 360.0F);
         this.ringVbo.method_1353();
         this.ringVbo.method_1352(builder.method_60800());
         builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         Draw.sphere(builder, new class_4587(), radius, 24, 24, 1.0F, 1.0F, 1.0F, 1.0F);
         this.sphereVbo.method_1353();
         this.sphereVbo.method_1352(builder.method_60800());
         class_291.method_1354();
         this.lastScale = scale;
         this.lastThickness = thickness;
      }
   }

   public void drawSphere(Matrix4f modelView, Matrix4f projection) {
      this.update();
      this.sphereVbo.method_1353();
      this.sphereVbo.method_34427(modelView, projection, class_757.method_34540());
      class_291.method_1354();
   }

   public void drawOccluded(class_4587 stack, Axis axis, float radius, float thickness, float r, float g, float b) {
      this.update();
      Vector2f arc = this.arcScratch;
      this.visibleArc(stack, axis, arc);
      GizmoRings.ArcSlot slot = this.arcSlots[axis.ordinal()];
      if (slot.vbo == null
         || Float.compare(slot.radius, radius) != 0
         || Float.compare(slot.thickness, thickness) != 0
         || Float.compare(slot.start, arc.x) != 0
         || Float.compare(slot.sweep, arc.y) != 0) {
         if (slot.vbo == null) {
            slot.vbo = new class_291(class_8555.field_44794);
         }

         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         Draw.arc3D(builder, IDENTITY, Axis.Y, radius, thickness, 1.0F, 1.0F, 1.0F, arc.x, arc.y, 64, 12, arc.y < 360.0F ? 22.0F : 0.0F);
         slot.vbo.method_1353();
         slot.vbo.method_1352(builder.method_60800());
         class_291.method_1354();
         slot.radius = radius;
         slot.thickness = thickness;
         slot.start = arc.x;
         slot.sweep = arc.y;
      }

      Matrix4f matrix = new Matrix4f(stack.method_23760().method_23761());
      if (axis == Axis.X) {
         matrix.rotateZ((float) (Math.PI / 2));
      } else if (axis == Axis.Z) {
         matrix.rotateX((float) (Math.PI / 2));
      }

      float[] shaderColor = RenderSystem.getShaderColor();
      float pr = shaderColor[0];
      float pg = shaderColor[1];
      float pb = shaderColor[2];
      float pa = shaderColor[3];
      RenderSystem.setShaderColor(r, g, b, pa);
      slot.vbo.method_1353();
      slot.vbo.method_34427(matrix, RenderSystem.getProjectionMatrix(), class_757.method_34540());
      class_291.method_1354();
      RenderSystem.setShaderColor(pr, pg, pb, pa);
   }

   public void drawBillboard(class_4587 stack, float r, float g, float b, float a) {
      this.update();
      stack.method_22903();
      Matrix4f matrix = stack.method_23760().method_23761();
      Vector3f toCamera = matrix.getTranslation(new Vector3f()).negate();
      Matrix3f inverse = GizmoJacobian.inverse(matrix.get3x3(new Matrix3f()));
      if (inverse.isFinite() && inverse.determinant() != 0.0F) {
         inverse.transform(toCamera);
      }

      if (toCamera.lengthSquared() > 1.0E-8F) {
         toCamera.normalize();
         stack.method_22907(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, toCamera.x, toCamera.y, toCamera.z));
      }

      stack.method_22905(1.2F, 1.2F, 1.2F);
      RenderSystem.setShaderColor(r, g, b, a);
      this.ringVbo.method_1353();
      this.ringVbo.method_34427(stack.method_23760().method_23761(), RenderSystem.getProjectionMatrix(), class_757.method_34540());
      class_291.method_1354();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      stack.method_22909();
   }

   private void visibleArc(class_4587 stack, Axis axis, Vector2f out) {
      Matrix4f matrix = stack.method_23760().method_23761();
      Vector3f camera = matrix.getTranslation(new Vector3f()).negate();
      Matrix3f inverse = GizmoJacobian.inverse(matrix.get3x3(new Matrix3f()));
      if (inverse.isFinite() && inverse.determinant() != 0.0F) {
         inverse.transform(camera);
      }

      Quaternionf rot = new Quaternionf();
      if (axis == Axis.X) {
         rot.rotationZ((float) (Math.PI / 2));
      } else if (axis == Axis.Z) {
         rot.rotationX((float) (Math.PI / 2));
      }

      rot.conjugate().transform(camera);
      float length = camera.length();
      float bias = length > 1.0E-6F ? 0.18F * camera.y * camera.y / length : 0.0F;
      float inPlane = (float)Math.hypot((double)camera.x, (double)camera.z);
      if (!(inPlane <= bias) && !(length <= 1.0E-6F)) {
         double center = Math.atan2((double)camera.z, (double)camera.x);
         double halfSweep = Math.acos((double)(-bias / inPlane));
         float start = (float)Math.toDegrees(center - halfSweep);
         out.set((start % 360.0F + 360.0F) % 360.0F, (float)Math.toDegrees(2.0 * halfSweep));
      } else {
         out.set(0.0F, 360.0F);
      }
   }

   @Environment(EnvType.CLIENT)
   private static class ArcSlot {
      class_291 vbo;
      float radius = -1.0F;
      float thickness;
      float start;
      float sweep;
   }
}

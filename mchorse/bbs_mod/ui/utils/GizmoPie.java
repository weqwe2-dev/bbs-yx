package mchorse.bbs_mod.ui.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.elements.input.drag.DragStrategy;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformGesture;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformOp;
import mchorse.bbs_mod.utils.Axis;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import net.minecraft.class_7833;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class GizmoPie {
   public static void draw(class_4587 stack, TransformGesture transform, DragStrategy ringGesture) {
      if (transform != null && transform.isEditing() && transform.getOp() == TransformOp.ROTATE) {
         if (!transform.isSphereRotate() && !transform.isViewRotate()) {
            Axis axis = transform.getAxis();
            if (axis != null) {
               drawAxis(stack, transform, ringGesture, axis);
            }
         }
      }
   }

   private static void drawAxis(class_4587 stack, TransformGesture transform, DragStrategy ringGesture, Axis axis) {
      if (transform.drag() != null) {
         float scale = BBSSettings.axesScale.get();
         float radius = 0.22F * scale;
         Vector3f initialVec = transform.getInitialDragRingVec();
         Vector3f axisX = transform.drag().gizmoWorldAxes.getColumn(0, new Vector3f());
         Vector3f axisY = transform.drag().gizmoWorldAxes.getColumn(1, new Vector3f());
         Vector3f axisZ = transform.drag().gizmoWorldAxes.getColumn(2, new Vector3f());
         Vector3f dragAxisDir = ringGesture != null ? ringGesture.ringAxisDir() : null;
         if (dragAxisDir == null) {
            dragAxisDir = transform.drag().frameBasis(transform.space()).getColumn(axis.ordinal(), new Vector3f());
         }

         float gx = initialVec.dot(axisX);
         float gy = initialVec.dot(axisY);
         float gz = initialVec.dot(axisZ);
         float px = 0.0F;
         float pz = 0.0F;
         float sweepDir = 1.0F;
         if (axis == Axis.Y) {
            px = gx;
            pz = gz;
            sweepDir = Math.signum(dragAxisDir.dot(new Vector3f(axisY).mul(-1.0F)));
         } else if (axis == Axis.X) {
            px = gy;
            pz = gz;
            sweepDir = Math.signum(dragAxisDir.dot(axisX));
         } else if (axis == Axis.Z) {
            px = gx;
            pz = -gy;
            sweepDir = Math.signum(dragAxisDir.dot(new Vector3f(axisZ).mul(-1.0F)));
         }

         if (sweepDir == 0.0F) {
            sweepDir = 1.0F;
         }

         float startDeg = MathUtils.toDeg((float)Math.atan2((double)pz, (double)px));
         float sweepDeg = transform.getAccumulatedRotateDeg() * sweepDir;
         stack.method_22903();
         if (axis == Axis.X) {
            stack.method_22907(class_7833.field_40718.rotation((float) (Math.PI / 2)));
         }

         if (axis == Axis.Z) {
            stack.method_22907(class_7833.field_40714.rotation((float) (Math.PI / 2)));
         }

         int color = axis == Axis.X ? 16728153 : (axis == Axis.Y ? 5888320 : 4223999);
         float r = Colors.getR(color);
         float g = Colors.getG(color);
         float b = Colors.getB(color);
         float a = 0.25F;
         Matrix4f mat = stack.method_23760().method_23761();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(class_757::method_34540);
         RenderSystem.depthFunc(519);
         RenderSystem.disableCull();
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         int segments = Math.max(12, (int)(Math.abs(sweepDeg) / 360.0F * 64.0F));
         float step = sweepDeg / (float)segments;

         for (int i = 0; i < segments; i++) {
            float a1 = MathUtils.toRad(startDeg + step * (float)i);
            float a2 = MathUtils.toRad(startDeg + step * (float)(i + 1));
            float x1 = (float)Math.cos((double)a1) * radius;
            float z1 = (float)Math.sin((double)a1) * radius;
            float x2 = (float)Math.cos((double)a2) * radius;
            float z2 = (float)Math.sin((double)a2) * radius;
            builder.method_22918(mat, 0.0F, 0.0F, 0.0F).method_22915(r, g, b, a);
            if (sweepDeg > 0.0F) {
               builder.method_22918(mat, x1, 0.0F, z1).method_22915(r, g, b, a);
               builder.method_22918(mat, x2, 0.0F, z2).method_22915(r, g, b, a);
            } else {
               builder.method_22918(mat, x2, 0.0F, z2).method_22915(r, g, b, a);
               builder.method_22918(mat, x1, 0.0F, z1).method_22915(r, g, b, a);
            }
         }

         class_286.method_43433(builder.method_60800());
         float lineThickness = 0.005F * scale;
         builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
         float endDeg = startDeg + sweepDeg;
         float sx = (float)Math.cos((double)MathUtils.toRad(startDeg)) * radius;
         float sz = (float)Math.sin((double)MathUtils.toRad(startDeg)) * radius;
         float ex = (float)Math.cos((double)MathUtils.toRad(endDeg)) * radius;
         float ez = (float)Math.sin((double)MathUtils.toRad(endDeg)) * radius;
         Vector3f p1 = new Vector3f(-sz, 0.0F, sx).normalize().mul(lineThickness);
         builder.method_22918(mat, p1.x, 0.0F, p1.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, -p1.x, 0.0F, -p1.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, sx - p1.x, 0.0F, sz - p1.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, p1.x, 0.0F, p1.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, sx - p1.x, 0.0F, sz - p1.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, sx + p1.x, 0.0F, sz + p1.z).method_22915(r, g, b, 1.0F);
         Vector3f p2 = new Vector3f(-ez, 0.0F, ex).normalize().mul(lineThickness);
         builder.method_22918(mat, p2.x, 0.0F, p2.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, -p2.x, 0.0F, -p2.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, ex - p2.x, 0.0F, ez - p2.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, p2.x, 0.0F, p2.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, ex - p2.x, 0.0F, ez - p2.z).method_22915(r, g, b, 1.0F);
         builder.method_22918(mat, ex + p2.x, 0.0F, ez + p2.z).method_22915(r, g, b, 1.0F);
         class_286.method_43433(builder.method_60800());
         RenderSystem.enableCull();
         RenderSystem.depthFunc(515);
         RenderSystem.disableBlend();
         stack.method_22909();
      }
   }
}

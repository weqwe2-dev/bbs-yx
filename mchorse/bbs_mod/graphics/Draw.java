package mchorse.bbs_mod.graphics;

import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.data.Angle;
import mchorse.bbs_mod.utils.Axis;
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
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class Draw {
   public static void renderBox(class_4587 stack, double x, double y, double z, double w, double h, double d) {
      renderBox(stack, x, y, z, w, h, d, 1.0F, 1.0F, 1.0F);
   }

   public static void renderBox(class_4587 stack, double x, double y, double z, double w, double h, double d, float r, float g, float b) {
      renderBox(stack, x, y, z, w, h, d, r, g, b, 1.0F);
   }

   public static void renderBox(class_4587 stack, double x, double y, double z, double w, double h, double d, float r, float g, float b, float a) {
      renderBox(stack, x, y, z, w, h, d, r, g, b, a, 0.010416667F + (float)(Math.sqrt(w * w + h + h + d + d) / 2000.0));
   }

   public static void renderBox(class_4587 stack, double x, double y, double z, double w, double h, double d, float r, float g, float b, float a, float t) {
      stack.method_22903();
      stack.method_22904(x, y, z);
      float fw = (float)w;
      float fh = (float)h;
      float fd = (float)d;
      RenderSystem.setShader(class_757::method_34540);
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      fillBox(builder, stack, -t, -t, -t, t, t + fh, t, r, g, b, a);
      fillBox(builder, stack, -t + fw, -t, -t, t + fw, t + fh, t, r, g, b, a);
      fillBox(builder, stack, -t, -t, -t + fd, t, t + fh, t + fd, r, g, b, a);
      fillBox(builder, stack, -t + fw, -t, -t + fd, t + fw, t + fh, t + fd, r, g, b, a);
      fillBox(builder, stack, -t, -t + fh, -t, t + fw, t + fh, t, r, g, b, a);
      fillBox(builder, stack, -t, -t + fh, -t + fd, t + fw, t + fh, t + fd, r, g, b, a);
      fillBox(builder, stack, -t, -t + fh, -t, t, t + fh, t + fd, r, g, b, a);
      fillBox(builder, stack, -t + fw, -t + fh, -t, t + fw, t + fh, t + fd, r, g, b, a);
      fillBox(builder, stack, -t, -t, -t, t + fw, t, t, r, g, b, a);
      fillBox(builder, stack, -t, -t, -t + fd, t + fw, t, t + fd, r, g, b, a);
      fillBox(builder, stack, -t, -t, -t, t, t, t + fd, r, g, b, a);
      fillBox(builder, stack, -t + fw, -t, -t, t + fw, t, t + fd, r, g, b, a);
      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }

      stack.method_22909();
   }

   public static void fillTexturedNormalQuad(
      class_287 builder,
      class_4587 stack,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float x4,
      float y4,
      float z4,
      float u1,
      float v1,
      float u2,
      float v2,
      float r,
      float g,
      float b,
      float a,
      float nx,
      float ny,
      float nz
   ) {
      Matrix4f matrix4f = stack.method_23760().method_23761();
      builder.method_22918(matrix4f, x2, y2, z2).method_22913(u1, v2).method_22915(r, g, b, a).method_22914(nx, ny, nz);
      builder.method_22918(matrix4f, x1, y1, z1).method_22913(u2, v2).method_22915(r, g, b, a).method_22914(nx, ny, nz);
      builder.method_22918(matrix4f, x4, y4, z4).method_22913(u2, v1).method_22915(r, g, b, a).method_22914(nx, ny, nz);
      builder.method_22918(matrix4f, x2, y2, z2).method_22913(u1, v2).method_22915(r, g, b, a).method_22914(nx, ny, nz);
      builder.method_22918(matrix4f, x4, y4, z4).method_22913(u2, v1).method_22915(r, g, b, a).method_22914(nx, ny, nz);
      builder.method_22918(matrix4f, x3, y3, z3).method_22913(u1, v1).method_22915(r, g, b, a).method_22914(nx, ny, nz);
   }

   public static void fillQuad(
      class_287 builder,
      class_4587 stack,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float x4,
      float y4,
      float z4,
      float r,
      float g,
      float b,
      float a
   ) {
      Matrix4f matrix4f = stack.method_23760().method_23761();
      builder.method_22918(matrix4f, x1, y1, z1).method_22915(r, g, b, a);
      builder.method_22918(matrix4f, x2, y2, z2).method_22915(r, g, b, a);
      builder.method_22918(matrix4f, x3, y3, z3).method_22915(r, g, b, a);
      builder.method_22918(matrix4f, x1, y1, z1).method_22915(r, g, b, a);
      builder.method_22918(matrix4f, x3, y3, z3).method_22915(r, g, b, a);
      builder.method_22918(matrix4f, x4, y4, z4).method_22915(r, g, b, a);
   }

   public static void fillBoxTo(
      class_287 builder, class_4587 stack, float x1, float y1, float z1, float x2, float y2, float z2, float thickness, float r, float g, float b, float a
   ) {
      float dx = x2 - x1;
      float dy = y2 - y1;
      float dz = z2 - z1;
      double distance = Math.sqrt((double)(dx * dx + dy * dy + dz * dz));
      Angle angle = Angle.angle((double)dx, (double)dy, (double)dz);
      stack.method_22903();
      stack.method_46416(x1, y1, z1);
      stack.method_22907(class_7833.field_40716.rotationDegrees(angle.yaw));
      stack.method_22907(class_7833.field_40714.rotationDegrees(angle.pitch));
      fillBox(builder, stack, -thickness / 2.0F, -thickness / 2.0F, 0.0F, thickness / 2.0F, thickness / 2.0F, (float)distance, r, g, b, a);
      stack.method_22909();
   }

   public static void fillBox(class_287 builder, class_4587 stack, float x1, float y1, float z1, float x2, float y2, float z2, int color) {
      float alpha = Colors.getA(color);
      if (alpha <= 0.0F) {
         alpha = 1.0F;
      }

      fillBox(builder, stack, x1, y1, z1, x2, y2, z2, Colors.getR(color), Colors.getG(color), Colors.getB(color), alpha);
   }

   public static void fillBox(class_287 builder, class_4587 stack, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b) {
      fillBox(builder, stack, x1, y1, z1, x2, y2, z2, r, g, b, 1.0F);
   }

   public static void fillBox(
      class_287 builder, class_4587 stack, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a
   ) {
      fillQuad(builder, stack, x1, y1, z2, x1, y2, z2, x1, y2, z1, x1, y1, z1, r, g, b, a);
      fillQuad(builder, stack, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, r, g, b, a);
      fillQuad(builder, stack, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a);
      fillQuad(builder, stack, x2, y2, z1, x1, y2, z1, x1, y2, z2, x2, y2, z2, r, g, b, a);
      fillQuad(builder, stack, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, r, g, b, a);
      fillQuad(builder, stack, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a);
   }

   public static void coolerAxes(class_4587 stack, float axisSize, float axisOffset) {
      float scale = BBSSettings.axesScale.get();
      float thickness = BBSSettings.axesThickness.get();
      axisSize *= scale;
      axisOffset *= scale * thickness;
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      fillBox(builder, stack, 0.0F, -axisOffset, -axisOffset, axisSize, axisOffset, axisOffset, 16728153);
      fillBox(builder, stack, -axisOffset, 0.0F, -axisOffset, axisOffset, axisSize, axisOffset, 5888320);
      fillBox(builder, stack, -axisOffset, -axisOffset, 0.0F, axisOffset, axisOffset, axisSize, 4223999);
      fillBox(builder, stack, -axisOffset, -axisOffset, -axisOffset, axisOffset, axisOffset, axisOffset, -1);
      RenderSystem.setShader(class_757::method_34540);
      RenderSystem.disableDepthTest();
      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }
   }

   public static void arc3D(class_287 builder, class_4587 stack, Axis axis, float radius, float thickness, int color) {
      arc3D(builder, stack, axis, radius, thickness, Colors.getR(color), Colors.getG(color), Colors.getB(color), 0.0F, 360.0F);
   }

   public static void arc3D(class_287 builder, class_4587 stack, Axis axis, float radius, float thickness, float r, float g, float b) {
      arc3D(builder, stack, axis, radius, thickness, r, g, b, 0.0F, 360.0F);
   }

   public static void arc3D(
      class_287 builder, class_4587 stack, Axis axis, float radius, float thickness, float r, float g, float b, float startDeg, float sweepDeg
   ) {
      arc3D(builder, stack, axis, radius, thickness, r, g, b, startDeg, sweepDeg, 64, 12);
   }

   public static void arc3D(
      class_287 builder,
      class_4587 stack,
      Axis axis,
      float radius,
      float thickness,
      float r,
      float g,
      float b,
      float startDeg,
      float sweepDeg,
      int segU,
      int segV
   ) {
      arc3D(builder, stack, axis, radius, thickness, r, g, b, startDeg, sweepDeg, segU, segV, 0.0F);
   }

   public static void arc3D(
      class_287 builder,
      class_4587 stack,
      Axis axis,
      float radius,
      float thickness,
      float r,
      float g,
      float b,
      float startDeg,
      float sweepDeg,
      int segU,
      int segV,
      float taperDeg
   ) {
      double u0 = Math.toRadians((double)startDeg);
      double uStep = Math.toRadians((double)sweepDeg / (double)segU);
      double vStep = (Math.PI * 2) / (double)segV;
      stack.method_22903();
      if (axis == Axis.X) {
         stack.method_22907(class_7833.field_40718.rotation((float) (Math.PI / 2)));
      }

      if (axis == Axis.Z) {
         stack.method_22907(class_7833.field_40714.rotation((float) (Math.PI / 2)));
      }

      float tubeR = thickness * 0.5F;
      Matrix4f mat = stack.method_23760().method_23761();
      double[] ringR = new double[segV + 1];
      float[] ringY = new float[segV + 1];

      for (int iv = 0; iv <= segV; iv++) {
         double v = vStep * (double)iv;
         ringR[iv] = (double)radius + (double)tubeR * Math.cos(v);
         ringY[iv] = (float)((double)tubeR * Math.sin(v));
      }

      float taper = Math.min(taperDeg, Math.abs(sweepDeg) * 0.5F);
      float width2 = taper > 0.0F ? 0.0F : 1.0F;
      double cosU2 = Math.cos(u0);
      double sinU2 = Math.sin(u0);

      for (int iu = 0; iu < segU; iu++) {
         float width1 = width2;
         float endDistance = Math.abs(sweepDeg) * (float)Math.min(iu + 1, segU - iu - 1) / (float)segU;
         float t = taper > 0.0F ? Math.min(endDistance / taper, 1.0F) : 1.0F;
         width2 = t * t * (3.0F - 2.0F * t);
         double cosU1 = cosU2;
         double sinU1 = sinU2;
         double u2 = u0 + uStep * (double)(iu + 1);
         cosU2 = Math.cos(u2);
         sinU2 = Math.sin(u2);

         for (int iv = 0; iv < segV; iv++) {
            double r1 = ringR[iv];
            double r2 = ringR[iv + 1];
            float y1 = ringY[iv];
            float y2 = ringY[iv + 1];
            double r11 = (double)radius + (r1 - (double)radius) * (double)width1;
            double r12 = (double)radius + (r2 - (double)radius) * (double)width1;
            double r21 = (double)radius + (r1 - (double)radius) * (double)width2;
            double r22 = (double)radius + (r2 - (double)radius) * (double)width2;
            float x11 = (float)(r11 * cosU1);
            float z11 = (float)(r11 * sinU1);
            float x12 = (float)(r12 * cosU1);
            float z12 = (float)(r12 * sinU1);
            float x21 = (float)(r21 * cosU2);
            float z21 = (float)(r21 * sinU2);
            float x22 = (float)(r22 * cosU2);
            float z22 = (float)(r22 * sinU2);
            builder.method_22918(mat, x11, y1 * width1, z11).method_22915(r, g, b, 1.0F);
            builder.method_22918(mat, x12, y2 * width1, z12).method_22915(r, g, b, 1.0F);
            builder.method_22918(mat, x22, y2 * width2, z22).method_22915(r, g, b, 1.0F);
            builder.method_22918(mat, x11, y1 * width1, z11).method_22915(r, g, b, 1.0F);
            builder.method_22918(mat, x22, y2 * width2, z22).method_22915(r, g, b, 1.0F);
            builder.method_22918(mat, x21, y1 * width2, z21).method_22915(r, g, b, 1.0F);
         }
      }

      stack.method_22909();
   }

   public static void sphere(class_287 builder, class_4587 stack, float radius, int rings, int sectors, float r, float g, float b, float a) {
      float constR = 1.0F / (float)(rings - 1);
      float constS = 1.0F / (float)(sectors - 1);
      Matrix4f mat = stack.method_23760().method_23761();

      for (int i = 0; i < rings - 1; i++) {
         for (int j = 0; j < sectors - 1; j++) {
            float y0 = (float)Math.sin((-Math.PI / 2) + Math.PI * (double)i * (double)constR);
            float x0 = (float)Math.cos((Math.PI * 2) * (double)j * (double)constS) * (float)Math.sin(Math.PI * (double)i * (double)constR);
            float z0 = (float)Math.sin((Math.PI * 2) * (double)j * (double)constS) * (float)Math.sin(Math.PI * (double)i * (double)constR);
            float y1 = (float)Math.sin((-Math.PI / 2) + Math.PI * (double)(i + 1) * (double)constR);
            float x1 = (float)Math.cos((Math.PI * 2) * (double)j * (double)constS) * (float)Math.sin(Math.PI * (double)(i + 1) * (double)constR);
            float z1 = (float)Math.sin((Math.PI * 2) * (double)j * (double)constS) * (float)Math.sin(Math.PI * (double)(i + 1) * (double)constR);
            float y2 = (float)Math.sin((-Math.PI / 2) + Math.PI * (double)(i + 1) * (double)constR);
            float x2 = (float)Math.cos((Math.PI * 2) * (double)(j + 1) * (double)constS) * (float)Math.sin(Math.PI * (double)(i + 1) * (double)constR);
            float z2 = (float)Math.sin((Math.PI * 2) * (double)(j + 1) * (double)constS) * (float)Math.sin(Math.PI * (double)(i + 1) * (double)constR);
            float y3 = (float)Math.sin((-Math.PI / 2) + Math.PI * (double)i * (double)constR);
            float x3 = (float)Math.cos((Math.PI * 2) * (double)(j + 1) * (double)constS) * (float)Math.sin(Math.PI * (double)i * (double)constR);
            float z3 = (float)Math.sin((Math.PI * 2) * (double)(j + 1) * (double)constS) * (float)Math.sin(Math.PI * (double)i * (double)constR);
            builder.method_22918(mat, x0 * radius, y0 * radius, z0 * radius).method_22915(r, g, b, a);
            builder.method_22918(mat, x1 * radius, y1 * radius, z1 * radius).method_22915(r, g, b, a);
            builder.method_22918(mat, x2 * radius, y2 * radius, z2 * radius).method_22915(r, g, b, a);
            builder.method_22918(mat, x0 * radius, y0 * radius, z0 * radius).method_22915(r, g, b, a);
            builder.method_22918(mat, x2 * radius, y2 * radius, z2 * radius).method_22915(r, g, b, a);
            builder.method_22918(mat, x3 * radius, y3 * radius, z3 * radius).method_22915(r, g, b, a);
         }
      }
   }
}

package mchorse.bbs_mod.forms.renderers.utils;

import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4588;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class RecolorVertexConsumer implements class_4588 {
   public static Color newColor;
   protected class_4588 consumer;
   protected Color color;

   public static int tintPackedABGR(int color) {
      Color tint = newColor;
      if (tint == null) {
         return color;
      } else {
         int r = MathUtils.clamp((int)(tint.r * (float)(color & 0xFF)), 0, 255);
         int g = MathUtils.clamp((int)(tint.g * (float)(color >> 8 & 0xFF)), 0, 255);
         int b = MathUtils.clamp((int)(tint.b * (float)(color >> 16 & 0xFF)), 0, 255);
         int a = MathUtils.clamp((int)(tint.a * (float)(color >> 24 & 0xFF)), 0, 255);
         return a << 24 | b << 16 | g << 8 | r;
      }
   }

   public RecolorVertexConsumer(class_4588 consumer, Color color) {
      this.consumer = consumer;
      this.color = color;
   }

   public class_4588 method_22912(float x, float y, float z) {
      return this.consumer.method_22912(x, y, z);
   }

   public class_4588 method_22918(Matrix4f matrix, float x, float y, float z) {
      return this.consumer.method_22918(matrix, x, y, z);
   }

   public class_4588 method_1336(int red, int green, int blue, int alpha) {
      red = MathUtils.clamp((int)(this.color.r * (float)red), 0, 255);
      green = MathUtils.clamp((int)(this.color.g * (float)green), 0, 255);
      blue = MathUtils.clamp((int)(this.color.b * (float)blue), 0, 255);
      alpha = MathUtils.clamp((int)(this.color.a * (float)alpha), 0, 255);
      return this.consumer.method_1336(red, green, blue, alpha);
   }

   public class_4588 method_22913(float u, float v) {
      return this.consumer.method_22913(u, v);
   }

   public class_4588 method_60796(int u, int v) {
      return this.consumer.method_60796(u, v);
   }

   public class_4588 method_22921(int u, int v) {
      return this.consumer.method_22921(u, v);
   }

   public class_4588 method_22914(float x, float y, float z) {
      return this.consumer.method_22914(x, y, z);
   }
}

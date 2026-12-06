package mchorse.bbs_mod.utils.colors;

import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.StringUtils;

public class Color {
   public float r;
   public float g;
   public float b;
   public float a = 1.0F;

   public static Color rgb(int rgb) {
      return new Color().set(rgb, false);
   }

   public static Color rgba(int rgba) {
      return new Color().set(rgba);
   }

   public static Color white() {
      return new Color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public Color() {
   }

   public Color(float r, float g, float b) {
      this.r = r;
      this.g = g;
      this.b = b;
   }

   public Color(float r, float g, float b, float a) {
      this(r, g, b);
      this.a = a;
   }

   public Color set(float r, float g, float b) {
      return this.set(r, g, b, 1.0F);
   }

   public Color set(float r, float g, float b, float a) {
      this.r = r;
      this.g = g;
      this.b = b;
      this.a = a;
      return this;
   }

   public Color set(float value, int component) {
      switch (component) {
         case 1:
            this.r = value;
            break;
         case 2:
            this.g = value;
            break;
         case 3:
            this.b = value;
            break;
         default:
            this.a = value;
      }

      return this;
   }

   public Color set(int color) {
      return this.set(color, true);
   }

   public Color set(int color, boolean alpha) {
      float r = (float)(color >> 16 & 0xFF) / 255.0F;
      float g = (float)(color >> 8 & 0xFF) / 255.0F;
      float b = (float)(color & 0xFF) / 255.0F;
      float a = alpha ? (float)(color >> 24 & 0xFF) / 255.0F : 1.0F;
      this.set(r, g, b, a);
      return this;
   }

   public Color copy() {
      return new Color().copy(this);
   }

   public Color copy(Color color) {
      this.set(color.r, color.g, color.b, color.a);
      return this;
   }

   public int getARGBColor() {
      float r = MathUtils.clamp(this.r, 0.0F, 1.0F);
      float g = MathUtils.clamp(this.g, 0.0F, 1.0F);
      float b = MathUtils.clamp(this.b, 0.0F, 1.0F);
      float a = MathUtils.clamp(this.a, 0.0F, 1.0F);
      return (int)(a * 255.0F) << 24 | (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
   }

   public int getRGBColor() {
      return this.getARGBColor() & 16777215;
   }

   public String stringify() {
      return this.stringify(false);
   }

   public String stringify(boolean alpha) {
      return alpha
         ? "#" + StringUtils.leftPad(Integer.toHexString(this.getARGBColor()), 8, "0")
         : "#" + StringUtils.leftPad(Integer.toHexString(this.getRGBColor()), 6, "0");
   }

   public void mul(int color) {
      Color newColor = new Color().set(color, true);
      this.r = this.r * newColor.r;
      this.g = this.g * newColor.g;
      this.b = this.b * newColor.b;
      this.a = this.a * newColor.a;
   }

   public void mul(Color set) {
      this.r = this.r * set.r;
      this.g = this.g * set.g;
      this.b = this.b * set.b;
      this.a = this.a * set.a;
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof Color color ? color.getARGBColor() == this.getARGBColor() : super.equals(obj);
   }

   @Override
   public String toString() {
      int r = (int)(MathUtils.clamp(this.r, 0.0F, 1.0F) * 255.0F);
      int g = (int)(MathUtils.clamp(this.g, 0.0F, 1.0F) * 255.0F);
      int b = (int)(MathUtils.clamp(this.b, 0.0F, 1.0F) * 255.0F);
      int a = (int)(MathUtils.clamp(this.a, 0.0F, 1.0F) * 255.0F);
      return "rgba(" + r + ", " + g + ", " + b + ", " + a + ")";
   }
}

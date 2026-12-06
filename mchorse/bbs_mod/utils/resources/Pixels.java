package mchorse.bbs_mod.utils.resources;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import mchorse.bbs_mod.utils.IOUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.interps.Lerps;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public class Pixels {
   private ByteBuffer buffer;
   public final int width;
   public final int height;
   public final int bits;
   public Color color = new Color();

   public static Pixels fromPNGStream(InputStream stream) throws IOException {
      ByteBuffer image = IOUtils.readByteBuffer(stream, 8192);
      MemoryStack stack = MemoryStack.stackPush();

      ByteBuffer pixels;
      int w;
      int h;
      int bitsPerPixel;
      try {
         IntBuffer width = stack.mallocInt(1);
         IntBuffer height = stack.mallocInt(1);
         IntBuffer bits = stack.mallocInt(1);
         if (!STBImage.stbi_info_from_memory(image, width, height, bits)) {
            throw new RuntimeException("Failed to read image information: " + STBImage.stbi_failure_reason());
         }

         w = width.get(0);
         h = height.get(0);
         bitsPerPixel = bits.get(0);
         pixels = STBImage.stbi_load_from_memory(image, width, height, bits, 0);
         if (bitsPerPixel <= 2) {
            ByteBuffer newBuffer = MemoryUtil.memAlloc(w * h * 4);
            pixels.position(0);
            pixels.limit(pixels.capacity());
            int i = 0;

            for (int c = pixels.limit() / bitsPerPixel; i < c; i++) {
               byte g = pixels.get();
               byte a = bitsPerPixel == 1 ? -1 : pixels.get();
               newBuffer.put(g);
               newBuffer.put(g);
               newBuffer.put(g);
               newBuffer.put(a);
            }

            newBuffer.flip();
            MemoryUtil.memFree(pixels);
            pixels = newBuffer;
            bitsPerPixel = 4;
         }
      } catch (Throwable var16) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var15) {
               var16.addSuppressed(var15);
            }
         }

         throw var16;
      }

      if (stack != null) {
         stack.close();
      }

      MemoryUtil.memFree(image);
      return new Pixels(pixels, w, h, bitsPerPixel);
   }

   public static Pixels fromIntArray(int width, int height, int[] data) {
      Pixels pixels = fromSize(width, height);

      for (int x = 0; x < width; x++) {
         for (int y = 0; y < height; y++) {
            int i = x + y * width;
            pixels.setColor(x, y, Colors.COLOR.set(data[i]));
         }
      }

      return pixels;
   }

   public static Pixels fromSize(int w, int h) {
      ByteBuffer buffer = MemoryUtil.memAlloc(w * h * 4);
      buffer.position(0);
      int i = 0;

      for (int c = w * h; i < c; i++) {
         buffer.put((byte)0);
         buffer.put((byte)0);
         buffer.put((byte)0);
         buffer.put((byte)0);
      }

      return new Pixels(buffer, w, h);
   }

   public Pixels(ByteBuffer buffer, int w, int h) {
      this(buffer, w, h, 4);
   }

   public Pixels(ByteBuffer buffer, int w, int h, int bits) {
      this.buffer = buffer;
      this.width = w;
      this.height = h;
      this.bits = bits;
   }

   public ByteBuffer getBuffer() {
      return this.buffer;
   }

   public int toIndex(int x, int y) {
      return x + y * this.width;
   }

   public int toX(int index) {
      return index % this.width;
   }

   public int toY(int index) {
      return index / this.width;
   }

   public int getCount() {
      return this.width * this.height;
   }

   public Color getColor(int index) {
      if (index >= 0 && index < this.width * this.height) {
         this.buffer.position(index * this.bits);
         this.color.r = (float)(this.buffer.get() & 255) / 255.0F;
         this.color.g = (float)(this.buffer.get() & 255) / 255.0F;
         this.color.b = (float)(this.buffer.get() & 255) / 255.0F;
         this.color.a = this.bits == 4 ? (float)(this.buffer.get() & 255) / 255.0F : 1.0F;
         return this.color;
      } else {
         return null;
      }
   }

   public Color getColor(int x, int y) {
      return this.getColor(this.toIndex(x, y));
   }

   public void setColor(int index, Color color) {
      this.buffer.position(index * this.bits);
      this.buffer.put((byte)((int)(color.r * 255.0F)));
      this.buffer.put((byte)((int)(color.g * 255.0F)));
      this.buffer.put((byte)((int)(color.b * 255.0F)));
      if (this.bits == 4) {
         this.buffer.put((byte)((int)(color.a * 255.0F)));
      }
   }

   public void setColor(int x, int y, Color color) {
      this.setColor(this.toIndex(x, y), color);
   }

   public void draw(Pixels pixels, int x, int y) {
      this.draw(pixels, x, y, 1.0F);
   }

   public void draw(Pixels pixels, int x, int y, float opacity) {
      Color color = new Color();
      int i = Math.max(x, 0);

      for (int ic = Math.min(x + pixels.width, this.width); i < ic; i++) {
         int j = Math.max(y, 0);

         for (int jc = Math.min(y + pixels.height, this.height); j < jc; j++) {
            int px = i - x;
            int py = j - y;
            Color target = pixels.getColor(px, py);
            Color source = this.getColor(i, j);
            float targetAlpha = target.a * opacity;
            color.a = 1.0F - (1.0F - targetAlpha) * (1.0F - source.a);
            if (color.a > 0.0F) {
               color.r = target.r * targetAlpha / color.a + source.r * source.a * (1.0F - targetAlpha) / color.a;
               color.g = target.g * targetAlpha / color.a + source.g * source.a * (1.0F - targetAlpha) / color.a;
               color.b = target.b * targetAlpha / color.a + source.b * source.a * (1.0F - targetAlpha) / color.a;
            }

            this.setColor(i, j, color);
         }
      }
   }

   public void draw(Pixels pixels, int x, int y, int w, int h) {
      this.draw(pixels, x, y, w, h, 1.0F);
   }

   public void draw(Pixels pixels, int x, int y, int w, int h, float opacity) {
      Color color = new Color();
      int i = Math.max(x, 0);

      for (int ic = Math.min(x + w, this.width); i < ic; i++) {
         int j = Math.max(y, 0);

         for (int jc = Math.min(y + h, this.height); j < jc; j++) {
            float fx = (float)(i - x) / (float)w;
            float fy = (float)(j - y) / (float)h;
            int px = (int)((float)pixels.width * fx);
            int py = (int)((float)pixels.height * fy);
            Color target = pixels.getColor(px, py);
            Color source = this.getColor(i, j);
            float targetAlpha = target.a * opacity;
            color.a = 1.0F - (1.0F - targetAlpha) * (1.0F - source.a);
            if (color.a > 0.0F) {
               color.r = target.r * targetAlpha / color.a + source.r * source.a * (1.0F - targetAlpha) / color.a;
               color.g = target.g * targetAlpha / color.a + source.g * source.a * (1.0F - targetAlpha) / color.a;
               color.b = target.b * targetAlpha / color.a + source.b * source.a * (1.0F - targetAlpha) / color.a;
            }

            this.setColor(i, j, color);
         }
      }
   }

   public void drawRect(int x, int y, int w, int h, int c) {
      Color color = new Color().set(c);
      int i = Math.max(x, 0);

      for (int ic = Math.min(x + w, this.width); i < ic; i++) {
         int j = Math.max(y, 0);

         for (int jc = Math.min(y + h, this.height); j < jc; j++) {
            this.setColor(i, j, color);
         }
      }
   }

   public void drawPixels(Pixels source, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2) {
      int dirX = dx2 - dx1 < 0 ? -1 : 1;
      int dirY = dy2 - dy1 < 0 ? -1 : 1;
      if (dirX < 0) {
         dx1--;
         dx2--;
      }

      if (dirY < 0) {
         dy1--;
         dy2--;
      }

      for (int x = dx1; x != dx2; x += dirX) {
         for (int y = dy1; y != dy2; y += dirY) {
            float fx = (float)(x - dx1) / (float)(dx2 - dx1);
            float fy = (float)(y - dy1) / (float)(dy2 - dy1);
            int xx = (int)Lerps.lerp((float)sx1, (float)sx2, fx);
            int yy = (int)Lerps.lerp((float)sy1, (float)sy2, fy);
            Color color = source.getColor(xx, yy);
            if (color != null) {
               this.setColor(x, y, color);
            }
         }
      }
   }

   public int[] getARGB() {
      int[] colors = new int[this.width * this.height * 4];
      int i = 0;

      for (int c = this.getCount(); i < c; i++) {
         colors[i] = this.getColor(i).getARGBColor();
      }

      return colors;
   }

   public Pixels createCopy(int x, int y, int w, int h) {
      Pixels pixels = fromSize(w, h);
      if (x == 0 && w == this.width && this.bits == 4 && y >= 0 && y + h <= this.height) {
         long row = (long)w * 4L;
         MemoryUtil.memCopy(MemoryUtil.memAddress(this.buffer, 0) + (long)y * row, MemoryUtil.memAddress(pixels.buffer, 0), (long)h * row);
         return pixels;
      } else {
         for (int i = 0; i < w; i++) {
            for (int j = 0; j < h; j++) {
               Color color = this.getColor(x + i, y + j);
               if (color != null) {
                  pixels.setColor(i, j, color);
               }
            }
         }

         return pixels;
      }
   }

   public void rewindBuffer() {
      if (this.buffer != null) {
         this.buffer.position(0);
         this.buffer.limit(this.buffer.capacity());
      }
   }

   public void delete() {
      MemoryUtil.memFree(this.buffer);
      this.buffer = null;
   }
}

package mchorse.bbs_mod.ui.dashboard.textures.data;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.resources.Pixels;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TextureLayer {
   public String name;
   public Pixels pixels;
   public Texture texture;
   public boolean visible = true;
   public float opacity = 1.0F;
   public int offsetX;
   public int offsetY;
   private final List<Texture> bands = new ArrayList<>();
   private int bandHeight;
   private static int maxBandHeight;

   public static int maxBandHeight() {
      if (maxBandHeight <= 0) {
         maxBandHeight = Math.max(1, GL11.glGetInteger(3379) / 2);
      }

      return maxBandHeight;
   }

   public TextureLayer(String name, Pixels pixels) {
      this.name = name;
      this.pixels = pixels;
      this.updateTexture();
   }

   public int width() {
      return this.pixels == null ? 0 : this.pixels.width;
   }

   public int height() {
      return this.pixels == null ? 0 : this.pixels.height;
   }

   public void updateTexture() {
      if (this.pixels != null) {
         int height = Math.min(this.pixels.height, maxBandHeight());
         int count = Math.max(1, (this.pixels.height + height - 1) / height);
         this.bandHeight = height;

         while (this.bands.size() > count) {
            this.bands.remove(this.bands.size() - 1).delete();
         }

         while (this.bands.size() < count) {
            Texture band = new Texture();
            band.setFilter(9728);
            this.bands.add(band);
         }

         ByteBuffer buffer = this.pixels.getBuffer();

         for (int i = 0; i < count; i++) {
            Texture band = this.bands.get(i);
            int top = i * height;
            int rows = Math.min(height, this.pixels.height - top);
            buffer.limit(buffer.capacity());
            buffer.position(top * this.pixels.width * this.pixels.bits);
            band.bind();
            band.uploadTexture(band.target, 0, this.pixels.width, rows, buffer);
         }

         this.pixels.rewindBuffer();
         this.texture = count == 1 ? this.bands.get(0) : null;
      }
   }

   public void draw(Batcher2D batcher, int color, float x, float y, float w, float h, int x1, int y1, int x2, int y2) {
      if (!this.bands.isEmpty() && x2 > x1 && y2 > y1) {
         float scale = h / (float)(y2 - y1);
         int last = Math.min(this.bands.size() - 1, (y2 - 1) / this.bandHeight);

         for (int i = Math.max(0, y1 / this.bandHeight); i <= last; i++) {
            Texture band = this.bands.get(i);
            int top = i * this.bandHeight;
            int by1 = Math.max(y1, top);
            int by2 = Math.min(y2, top + band.height);
            if (by2 > by1) {
               batcher.texturedBox(
                  band,
                  color,
                  x,
                  y + (float)(by1 - y1) * scale,
                  w,
                  (float)(by2 - by1) * scale,
                  (float)x1,
                  (float)(by1 - top),
                  (float)x2,
                  (float)(by2 - top),
                  band.width,
                  band.height
               );
            }
         }
      }
   }

   public void delete() {
      if (this.pixels != null) {
         this.pixels.delete();
      }

      for (Texture band : this.bands) {
         band.delete();
      }

      this.bands.clear();
      this.texture = null;
   }
}

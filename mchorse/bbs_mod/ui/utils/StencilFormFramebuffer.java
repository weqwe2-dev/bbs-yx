package mchorse.bbs_mod.ui.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.graphics.Framebuffer;
import mchorse.bbs_mod.graphics.Renderbuffer;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_284;
import net.minecraft.class_5944;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class StencilFormFramebuffer {
   private Framebuffer framebuffer;
   private int index;
   private Map<Integer, Pair<Form, String>> indexMap = new HashMap<>();
   private FloatBuffer pickBuffer;

   public Framebuffer getFramebuffer() {
      return this.framebuffer;
   }

   public void renderPreview(UIContext context, Area area) {
      this.renderPreview(context, area, this.getIndex());
   }

   public void renderPreview(UIContext context, Area area, int index) {
      Texture texture = this.getFramebuffer().getMainTexture();
      class_5944 program = BBSShaders.getPickerPreviewProgram();
      class_284 target = program.method_34582("Target");
      if (target != null) {
         target.method_35649(index);
      }

      class_284 highlight = program.method_34582("HighlightColor");
      if (highlight != null) {
         int color = BBSSettings.stencilHighlightColor.get();
         highlight.method_35657(Colors.getR(color), Colors.getG(color), Colors.getB(color), Colors.getA(color));
      }

      RenderSystem.enableBlend();
      context.batcher
         .texturedBox(
            BBSShaders::getPickerPreviewProgram,
            texture.id,
            -1,
            (float)area.x,
            (float)area.y,
            (float)area.w,
            (float)area.h,
            0.0F,
            (float)texture.height,
            (float)texture.width,
            0.0F,
            texture.width,
            texture.height
         );
   }

   public int getIndex() {
      return this.index;
   }

   public Pair<Form, String> getPicked() {
      return this.indexMap.get(this.index);
   }

   public int indexOf(Form form, String bone) {
      for (Entry<Integer, Pair<Form, String>> entry : this.indexMap.entrySet()) {
         Pair<Form, String> pair = entry.getValue();
         if (pair.a == form && pair.b.equals(bone)) {
            return entry.getKey();
         }
      }

      return 0;
   }

   public void setup(Link id) {
      if (this.framebuffer == null) {
         this.framebuffer = BBSModClient.getFramebuffers().getFramebuffer(id, framebuffer -> {
            Texture texture = new Texture();
            texture.setSize(2, 2);
            texture.setFilter(9728);
            texture.setWrap(33071);
            Renderbuffer renderbuffer = new Renderbuffer();
            renderbuffer.resize(2, 2);
            framebuffer.deleteTextures().attach(texture, 36064);
            framebuffer.attach(renderbuffer);
            framebuffer.unbind();
         });
      }
   }

   public void resizeGUI(int w, int h) {
      float scale = BBSModClient.getGUIScale();
      this.resize(Math.round((float)w * scale), Math.round((float)h * scale));
   }

   public void resize(int w, int h) {
      if (this.framebuffer != null) {
         this.framebuffer.resize(w, h);
      }
   }

   public void apply() {
      this.framebuffer.applyClear();
   }

   public void pickGUI(UIContext context, Area area) {
      this.pickGUI(context.mouseX - area.x, area.h - context.mouseY + area.y);
   }

   public void pickGUI(UIContext context, Area area, int radius, int handleMax) {
      float scale = BBSModClient.getGUIScale();
      int x = Math.round((float)(context.mouseX - area.x) * scale);
      int y = Math.round((float)(area.h - context.mouseY + area.y) * scale);
      this.pick(x, y, Math.round((float)radius * scale), handleMax);
   }

   public void pickGUI(int x, int y) {
      float scale = BBSModClient.getGUIScale();
      this.pick(Math.round((float)x * scale), Math.round((float)y * scale));
   }

   public void pick(int x, int y) {
      MemoryStack stack = MemoryStack.stackPush();

      try {
         FloatBuffer floats = stack.mallocFloat(4);
         GL11.glReadPixels(x, y, 1, 1, 6408, 5126, floats);
         int r = (int)(floats.get() * 255.0F);
         int g = (int)(floats.get() * 255.0F);
         int b = (int)(floats.get() * 255.0F);
         int a = (int)(floats.get() * 255.0F);
         this.index = (float)a < 1.0F ? 0 : r | g << 8 | b << 16;
      } catch (Throwable var10) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }
         }

         throw var10;
      }

      if (stack != null) {
         stack.close();
      }
   }

   public void pick(int x, int y, int radius, int handleMax) {
      if (radius > 0 && this.framebuffer != null) {
         Texture texture = this.framebuffer.getMainTexture();
         int x0 = Math.max(0, x - radius);
         int y0 = Math.max(0, y - radius);
         int x1 = Math.min(texture.width - 1, x + radius);
         int y1 = Math.min(texture.height - 1, y + radius);
         int w = x1 - x0 + 1;
         int h = y1 - y0 + 1;
         if (w > 0 && h > 0) {
            int needed = w * h * 4;
            if (this.pickBuffer == null || this.pickBuffer.capacity() < needed) {
               this.pickBuffer = BufferUtils.createFloatBuffer(needed);
            }

            FloatBuffer floats = this.pickBuffer;
            floats.clear();
            GL11.glReadPixels(x0, y0, w, h, 6408, 5126, floats);
            int centerId = 0;
            int nearestHandle = 0;
            long nearestDist = Long.MAX_VALUE;
            long radiusSq = (long)radius * (long)radius;

            for (int py = 0; py < h; py++) {
               for (int px = 0; px < w; px++) {
                  int base = (py * w + px) * 4;
                  if ((int)(floats.get(base + 3) * 255.0F) >= 1) {
                     int id = (int)(floats.get(base) * 255.0F) | (int)(floats.get(base + 1) * 255.0F) << 8 | (int)(floats.get(base + 2) * 255.0F) << 16;
                     int fx = x0 + px;
                     int fy = y0 + py;
                     if (fx == x && fy == y) {
                        centerId = id;
                     }

                     if (id >= 1 && id <= handleMax) {
                        long dx = (long)(fx - x);
                        long dy = (long)(fy - y);
                        long dist = dx * dx + dy * dy;
                        if (dist <= radiusSq && dist < nearestDist) {
                           nearestDist = dist;
                           nearestHandle = id;
                        }
                     }
                  }
               }
            }

            this.index = nearestHandle != 0 ? nearestHandle : centerId;
         } else {
            this.index = 0;
         }
      } else {
         this.pick(x, y);
      }
   }

   public void unbind(StencilMap map) {
      this.unbind();
      this.indexMap.clear();
      this.indexMap.putAll(map.indexMap);
   }

   public void unbind() {
      this.framebuffer.unbind();
   }

   public void clearPicking() {
      this.index = 0;
      this.indexMap.clear();
   }

   public void clearIndex() {
      this.index = 0;
   }

   public boolean hasPicked() {
      return this.index > 0;
   }
}

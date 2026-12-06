package mchorse.bbs_mod.graphics;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import mchorse.bbs_mod.graphics.texture.Texture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL30;

@Environment(EnvType.CLIENT)
public class FramebufferPool {
   private static final int MAX_IDLE_BUFFERS = 8;
   private static final long MAX_IDLE_BYTES = 134217728L;
   private final Set<Framebuffer> idle = new LinkedHashSet<>();
   private final Set<Framebuffer> active = new HashSet<>();
   private long idleBytes;

   private static long getBytes(Framebuffer framebuffer) {
      Texture texture = framebuffer.getMainTexture();
      return (long)texture.width * (long)texture.height * 8L;
   }

   private static Framebuffer create(int width, int height) {
      int previousDraw = GL30.glGetInteger(36006);
      int previousRead = GL30.glGetInteger(36010);
      Framebuffer framebuffer = new Framebuffer();

      Framebuffer var7;
      try {
         Texture texture = new Texture();
         texture.setSize(width, height);
         texture.setFilter(9728);
         texture.setWrap(33071);
         texture.setParameter(33085, 0);
         Renderbuffer renderbuffer = new Renderbuffer();
         renderbuffer.resize(width, height);
         framebuffer.deleteTextures().attach(texture, 36064);
         framebuffer.attach(renderbuffer);
         var7 = framebuffer;
      } catch (Error | RuntimeException var11) {
         framebuffer.delete();
         throw var11;
      } finally {
         GL30.glBindFramebuffer(36009, previousDraw);
         GL30.glBindFramebuffer(36008, previousRead);
      }

      return var7;
   }

   public Framebuffer get(int width, int height) {
      Iterator<Framebuffer> iterator = this.idle.iterator();

      while (iterator.hasNext()) {
         Framebuffer framebuffer = iterator.next();
         Texture texture = framebuffer.getMainTexture();
         if (texture.width == width && texture.height == height) {
            iterator.remove();
            this.idleBytes = this.idleBytes - getBytes(framebuffer);
            this.active.add(framebuffer);
            return framebuffer;
         }
      }

      Framebuffer framebuffer = create(width, height);
      this.active.add(framebuffer);
      return framebuffer;
   }

   public void release(Framebuffer framebuffer) {
      if (this.active.remove(framebuffer)) {
         this.idle.add(framebuffer);
         this.idleBytes = this.idleBytes + getBytes(framebuffer);
         Iterator<Framebuffer> iterator = this.idle.iterator();

         while (this.idle.size() > 8 || this.idleBytes > 134217728L) {
            Framebuffer oldest = iterator.next();
            iterator.remove();
            this.idleBytes = this.idleBytes - getBytes(oldest);
            oldest.delete();
         }
      }
   }

   public void delete() {
      for (Framebuffer framebuffer : this.idle) {
         framebuffer.delete();
      }

      for (Framebuffer framebuffer : this.active) {
         framebuffer.delete();
      }

      this.idle.clear();
      this.active.clear();
      this.idleBytes = 0L;
   }
}

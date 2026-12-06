package mchorse.bbs_mod.graphics;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL30;

@Environment(EnvType.CLIENT)
public class Renderbuffer {
   public int id = GL30.glGenRenderbuffers();
   public final int target;
   public final int storage;

   public Renderbuffer() {
      this(33306, 35056);
   }

   public Renderbuffer(int target, int storage) {
      this.target = target;
      this.storage = storage;
   }

   public void bind() {
      GL30.glBindRenderbuffer(36161, this.id);
   }

   public void unbind() {
      GL30.glBindRenderbuffer(36161, 0);
   }

   public void delete() {
      if (this.id >= 0) {
         GL30.glDeleteRenderbuffers(this.id);
         this.id = -1;
      }
   }

   public void resize(int width, int height) {
      this.bind();
      GL30.glRenderbufferStorage(36161, this.storage, width, height);
   }
}

package mchorse.bbs_mod.graphics;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.graphics.texture.Texture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

@Environment(EnvType.CLIENT)
public class Framebuffer {
   private static final float[] CLEAR_COLOR = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
   private static final float[] CLEAR_DEPTH = new float[]{1.0F};
   public int id;
   public List<Texture> textures = new ArrayList<>();
   public final List<Renderbuffer> renderbuffers = new ArrayList<>();
   private boolean deleteTextures;
   private boolean advancedClearing;

   public Framebuffer() {
      this.id = GL30.glGenFramebuffers();
   }

   public Framebuffer enableAdvancedClearing() {
      this.advancedClearing = true;
      return this;
   }

   public Framebuffer deleteTextures() {
      this.deleteTextures = true;
      return this;
   }

   public Texture getMainTexture() {
      return this.textures.get(0);
   }

   public Framebuffer attach(Texture texture, int attachment) {
      this.textures.add(texture);
      this.bind();
      texture.bind();
      GL30.glFramebufferTexture2D(36160, attachment, texture.target, texture.id, 0);
      return this;
   }

   public void attach(Renderbuffer renderbuffer) {
      this.renderbuffers.add(renderbuffer);
      renderbuffer.bind();
      GL30.glFramebufferRenderbuffer(36160, renderbuffer.target, 36161, renderbuffer.id);
   }

   public void attachments(int count) {
      int[] attachments = new int[count];

      for (int i = 0; i < count; i++) {
         attachments[i] = 36064 + i;
      }

      this.attachments(attachments);
   }

   public void attachments(int... attachments) {
      GL30.glDrawBuffers(attachments);
   }

   public void applyClear() {
      this.apply();
      this.clear();
   }

   public void apply() {
      Texture texture = this.getMainTexture();
      RenderSystem.viewport(0, 0, texture.width, texture.height);
      this.bind();
   }

   public void clear() {
      if (this.advancedClearing) {
         int i = 0;

         for (Texture texture : this.textures) {
            if (texture.getFormat().isColor()) {
               if (texture.isClearable()) {
                  GL30.glClearBufferfv(6144, i, CLEAR_COLOR);
               }

               i++;
            } else if (texture.isClearable()) {
               GL30.glClearBufferfv(6145, 0, CLEAR_DEPTH);
            }
         }
      } else {
         GL11.glClear(16640);
      }
   }

   public void bind() {
      GL30.glBindFramebuffer(36160, this.id);
   }

   public void unbind() {
      GL30.glBindFramebuffer(36160, 0);
   }

   public void resize(int w, int h) {
      for (Texture texture : this.textures) {
         texture.bind();
         texture.setSize(w, h);
      }

      for (Renderbuffer renderbuffer : this.renderbuffers) {
         renderbuffer.bind();
         renderbuffer.resize(w, h);
         renderbuffer.unbind();
      }
   }

   public void delete() {
      GL30.glDeleteFramebuffers(this.id);
      if (this.deleteTextures) {
         for (Texture texture : this.textures) {
            texture.delete();
         }

         this.textures.clear();
      }

      for (Renderbuffer renderbuffer : this.renderbuffers) {
         renderbuffer.delete();
      }

      this.renderbuffers.clear();
   }
}

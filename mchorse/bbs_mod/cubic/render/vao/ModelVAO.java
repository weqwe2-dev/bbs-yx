package mchorse.bbs_mod.cubic.render.vao;

import mchorse.bbs_mod.client.BBSRendering;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_290;
import net.minecraft.class_293;
import org.lwjgl.opengl.GL30;

@Environment(EnvType.CLIENT)
public class ModelVAO implements IModelVAO {
   private int vao;
   private int vao2;
   private int count;

   public ModelVAO(ModelVAOData data) {
      int currentVAO = GL30.glGetInteger(34229);
      this.upload(data);
      GL30.glBindVertexArray(currentVAO);
   }

   public void delete() {
      GL30.glDeleteVertexArrays(this.vao);
      GL30.glDeleteVertexArrays(this.vao2);
   }

   public void upload(ModelVAOData data) {
      this.vao = GL30.glGenVertexArrays();
      this.vao2 = GL30.glGenVertexArrays();
      GL30.glBindVertexArray(this.vao);
      int vertexBuffer = GL30.glGenBuffers();
      int normalBuffer = GL30.glGenBuffers();
      int tangentsBuffer = GL30.glGenBuffers();
      int texCoordBuffer = GL30.glGenBuffers();
      int midTexCoordBuffer = GL30.glGenBuffers();
      GL30.glBindBuffer(34962, vertexBuffer);
      GL30.glBufferData(34962, data.vertices(), 35044);
      GL30.glVertexAttribPointer(0, 3, 5126, false, 0, 0L);
      GL30.glBindBuffer(34962, normalBuffer);
      GL30.glBufferData(34962, data.normals(), 35044);
      GL30.glVertexAttribPointer(5, 3, 5126, false, 0, 0L);
      GL30.glBindBuffer(34962, texCoordBuffer);
      GL30.glBufferData(34962, data.texCoords(), 35044);
      GL30.glVertexAttribPointer(2, 2, 5126, false, 0, 0L);
      GL30.glBindBuffer(34962, tangentsBuffer);
      GL30.glBufferData(34962, data.tangents(), 35044);
      GL30.glVertexAttribPointer(9, 4, 5126, false, 0, 0L);
      GL30.glBindBuffer(34962, midTexCoordBuffer);
      GL30.glBufferData(34962, data.texCoords(), 35044);
      GL30.glVertexAttribPointer(8, 2, 5126, false, 0, 0L);
      GL30.glEnableVertexAttribArray(0);
      GL30.glEnableVertexAttribArray(2);
      GL30.glEnableVertexAttribArray(5);
      GL30.glDisableVertexAttribArray(1);
      GL30.glDisableVertexAttribArray(3);
      GL30.glDisableVertexAttribArray(4);
      GL30.glDisableVertexAttribArray(9);
      GL30.glDisableVertexAttribArray(8);
      GL30.glBindVertexArray(this.vao2);
      GL30.glBindBuffer(34962, vertexBuffer);
      GL30.glVertexAttribPointer(0, 3, 5126, false, 0, 0L);
      GL30.glBindBuffer(34962, texCoordBuffer);
      GL30.glVertexAttribPointer(1, 2, 5126, false, 0, 0L);
      GL30.glEnableVertexAttribArray(0);
      GL30.glEnableVertexAttribArray(1);
      GL30.glDisableVertexAttribArray(2);
      GL30.glDisableVertexAttribArray(3);
      this.count = data.vertices().length / 3;
   }

   @Override
   public void render(class_293 format, float r, float g, float b, float a, int light, int overlay) {
      boolean hasShaders = isShadersEnabled();
      int vao = !hasShaders && format != class_290.field_1580 ? this.vao2 : this.vao;
      GL30.glBindVertexArray(vao);
      if (vao == this.vao) {
         GL30.glVertexAttrib4f(1, r, g, b, a);
         GL30.glVertexAttribI2i(3, overlay & 65535, overlay >> 16 & 65535);
         GL30.glVertexAttribI2i(4, light & 65535, light >> 16 & 65535);
      } else {
         GL30.glVertexAttribI2i(2, light & 65535, light >> 16 & 65535);
         GL30.glVertexAttrib4f(3, r, g, b, a);
      }

      if (hasShaders) {
         GL30.glEnableVertexAttribArray(8);
      } else {
         GL30.glDisableVertexAttribArray(8);
      }

      if (hasShaders) {
         GL30.glEnableVertexAttribArray(9);
      } else {
         GL30.glDisableVertexAttribArray(9);
      }

      GL30.glDrawArrays(4, 0, this.count);
      GL30.glBindVertexArray(0);
   }

   public static boolean isShadersEnabled() {
      return BBSRendering.isIrisShadersEnabled();
   }
}

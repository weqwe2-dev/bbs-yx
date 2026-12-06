package mchorse.bbs_mod.cubic.render.vao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import mchorse.bbs_mod.bobj.BOBJArmature;
import mchorse.bbs_mod.bobj.BOBJBone;
import mchorse.bbs_mod.bobj.BOBJLoader;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.joml.Matrices;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_5944;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;

@Environment(EnvType.CLIENT)
public class BOBJModelVAO {
   public BOBJLoader.CompiledData data;
   public BOBJArmature armature;
   private int vao;
   private int count;
   private List<int[]> visibleRanges;
   public int vertexBuffer;
   public int normalBuffer;
   public int lightBuffer;
   public int texCoordBuffer;
   public int tangentBuffer;
   public int midTextureBuffer;
   private float[] tmpVertices;
   private float[] tmpNormals;
   private int[] tmpLight;
   private float[] tmpTangents;
   private int uploadCount;
   private static final long NO_KEY = Long.MIN_VALUE;
   private long uploadedKey = Long.MIN_VALUE;
   private int uploadedMode = -1;

   public BOBJModelVAO(BOBJLoader.CompiledData data) {
      this.data = data;
      this.armature = this.data.mesh.armature;
      this.initBuffers();
   }

   private void initBuffers() {
      this.vao = GL30.glGenVertexArrays();
      GL30.glBindVertexArray(this.vao);
      this.vertexBuffer = GL30.glGenBuffers();
      this.normalBuffer = GL30.glGenBuffers();
      this.lightBuffer = GL30.glGenBuffers();
      this.texCoordBuffer = GL30.glGenBuffers();
      this.tangentBuffer = GL30.glGenBuffers();
      this.midTextureBuffer = GL30.glGenBuffers();
      this.count = this.data.normData.length / 3;
      this.tmpVertices = new float[this.data.posData.length];
      this.tmpNormals = new float[this.data.normData.length];
      this.tmpLight = new int[this.data.posData.length];
      this.tmpTangents = new float[this.count * 4];
      GL30.glBindBuffer(34962, this.vertexBuffer);
      GL30.glBufferData(34962, this.data.posData, 35048);
      GL30.glVertexAttribPointer(0, 3, 5126, false, 0, 0L);
      GL30.glBindBuffer(34962, this.normalBuffer);
      GL30.glBufferData(34962, this.data.normData, 35048);
      GL30.glVertexAttribPointer(5, 3, 5126, false, 0, 0L);
      GL30.glBindBuffer(34962, this.lightBuffer);
      GL30.glBufferData(34962, this.tmpLight, 35048);
      GL30.glVertexAttribIPointer(4, 2, 5124, 0, 0L);
      GL30.glBindBuffer(34962, this.texCoordBuffer);
      GL30.glBufferData(34962, this.data.texData, 35044);
      GL30.glVertexAttribPointer(2, 2, 5126, false, 0, 0L);
      GL30.glBindBuffer(34962, this.tangentBuffer);
      GL30.glBufferData(34962, this.tmpTangents, 35044);
      GL30.glVertexAttribPointer(9, 4, 5126, false, 0, 0L);
      GL30.glBindBuffer(34962, this.texCoordBuffer);
      GL30.glBufferData(34962, this.data.texData, 35044);
      GL30.glVertexAttribPointer(8, 2, 5126, false, 0, 0L);
   }

   public void delete() {
      GL30.glDeleteVertexArrays(this.vao);
      GL15.glDeleteBuffers(this.vertexBuffer);
      GL15.glDeleteBuffers(this.normalBuffer);
      GL15.glDeleteBuffers(this.lightBuffer);
      GL15.glDeleteBuffers(this.texCoordBuffer);
      GL15.glDeleteBuffers(this.tangentBuffer);
      GL15.glDeleteBuffers(this.midTextureBuffer);
   }

   public int getUploadCount() {
      return this.uploadCount;
   }

   public Matrix4f[] snapshotArmature() {
      Matrix4f[] matrices = this.armature.matrices;
      Matrix4f[] snapshot = new Matrix4f[matrices.length];

      for (int i = 0; i < matrices.length; i++) {
         snapshot[i] = matrices[i] == null ? null : new Matrix4f(matrices[i]);
      }

      return snapshot;
   }

   public boolean[] snapshotVisibility() {
      boolean[] visible = null;

      for (int i = 0; i < this.armature.orderedBones.size(); i++) {
         if (!this.armature.orderedBones.get(i).visible) {
            if (visible == null) {
               visible = new boolean[this.armature.orderedBones.size()];
               Arrays.fill(visible, true);
            }

            visible[i] = false;
         }
      }

      return visible;
   }

   public static long armatureKey(BOBJArmature armature) {
      long key = 1469598103934665603L;

      for (Matrix4f matrix : armature.matrices) {
         key = key * 31L + (long)(matrix == null ? 0 : matrix.hashCode());
      }

      for (BOBJBone bone : armature.orderedBones) {
         key = key * 31L + (long)(bone.visible ? 1 : 0);
      }

      return key;
   }

   public void updateMesh(StencilMap stencilMap) {
      this.updateMesh(stencilMap, armatureKey(this.armature));
   }

   public void updateMesh(StencilMap stencilMap, long key) {
      int mode = (stencilMap == null ? 0 : (stencilMap.increment ? 2 : 1)) | (BBSRendering.isIrisShadersEnabled() ? 4 : 0);
      if (key != Long.MIN_VALUE && key == this.uploadedKey && mode == this.uploadedMode) {
         BBSProfiler.count(BBSProfiler.Section.BOBJ_SKINS_SKIPPED);
      } else {
         this.updateMesh(stencilMap, this.armature.matrices);
         this.uploadedKey = key;
         this.uploadedMode = mode;
      }
   }

   public void updateMesh(StencilMap stencilMap, Matrix4f[] matrices) {
      this.updateMesh(stencilMap, matrices, this.snapshotVisibility());
   }

   public void updateMesh(StencilMap stencilMap, Matrix4f[] matrices, boolean[] visible) {
      this.uploadedKey = Long.MIN_VALUE;
      this.updateVisibleRanges(visible);
      BBSProfiler.count(BBSProfiler.Section.BOBJ_SKINS);
      Vector4f sum = new Vector4f();
      Vector4f result = new Vector4f(0.0F, 0.0F, 0.0F, 0.0F);
      Vector3f sumNormal = new Vector3f();
      Vector3f resultNormal = new Vector3f();
      float[] oldVertices = this.data.posData;
      float[] newVertices = this.tmpVertices;
      float[] oldNormals = this.data.normData;
      float[] newNormals = this.tmpNormals;
      int i = 0;

      for (int c = this.count; i < c; i++) {
         int count = 0;
         float maxWeight = -1.0F;
         int lightBone = -1;

         for (int w = 0; w < 4; w++) {
            float weight = this.data.weightData[i * 4 + w];
            if (weight > 0.0F) {
               int index = this.data.boneIndexData[i * 4 + w];
               sum.set(oldVertices[i * 3], oldVertices[i * 3 + 1], oldVertices[i * 3 + 2], 1.0F);
               matrices[index].transform(sum);
               result.add(sum.mul(weight));
               sumNormal.set(oldNormals[i * 3], oldNormals[i * 3 + 1], oldNormals[i * 3 + 2]);
               Matrices.TEMP_3F.set(matrices[index]).transform(sumNormal);
               resultNormal.add(sumNormal.mul(weight));
               count++;
               if (weight > maxWeight) {
                  lightBone = index;
                  maxWeight = weight;
               }
            }
         }

         if (count == 0) {
            result.set(oldVertices[i * 3], oldVertices[i * 3 + 1], oldVertices[i * 3 + 2], 1.0F);
            resultNormal.set(oldNormals[i * 3], oldNormals[i * 3 + 1], oldNormals[i * 3 + 2]);
         }

         result.x = result.x / result.w;
         result.y = result.y / result.w;
         result.z = result.z / result.w;
         newVertices[i * 3] = result.x;
         newVertices[i * 3 + 1] = result.y;
         newVertices[i * 3 + 2] = result.z;
         newNormals[i * 3] = resultNormal.x;
         newNormals[i * 3 + 1] = resultNormal.y;
         newNormals[i * 3 + 2] = resultNormal.z;
         result.set(0.0F, 0.0F, 0.0F, 0.0F);
         resultNormal.set(0.0F, 0.0F, 0.0F);
         if (stencilMap != null) {
            this.tmpLight[i * 2] = Math.max(0, stencilMap.increment ? lightBone : 0);
            this.tmpLight[i * 2 + 1] = 0;
         }
      }

      this.processData(newVertices, newNormals, matrices);
      this.uploadCount++;
      GL15.glBindBuffer(34962, this.vertexBuffer);
      GL15.glBufferData(34962, newVertices, 35048);
      GL15.glBindBuffer(34962, this.normalBuffer);
      GL15.glBufferData(34962, newNormals, 35048);
      if (BBSRendering.isIrisShadersEnabled()) {
         BBSRendering.calculateTangents(this.tmpTangents, newVertices, newNormals, this.data.texData);
         GL15.glBindBuffer(34962, this.tangentBuffer);
         GL15.glBufferData(34962, this.tmpTangents, 35048);
      }

      if (stencilMap != null) {
         GL15.glBindBuffer(34962, this.lightBuffer);
         GL15.glBufferData(34962, this.tmpLight, 35048);
      }
   }

   private void updateVisibleRanges(boolean[] visible) {
      this.visibleRanges = null;
      if (visible != null) {
         this.visibleRanges = new ArrayList<>();
         int start = 0;

         for (int i = 0; i < this.count; i += 3) {
            boolean shown = true;

            for (int w = i * 4; w < (i + 3) * 4 && shown; w++) {
               if (this.data.weightData[w] > 0.0F && !visible[this.data.boneIndexData[w]]) {
                  shown = false;
               }
            }

            if (!shown) {
               if (start < i) {
                  this.visibleRanges.add(new int[]{start, i - start});
               }

               start = i + 3;
            }
         }

         if (start < this.count) {
            this.visibleRanges.add(new int[]{start, this.count - start});
         }
      }
   }

   protected void processData(float[] newVertices, float[] newNormals, Matrix4f[] matrices) {
   }

   public void render(class_5944 shader, class_4587 stack, float r, float g, float b, float a, StencilMap stencilMap, int light, int overlay) {
      this.render(shader, ModelVAORenderer.captureModelView(stack), stack.method_23760().method_23762(), r, g, b, a, stencilMap, light, overlay);
   }

   public void render(
      class_5944 shader, Matrix4f modelView, Matrix3f normalMat, float r, float g, float b, float a, StencilMap stencilMap, int light, int overlay
   ) {
      boolean hasShaders = BBSRendering.isIrisShadersEnabled();
      GL30.glVertexAttrib4f(1, r, g, b, a);
      GL30.glVertexAttribI2i(3, overlay & 65535, overlay >> 16 & 65535);
      GL30.glVertexAttribI2i(4, light & 65535, light >> 16 & 65535);
      int currentVAO = GL30.glGetInteger(34229);
      int currentElementArrayBuffer = GL30.glGetInteger(34965);
      ModelVAORenderer.setupUniforms(shader, modelView, normalMat);
      shader.method_34586();
      GL30.glBindVertexArray(this.vao);
      GL30.glEnableVertexAttribArray(0);
      GL30.glEnableVertexAttribArray(2);
      GL30.glEnableVertexAttribArray(5);
      if (stencilMap != null) {
         GL30.glEnableVertexAttribArray(4);
      }

      if (hasShaders) {
         GL30.glEnableVertexAttribArray(9);
      }

      if (hasShaders) {
         GL30.glEnableVertexAttribArray(8);
      }

      if (this.visibleRanges == null) {
         GL30.glDrawArrays(4, 0, this.count);
      } else {
         for (int[] range : this.visibleRanges) {
            GL30.glDrawArrays(4, range[0], range[1]);
         }
      }

      GL30.glDisableVertexAttribArray(0);
      GL30.glDisableVertexAttribArray(2);
      GL30.glDisableVertexAttribArray(5);
      if (stencilMap != null) {
         GL30.glDisableVertexAttribArray(4);
      }

      if (hasShaders) {
         GL30.glDisableVertexAttribArray(9);
      }

      if (hasShaders) {
         GL30.glDisableVertexAttribArray(8);
      }

      shader.method_34585();
      GL30.glBindVertexArray(currentVAO);
      GL30.glBindBuffer(34963, currentElementArrayBuffer);
   }
}

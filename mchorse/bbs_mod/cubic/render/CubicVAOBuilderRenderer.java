package mchorse.bbs_mod.cubic.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelCube;
import mchorse.bbs_mod.cubic.data.model.ModelData;
import mchorse.bbs_mod.cubic.data.model.ModelGroup;
import mchorse.bbs_mod.cubic.data.model.ModelMesh;
import mchorse.bbs_mod.cubic.data.model.ModelQuad;
import mchorse.bbs_mod.cubic.data.model.ModelVertex;
import mchorse.bbs_mod.cubic.render.vao.ModelVAO;
import mchorse.bbs_mod.cubic.render.vao.ModelVAOData;
import mchorse.bbs_mod.utils.CollectionUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287;
import net.minecraft.class_4587;
import org.joml.Vector2f;
import org.joml.Vector2fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class CubicVAOBuilderRenderer implements ICubicRenderer {
   private static final Vector3f v1 = new Vector3f();
   private static final Vector3f v2 = new Vector3f();
   private static final Vector3f v3 = new Vector3f();
   private static final Vector3f n1 = new Vector3f();
   private static final Vector3f n2 = new Vector3f();
   private static final Vector3f n3 = new Vector3f();
   private static final Vector2f u1 = new Vector2f();
   private static final Vector2f u2 = new Vector2f();
   private static final Vector2f u3 = new Vector2f();
   private Map<ModelGroup, Map<String, ModelVAO>> model;
   private ModelVertex modelVertex = new ModelVertex();
   private Vector3f normal = new Vector3f();
   private Vector4f vertex = new Vector4f();

   public CubicVAOBuilderRenderer(Map<ModelGroup, Map<String, ModelVAO>> model) {
      this.model = model;
   }

   @Override
   public void applyGroupTransformations(class_4587 stack, ModelGroup group) {
   }

   @Override
   public boolean renderGroup(class_287 builder, class_4587 stack, ModelGroup group, Model model) {
      for (ModelMesh mesh : group.meshes) {
         if (!mesh.data.isEmpty()) {
            return false;
         }
      }

      Map<String, CubicVAOBuilderRenderer.MaterialBucket> buckets = new LinkedHashMap<>();

      for (ModelCube cube : group.cubes) {
         String material = cube.material == null ? "" : cube.material;
         this.renderCube(buckets.computeIfAbsent(material, k -> new CubicVAOBuilderRenderer.MaterialBucket()), stack, group, cube);
      }

      for (ModelMesh meshx : group.meshes) {
         String material = meshx.material == null ? "" : meshx.material;
         this.renderMesh(buckets.computeIfAbsent(material, k -> new CubicVAOBuilderRenderer.MaterialBucket()), stack, model, group, meshx);
      }

      Map<String, ModelVAO> groupVaos = new HashMap<>();

      for (Entry<String, CubicVAOBuilderRenderer.MaterialBucket> entry : buckets.entrySet()) {
         CubicVAOBuilderRenderer.MaterialBucket bucket = entry.getValue();
         if (!bucket.vertices.isEmpty()) {
            float[] v = CollectionUtils.toArray(bucket.vertices);
            float[] n = CollectionUtils.toArray(bucket.normals);
            float[] u = CollectionUtils.toArray(bucket.uvs);
            float[] t = BBSRendering.calculateTangents(v, n, u);
            groupVaos.put(entry.getKey(), new ModelVAO(new ModelVAOData(v, n, t, u)));
         }
      }

      if (!groupVaos.isEmpty()) {
         this.model.put(group, groupVaos);
      }

      return false;
   }

   private void renderCube(CubicVAOBuilderRenderer.MaterialBucket bucket, class_4587 stack, ModelGroup group, ModelCube cube) {
      stack.method_22903();
      CubicCubeRenderer.moveToPivot(stack, cube.pivot);
      CubicCubeRenderer.rotate(stack, cube.rotate);
      CubicCubeRenderer.moveBackFromPivot(stack, cube.pivot);

      for (ModelQuad quad : cube.quads) {
         int count = quad.vertices.size();
         if (count == 3 || count == 4) {
            this.writeVertex(bucket, stack, group, quad.vertices.get(0));
            this.writeVertex(bucket, stack, group, quad.vertices.get(1));
            this.writeVertex(bucket, stack, group, quad.vertices.get(2));
            if (count == 4) {
               this.writeVertex(bucket, stack, group, quad.vertices.get(0));
               this.writeVertex(bucket, stack, group, quad.vertices.get(2));
               this.writeVertex(bucket, stack, group, quad.vertices.get(3));
            }
         }
      }

      stack.method_22909();
   }

   private void renderMesh(CubicVAOBuilderRenderer.MaterialBucket bucket, class_4587 stack, Model model, ModelGroup group, ModelMesh mesh) {
      stack.method_22903();
      CubicCubeRenderer.moveToPivot(stack, mesh.origin);
      CubicCubeRenderer.rotate(stack, mesh.rotate);
      CubicCubeRenderer.moveBackFromPivot(stack, mesh.origin);
      ModelData baseData = mesh.baseData;
      int i = 0;

      for (int c = baseData.vertices.size() / 3; i < c; i++) {
         v1.set((Vector3fc)baseData.vertices.get(i * 3));
         v2.set((Vector3fc)baseData.vertices.get(i * 3 + 1));
         v3.set((Vector3fc)baseData.vertices.get(i * 3 + 2));
         n1.set((Vector3fc)baseData.normals.get(i * 3));
         n2.set((Vector3fc)baseData.normals.get(i * 3 + 1));
         n3.set((Vector3fc)baseData.normals.get(i * 3 + 2));
         u1.set((Vector2fc)baseData.uvs.get(i * 3));
         u2.set((Vector2fc)baseData.uvs.get(i * 3 + 1));
         u3.set((Vector2fc)baseData.uvs.get(i * 3 + 2));
         this.normal.set(n1.x, n1.y, n1.z);
         stack.method_23760().method_23762().transform(this.normal);
         this.modelVertex.set(v1, u1, model);
         this.writeVertex(bucket, stack, group, this.modelVertex, this.normal);
         this.normal.set(n2.x, n2.y, n2.z);
         stack.method_23760().method_23762().transform(this.normal);
         this.modelVertex.set(v2, u2, model);
         this.writeVertex(bucket, stack, group, this.modelVertex, this.normal);
         this.normal.set(n3.x, n3.y, n3.z);
         stack.method_23760().method_23762().transform(this.normal);
         this.modelVertex.set(v3, u3, model);
         this.writeVertex(bucket, stack, group, this.modelVertex, this.normal);
      }

      stack.method_22909();
   }

   private void writeVertex(CubicVAOBuilderRenderer.MaterialBucket bucket, class_4587 stack, ModelGroup group, ModelVertex vertex) {
      this.normal.set(vertex.normal.x, vertex.normal.y, vertex.normal.z);
      stack.method_23760().method_23762().transform(this.normal);
      this.writeVertex(bucket, stack, group, vertex, this.normal);
   }

   private void writeVertex(CubicVAOBuilderRenderer.MaterialBucket bucket, class_4587 stack, ModelGroup group, ModelVertex vertex, Vector3f normal) {
      this.vertex.set(vertex.vertex.x, vertex.vertex.y, vertex.vertex.z, 1.0F);
      stack.method_23760().method_23761().transform(this.vertex);
      bucket.vertices.add(this.vertex.x);
      bucket.vertices.add(this.vertex.y);
      bucket.vertices.add(this.vertex.z);
      bucket.normals.add(normal.x);
      bucket.normals.add(normal.y);
      bucket.normals.add(normal.z);
      bucket.uvs.add(vertex.uv.x);
      bucket.uvs.add(vertex.uv.y);
   }

   @Environment(EnvType.CLIENT)
   private static class MaterialBucket {
      private final List<Float> vertices = new ArrayList<>();
      private final List<Float> normals = new ArrayList<>();
      private final List<Float> uvs = new ArrayList<>();
   }
}

package mchorse.bbs_mod.bobj;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.utils.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.joml.Matrix4f;
import org.joml.Vector2d;
import org.joml.Vector3f;

public class BOBJLoader {
   public static void merge(BOBJLoader.BOBJData to, BOBJLoader.BOBJData from) {
      int vertSize = to.vertices.size();
      int normSize = to.normals.size();
      int textSize = to.textures.size();
      to.vertices.addAll(from.vertices);
      to.normals.addAll(from.normals);
      to.textures.addAll(from.textures);
      to.armatures.putAll(from.armatures);

      for (BOBJLoader.BOBJMesh mesh : from.meshes) {
         BOBJLoader.BOBJMesh newMesh = mesh.add(vertSize, normSize, textSize);
         newMesh.armature = to.armatures.get(newMesh.armatureName);
         to.meshes.add(newMesh);
      }
   }

   public static BOBJLoader.BOBJData readData(InputStream stream) throws Exception {
      List<String> lines = IOUtils.readLines(stream);
      List<BOBJLoader.Vertex> vertices = new ArrayList<>();
      List<Vector2d> textures = new ArrayList<>();
      List<Vector3f> normals = new ArrayList<>();
      List<BOBJLoader.BOBJMesh> objects = new ArrayList<>();
      Map<String, BOBJAction> actions = new HashMap<>();
      Map<String, BOBJArmature> armatures = new HashMap<>();
      BOBJLoader.BOBJMesh mesh = null;
      BOBJAction action = null;
      BOBJGroup group = null;
      BOBJChannel channel = null;
      BOBJArmature armature = null;
      BOBJBone bone = null;
      BOBJLoader.Vertex vertex = null;
      int i = 0;

      for (String line : lines) {
         String[] tokens = line.split("\\s");
         String first = tokens[0];
         if (first.equals("o")) {
            objects.add(mesh = new BOBJLoader.BOBJMesh(tokens[1]));
            armature = null;
            vertex = null;
         } else if (first.equals("o_arm")) {
            mesh.armatureName = tokens[1];
         } else if (first.equals("v")) {
            if (vertex != null) {
               vertex.eliminateTinyWeights();
            }

            vertices.add(vertex = new BOBJLoader.Vertex(Float.parseFloat(tokens[1]), Float.parseFloat(tokens[2]), Float.parseFloat(tokens[3])));
         } else if (first.equals("vw")) {
            float weight = Float.parseFloat(tokens[2]);
            if (weight != 0.0F) {
               vertex.weights.add(new BOBJLoader.Weight(tokens[1], weight));
            }
         } else if (first.equals("vt")) {
            textures.add(new Vector2d(Double.parseDouble(tokens[1]), Double.parseDouble(tokens[2])));
         } else if (first.equals("vn")) {
            normals.add(new Vector3f(Float.parseFloat(tokens[1]), Float.parseFloat(tokens[2]), Float.parseFloat(tokens[3])));
         } else if (first.equals("f")) {
            mesh.faces.add(new BOBJLoader.Face(tokens[1], tokens[2], tokens[3]));
         } else if (first.equals("arm_name")) {
            i = 0;
            bone = null;
            armature = new BOBJArmature(tokens[1]);
            armatures.put(armature.name, armature);
         } else if (!first.equals("arm_bone")) {
            if (first.equals("an")) {
               actions.put(tokens[1], action = new BOBJAction(tokens[1]));
            } else if (first.equals("ao")) {
               action.groups.put(tokens[1], group = new BOBJGroup(tokens[1]));
            } else if (first.equals("ag")) {
               group.channels.add(channel = new BOBJChannel(tokens[1], Integer.parseInt(tokens[2])));
            } else if (first.equals("kf")) {
               channel.keyframes.add(BOBJKeyframe.parse(tokens));
            }
         } else {
            new Vector3f(Float.parseFloat(tokens[3]), Float.parseFloat(tokens[4]), Float.parseFloat(tokens[5]));
            Matrix4f boneMat = new Matrix4f();
            float[] mat = new float[16];

            for (int j = 6; j < 22; j++) {
               mat[j - 6] = Float.parseFloat(tokens[j]);
            }

            boneMat.set(mat);
            boneMat.transpose();
            bone = new BOBJBone(i++, tokens[1], tokens[2], boneMat);
            armature.addBone(bone);
         }
      }

      if (vertex != null) {
         vertex.eliminateTinyWeights();
      }

      return new BOBJLoader.BOBJData(vertices, textures, normals, objects, actions, armatures);
   }

   public static Map<String, BOBJLoader.CompiledData> loadMeshes(BOBJLoader.BOBJData data) {
      Map<String, BOBJLoader.CompiledData> meshes = new HashMap<>();

      for (BOBJLoader.BOBJMesh mesh : data.meshes) {
         meshes.put(mesh.name, compileMesh(data, mesh));
      }

      return meshes;
   }

   public static BOBJLoader.CompiledData compileMesh(BOBJLoader.BOBJData data, BOBJLoader.BOBJMesh mesh) {
      List<Integer> indices = new ArrayList<>();
      List<BOBJLoader.Face> facesList = mesh.faces;
      int[] boneIndicesArr = new int[facesList.size() * 3 * 4];
      float[] weightsArr = new float[facesList.size() * 3 * 4];
      float[] posArr = new float[facesList.size() * 3 * 3];
      float[] textCoordArr = new float[facesList.size() * 3 * 2];
      float[] normArr = new float[facesList.size() * 3 * 3];
      Arrays.fill(boneIndicesArr, -1);
      Arrays.fill(weightsArr, -1.0F);
      int i = 0;

      for (BOBJLoader.Face face : facesList) {
         for (BOBJLoader.IndexGroup indValue : face.idxGroups) {
            processFaceVertex(i, indValue, mesh, data, indices, posArr, textCoordArr, normArr, weightsArr, boneIndicesArr);
            i++;
         }
      }

      Integer[] integerArray = indices.toArray(new Integer[0]);
      int[] indicesArr = ArrayUtils.toPrimitive(integerArray);
      return new BOBJLoader.CompiledData(posArr, textCoordArr, normArr, weightsArr, boneIndicesArr, indicesArr, mesh);
   }

   public static BOBJLoader.CompiledData loadMesh(BOBJLoader.BOBJData data) {
      List<Integer> indices = new ArrayList<>();
      List<BOBJLoader.Face> facesList = new ArrayList<>();

      for (BOBJLoader.BOBJMesh mesh : data.meshes) {
         facesList.addAll(mesh.faces);
      }

      float[] posArr = new float[facesList.size() * 3 * 3];
      float[] textCoordArr = new float[facesList.size() * 3 * 2];
      float[] normArr = new float[facesList.size() * 3 * 3];
      int i = 0;

      for (BOBJLoader.Face face : facesList) {
         for (BOBJLoader.IndexGroup indValue : face.idxGroups) {
            processFaceVertex(i, indValue, null, data, indices, posArr, textCoordArr, normArr, null, null);
            i++;
         }
      }

      Integer[] integerArray = indices.toArray(new Integer[0]);
      int[] indicesArr = ArrayUtils.toPrimitive(integerArray);
      return new BOBJLoader.CompiledData(posArr, textCoordArr, normArr, null, null, indicesArr, null);
   }

   private static void processFaceVertex(
      int index,
      BOBJLoader.IndexGroup indices,
      BOBJLoader.BOBJMesh mesh,
      BOBJLoader.BOBJData data,
      List<Integer> indicesList,
      float[] posArr,
      float[] texCoordArr,
      float[] normArr,
      float[] weightsArr,
      int[] boneIndicesArr
   ) {
      indicesList.add(index);
      if (indices.idxPos >= 0) {
         BOBJLoader.Vertex vec = data.vertices.get(indices.idxPos);
         posArr[index * 3] = vec.x;
         posArr[index * 3 + 1] = vec.y;
         posArr[index * 3 + 2] = vec.z;
         if (mesh != null) {
            int i = 0;

            for (int c = Math.min(vec.weights.size(), 4); i < c; i++) {
               BOBJLoader.Weight weight = vec.weights.get(i);
               BOBJBone bone = mesh.armature.bones.get(weight.name);
               weightsArr[index * 4 + i] = bone == null ? 0.0F : weight.factor;
               boneIndicesArr[index * 4 + i] = bone == null ? -1 : bone.index;
            }
         }
      }

      if (indices.idxTextCoord >= 0) {
         Vector2d textCoord = data.textures.get(indices.idxTextCoord);
         texCoordArr[index * 2] = (float)textCoord.x;
         texCoordArr[index * 2 + 1] = (float)(1.0 - textCoord.y);
      }

      if (indices.idxVecNormal >= 0) {
         Vector3f vecNorm = data.normals.get(indices.idxVecNormal);
         normArr[index * 3] = vecNorm.x;
         normArr[index * 3 + 1] = vecNorm.y;
         normArr[index * 3 + 2] = vecNorm.z;
      }
   }

   public static class BOBJData {
      public List<BOBJLoader.Vertex> vertices;
      public List<Vector2d> textures;
      public List<Vector3f> normals;
      public List<BOBJLoader.BOBJMesh> meshes;
      public Map<String, BOBJAction> actions;
      public Map<String, BOBJArmature> armatures;

      public BOBJData(
         List<BOBJLoader.Vertex> vertices,
         List<Vector2d> textures,
         List<Vector3f> normals,
         List<BOBJLoader.BOBJMesh> meshes,
         Map<String, BOBJAction> actions,
         Map<String, BOBJArmature> armatures
      ) {
         this.vertices = vertices;
         this.textures = textures;
         this.normals = normals;
         this.meshes = meshes;
         this.actions = actions;
         this.armatures = armatures;

         for (BOBJLoader.BOBJMesh mesh : meshes) {
            mesh.armature = armatures.get(mesh.armatureName);
         }
      }

      public boolean hasGeometry() {
         return !this.meshes.isEmpty();
      }

      public void dispose() {
         this.vertices.clear();
         this.textures.clear();
         this.normals.clear();
         this.meshes.clear();
      }

      public void initiateArmatures() {
         for (BOBJArmature armature : this.armatures.values()) {
            armature.initArmature();
         }
      }
   }

   public static class BOBJMesh {
      public String name;
      public List<BOBJLoader.Face> faces = new ArrayList<>();
      public String armatureName;
      public BOBJArmature armature;

      public BOBJMesh(String name) {
         this.name = name;
      }

      public BOBJLoader.BOBJMesh add(int vertices, int normals, int textures) {
         BOBJLoader.BOBJMesh mesh = new BOBJLoader.BOBJMesh(this.name);
         mesh.armatureName = this.armatureName;
         mesh.armature = this.armature;

         for (BOBJLoader.Face face : this.faces) {
            mesh.faces.add(face.add(vertices, normals, textures));
         }

         return mesh;
      }
   }

   public static class CompiledData {
      public float[] posData;
      public float[] texData;
      public float[] normData;
      public float[] weightData;
      public int[] boneIndexData;
      public int[] indexData;
      public BOBJLoader.BOBJMesh mesh;

      public CompiledData(
         float[] posData, float[] texData, float[] normData, float[] weightData, int[] boneIndexData, int[] indexData, BOBJLoader.BOBJMesh mesh
      ) {
         this.posData = posData;
         this.texData = texData;
         this.normData = normData;
         this.weightData = weightData;
         this.boneIndexData = boneIndexData;
         this.indexData = indexData;
         this.mesh = mesh;
      }
   }

   public static class Face {
      public BOBJLoader.IndexGroup[] idxGroups = new BOBJLoader.IndexGroup[3];

      public Face(String v1, String v2, String v3) {
         this.idxGroups[0] = this.parseLine(v1);
         this.idxGroups[1] = this.parseLine(v2);
         this.idxGroups[2] = this.parseLine(v3);
      }

      public Face() {
      }

      private BOBJLoader.IndexGroup parseLine(String line) {
         BOBJLoader.IndexGroup idxGroup = new BOBJLoader.IndexGroup();
         String[] lineTokens = line.split("/");
         int length = lineTokens.length;
         idxGroup.idxPos = Integer.parseInt(lineTokens[0]) - 1;
         if (length > 1) {
            String textCoord = lineTokens[1];
            if (!textCoord.isEmpty()) {
               idxGroup.idxTextCoord = Integer.parseInt(textCoord) - 1;
            }

            if (length > 2) {
               idxGroup.idxVecNormal = Integer.parseInt(lineTokens[2]) - 1;
            }
         }

         return idxGroup;
      }

      public BOBJLoader.Face add(int v, int n, int t) {
         BOBJLoader.Face face = new BOBJLoader.Face();

         for (int i = 0; i < face.idxGroups.length; i++) {
            BOBJLoader.IndexGroup group = this.idxGroups[i];
            face.idxGroups[i] = new BOBJLoader.IndexGroup(group.idxPos + v, group.idxTextCoord + t, group.idxVecNormal + n);
         }

         return face;
      }
   }

   public static class IndexGroup {
      public static final int NO_VALUE = -1;
      public int idxPos = -1;
      public int idxTextCoord = -1;
      public int idxVecNormal = -1;

      public IndexGroup(int v, int t, int n) {
         this.idxPos = v;
         this.idxTextCoord = t;
         this.idxVecNormal = n;
      }

      public IndexGroup() {
      }
   }

   public static class Vertex {
      public float x;
      public float y;
      public float z;
      public List<BOBJLoader.Weight> weights = new ArrayList<>();

      public Vertex(float x, float y, float z) {
         this.x = x;
         this.y = y;
         this.z = z;
      }

      public void eliminateTinyWeights() {
         this.weights.removeIf(wx -> (double)wx.factor < 0.01);
         if (!this.weights.isEmpty()) {
            float weight = 0.0F;

            for (BOBJLoader.Weight w : this.weights) {
               weight += w.factor;
            }

            if (weight != 1.0F) {
               for (BOBJLoader.Weight w : this.weights) {
                  w.factor /= weight;
               }
            }
         }
      }
   }

   public static class Weight {
      public String name;
      public float factor;

      public Weight(String name, float factor) {
         this.name = name;
         this.factor = factor;
      }
   }
}

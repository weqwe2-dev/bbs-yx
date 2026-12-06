package mchorse.bbs_mod.cubic.data.model;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.obj.MeshOBJ;
import org.joml.Vector2f;
import org.joml.Vector3f;

public class ModelData {
   public List<Vector3f> vertices = new ArrayList<>();
   public List<Vector3f> normals = new ArrayList<>();
   public List<Vector2f> uvs = new ArrayList<>();

   public void clear() {
      this.vertices.clear();
      this.normals.clear();
      this.uvs.clear();
   }

   public void fill(MeshOBJ mesh, int tx, int ty) {
      int i = 0;

      for (int c = mesh.triangles; i < c; i++) {
         this.vertices.add(new Vector3f(mesh.posData[i * 3] * 16.0F, mesh.posData[i * 3 + 1] * 16.0F, mesh.posData[i * 3 + 2] * 16.0F));
         this.normals.add(new Vector3f(mesh.normData[i * 3], mesh.normData[i * 3 + 1], mesh.normData[i * 3 + 2]));
         this.uvs.add(new Vector2f(mesh.texData[i * 2] * (float)tx, mesh.texData[i * 2 + 1] * (float)ty));
      }
   }
}

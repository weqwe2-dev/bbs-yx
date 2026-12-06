package mchorse.bbs_mod.cubic.data.model;

import org.joml.Vector2f;
import org.joml.Vector3f;

public class ModelVertex {
   public Vector3f vertex = new Vector3f();
   public Vector2f uv = new Vector2f();
   public Vector3f normal = new Vector3f();

   public void set(Vector3f vertex, Vector2f uv, Model model) {
      this.vertex.set(vertex);
      this.uv.set(uv);
      this.vertex.x /= 16.0F;
      this.vertex.y /= 16.0F;
      this.vertex.z /= 16.0F;
      this.uv.x = this.uv.x / (float)model.textureWidth;
      this.uv.y = this.uv.y / (float)model.textureHeight;
   }
}

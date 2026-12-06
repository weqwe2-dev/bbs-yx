package mchorse.bbs_mod.cubic.data.model;

import org.joml.Vector3f;

public enum CubeFace {
   FRONT(0.0F, 0.0F, -1.0F),
   BACK(0.0F, 0.0F, 1.0F),
   RIGHT(1.0F, 0.0F, 0.0F),
   LEFT(-1.0F, 0.0F, 0.0F),
   TOP(0.0F, 1.0F, 0.0F),
   BOTTOM(0.0F, -1.0F, 0.0F);

   public final Vector3f normal;

   private CubeFace(float x, float y, float z) {
      this.normal = new Vector3f(x, y, z);
   }

   public static CubeFace fromName(String name) {
      if (name == null) {
         return null;
      } else {
         try {
            return valueOf(name.trim().toUpperCase());
         } catch (IllegalArgumentException var2) {
            return null;
         }
      }
   }
}

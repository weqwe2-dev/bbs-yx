package mchorse.bbs_mod.obj;

import mchorse.bbs_mod.resources.Link;

public class OBJMaterial {
   public String name;
   public float r = 1.0F;
   public float g = 1.0F;
   public float b = 1.0F;
   public boolean useTexture;
   public boolean linear = false;
   public Link texture;

   public OBJMaterial(String name) {
      this.name = name;
   }
}

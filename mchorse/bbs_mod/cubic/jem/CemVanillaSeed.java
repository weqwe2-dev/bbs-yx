package mchorse.bbs_mod.cubic.jem;

import java.util.HashMap;
import java.util.Map;

public class CemVanillaSeed {
   private final Map<String, CemVanillaSeed.Part> parts = new HashMap<>();

   public CemVanillaSeed.Part part(String name) {
      return this.parts.computeIfAbsent(name, key -> new CemVanillaSeed.Part());
   }

   public CemVanillaSeed.Part get(String name) {
      return this.parts.get(name);
   }

   public static class Part {
      public float tx;
      public float ty;
      public float tz;
      public float ax;
      public float ay;
      public float az;
      public float rx;
      public float ry;
      public float rz;
      public float sx;
      public float sy;
      public float sz;
      public boolean visible;
   }
}

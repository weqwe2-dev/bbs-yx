package mchorse.bbs_mod.cubic.jem;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.forms.renderers.mob.IBBSModelPart;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5600;
import net.minecraft.class_5601;
import net.minecraft.class_5607;
import net.minecraft.class_630;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class VanillaRigs {
   private static final String MAIN = "main";
   private static final float Y_OFFSET = 24.0F;
   private static Map<String, CemHierarchy> rigs;

   public static synchronized CemHierarchy of(String entity) {
      if (rigs == null) {
         rigs = build();
      }

      return rigs.getOrDefault(entity, CemHierarchy.NONE);
   }

   public static synchronized void clear() {
      rigs = null;
   }

   private static Map<String, CemHierarchy> build() {
      Map<String, CemHierarchy> rigs = new HashMap<>();

      for (Entry<class_5601, class_5607> entry : class_5600.method_32073().entrySet()) {
         class_5601 layer = entry.getKey();
         if (layer.method_35744().equals("main")) {
            Map<String, String> parents = new LinkedHashMap<>();
            Map<String, Vector3f> pivots = new LinkedHashMap<>();
            Map<String, Vector3f> offsets = new LinkedHashMap<>();

            try {
               collect(entry.getValue().method_32109(), null, parents, pivots, offsets, CemPartNames.of(layer.method_35743().method_12832()), new Vector3f());
            } catch (Exception var8) {
               System.err.println("Vanilla rig of " + layer.method_35743() + " could not be read: " + var8);
               continue;
            }

            if (!pivots.isEmpty()) {
               rigs.put(layer.method_35743().method_12832(), new CemHierarchy(parents, pivots, offsets));
            }
         }
      }

      return rigs;
   }

   private static void collect(
      class_630 part,
      String name,
      Map<String, String> parents,
      Map<String, Vector3f> pivots,
      Map<String, Vector3f> offsets,
      CemPartNames names,
      Vector3f origin
   ) {
      for (Entry<String, class_630> entry : IBBSModelPart.of(part).bbs$children().entrySet()) {
         String child = entry.getKey();
         class_630 childPart = entry.getValue();
         Vector3f absolute = new Vector3f(origin).add(childPart.field_3657, childPart.field_3656, childPart.field_3655);
         Vector3f pivot = new Vector3f(-absolute.x, 24.0F - absolute.y, absolute.z);
         Vector3f offset = new Vector3f(-childPart.field_3657, -childPart.field_3656, childPart.field_3655);
         pivots.putIfAbsent(names.optifine(child), pivot);
         pivots.putIfAbsent(child, pivot);
         offsets.putIfAbsent(names.optifine(child), offset);
         offsets.putIfAbsent(child, offset);
         if (name != null) {
            parents.putIfAbsent(names.optifine(child), names.optifine(name));
            parents.putIfAbsent(child, name);
         }

         collect(childPart, child, parents, pivots, offsets, names, absolute);
      }
   }
}

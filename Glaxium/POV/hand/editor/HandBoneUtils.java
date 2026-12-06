package Glaxium.POV.hand.editor;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.RigBone;
import mchorse.bbs_mod.cubic.model.ArmorSlot;

public final class HandBoneUtils {
   private HandBoneUtils() {
   }

   public static HandBoneUtils.HandBones collect(ModelInstance var0) {
      if (var0 != null && var0.getModel() != null) {
         String var1 = getRoot(var0.getFpMain(), "right_arm");
         String var2 = getRoot(var0.getFpOffhand(), "left_arm");
         LinkedHashSet var3 = new LinkedHashSet();
         var3.add(var1);
         var3.add(var2);
         LinkedHashMap var4 = new LinkedHashMap();
         Set var5 = var0.getDisabledBones();

         for (String var7 : var0.getModel().getGroupKeysInHierarchyOrder()) {
            if (var5 == null || !var5.contains(var7)) {
               RigBone var8 = var0.getModel().getBone(var7);
               int var9 = handDepth(var8, var3);
               if (var9 >= 0) {
                  var4.put(var7, Integer.valueOf(var9));
               }
            }
         }

         if (var4.isEmpty()) {
            for (String var11 : var0.getModel().getGroupKeysInHierarchyOrder()) {
               if (var5 == null || !var5.contains(var11)) {
                  var4.put(var11, Integer.valueOf(0));
               }
            }
         }

         return new HandBoneUtils.HandBones(var1, var2, var4);
      } else {
         return HandBoneUtils.HandBones.EMPTY;
      }
   }

   private static int handDepth(RigBone var0, Set<String> var1) {
      for (int var2 = 0; var0 != null; var2++) {
         if (var1.contains(var0.getBoneName())) {
            return var2;
         }

         var0 = var0.getParentBone();
      }

      return -1;
   }

   private static String getRoot(ArmorSlot var0, String var1) {
      return var0 != null && var0.group != null && !var0.group.isBlank() ? var0.group : var1;
   }

   public static record HandBones(String mainRoot, String offRoot, Map<String, Integer> depths) {
      private static final HandBoneUtils.HandBones EMPTY = new HandBoneUtils.HandBones("right_arm", "left_arm", Map.of());

      public boolean contains(String var1) {
         return this.depths.containsKey(var1);
      }
   }
}

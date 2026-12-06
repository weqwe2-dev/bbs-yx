package Glaxium.POV.hand.editor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import mchorse.bbs_mod.cubic.IBoneHierarchy;

public class HandBoneHierarchy implements IBoneHierarchy {
   private final IBoneHierarchy delegate;
   private final Set<String> roots;
   private final Set<String> allHandBones;

   public HandBoneHierarchy(IBoneHierarchy var1, HandBoneUtils.HandBones var2) {
      this.delegate = var1;
      this.allHandBones = var2 != null ? var2.depths().keySet() : Collections.emptySet();
      this.roots = new LinkedHashSet<>();
      if (var2 != null) {
         if (var2.mainRoot() != null && this.allHandBones.contains(var2.mainRoot())) {
            this.roots.add(var2.mainRoot());
         }

         if (var2.offRoot() != null && this.allHandBones.contains(var2.offRoot())) {
            this.roots.add(var2.offRoot());
         }
      }

      if (this.roots.isEmpty()) {
         this.roots.addAll(this.allHandBones);
      }
   }

   @Override
   public Collection<String> getRootGroupKeys() {
      return this.roots;
   }

   @Override
   public Collection<String> getDirectChildrenKeys(String var1) {
      if (this.delegate != null && this.allHandBones.contains(var1)) {
         ArrayList var2 = new ArrayList();

         for (String var4 : this.delegate.getDirectChildrenKeys(var1)) {
            if (this.allHandBones.contains(var4)) {
               var2.add(var4);
            }
         }

         return var2;
      } else {
         return Collections.emptyList();
      }
   }

   @Override
   public String getParentGroupKey(String var1) {
      if (!this.roots.contains(var1) && this.allHandBones.contains(var1) && this.delegate != null) {
         String var2 = this.delegate.getParentGroupKey(var1);
         return this.allHandBones.contains(var2) ? var2 : null;
      } else {
         return null;
      }
   }
}

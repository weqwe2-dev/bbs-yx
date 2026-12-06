package mchorse.bbs_mod.cubic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public interface IBoneHierarchy {
   Collection<String> getRootGroupKeys();

   Collection<String> getDirectChildrenKeys(String var1);

   String getParentGroupKey(String var1);

   default Collection<String> getAllChildrenKeys(String key) {
      List<String> out = new ArrayList<>();

      for (String child : this.getDirectChildrenKeys(key)) {
         this.collectGroupAndDescendants(child, out);
      }

      return out;
   }

   default Collection<String> getAdjacentGroups(String groupName) {
      String parent = this.getParentGroupKey(groupName);
      return parent == null ? this.getRootGroupKeys() : this.getDirectChildrenKeys(parent);
   }

   default Collection<String> getHierarchyGroups(String groupName) {
      List<String> groups = new ArrayList<>();
      String bone = groupName;

      while (bone != null) {
         groups.add(bone);
         bone = this.getParentGroupKey(bone);
      }

      return groups;
   }

   default List<String> getGroupKeysInHierarchyOrder() {
      List<String> out = new ArrayList<>();

      for (String root : this.getRootGroupKeys()) {
         this.collectGroupAndDescendants(root, out);
      }

      return out;
   }

   default void collectGroupAndDescendants(String name, List<String> out) {
      out.add(name);

      for (String child : this.getDirectChildrenKeys(name)) {
         this.collectGroupAndDescendants(child, out);
      }
   }
}

package mchorse.bbs_mod.forms.renderers.mob;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import mchorse.bbs_mod.cubic.IBoneHierarchy;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_583;
import net.minecraft.class_630;

@Environment(EnvType.CLIENT)
public class MobRig implements IBoneHierarchy {
   private final List<class_630> ordered = new ArrayList<>();
   private final Map<class_630, Integer> indices = new IdentityHashMap<>();
   private final Map<class_630, String> names = new IdentityHashMap<>();
   private final Map<String, class_630> byName = new LinkedHashMap<>();
   private final Map<String, String> parents = new LinkedHashMap<>();
   private final Map<String, List<String>> children = new LinkedHashMap<>();
   private final List<String> roots = new ArrayList<>();
   private final Map<String, String> legacyNames = new LinkedHashMap<>();

   public MobRig(class_583 model) {
      Map<String, class_630> scraped = scrape(model);
      Map<class_630, String> fieldNames = new IdentityHashMap<>();

      for (Entry<String, class_630> entry : scraped.entrySet()) {
         fieldNames.putIfAbsent(entry.getValue(), entry.getKey());
      }

      for (class_630 root : roots(scraped.values())) {
         this.visit(root, null, fieldNames);
      }

      for (Entry<String, class_630> entry : scraped.entrySet()) {
         if (!this.names.containsKey(entry.getValue())) {
            this.visit(entry.getValue(), null, fieldNames);
         }
      }

      for (Entry<String, class_630> entryx : scraped.entrySet()) {
         String canonical = this.names.get(entryx.getValue());
         if (canonical != null && !canonical.equals(entryx.getKey())) {
            this.legacyNames.putIfAbsent(canonical, entryx.getKey());
         }
      }
   }

   private static Map<String, class_630> scrape(class_583 model) {
      Map<String, class_630> fields = new LinkedHashMap<>();

      for (Class<?> aClass = model.getClass(); aClass != null && aClass != Object.class; aClass = aClass.getSuperclass()) {
         for (Field field : aClass.getDeclaredFields()) {
            if (field.getType().equals(class_630.class)) {
               try {
                  field.setAccessible(true);
                  class_630 part = (class_630)field.get(model);
                  if (part != null) {
                     fields.putIfAbsent(field.getName(), part);
                  }
               } catch (Exception var8) {
                  var8.printStackTrace();
               }
            }
         }
      }

      return fields;
   }

   private static List<class_630> roots(Collection<class_630> parts) {
      List<class_630> roots = new ArrayList<>();
      Set<class_630> seen = Collections.newSetFromMap(new IdentityHashMap<>());

      for (class_630 part : parts) {
         class_630 root = part;

         class_630 parent;
         while ((parent = IBBSModelPart.of(root).bbs$getParent()) != null) {
            root = parent;
         }

         if (seen.add(root)) {
            roots.add(root);
         }
      }

      return roots;
   }

   private void visit(class_630 part, String parentName, Map<class_630, String> fieldNames) {
      if (!this.names.containsKey(part)) {
         String name = this.register(part, parentName, fieldNames);

         for (class_630 child : IBBSModelPart.of(part).bbs$children().values()) {
            this.visit(child, name, fieldNames);
         }
      }
   }

   private String register(class_630 part, String parentName, Map<class_630, String> fieldNames) {
      String base = IBBSModelPart.of(part).bbs$getName();
      if (base == null) {
         base = fieldNames.get(part);
      }

      if (base == null) {
         base = "root";
      }

      String name = this.unique(base, parentName);
      this.names.put(part, name);
      this.indices.put(part, this.ordered.size());
      this.ordered.add(part);
      this.byName.put(name, part);
      this.children.put(name, new ArrayList<>());
      if (parentName == null) {
         this.roots.add(name);
      } else {
         this.parents.put(name, parentName);
         this.children.get(parentName).add(name);
      }

      return name;
   }

   private String unique(String base, String parentName) {
      if (!this.byName.containsKey(base)) {
         return base;
      } else {
         if (parentName != null) {
            String qualified = parentName + "/" + base;
            if (!this.byName.containsKey(qualified)) {
               return qualified;
            }
         }

         int index = 2;

         while (this.byName.containsKey(base + "." + index)) {
            index++;
         }

         return base + "." + index;
      }
   }

   public PoseTransform resolve(Pose pose, String bone) {
      PoseTransform transform = pose.transforms.get(bone);
      if (transform != null) {
         return transform;
      } else {
         String legacy = this.legacyNames.get(bone);
         return legacy == null ? null : pose.transforms.get(legacy);
      }
   }

   public List<class_630> ordered() {
      return this.ordered;
   }

   public boolean isEmpty() {
      return this.ordered.isEmpty();
   }

   public int index(class_630 part) {
      Integer index = this.indices.get(part);
      return index == null ? -1 : index;
   }

   public String name(class_630 part) {
      return this.names.get(part);
   }

   public class_630 part(String bone) {
      return this.byName.get(bone);
   }

   @Override
   public Collection<String> getRootGroupKeys() {
      return this.roots;
   }

   @Override
   public Collection<String> getDirectChildrenKeys(String key) {
      return this.children.getOrDefault(key, Collections.emptyList());
   }

   @Override
   public String getParentGroupKey(String key) {
      return this.parents.get(key);
   }

   @Override
   public List<String> getGroupKeysInHierarchyOrder() {
      return new ArrayList<>(this.byName.keySet());
   }
}

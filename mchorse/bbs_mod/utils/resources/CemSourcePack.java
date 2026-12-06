package mchorse.bbs_mod.utils.resources;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import mchorse.bbs_mod.cubic.jem.CemNames;
import mchorse.bbs_mod.resources.ISourcePack;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.IOUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_3300;

@Environment(EnvType.CLIENT)
public class CemSourcePack implements ISourcePack {
   public static final String NAME = "cem";
   public static final String FOLDER = "models/cem/";
   private static final String CEM = "optifine/cem";
   private static final String TEXTURES = "textures/entity";
   private static final String TEXTURE = "model.png";
   private final class_3300 manager;
   private volatile Map<String, class_2960> assets = new HashMap<>();
   private static final String[] PREFIXES = new String[]{"cold_", "warm_"};
   private static final String EMISSIVE = "_e";
   private static final String BABY = "_baby";
   private static final String[] LAYERS = new String[]{
      "_outer",
      "_saddle",
      "_armor",
      "_decor",
      "_patch",
      "_collar",
      "_wool",
      "_charge",
      "_undercoat",
      "_harness",
      "_ropes",
      "_big",
      "_medium",
      "_small",
      "_pattern_a",
      "_pattern_b",
      "_a",
      "_b",
      "_left",
      "_right",
      "_layer"
   };
   private static final Map<String, String> ALIASES = Map.ofEntries(
      Map.entry("bogged_outer", "skeleton/bogged_overlay.png"),
      Map.entry("chest", "chest/normal.png"),
      Map.entry("chest_large", "chest/normal_left.png"),
      Map.entry("chest_raft", "chest_boat/bamboo.png"),
      Map.entry("drowned_outer", "zombie/drowned_outer_layer.png"),
      Map.entry("ender_chest", "chest/ender.png"),
      Map.entry("trapped_chest", "chest/trapped.png"),
      Map.entry("trapped_chest_large", "chest/trapped_left.png"),
      Map.entry("elder_guardian", "guardian_elder.png"),
      Map.entry("giant", "zombie/zombie.png"),
      Map.entry("horse_armor", "horse/armor/horse_armor_iron.png"),
      Map.entry("llama_decor", "llama/decor/white.png"),
      Map.entry("magma_cube", "slime/magmacube.png"),
      Map.entry("mooshroom", "cow/red_mooshroom.png"),
      Map.entry("player", "player/wide/steve.png"),
      Map.entry("player_slim", "player/slim/steve.png"),
      Map.entry("puffer_fish", "fish/pufferfish.png"),
      Map.entry("raft", "boat/bamboo.png"),
      Map.entry("sheep_wool", "sheep/sheep_fur.png"),
      Map.entry("shulker_box", "shulker/shulker.png"),
      Map.entry("skeleton_horse", "horse/horse_skeleton.png"),
      Map.entry("stray_outer", "skeleton/stray_overlay.png"),
      Map.entry("trader_llama", "llama/creamy.png"),
      Map.entry("trader_llama_decor", "llama/decor/trader_llama.png"),
      Map.entry("tropical_fish", "fish/tropical_a.png"),
      Map.entry("zombie_horse", "horse/horse_zombie.png")
   );

   public CemSourcePack() {
      this.manager = class_310.method_1551().method_1478();
      this.reindex();
   }

   public void reindex() {
      Map<String, class_2960> assets = new TreeMap<>();
      Map<String, Map<String, class_2960>> layers = new TreeMap<>();
      CemSourcePack.Textures textures = this.textures();

      for (class_2960 jem : this.manager.method_14488("optifine/cem", id -> isMinecraft(id) && id.method_12832().endsWith(".jem")).keySet()) {
         String model = jem.method_12832().substring("optifine/cem".length() + 1, jem.method_12832().length() - 4);
         String name = model.substring(model.lastIndexOf(47) + 1);
         CemNames.Layer layer = CemNames.layer(name);
         String folder = "models/cem/" + (layer == null ? model : model.substring(0, model.length() - name.length()) + layer.base()) + "/";
         String subfolder = layer == null ? "" : "textures/" + layer.name() + "/";
         Map<String, class_2960> own = new TreeMap<>();
         own.put(folder + name + ".jem", jem);
         this.collectParts(jem, folder, own);
         class_2960 texture = this.resolveTexture(textures, name);
         if (texture != null) {
            own.put(folder + subfolder + "model.png", texture);

            for (class_2960 alternative : alternatives(textures, texture)) {
               own.put(folder + subfolder + fileName(alternative) + ".png", alternative);
            }
         }

         assets.putAll(own);
         if (layer != null) {
            layers.computeIfAbsent(folder, key -> new TreeMap<>()).putAll(own);
         }
      }

      this.dressTheYoung(assets, layers);
      this.assets = assets;
   }

   private void dressTheYoung(Map<String, class_2960> assets, Map<String, Map<String, class_2960>> layers) {
      for (Entry<String, Map<String, class_2960>> layer : layers.entrySet()) {
         String folder = layer.getKey();
         String name = folder.substring(folder.lastIndexOf(47, folder.length() - 2) + 1, folder.length() - 1);
         String babyFolder = folder.substring(0, folder.length() - 1) + "_baby/";
         if (assets.containsKey(babyFolder + name + "_baby.jem")) {
            for (Entry<String, class_2960> asset : layer.getValue().entrySet()) {
               assets.putIfAbsent(babyFolder + asset.getKey().substring(folder.length()), asset.getValue());
            }
         }
      }
   }

   private void collectParts(class_2960 jem, String folder, Map<String, class_2960> assets) {
      Set<String> visited = new HashSet<>();
      Set<String> queue = new HashSet<>(this.references(jem));

      while (!queue.isEmpty()) {
         String reference = queue.iterator().next();
         queue.remove(reference);
         if (visited.add(reference)) {
            class_2960 part = this.resolve(jem, reference);
            if (part != null) {
               assets.put(folder + reference.substring(reference.lastIndexOf(47) + 1), part);
               queue.addAll(this.references(part));
            }
         }
      }
   }

   private Set<String> references(class_2960 id) {
      Set<String> references = new HashSet<>();

      try {
         Object var4;
         try (InputStream stream = this.open(id)) {
            if (stream != null) {
               collectReferences(JsonParser.parseString(IOUtils.readText(stream)), references);
               return references;
            }

            var4 = references;
         }

         return (Set<String>)var4;
      } catch (Exception var8) {
         System.err.println("CEM model " + id + " could not be read for its part models: " + var8);
         return references;
      }
   }

   private static void collectReferences(JsonElement element, Set<String> references) {
      if (element instanceof JsonObject object) {
         for (Entry<String, JsonElement> entry : object.entrySet()) {
            if (entry.getKey().equals("model") && entry.getValue().isJsonPrimitive()) {
               references.add(entry.getValue().getAsString());
            } else {
               collectReferences(entry.getValue(), references);
            }
         }
      } else if (element instanceof JsonArray) {
         for (JsonElement child : (JsonArray)element) {
            collectReferences(child, references);
         }
      }
   }

   private class_2960 resolve(class_2960 jem, String reference) {
      String path = jem.method_12832();
      String beside = path.substring(0, path.lastIndexOf(47) + 1) + reference;

      for (String candidate : new String[]{beside, "optifine/cem/" + reference}) {
         class_2960 id = tryIdentifier(candidate);
         if (id != null && this.manager.method_14486(id).isPresent()) {
            return id;
         }
      }

      return null;
   }

   private CemSourcePack.Textures textures() {
      CemSourcePack.Textures textures = new CemSourcePack.Textures();

      for (class_2960 id : new TreeMap(this.manager.method_14488("textures/entity", l -> isMinecraft(l) && l.method_12832().endsWith(".png"))).keySet()) {
         String path = id.method_12832().substring("textures/entity".length() + 1);
         String name = path.substring(path.lastIndexOf(47) + 1, path.length() - 4);
         textures.byPath.putIfAbsent(path, id);
         textures.byName.computeIfAbsent(name, k -> new ArrayList<>()).add(id);

         for (int slash = path.indexOf(47); slash >= 0; slash = path.indexOf(47, slash + 1)) {
            textures.byFolder.computeIfAbsent(path.substring(0, slash), k -> new ArrayList<>()).add(id);
         }
      }

      return textures;
   }

   private class_2960 resolveTexture(CemSourcePack.Textures textures, String entity) {
      Collection<String> names = variants(entity);

      for (String name : names) {
         class_2960 id = textures.byPath.get(ALIASES.getOrDefault(name, ""));
         if (id != null) {
            return id;
         }
      }

      for (String namex : names) {
         class_2960 id = pickByName(textures, namex);
         if (id != null) {
            return id;
         }
      }

      for (String namexx : names) {
         class_2960 id = pickFromFolder(textures, namexx);
         if (id != null) {
            return id;
         }
      }

      return null;
   }

   private static class_2960 pickByName(CemSourcePack.Textures textures, String name) {
      List<class_2960> all = textures.byName.get(name);
      if (all == null) {
         return null;
      } else {
         for (class_2960 id : all) {
            if (folderName(id).equals(name)) {
               return id;
            }
         }

         for (class_2960 idx : all) {
            if (folderName(idx).isEmpty()) {
               return idx;
            }
         }

         return all.get(0);
      }
   }

   private static String folderName(class_2960 id) {
      String path = id.method_12832().substring("textures/entity".length() + 1);
      int slash = path.lastIndexOf(47);
      return slash < 0 ? "" : path.substring(path.lastIndexOf(47, slash - 1) + 1, slash);
   }

   private static Collection<String> variants(String entity) {
      Set<String> names = new LinkedHashSet<>();
      names.add(entity);
      String name;
      names.add(name = stripDigits(entity.replace("_baby", "")));

      for (String prefix : PREFIXES) {
         if (name.startsWith(prefix)) {
            names.add(name = name.substring(prefix.length()));
         }
      }

      for (String shorter = peel(name); shorter != null; shorter = peel(shorter)) {
         name = shorter;
         names.add(shorter);
      }

      if (name.endsWith("_minecart")) {
         names.add("minecart");
      }

      return names;
   }

   private static String peel(String name) {
      for (String suffix : LAYERS) {
         if (name.endsWith(suffix) && name.length() > suffix.length()) {
            return stripDigits(name.substring(0, name.length() - suffix.length()));
         }
      }

      return name.startsWith("head_") ? name.substring(5) : null;
   }

   private static List<class_2960> alternatives(CemSourcePack.Textures textures, class_2960 texture) {
      String path = texture.method_12832().substring("textures/entity".length() + 1);
      int slash = path.lastIndexOf(47);
      if (slash < 0) {
         return Collections.emptyList();
      } else {
         List<class_2960> alternatives = new ArrayList<>();

         for (class_2960 id : direct(textures, path.substring(0, slash))) {
            String name = fileName(id);
            if (!id.equals(texture) && !isLayer(name) && !name.endsWith("_e")) {
               alternatives.add(id);
            }
         }

         return alternatives;
      }
   }

   private static class_2960 pickFromFolder(CemSourcePack.Textures textures, String folder) {
      List<class_2960> all = textures.byFolder.get(folder);
      if (all == null) {
         return null;
      } else {
         List<class_2960> direct = direct(textures, folder);
         List<class_2960> pool = direct.isEmpty() ? all : direct;
         String name = folder.substring(folder.lastIndexOf(47) + 1);

         for (class_2960 id : pool) {
            if (fileName(id).equals(name)) {
               return id;
            }
         }

         for (class_2960 idx : pool) {
            String file = fileName(idx);
            if (file.startsWith(name) && !isLayer(file)) {
               return idx;
            }
         }

         return pool.get(0);
      }
   }

   private static List<class_2960> direct(CemSourcePack.Textures textures, String folder) {
      List<class_2960> direct = new ArrayList<>();
      List<class_2960> all = textures.byFolder.get(folder);
      if (all == null) {
         return direct;
      } else {
         int depth = folder.length() - folder.replace("/", "").length();

         for (class_2960 id : all) {
            String path = id.method_12832().substring("textures/entity".length() + 1);
            if (path.length() - path.replace("/", "").length() == depth + 1) {
               direct.add(id);
            }
         }

         return direct;
      }
   }

   private static String fileName(class_2960 id) {
      String path = id.method_12832();
      return path.substring(path.lastIndexOf(47) + 1, path.length() - 4);
   }

   private static boolean isLayer(String name) {
      for (String suffix : LAYERS) {
         if (name.endsWith(suffix)) {
            return true;
         }
      }

      return false;
   }

   private static String stripDigits(String name) {
      int end = name.length();

      while (end > 0 && Character.isDigit(name.charAt(end - 1))) {
         end--;
      }

      return name.substring(0, end);
   }

   private static boolean isMinecraft(class_2960 id) {
      return id.method_12836().equals("minecraft");
   }

   private static class_2960 tryIdentifier(String path) {
      try {
         return class_2960.method_60655("minecraft", path);
      } catch (Exception var2) {
         return null;
      }
   }

   private InputStream open(class_2960 id) throws IOException {
      Optional<class_3298> resource = this.manager.method_14486(id);
      return resource.isPresent() ? resource.get().method_14482() : null;
   }

   @Override
   public String getPrefix() {
      return "assets";
   }

   @Override
   public boolean hasAsset(Link link) {
      return this.assets.containsKey(link.path);
   }

   @Override
   public InputStream getAsset(Link link) throws IOException {
      class_2960 id = this.assets.get(link.path);
      return id == null ? null : this.open(id);
   }

   @Override
   public File getFile(Link link) {
      return null;
   }

   @Override
   public Link getLink(File file) {
      return null;
   }

   @Override
   public void getLinksFromPath(Collection<Link> links, Link link, boolean recursive) {
      String path = !link.path.isEmpty() && !link.path.equals("/") ? (link.path.endsWith("/") ? link.path : link.path + "/") : "";
      if (path.isEmpty() || "models/cem/".startsWith(path) || path.startsWith("models/cem/")) {
         for (String asset : this.assets.keySet()) {
            if (asset.startsWith(path)) {
               String rest = asset.substring(path.length());
               int slash = rest.indexOf(47);
               if (slash < 0) {
                  links.add(Link.assets(asset));
               } else if (recursive) {
                  links.add(Link.assets(asset));
                  links.add(Link.assets(path + rest.substring(0, slash) + "/"));
               } else {
                  links.add(Link.assets(path + rest.substring(0, slash) + "/"));
               }
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static final class Textures {
      final Map<String, class_2960> byPath = new LinkedHashMap<>();
      final Map<String, List<class_2960>> byName = new LinkedHashMap<>();
      final Map<String, List<class_2960>> byFolder = new LinkedHashMap<>();
   }
}

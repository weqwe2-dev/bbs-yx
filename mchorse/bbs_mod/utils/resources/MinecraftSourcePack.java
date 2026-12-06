package mchorse.bbs_mod.utils.resources;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import mchorse.bbs_mod.resources.ISourcePack;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.DataPath;
import mchorse.bbs_mod.utils.StringUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_3300;

@Environment(EnvType.CLIENT)
public class MinecraftSourcePack implements ISourcePack {
   private final class_3300 manager;
   private Map<String, Object> links = new HashMap<>();

   public MinecraftSourcePack() {
      this.manager = class_310.method_1551().method_1478();
      this.setupPaths();
   }

   public void setupPaths() {
      Map<class_2960, List<class_3298>> map = this.manager
         .method_41265("textures", l -> l.method_12836().equals("minecraft") && l.method_12832().endsWith(".png"));

      for (class_2960 id : map.keySet()) {
         DataPath path = new DataPath(id.method_12832());
         this.insert(path);
      }
   }

   private void insert(DataPath path) {
      Map<String, Object> links = this.links;

      for (String string : path.strings) {
         if (string.endsWith(".png")) {
            links.put(string, string);
            return;
         }

         if (!links.containsKey(string)) {
            links.put(string, new HashMap());
         }

         links = (Map<String, Object>)links.get(string);
      }
   }

   @Override
   public String getPrefix() {
      return "minecraft";
   }

   @Override
   public boolean hasAsset(Link link) {
      return this.manager.method_14486(class_2960.method_60654(link.toString())).isPresent();
   }

   @Override
   public InputStream getAsset(Link link) throws IOException {
      Optional<class_3298> resource = this.manager.method_14486(class_2960.method_60654(link.toString()));
      return resource.isPresent() ? resource.get().method_14482() : null;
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
      String path = link.path.endsWith("/") ? link.path.substring(0, link.path.length() - 1) : link.path;
      Map<String, Object> allLinks = this.findBasePath(path);
      if (allLinks != null) {
         this.traverse(links, path, allLinks, recursive);
      }
   }

   private Map<String, Object> findBasePath(String path) {
      if (path.isEmpty()) {
         return this.links;
      } else {
         DataPath dataPath = new DataPath(path);
         map = this.links;

         for (String next : dataPath.strings) {
            if (!(map.get(next) instanceof Map map)) {
               return null;
            }
         }

         return map;
      }
   }

   private void traverse(Collection<Link> links, String path, Map<String, Object> allLinks, boolean recursive) {
      for (Entry<String, Object> entry : allLinks.entrySet()) {
         if (entry.getValue() instanceof Map) {
            if (recursive) {
               this.traverse(links, StringUtils.combinePaths(path, entry.getKey()), (Map<String, Object>)entry.getValue(), recursive);
            }

            links.add(new Link(this.getPrefix(), StringUtils.combinePaths(path, entry.getKey()) + "/"));
         } else {
            links.add(new Link(this.getPrefix(), StringUtils.combinePaths(path, entry.getKey())));
         }
      }
   }
}

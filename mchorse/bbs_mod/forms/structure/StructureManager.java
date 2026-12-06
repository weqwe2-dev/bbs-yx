package mchorse.bbs_mod.forms.structure;

import java.io.File;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.resources.Link;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2487;
import net.minecraft.class_2505;
import net.minecraft.class_2507;
import net.minecraft.class_310;
import net.minecraft.class_5218;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.CLIENT)
public class StructureManager {
   private static final Map<String, SoftReference<StructureRenderData>> CACHE = new HashMap<>();
   private static final Set<String> FAILED = new HashSet<>();
   private static StructureRenderData preview;
   private static final String PREVIEW_PREFIX = "bbs:preview/";
   private static final String ASSETS_PREFIX = "assets:";
   private static final String EXTENSION = ".nbt";
   private static int previews;
   private static MinecraftServer lastServer;
   private static int generation;

   public static void setPreview(StructureRenderData data) {
      preview = data;
   }

   public static String nextPreviewId() {
      return "bbs:preview/" + ++previews;
   }

   public static int getGeneration() {
      checkServer();
      return generation;
   }

   public static void invalidate() {
      CACHE.clear();
      FAILED.clear();
      generation++;
   }

   private static void checkServer() {
      MinecraftServer server = class_310.method_1551().method_1576();
      if (server != lastServer) {
         lastServer = server;
         invalidate();
      }
   }

   private static Path getGeneratedPath() {
      MinecraftServer server = class_310.method_1551().method_1576();
      return server == null ? null : server.method_27050(class_5218.field_24185);
   }

   public static File getAssetsFolder() {
      return BBSMod.getAssetsPath("structures");
   }

   public static String assetId(String path) {
      return "assets:" + path;
   }

   private static String toAssetId(Link link) {
      String path = link.path.substring("structures".length() + 1);
      return assetId(path.substring(0, path.length() - ".nbt".length()));
   }

   private static Link toAssetLink(String id) {
      return Link.assets("structures/" + id.substring("assets:".length()) + ".nbt");
   }

   public static List<String> getStructureIds() {
      checkServer();
      List<String> ids = new ArrayList<>();
      collectAssetIds(ids);
      collectWorldIds(ids);
      return ids;
   }

   private static void collectAssetIds(List<String> ids) {
      for (Link link : BBSMod.getProvider().getLinksFromPath(Link.assets("structures"))) {
         if (link.path.endsWith(".nbt")) {
            ids.add(toAssetId(link));
         }
      }
   }

   private static void collectWorldIds(List<String> ids) {
      Path generated = getGeneratedPath();
      if (generated != null && Files.isDirectory(generated)) {
         try (Stream<Path> namespaces = Files.list(generated)) {
            namespaces.filter(x$0 -> Files.isDirectory(x$0)).forEach(namespace -> {
               Path structures = namespace.resolve("structures");
               if (Files.isDirectory(structures)) {
                  try (Stream<Path> files = Files.walk(structures)) {
                     files.filter(p -> p.getFileName().toString().endsWith(".nbt")).forEach(file -> {
                        String relative = structures.relativize(file).toString().replace('\\', '/');
                        relative = relative.substring(0, relative.length() - ".nbt".length());
                        ids.add(namespace.getFileName() + ":" + relative);
                     });
                  } catch (Exception var8) {
                     var8.printStackTrace();
                  }
               }
            });
         } catch (Exception var7) {
            var7.printStackTrace();
         }
      }
   }

   public static StructureRenderData get(String id) {
      checkServer();
      if (id != null && id.startsWith("bbs:preview/")) {
         return preview != null && preview.id.equals(id) ? preview : null;
      } else if (id != null && !id.isEmpty() && !FAILED.contains(id)) {
         SoftReference<StructureRenderData> cached = CACHE.get(id);
         StructureRenderData data = cached == null ? null : cached.get();
         if (data != null) {
            return data;
         } else {
            try {
               class_2487 root = id.startsWith("assets:") ? readAsset(id) : readGenerated(id);
               if (root == null) {
                  FAILED.add(id);
                  return null;
               } else {
                  data = StructureRenderData.parse(id, root);
                  CACHE.put(id, new SoftReference<>(data));
                  return data;
               }
            } catch (Exception var4) {
               var4.printStackTrace();
               FAILED.add(id);
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static class_2487 readAsset(String id) throws Exception {
      Link link = toAssetLink(id);
      if (!link.path.contains("..") && BBSMod.getProvider().hasAsset(link)) {
         class_2487 var3;
         try (InputStream stream = BBSMod.getProvider().getAsset(link)) {
            var3 = class_2507.method_10629(stream, class_2505.method_53898());
         }

         return var3;
      } else {
         return null;
      }
   }

   private static class_2487 readGenerated(String id) throws Exception {
      Path generated = getGeneratedPath();
      if (generated == null) {
         return null;
      } else {
         int colon = id.indexOf(58);
         String namespace = colon < 0 ? "minecraft" : id.substring(0, colon);
         String path = colon < 0 ? id : id.substring(colon + 1);
         Path file = generated.resolve(namespace).resolve("structures").resolve(path + ".nbt").normalize();
         return file.startsWith(generated.normalize()) && Files.isRegularFile(file) ? class_2507.method_30613(file, class_2505.method_53898()) : null;
      }
   }
}

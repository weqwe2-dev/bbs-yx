package mchorse.bbs_mod.emotecraft;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.MolangHelper;
import mchorse.bbs_mod.cubic.data.animation.Animation;
import mchorse.bbs_mod.cubic.data.animation.Animations;
import mchorse.bbs_mod.cubic.model.ModelManager;
import mchorse.bbs_mod.emotecraft.converter.EmotecraftToBBS;
import mchorse.bbs_mod.emotecraft.parser.EmotecraftParser;
import mchorse.bbs_mod.emotecraft.ui.IEmoteBrowserHost;
import mchorse.bbs_mod.math.molang.MolangParser;
import net.fabricmc.loader.api.FabricLoader;

public class EmoteLibrary {
   public static final Map<String, Animation> EMOTES = new LinkedHashMap<>();
   public static final Map<String, EmotecraftParser.EmoteResult> METADATA = new LinkedHashMap<>();
   private static final Map<Animations, Map<String, Animation>> INJECTED_ANIMS = new WeakHashMap<>();
   private static final Set<IEmoteBrowserHost> HOSTS = Collections.newSetFromMap(new WeakHashMap<>());
   private static MolangParser parser;

   public static MolangParser getParser() {
      if (parser == null) {
         parser = new MolangParser();
         MolangHelper.registerVars(parser);
      }

      return parser;
   }

   public static List<File> getSearchDirectories() {
      ArrayList var0 = new ArrayList();
      LinkedHashSet var1 = new LinkedHashSet();

      try {
         Path var2 = FabricLoader.getInstance().getConfigDir();
         File var3 = var2.resolve("bbs/emotes").toFile();
         if (!var3.exists()) {
            var3.mkdirs();
         }

         addDirUnique(var0, var1, var3);
         File var4 = var2.resolve("bbs/assets/emotes").toFile();
         if (var4.exists()) {
            addDirUnique(var0, var1, var4);
         }

         File var5 = FabricLoader.getInstance().getGameDir().resolve("emotes").toFile();
         if (var5.exists()) {
            addDirUnique(var0, var1, var5);
         }

         File var6 = var2.resolve("emotecraft").toFile();
         if (var6.exists()) {
            addDirUnique(var0, var1, var6);
         }
      } catch (Throwable var10) {
      }

      String var11 = System.getProperty("user.home", "");
      String[] var12 = new String[]{
         "AppData/Roaming/.fastclient/profiles/bbs/config/bbs/emotes",
         "AppData/Roaming/.fastclient/profiles/bbs/config/bbs/assets/emotes",
         "AppData/Roaming/.minecraft/config/bbs/emotes",
         "AppData/Roaming/.minecraft/emotes",
         "Desktop/emote/emotes",
         "config/bbs/emotes",
         "config/bbs/assets/emotes"
      };

      for (String var7 : var12) {
         File var8 = new File(var11, var7);
         if (var8.exists()) {
            addDirUnique(var0, var1, var8);
         }

         File var9 = new File(var7);
         if (var9.exists()) {
            addDirUnique(var0, var1, var9);
         }
      }

      return var0;
   }

   private static void addDirUnique(List<File> var0, Set<String> var1, File var2) {
      try {
         String var3 = var2.getCanonicalPath().toLowerCase();
         if (var1.add(var3)) {
            var0.add(var2);
         }
      } catch (Throwable var5) {
         String var4 = var2.getAbsolutePath().toLowerCase();
         if (var1.add(var4)) {
            var0.add(var2);
         }
      }
   }

   public static File getPrimaryEmotesDir() {
      List var0 = getSearchDirectories();
      return var0.isEmpty() ? new File("config/bbs/emotes") : (File)var0.get(0);
   }

   public static void reload() {
      synchronized (EmoteLibrary.class) {
         EMOTES.clear();
         METADATA.clear();

         for (File var2 : getSearchDirectories()) {
            File[] var3 = var2.listFiles((var0, var1) -> var1.toLowerCase().endsWith(".emotecraft"));
            if (var3 != null) {
               for (File var7 : var3) {
                  loadFile(var7);
               }
            }
         }

         injectAllGlobal();
      }

      for (IEmoteBrowserHost var13 : snapshotHosts()) {
         try {
            var13.bbsMsOnEmotesReloaded();
         } catch (Throwable var9) {
         }
      }
   }

   public static String loadFile(File var0) {
      try {
         EmotecraftParser.EmoteResult var1 = EmotecraftParser.parse(var0);
         synchronized (EmoteLibrary.class) {
            String var3 = resolveCleanId(var0, var1);
            Animation var4 = EmotecraftToBBS.convert(var3, var1, getParser());
            EMOTES.put(var3, var4);
            METADATA.put(var3, var1);
            return var3;
         }
      } catch (Throwable var7) {
         return null;
      }
   }

   public static String resolveCleanId(File var0, EmotecraftParser.EmoteResult var1) {
      String var2 = stripExtension(var0.getName());
      String var3 = "";
      if (var1 != null && var1.name != null && !var1.name.isBlank()) {
         String var4 = var1.name.trim();
         if (var4.startsWith("{")) {
            var3 = extractJsonDisplayText(var4);
         } else {
            var3 = var4;
         }
      }

      String var8 = sanitizeId(var3);
      if (var8.isEmpty() || var8.length() < 2) {
         var8 = sanitizeId(var2);
      }

      if (var3.isEmpty() && !var2.isEmpty()) {
         var8 = sanitizeId(var2);
      }

      if (var1 != null && var1.name != null && var1.name.trim().startsWith("{")) {
         var8 = sanitizeId(var2);
      }

      if (var8.isEmpty()) {
         var8 = "emote_" + Math.abs(var0.getName().hashCode());
      }

      if (EMOTES.containsKey(var8)) {
         EmotecraftParser.EmoteResult var5 = METADATA.get(var8);
         if (isSameEmote(var5, var1, var2)) {
            return var8;
         }
      }

      String var9 = var8;

      for (int var6 = 2; EMOTES.containsKey(var9); var6++) {
         EmotecraftParser.EmoteResult var7 = METADATA.get(var9);
         if (isSameEmote(var7, var1, var2)) {
            return var9;
         }

         var9 = var8 + "_" + var6;
      }

      return var9;
   }

   private static boolean isSameEmote(EmotecraftParser.EmoteResult var0, EmotecraftParser.EmoteResult var1, String var2) {
      if (var0 == null || var1 == null) {
         return false;
      } else {
         return var0 == var1
            ? true
            : var0.endTick == var1.endTick && var0.stopTick == var1.stopTick && var0.isLooped == var1.isLooped && var0.parts.size() == var1.parts.size();
      }
   }

   private static String extractJsonDisplayText(String var0) {
      try {
         JsonElement var1 = JsonParser.parseString(var0);
         if (var1.isJsonObject()) {
            JsonObject var2 = var1.getAsJsonObject();
            if (var2.has("fallback") && !var2.get("fallback").isJsonNull()) {
               String var3 = var2.get("fallback").getAsString().replaceAll("§.", "");
               String var4 = sanitizeId(var3);
               if (var4.length() >= 3 && !var4.matches("^[0-9a-z_]{0,2}$")) {
                  return var3;
               }
            }

            if (var2.has("text") && !var2.get("text").isJsonNull()) {
               String var6 = var2.get("text").getAsString().replaceAll("§.", "");
               if (!var6.isBlank()) {
                  return var6;
               }
            }
         }
      } catch (Throwable var5) {
      }

      return "";
   }

   private static String stripExtension(String var0) {
      int var1 = var0.lastIndexOf(46);
      return var1 > 0 ? var0.substring(0, var1) : var0;
   }

   public static void injectAll(Animations var0) {
      if (var0 != null) {
         synchronized (EmoteLibrary.class) {
            Map var2 = INJECTED_ANIMS.computeIfAbsent(var0, var0x -> new LinkedHashMap<>());
            Iterator var3 = var2.entrySet().iterator();

            while (var3.hasNext()) {
               Entry var4 = (Entry)var3.next();
               String var5 = (String)var4.getKey();
               if (!EMOTES.containsKey(var5)) {
                  if (var0.animations != null && var0.animations.get(var5) == var4.getValue()) {
                     var0.animations.remove(var5);
                  }

                  var3.remove();
               }
            }

            for (Entry var9 : EMOTES.entrySet()) {
               var0.add((Animation)var9.getValue());
               var2.put((String)var9.getKey(), (Animation)var9.getValue());
            }
         }
      }
   }

   public static void injectAll(ModelInstance var0) {
      if (var0 != null && var0.animations != null) {
         injectAll(var0.animations);
      }
   }

   public static void injectAllGlobal() {
      try {
         ModelManager var0 = BBSModClient.getModels();
         if (var0 != null && var0.models != null) {
            for (ModelInstance var3 : new ArrayList<>(var0.models.values())) {
               injectAll(var3);
            }
         }
      } catch (Throwable var4) {
      }
   }

   public static EmotecraftParser.EmoteResult getMetadata(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         synchronized (EmoteLibrary.class) {
            return METADATA.get(var0);
         }
      } else {
         return null;
      }
   }

   public static boolean isLooped(String var0) {
      EmotecraftParser.EmoteResult var1 = getMetadata(var0);
      return var1 != null && var1.isLooped;
   }

   public static int getLoopReturnTick(String var0) {
      EmotecraftParser.EmoteResult var1 = getMetadata(var0);
      if (var1 != null && var1.isLooped) {
         int var2 = Math.max(0, var1.returnTick - 1);
         Animation var3;
         synchronized (EmoteLibrary.class) {
            var3 = EMOTES.get(var0);
         }

         if (var3 != null) {
            int var7 = var3.getLengthInTicks();
            if (var7 > 0 && var2 >= var7) {
               var2 = var7 - 1;
            }
         }

         return var2;
      } else {
         return 0;
      }
   }

   public static void registerHost(IEmoteBrowserHost var0) {
      if (var0 != null) {
         synchronized (HOSTS) {
            HOSTS.add(var0);
         }
      }
   }

   public static void notifyModelLoaded(ModelInstance var0) {
      if (var0 != null) {
         for (IEmoteBrowserHost var2 : snapshotHosts()) {
            try {
               var2.bbsMsOnModelLoaded(var0);
            } catch (Throwable var4) {
            }
         }
      }
   }

   private static List<IEmoteBrowserHost> snapshotHosts() {
      synchronized (HOSTS) {
         return new ArrayList<>(HOSTS);
      }
   }

   public static String sanitizeId(String var0) {
      if (var0 == null) {
         return "";
      } else {
         String var1 = var0.replaceAll("§.", "").replaceAll("&[0-9a-fA-Fk-oK-OrR]", "");
         return var1.toLowerCase().replaceAll("[^a-z0-9_]+", "_").replaceAll("^_+|_+$", "");
      }
   }
}

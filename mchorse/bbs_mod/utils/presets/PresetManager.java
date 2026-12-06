package mchorse.bbs_mod.utils.presets;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.data.DataToString;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;

public class PresetManager {
   public static final PresetManager CLIPS = new PresetManager(BBSMod.getSettingsPath("presets/clips"));
   public static final PresetManager LAYOUTS = new PresetManager(BBSMod.getSettingsPath("presets/layouts"));
   public static final PresetManager PARTICLE_LAYOUTS = new PresetManager(BBSMod.getSettingsPath("presets/particle_layouts"));
   public static final PresetManager BODY_PARTS = new PresetManager(BBSMod.getSettingsPath("presets/body_parts"));
   public static final PresetManager TEXTURES = new PresetManager(BBSMod.getSettingsPath("presets/textures"));
   public static final PresetManager KEYFRAMES = new PresetManager(BBSMod.getSettingsPath("presets/keyframes"));
   public static final PresetManager GUNS = new PresetManager(BBSMod.getSettingsPath("presets/guns"));
   public static final PresetManager ANIMATION_STATES = new PresetManager(BBSMod.getSettingsPath("presets/animation_states"));
   public static final PresetManager REPLAYS = new PresetManager(BBSMod.getSettingsPath("presets/replays"));
   public static final PresetManager MODEL_WELDS = new PresetManager(BBSMod.getSettingsPath("presets/model_welds"));
   private final File folder;
   private final Path rootPath;

   public PresetManager(File folder) {
      this.folder = folder;
      this.folder.mkdirs();

      Path p;
      try {
         p = this.folder.getCanonicalFile().toPath();
      } catch (IOException var4) {
         p = this.folder.toPath().toAbsolutePath().normalize();
      }

      this.rootPath = p;
   }

   public File getFolder() {
      return this.folder;
   }

   public MapType load(String id) {
      File file = this.fileForPresetId(id);
      if (file != null && file.isFile()) {
         try {
            BaseType read = DataToString.read(file);
            if (read.isMap()) {
               return read.asMap();
            }
         } catch (Exception var4) {
            var4.printStackTrace();
         }

         return null;
      } else {
         return null;
      }
   }

   public void save(String id, MapType mapType) {
      File file = this.fileForPresetId(id);
      if (file != null) {
         File parent = file.getParentFile();
         if (parent != null) {
            parent.mkdirs();
         }

         DataToString.writeSilently(file, mapType, true);
      }
   }

   public List<String> listDirectory(String relativePath) {
      ArrayList<String> strings = new ArrayList<>();
      File dir = this.directoryForRelative(relativePath);
      if (dir != null && dir.isDirectory()) {
         if (relativePath != null && !relativePath.isEmpty()) {
            strings.add("..");
         }

         File[] files = dir.listFiles();
         if (files == null) {
            return strings;
         } else {
            Arrays.sort(files, (a, b) -> {
               if (a.isDirectory() != b.isDirectory()) {
                  return a.isDirectory() ? -1 : 1;
               } else {
                  return a.getName().compareToIgnoreCase(b.getName());
               }
            });

            for (File file : files) {
               String name = file.getName();
               if (file.isDirectory()) {
                  strings.add(name + "/");
               } else if (name.endsWith(".json")) {
                  strings.add(name.substring(0, name.length() - 5));
               }
            }

            return strings;
         }
      } else {
         return strings;
      }
   }

   public List<String> getKeys() {
      List<String> keys = new ArrayList<>();

      for (String s : this.listDirectory("")) {
         if (!s.endsWith("/")) {
            keys.add(s);
         }
      }

      return keys;
   }

   public static String joinRelative(String cwd, String name) {
      return cwd.isEmpty() ? name : cwd + "/" + name;
   }

   private File directoryForRelative(String relativePath) {
      if (relativePath != null && !relativePath.isEmpty()) {
         Path sub = Paths.get(relativePath.replace('/', File.separatorChar));
         Path resolved = this.rootPath.resolve(sub).normalize();
         return !resolved.startsWith(this.rootPath) ? null : resolved.toFile();
      } else {
         return this.folder;
      }
   }

   private File fileForPresetId(String id) {
      if (id != null && !id.isEmpty()) {
         Path resolved = this.rootPath.resolve(id + ".json").normalize();
         return !resolved.startsWith(this.rootPath) ? null : resolved.toFile();
      } else {
         return null;
      }
   }
}

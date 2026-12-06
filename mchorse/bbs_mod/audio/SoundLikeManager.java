package mchorse.bbs_mod.audio;

import com.mojang.logging.LogUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.data.storage.DataFileStorage;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.data.types.StringType;
import mchorse.bbs_mod.resources.Link;
import org.slf4j.Logger;

public class SoundLikeManager {
   private static final String LIKED_SOUNDS_FILE = "liked_sounds.dat";
   private static final Logger LOGGER = LogUtils.getLogger();
   private final LinkedHashMap<String, SoundLikeManager.LikedSound> likedSounds = new LinkedHashMap<>();
   private DataFileStorage storage;
   private boolean loadErrorLogged = false;
   private boolean saveErrorLogged = false;

   public SoundLikeManager() {
      File dataDir = new File(BBSMod.getSettingsFolder().getParentFile(), "data");
      File audioDir = new File(dataDir, "audio");
      if (!audioDir.exists()) {
         audioDir.mkdirs();
      }

      File configFile = new File(audioDir, "liked_sounds.dat");
      this.storage = new DataFileStorage(configFile);
      this.loadLikedSounds();
   }

   private void loadLikedSounds() {
      if (this.storage.getFile().exists()) {
         try {
            BaseType data = this.storage.read();
            if (data != null && data.isList()) {
               this.likedSounds.clear();

               for (BaseType item : data.asList()) {
                  if (item.isString()) {
                     this.addLoadedLikedSound(item.asString(), null);
                  } else if (item.isMap()) {
                     MapType map = item.asMap();
                     BaseType pathEntry = map.get("path");
                     if (pathEntry != null && pathEntry.isString()) {
                        String path = pathEntry.asString();
                        BaseType nameEntry = map.get("name");
                        String display = nameEntry != null && nameEntry.isString() ? nameEntry.asString() : null;
                        this.addLoadedLikedSound(path, display);
                     }
                  }
               }
            }
         } catch (Exception var10) {
            if (!this.loadErrorLogged) {
               LOGGER.error("Failed to load liked sounds from " + this.storage.getFile().getAbsolutePath(), var10);
               this.loadErrorLogged = true;
            }
         }
      }
   }

   private void saveLikedSounds() {
      try {
         ListType listData = new ListType();

         for (SoundLikeManager.LikedSound sound : this.likedSounds.values()) {
            MapType map = new MapType();
            map.put("path", new StringType(sound.getPath()));
            map.put("name", new StringType(sound.getDisplayName()));
            listData.add(map);
         }

         this.storage.write(listData);
      } catch (Exception var5) {
         if (!this.saveErrorLogged) {
            LOGGER.error("Failed to save liked sounds to " + this.storage.getFile().getAbsolutePath(), var5);
            this.saveErrorLogged = true;
         }
      }
   }

   public void setSoundLiked(String soundName, String displayName, boolean liked) {
      String normalized = this.normalizePath(soundName);
      if (normalized != null) {
         this.setSoundLikedNormalized(normalized, displayName, liked);
      }
   }

   private void setSoundLikedNormalized(String normalized, String displayName, boolean liked) {
      if (displayName == null) {
         displayName = this.getDefaultDisplayName(normalized);
      }

      boolean changed;
      if (liked) {
         SoundLikeManager.LikedSound previous = this.likedSounds.put(normalized, new SoundLikeManager.LikedSound(normalized, displayName));
         changed = previous == null || !previous.getDisplayName().equals(displayName);
      } else {
         changed = this.likedSounds.remove(normalized) != null;
      }

      if (changed) {
         this.saveLikedSounds();
      }
   }

   public boolean isSoundLiked(String soundName) {
      String normalized = this.normalizePath(soundName);
      return normalized != null && this.likedSounds.containsKey(normalized);
   }

   public boolean toggleSoundLiked(String soundName) {
      return this.toggleSoundLiked(soundName, null);
   }

   public boolean toggleSoundLiked(String soundName, String displayName) {
      String normalized = this.normalizePath(soundName);
      if (normalized == null) {
         return false;
      } else {
         boolean liked = !this.likedSounds.containsKey(normalized);
         this.setSoundLikedNormalized(normalized, displayName, liked);
         LOGGER.info("Toggled liked status for sound: " + normalized + " to " + (liked ? "liked" : "unliked"));
         return liked;
      }
   }

   public String getDisplayName(String soundName) {
      String normalized = this.normalizePath(soundName);
      if (normalized == null) {
         return null;
      } else {
         SoundLikeManager.LikedSound sound = this.likedSounds.get(normalized);
         return sound != null ? sound.getDisplayName() : null;
      }
   }

   public List<SoundLikeManager.LikedSound> getLikedSounds() {
      return new ArrayList<>(this.likedSounds.values());
   }

   public void removeSound(String soundName) {
      String normalized = this.normalizePath(soundName);
      if (normalized != null) {
         if (this.likedSounds.remove(normalized) != null) {
            this.saveLikedSounds();
            LOGGER.info("Removed sound: " + normalized);
         }
      }
   }

   private String normalizePath(String soundName) {
      return soundName != null && !soundName.isEmpty() ? Link.create(soundName).toString() : null;
   }

   private String getDefaultDisplayName(String soundName) {
      Link link = Link.create(soundName);
      return link.path != null && !link.path.isEmpty() ? link.path : link.toString();
   }

   private void addLoadedLikedSound(String soundPath, String displayName) {
      String normalized = this.normalizePath(soundPath);
      if (normalized != null) {
         if (displayName == null) {
            displayName = this.getDefaultDisplayName(normalized);
         }

         this.likedSounds.put(normalized, new SoundLikeManager.LikedSound(normalized, displayName));
      }
   }

   public static class LikedSound {
      private final String path;
      private final String displayName;

      public LikedSound(String path, String displayName) {
         this.path = path;
         this.displayName = displayName;
      }

      public String getPath() {
         return this.path;
      }

      public String getDisplayName() {
         return this.displayName;
      }
   }
}

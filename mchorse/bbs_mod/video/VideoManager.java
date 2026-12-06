package mchorse.bbs_mod.video;

import java.io.File;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.resources.Link;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VideoManager {
   private static final long STOP_MS = 5000L;
   private static final long DELETE_MS = 60000L;
   private static final long RETRY_MS = 3000L;
   private final Map<Link, VideoPlayer> players = new HashMap<>();
   private final Map<Object, VideoManager.PlayerEntry> ownedPlayers = new IdentityHashMap<>();
   private long frame;

   public VideoPlayer get(Link link) {
      if (!this.players.containsKey(link)) {
         File file = BBSMod.getProvider().getFile(link);
         VideoPlayer player = null;
         if (file != null && file.isFile()) {
            player = new VideoPlayer(file);
         }

         this.players.put(link, player);
         return player;
      } else {
         return this.players.get(link);
      }
   }

   public VideoPlayer getPlayer(Object owner, Link link) {
      VideoManager.PlayerEntry entry = this.ownedPlayers.get(owner);
      long now = System.currentTimeMillis();
      if (entry == null) {
         entry = this.adopt(owner, link);
      }

      boolean broken = entry != null && (entry.player == null || entry.player.isInvalid());
      boolean retry = broken && now - entry.createdAt > 3000L;
      if (entry == null || !entry.link.equals(link) || retry) {
         if (entry != null && entry.player != null) {
            entry.player.delete();
         }

         File file = BBSMod.getProvider().getFile(link);
         VideoPlayer player = file != null && file.isFile() ? new VideoPlayer(file) : null;
         entry = new VideoManager.PlayerEntry(link, player);
         this.ownedPlayers.put(owner, entry);
      }

      entry.lastUsed = now;
      entry.frame = this.frame;
      return entry.player;
   }

   private VideoManager.PlayerEntry adopt(Object owner, Link link) {
      Object taken = null;
      VideoManager.PlayerEntry adopted = null;

      for (Entry<Object, VideoManager.PlayerEntry> pair : this.ownedPlayers.entrySet()) {
         VideoManager.PlayerEntry entry = pair.getValue();
         if (entry.frame < this.frame && entry.link.equals(link) && entry.player != null && !entry.player.isInvalid()) {
            taken = pair.getKey();
            adopted = entry;
            break;
         }
      }

      if (adopted != null) {
         this.ownedPlayers.remove(taken);
         this.ownedPlayers.put(owner, adopted);
      }

      return adopted;
   }

   public void release(Object owner) {
      VideoManager.PlayerEntry entry = this.ownedPlayers.remove(owner);
      if (entry != null && entry.player != null) {
         entry.player.delete();
      }
   }

   public void startFrame() {
      this.frame++;
   }

   public void update() {
      if (!this.ownedPlayers.isEmpty()) {
         long now = System.currentTimeMillis();
         Iterator<VideoManager.PlayerEntry> it = this.ownedPlayers.values().iterator();

         while (it.hasNext()) {
            VideoManager.PlayerEntry entry = it.next();
            if (now - entry.lastUsed > 60000L) {
               if (entry.player != null) {
                  entry.player.delete();
               }

               it.remove();
            } else if (entry.player != null && now - entry.lastUsed > 5000L) {
               entry.player.stop();
            }
         }
      }
   }

   public void delete() {
      for (VideoPlayer player : this.players.values()) {
         if (player != null) {
            player.delete();
         }
      }

      this.players.clear();

      for (VideoManager.PlayerEntry entry : this.ownedPlayers.values()) {
         if (entry.player != null) {
            entry.player.delete();
         }
      }

      this.ownedPlayers.clear();
   }

   @Environment(EnvType.CLIENT)
   private static class PlayerEntry {
      public final Link link;
      public final VideoPlayer player;
      public final long createdAt = System.currentTimeMillis();
      public long lastUsed;
      public long frame = -1L;

      public PlayerEntry(Link link, VideoPlayer player) {
         this.link = link;
         this.player = player;
      }
   }
}

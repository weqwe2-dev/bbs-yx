package mchorse.bbs_mod.coop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.BBSMod;

public class CoOpFriendManager {
   private static final CoOpFriendManager INSTANCE = new CoOpFriendManager();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private final Map<String, CoOpFriend> friends = new LinkedHashMap<>();
   private boolean loaded = false;

   private CoOpFriendManager() {
   }

   public static CoOpFriendManager getInstance() {
      if (!INSTANCE.loaded) {
         INSTANCE.load();
      }

      return INSTANCE;
   }

   public synchronized void load() {
      this.friends.clear();
      this.loaded = true;
      File var1 = this.getFile();
      if (var1 != null && var1.exists()) {
         try {
            try (FileReader var2 = new FileReader(var1, StandardCharsets.UTF_8)) {
               JsonElement var3 = JsonParser.parseReader(var2);
               if (var3.isJsonObject()) {
                  JsonObject var4 = var3.getAsJsonObject();
                  if (!var4.has("friends") || !var4.get("friends").isJsonArray()) {
                     return;
                  }

                  for (JsonElement var7 : var4.getAsJsonArray("friends")) {
                     if (var7.isJsonObject()) {
                        JsonObject var8 = var7.getAsJsonObject();
                        String var9 = var8.has("username") ? var8.get("username").getAsString() : "";
                        if (!var9.isEmpty()) {
                           String var10 = var8.has("nickname") ? var8.get("nickname").getAsString() : "";
                           boolean var11 = var8.has("favorite") && var8.get("favorite").getAsBoolean();
                           long var12 = var8.has("lastSeen") ? var8.get("lastSeen").getAsLong() : System.currentTimeMillis();
                           String var14 = var8.has("note") ? var8.get("note").getAsString() : "";
                           this.friends.put(var9.toLowerCase(), new CoOpFriend(var9, var10, var11, var12, var14));
                        }
                     }
                  }

                  return;
               }
            }
         } catch (Exception var17) {
         }
      }
   }

   public synchronized void save() {
      File var1 = this.getFile();
      if (var1 != null) {
         try {
            File var2 = var1.getParentFile();
            if (var2 != null && !var2.exists()) {
               var2.mkdirs();
            }

            JsonObject var3 = new JsonObject();
            JsonArray var4 = new JsonArray();

            for (CoOpFriend var6 : this.friends.values()) {
               JsonObject var7 = new JsonObject();
               var7.addProperty("username", var6.getUsername());
               var7.addProperty("nickname", var6.getNickname());
               var7.addProperty("favorite", var6.isFavorite());
               var7.addProperty("lastSeen", var6.getLastSeenMs());
               var7.addProperty("note", var6.getNote());
               var4.add(var7);
            }

            var3.add("friends", var4);

            try (FileWriter var11 = new FileWriter(var1, StandardCharsets.UTF_8)) {
               GSON.toJson(var3, var11);
            }
         } catch (Exception var10) {
         }
      }
   }

   public synchronized List<CoOpFriend> getFriends() {
      ArrayList var1 = new ArrayList<>(this.friends.values());
      var1.sort(Comparator.comparing(CoOpFriend::isFavorite).reversed().thenComparing(CoOpFriend::getUsername, String.CASE_INSENSITIVE_ORDER));
      return Collections.unmodifiableList(var1);
   }

   public synchronized CoOpFriend addFriend(String var1) {
      if (var1 != null && !var1.trim().isEmpty()) {
         String var2 = var1.trim();
         String var3 = var2.toLowerCase();
         CoOpFriend var4 = this.friends.get(var3);
         if (var4 != null) {
            var4.setLastSeenMs(System.currentTimeMillis());
            this.save();
            return var4;
         } else {
            CoOpFriend var5 = new CoOpFriend(var2);
            this.friends.put(var3, var5);
            this.save();
            return var5;
         }
      } else {
         return null;
      }
   }

   public synchronized boolean removeFriend(String var1) {
      if (var1 == null) {
         return false;
      } else {
         CoOpFriend var2 = this.friends.remove(var1.trim().toLowerCase());
         if (var2 != null) {
            this.save();
            return true;
         } else {
            return false;
         }
      }
   }

   public synchronized void toggleFavorite(String var1) {
      if (var1 != null) {
         CoOpFriend var2 = this.friends.get(var1.trim().toLowerCase());
         if (var2 != null) {
            var2.setFavorite(!var2.isFavorite());
            this.save();
         }
      }
   }

   public synchronized void setNickname(String var1, String var2) {
      if (var1 != null) {
         CoOpFriend var3 = this.friends.get(var1.trim().toLowerCase());
         if (var3 != null) {
            var3.setNickname(var2);
            this.save();
         }
      }
   }

   public synchronized boolean isFriend(String var1) {
      return var1 == null ? false : this.friends.containsKey(var1.trim().toLowerCase());
   }

   private File getFile() {
      try {
         return BBSMod.getSettingsPath("coop_friends.json");
      } catch (Throwable var2) {
         return new File("config/bbs/coop_friends.json");
      }
   }
}

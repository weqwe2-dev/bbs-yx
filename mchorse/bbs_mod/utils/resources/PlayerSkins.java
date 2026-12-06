package mchorse.bbs_mod.utils.resources;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSResources;
import mchorse.bbs_mod.data.DataToString;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_640;

@Environment(EnvType.CLIENT)
public class PlayerSkins {
   public static final String SOURCE = "player";
   private static final Pattern NICKNAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
   private static final long TTL = 86400000L;
   private static final String PROFILE_URL = "https://api.mojang.com/users/profiles/minecraft/";
   private static final String SESSION_URL = "https://sessionserver.mojang.com/session/minecraft/profile/";
   private static final String[] DEFAULT_SKINS = new String[]{"textures/entity/player/wide/steve.png", "textures/entity/steve.png"};
   private static File folder;
   private static File cacheFile;
   private static final Map<String, PlayerSkins.Entry> cache = new ConcurrentHashMap<>();
   private static final Set<String> pending = ConcurrentHashMap.newKeySet();
   private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
      Thread thread = new Thread(runnable, "BBS player skins");
      thread.setDaemon(true);
      return thread;
   });

   public static void init(File folder) {
      PlayerSkins.folder = folder;
      cacheFile = new File(folder, "cache.json");
      folder.mkdirs();
      readCache();
   }

   public static String nickname(Link link) {
      if (link != null && "player".equals(link.source)) {
         String path = link.path;
         if (path.endsWith(".png")) {
            path = path.substring(0, path.length() - 4);
         }

         return NICKNAME.matcher(path).matches() ? path : null;
      } else {
         return null;
      }
   }

   public static boolean isNickname(String nickname) {
      return nickname != null && NICKNAME.matcher(nickname).matches();
   }

   public static Link link(String nickname) {
      return new Link("player", nickname);
   }

   public static InputStream open(Link link) throws IOException {
      String nickname = nickname(link);
      if (nickname == null) {
         throw new FileNotFoundException("\"" + link + "\" isn't a player skin link!");
      } else {
         File file = getFile(nickname);
         if (file != null) {
            if (isStale(nickname)) {
               request(link, nickname, null);
            }

            return new FileInputStream(file);
         } else {
            request(link, nickname, null);
            return openDefaultSkin();
         }
      }
   }

   public static File getFile(String nickname) {
      PlayerSkins.Entry entry = cache.get(nickname.toLowerCase());
      if (entry == null) {
         return null;
      } else {
         File file = skinFile(nickname);
         return file.isFile() ? file : null;
      }
   }

   private static boolean isStale(String nickname) {
      PlayerSkins.Entry entry = cache.get(nickname.toLowerCase());
      return entry == null || System.currentTimeMillis() - entry.time > 86400000L;
   }

   private static File skinFile(String nickname) {
      return new File(folder, nickname.toLowerCase() + ".png");
   }

   public static Collection<String> getNicknames() {
      List<String> nicknames = new ArrayList<>();

      for (PlayerSkins.Entry entry : cache.values()) {
         if (skinFile(entry.name).isFile()) {
            nicknames.add(entry.name);
         }
      }

      return nicknames;
   }

   public static void forget(String nickname) {
      String key = nickname.toLowerCase();
      if (cache.remove(key) != null) {
         skinFile(key).delete();
         saveCache();
         BBSResources.markAssetsChanged();
      }
   }

   public static void request(Link link, String nickname, Consumer<Boolean> callback) {
      if (folder != null && isNickname(nickname) && pending.add(nickname.toLowerCase())) {
         String url = skinUrlFromOnlinePlayers(nickname);
         EXECUTOR.execute(() -> {
            boolean loaded = false;

            try {
               loaded = fetch(link, nickname, url);
            } catch (Exception var9) {
               var9.printStackTrace();
            } finally {
               pending.remove(nickname.toLowerCase());
            }

            if (callback != null) {
               boolean result = loaded;
               class_310.method_1551().execute(() -> callback.accept(result));
            }
         });
      }
   }

   private static boolean fetch(Link link, String nickname, String onlineUrl) throws Exception {
      String url = onlineUrl == null ? skinUrlFromMojang(nickname) : onlineUrl;
      if (url == null) {
         System.out.println("Player skin \"" + nickname + "\" couldn't be found!");
         return false;
      } else {
         BufferedImage image = ImageIO.read(new ByteArrayInputStream(download(url)));
         if (image == null) {
            System.out.println("Player skin \"" + nickname + "\" wasn't a picture!");
            return false;
         } else {
            File file = skinFile(nickname);
            ImageIO.write(PlayerSkinImage.normalize(image), "png", file);
            class_310.method_1551().execute(() -> {
               cache.put(nickname.toLowerCase(), new PlayerSkins.Entry(nickname, System.currentTimeMillis()));
               saveCache();
               BBSResources.markAssetsChanged();
               upload(link, file);
            });
            return true;
         }
      }
   }

   private static void upload(Link link, File file) {
      try (InputStream stream = new FileInputStream(file)) {
         Texture texture = BBSModClient.getTextures().createTexture(link);
         texture.bind();
         texture.uploadTexture(Pixels.fromPNGStream(stream));
         System.out.println("Player skin \"" + link + "\" was loaded!");
      } catch (Exception var7) {
         var7.printStackTrace();
      }
   }

   private static String skinUrlFromOnlinePlayers(String nickname) {
      try {
         class_634 handler = class_310.method_1551().method_1562();
         if (handler == null) {
            return null;
         }

         for (class_640 entry : handler.method_2880()) {
            GameProfile profile = entry.method_2966();
            if (nickname.equalsIgnoreCase(profile.getName())) {
               return skinUrlFromProfile(profile);
            }
         }
      } catch (Exception var5) {
      }

      return null;
   }

   private static String skinUrlFromProfile(GameProfile profile) {
      for (Property property : profile.getProperties().get("textures")) {
         String url = skinUrlFromTextures(property.value());
         if (url != null) {
            return url;
         }
      }

      return null;
   }

   private static String skinUrlFromTextures(String base64) {
      try {
         String json = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
         JsonObject textures = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures");
         return textures != null && textures.has("SKIN") ? textures.getAsJsonObject("SKIN").get("url").getAsString() : null;
      } catch (Exception var3) {
         return null;
      }
   }

   private static String skinUrlFromMojang(String nickname) throws IOException {
      String profile = get("https://api.mojang.com/users/profiles/minecraft/" + nickname);
      if (profile != null && !profile.isEmpty()) {
         JsonElement id = JsonParser.parseString(profile).getAsJsonObject().get("id");
         if (id == null) {
            return null;
         } else {
            String session = get("https://sessionserver.mojang.com/session/minecraft/profile/" + id.getAsString());
            if (session != null && !session.isEmpty()) {
               JsonArray properties = JsonParser.parseString(session).getAsJsonObject().getAsJsonArray("properties");
               if (properties == null) {
                  return null;
               } else {
                  for (JsonElement element : properties) {
                     JsonObject property = element.getAsJsonObject();
                     if ("textures".equals(property.get("name").getAsString())) {
                        String url = skinUrlFromTextures(property.get("value").getAsString());
                        if (url != null) {
                           return url;
                        }
                     }
                  }

                  return null;
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static String get(String url) throws IOException {
      HttpURLConnection connection = connect(url);
      if (connection.getResponseCode() != 200) {
         return null;
      } else {
         String var3;
         try (InputStream stream = connection.getInputStream()) {
            var3 = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
         }

         return var3;
      }
   }

   private static byte[] download(String url) throws IOException {
      byte[] var2;
      try (InputStream stream = connect(url).getInputStream()) {
         var2 = stream.readAllBytes();
      }

      return var2;
   }

   private static HttpURLConnection connect(String url) throws IOException {
      HttpURLConnection connection = (HttpURLConnection)new URL(url).openConnection();
      connection.setRequestProperty("User-Agent", "curl/8.9.0");
      connection.setRequestProperty("Accept", "*/*");
      connection.setConnectTimeout(5000);
      connection.setReadTimeout(10000);
      return connection;
   }

   private static InputStream openDefaultSkin() throws IOException {
      for (String path : DEFAULT_SKINS) {
         try {
            InputStream stream = BBSMod.getProvider().getAsset(new Link("minecraft", path));
            if (stream != null) {
               return stream;
            }
         } catch (Exception var5) {
         }
      }

      throw new FileNotFoundException("Default player skin couldn't be found!");
   }

   private static void readCache() {
      try {
         MapType data = (MapType)DataToString.read(cacheFile);
         cache.clear();

         for (String key : data.keys()) {
            MapType entry = data.getMap(key);
            cache.put(key, new PlayerSkins.Entry(entry.getString("name"), entry.getLong("time")));
         }
      } catch (Exception var4) {
      }
   }

   private static void saveCache() {
      try {
         MapType data = new MapType();

         for (Map.Entry<String, PlayerSkins.Entry> entry : cache.entrySet()) {
            MapType value = new MapType();
            value.putString("name", entry.getValue().name);
            value.putLong("time", entry.getValue().time);
            data.put(entry.getKey(), value);
         }

         DataToString.writeSilently(cacheFile, data, true);
      } catch (Exception var4) {
      }
   }

   @Environment(EnvType.CLIENT)
   private static class Entry {
      public final String name;
      public long time;

      public Entry(String name, long time) {
         this.name = name;
         this.time = time;
      }
   }
}

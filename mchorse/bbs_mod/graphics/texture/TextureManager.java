package mchorse.bbs_mod.graphics.texture;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.resources.AssetProvider;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.resources.GifFrames;
import mchorse.bbs_mod.utils.resources.MultiLink;
import mchorse.bbs_mod.utils.resources.MultiLinkThread;
import mchorse.bbs_mod.utils.resources.Pixels;
import mchorse.bbs_mod.utils.watchdog.IWatchDogListener;
import mchorse.bbs_mod.utils.watchdog.WatchDogEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextureManager implements IWatchDogListener {
   public final Map<Link, Texture> textures = new HashMap<>();
   public final Map<Link, AnimatedTexture> animatedTextures = new HashMap<>();
   private final Map<Link, LinkedHashMap<String, Texture>> variants = new HashMap<>();
   private final Set<Link> failed = new HashSet<>();
   public AssetProvider provider;
   private Texture error;
   private TextureExtruder extruder = new TextureExtruder();
   private int tick;
   private Texture lastBound;

   public TextureManager(AssetProvider provider) {
      this.provider = provider;
   }

   public TextureExtruder getExtruder() {
      return this.extruder;
   }

   public Texture getError() {
      if (this.error != null && !this.error.isValid()) {
         this.error = null;
      }

      if (this.error == null) {
         try {
            Pixels pixels = Pixels.fromSize(16, 16);
            Color a = new Color().set(-16736288);
            Color b = new Color().set(-2097037);

            for (int x = 0; x < pixels.width; x++) {
               for (int y = 0; y < pixels.height; y++) {
                  Color color = a;
                  if (x / 4 % 2 == 0 ^ y / 4 % 2 == 0) {
                     color = b;
                  }

                  pixels.setColor(x, y, color);
               }
            }

            pixels.rewindBuffer();
            Texture texture = new Texture();
            texture.setFilter(9728);
            texture.uploadTexture(pixels);
            texture.unbind();
            this.error = texture;
         } catch (Exception var7) {
            var7.printStackTrace();
         }
      }

      return this.error;
   }

   public void bindTexture(Link texture) {
      this.bindTexture(texture, 0);
   }

   public void bindTexture(Link texture, int unit) {
      this.bindTexture(this.getTexture(texture), unit);
   }

   public void bindTexture(Texture texture) {
      this.bindTexture(texture, 0);
   }

   public void bindTexture(Texture texture, int unit) {
      BBSRendering.trackTexture(texture);
      if (unit == 0) {
         this.lastBound = texture;
      }

      RenderSystem.setShaderTexture(unit, texture.id);
   }

   public Texture getLastBound() {
      return this.lastBound;
   }

   public void bind(Link texture) {
      this.getTexture(texture).bind();
   }

   public void bind(Link texture, int unit) {
      this.getTexture(texture).bind(unit);
   }

   public boolean has(Link link) {
      return this.getTexture(link) != this.getError();
   }

   public void delete(Link link) {
      this.failed.remove(link);
      Texture texture = this.textures.remove(link);
      if (texture != null) {
         texture.delete();
      }

      AnimatedTexture animatedTexture = this.animatedTextures.remove(link);
      if (animatedTexture != null) {
         animatedTexture.delete();
      }

      this.deleteVariants(link);
   }

   private void deleteVariants(Link link) {
      LinkedHashMap<String, Texture> byKey = this.variants.remove(link);
      if (byKey != null) {
         for (Texture variant : byKey.values()) {
            variant.delete();
         }
      }
   }

   public Texture getVariant(Link link, String key) {
      if (this.failed.contains(link)) {
         return this.getError();
      } else {
         LinkedHashMap<String, Texture> byKey = this.variants.computeIfAbsent(link, l -> new LinkedHashMap<>());
         Texture texture = byKey.get(key);
         if (texture == null) {
            Pixels pixels;
            try {
               pixels = this.getPixels(link);
            } catch (Exception var8) {
               pixels = null;
            }

            if (pixels == null) {
               this.failed.add(link);
               return this.getError();
            }

            texture = Texture.textureFromPixels(pixels, 9728);
            byKey.put(key, texture);
            Iterator<Texture> it = byKey.values().iterator();

            while (byKey.size() > 4 && it.hasNext()) {
               Texture old = it.next();
               it.remove();
               old.delete();
            }
         }

         return texture;
      }
   }

   public Texture createTexture(Link link) {
      return this.createTexture(link, 9728);
   }

   public Texture createTexture(Link link, int filter) {
      Texture texture = this.textures.get(link);
      if (texture == null) {
         texture = new Texture();
         texture.setFilter(filter);
         this.textures.put(link, texture);
         this.failed.remove(link);
      }

      return texture;
   }

   public Pixels getPixels(Link link) throws Exception {
      if ("color".equals(link.source)) {
         Pixels pixels = Pixels.fromSize(1, 1);
         pixels.setColor(0, 0, new Color().set((int)Long.parseLong(link.path, 16)));
         pixels.rewindBuffer();
         return pixels;
      } else {
         Pixels pixels;
         if (link instanceof MultiLink) {
            pixels = MultiLinkThread.getStreamForMultiLink((MultiLink)link);
         } else {
            try (InputStream asset = this.provider.getAsset(link)) {
               pixels = Pixels.fromPNGStream(asset);
            }
         }

         return pixels;
      }
   }

   public Texture getTexture(Link link) {
      return this.getTexture(link, 9728);
   }

   public Texture getTexture(Link link, int filter) {
      return this.getTexture(link, filter, false);
   }

   public Texture getTexture(Link link, int filter, boolean silent) {
      Texture texture = this.get(link);
      if (texture != null) {
         return texture;
      } else if (this.failed.contains(link)) {
         return this.getError();
      } else {
         try {
            if (GifFrames.isGif(link)) {
               try {
                  Texture var19;
                  try (InputStream stream = this.provider.getAsset(link)) {
                     AnimatedTexture animatedTexture = AnimatedTexture.fromGif(stream);
                     System.out.println("Animated texture \"" + link + "\" was loaded!");
                     this.animatedTextures.put(link, animatedTexture);
                     var19 = animatedTexture.getTexture(this.tick);
                  }

                  return var19;
               } catch (Exception var14) {
                  if (!silent) {
                     var14.printStackTrace();
                  }
               }
            }

            Pixels pixels = this.getPixels(link);
            if (pixels == null) {
               this.failed.add(link);
               return this.getError();
            } else {
               if (!link.source.startsWith("http")) {
                  try {
                     Texture var8;
                     try (InputStream stream = this.provider.getAsset(new Link(link.source, link.path + ".mcmeta"))) {
                        AnimatedTexture animatedTexture = AnimatedTexture.load(stream, pixels);
                        texture = animatedTexture.getTexture(this.tick);
                        System.out.println("Animated texture \"" + link + "\" was loaded!");
                        this.animatedTextures.put(link, animatedTexture);
                        pixels.delete();
                        var8 = texture;
                     }

                     return var8;
                  } catch (Exception var13) {
                  }
               }

               texture = Texture.textureFromPixels(pixels, filter);
               System.out.println("Texture \"" + link + "\" was loaded!");
               this.textures.put(link, texture);
               return texture;
            }
         } catch (Exception var15) {
            if (!silent) {
               var15.printStackTrace();
            }

            this.failed.add(link);
            return this.getError();
         }
      }
   }

   private Texture get(Link link) {
      if (this.animatedTextures.containsKey(link)) {
         Texture texture = this.animatedTextures.get(link).getTexture(this.tick);
         return texture == null ? this.getError() : texture;
      } else {
         return this.textures.get(link);
      }
   }

   public void delete() {
      for (Texture texture : this.textures.values()) {
         texture.delete();
      }

      for (AnimatedTexture animatedTexture : this.animatedTextures.values()) {
         animatedTexture.delete();
      }

      for (LinkedHashMap<String, Texture> byKey : this.variants.values()) {
         for (Texture variant : byKey.values()) {
            variant.delete();
         }
      }

      this.variants.clear();
      this.textures.clear();
      this.animatedTextures.clear();
      this.failed.clear();
      this.extruder.deleteAll();
   }

   public void update() {
      this.tick++;
   }

   @Override
   public void accept(Path path, WatchDogEvent event) {
      Link link = BBSMod.getProvider().getLink(path.toFile());
      if (link != null) {
         if (link.path.endsWith(".mcmeta")) {
            link = new Link(link.source, StringUtils.removeExtension(link.path));
         }

         this.failed.remove(link);
         Texture texture = this.textures.remove(link);
         if (texture != null) {
            texture.delete();
         }

         AnimatedTexture remove = this.animatedTextures.remove(link);
         if (remove != null) {
            remove.delete();
         }

         this.deleteVariants(link);
         this.extruder.delete(link);
      }
   }
}

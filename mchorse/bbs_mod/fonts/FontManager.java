package mchorse.bbs_mod.fonts;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.utils.watchdog.IWatchDogListener;
import mchorse.bbs_mod.utils.watchdog.WatchDogEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_377;
import net.minecraft.class_395;
import net.minecraft.class_9111;
import net.minecraft.class_390.class_9241;
import net.minecraft.class_9243.class_9244;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FreeType;

@Environment(EnvType.CLIENT)
public class FontManager implements IWatchDogListener {
   public static final String FOLDER = "fonts";
   public static final int MIN_SIZE = 4;
   public static final int MAX_SIZE = 96;
   private static final long DELETE_MS = 30000L;
   private static final int MAX_RASTER = 192;
   public static final float MAX_DETAIL = Float.MAX_VALUE;
   private final Map<FontManager.FontKey, FontManager.FontEntry> fonts = new HashMap<>();

   public static boolean isFont(String path) {
      String lower = path.toLowerCase();
      return lower.endsWith(".ttf") || lower.endsWith(".otf");
   }

   public static List<Link> getFontLinks() {
      List<Link> links = new ArrayList<>();

      for (Link link : BBSMod.getProvider().getLinksFromPath(Link.assets("fonts"))) {
         if (isFont(link.path)) {
            links.add(link);
         }
      }

      return links;
   }

   public static File getFolder() {
      return new File(BBSMod.getAssetsFolder(), "fonts");
   }

   public FontRenderer get(Link link, int size, float scale) {
      if (link == null) {
         return null;
      } else {
         FontManager.FontKey key = new FontManager.FontKey(link, Math.max(4, Math.min(96, size)), scale);
         FontManager.FontEntry entry = this.fonts.get(key);
         if (entry == null) {
            entry = this.load(key);
            this.fonts.put(key, entry);
         }

         entry.lastUsed = System.currentTimeMillis();
         return entry.font;
      }
   }

   public void update() {
      long now = System.currentTimeMillis();
      Iterator<Entry<FontManager.FontKey, FontManager.FontEntry>> it = this.fonts.entrySet().iterator();

      while (it.hasNext()) {
         FontManager.FontEntry entry = it.next().getValue();
         if (now - entry.lastUsed > 30000L) {
            entry.delete();
            it.remove();
         }
      }
   }

   @Override
   public void accept(Path path, WatchDogEvent event) {
      if (isFont(path.toString())) {
         Link link = BBSMod.getProvider().getLink(path.toFile());
         if (link != null) {
            Iterator<Entry<FontManager.FontKey, FontManager.FontEntry>> it = this.fonts.entrySet().iterator();

            while (it.hasNext()) {
               Entry<FontManager.FontKey, FontManager.FontEntry> entry = it.next();
               if (entry.getKey().link.equals(link)) {
                  entry.getValue().delete();
                  it.remove();
               }
            }
         }
      }
   }

   public void delete() {
      for (FontManager.FontEntry entry : this.fonts.values()) {
         entry.delete();
      }

      this.fonts.clear();
   }

   private FontManager.FontEntry load(FontManager.FontKey key) {
      File file = BBSMod.getProvider().getFile(key.link);
      if (file != null && file.isFile()) {
         ByteBuffer buffer = null;
         FT_Face face = null;
         boolean adopted = false;

         try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            buffer = MemoryUtil.memAlloc(bytes.length);
            buffer.put(bytes);
            buffer.flip();
            synchronized (class_9111.field_51483) {
               MemoryStack stack = MemoryStack.stackPush();

               try {
                  PointerBuffer pointer = stack.mallocPointer(1);
                  class_9111.method_59837(FreeType.FT_New_Memory_Face(class_9111.method_56143(), buffer, 0L, pointer), "Initializing font face");
                  face = FT_Face.create(pointer.get());
               } catch (Throwable var15) {
                  if (stack != null) {
                     try {
                        stack.close();
                     } catch (Throwable var14) {
                        var15.addSuppressed(var14);
                     }
                  }

                  throw var15;
               }

               if (stack != null) {
                  stack.close();
               }

               if (!"TrueType".equals(FreeType.FT_Get_Font_Format(face))) {
                  throw new IllegalArgumentException("Not a TrueType font: " + key.link);
               }

               class_9111.method_59837(FreeType.FT_Select_Charmap(face, FreeType.FT_ENCODING_UNICODE), "Find unicode charmap");
            }

            FontManager.FontMetrics metrics = FontManager.FontMetrics.read(face, key.size);
            class_395 ttf = new class_395(buffer, face, (float)key.size, (float)key.oversample, 0.0F, 0.0F, "");
            adopted = true;
            class_377 storage = new class_377(class_310.method_1551().method_1531(), this.getStorageId(key));
            storage.method_2004(Collections.singletonList(new class_9241(ttf, class_9244.field_49118)), Collections.emptySet());
            FontRenderer font = new FontRenderer();
            font.setRenderer(new class_327(id -> storage, false), metrics.height, metrics.lineHeight);
            return new FontManager.FontEntry(font, storage);
         } catch (Exception var17) {
            var17.printStackTrace();
            if (!adopted) {
               if (face != null) {
                  synchronized (class_9111.field_51483) {
                     FreeType.FT_Done_Face(face);
                  }
               }

               if (buffer != null) {
                  MemoryUtil.memFree(buffer);
               }
            }

            return new FontManager.FontEntry(null, null);
         }
      } else {
         return new FontManager.FontEntry(null, null);
      }
   }

   private class_2960 getStorageId(FontManager.FontKey key) {
      StringBuilder builder = new StringBuilder("font/");

      for (char c : key.link.path.toLowerCase().toCharArray()) {
         boolean valid = c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '.' || c == '-' || c == '/';
         builder.append(valid ? c : '_');
      }

      return class_2960.method_60655("bbs", builder.append('_').append(key.size).append('x').append(key.oversample).toString());
   }

   @Environment(EnvType.CLIENT)
   private static class FontEntry {
      public final FontRenderer font;
      private final class_377 storage;
      public long lastUsed;

      public FontEntry(FontRenderer font, class_377 storage) {
         this.font = font;
         this.storage = storage;
         this.lastUsed = System.currentTimeMillis();
      }

      public void delete() {
         if (this.storage != null) {
            this.storage.close();
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static class FontKey {
      public final Link link;
      public final int size;
      public final int oversample;

      public FontKey(Link link, int size, float scale) {
         this.link = link;
         this.size = size;
         this.oversample = Math.max(1, Math.min(Math.max(1, 192 / size), Math.round(Math.min(scale, 192.0F))));
      }

      @Override
      public boolean equals(Object obj) {
         return !(obj instanceof FontManager.FontKey key)
            ? false
            : this.size == key.size && this.oversample == key.oversample && Objects.equals(this.link, key.link);
      }

      @Override
      public int hashCode() {
         return (this.link.hashCode() * 31 + this.size) * 31 + this.oversample;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class FontMetrics {
      public final int height;
      public final int lineHeight;

      public static FontManager.FontMetrics read(FT_Face face, int size) {
         int unitsPerEm = face.units_per_EM();
         float scale = unitsPerEm == 0 ? 0.0F : (float)size / (float)unitsPerEm;
         int height = Math.max(1, Math.round((float)face.ascender() * scale));
         return new FontManager.FontMetrics(height, Math.max(height + 1, Math.round((float)face.height() * scale)));
      }

      public FontMetrics(int height, int lineHeight) {
         this.height = height;
         this.lineHeight = lineHeight;
      }
   }
}

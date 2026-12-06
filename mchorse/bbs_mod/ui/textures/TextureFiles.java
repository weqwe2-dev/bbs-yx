package mchorse.bbs_mod.ui.textures;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSResources;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.dashboard.textures.data.TextureAnimation;
import mchorse.bbs_mod.utils.PNGEncoder;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.resources.GifFrames;
import mchorse.bbs_mod.utils.resources.Pixels;
import mchorse.bbs_mod.utils.resources.PlayerSkins;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextureFiles {
   public static final String COPY_SUFFIX = "_copy";
   public static final int MIN_COMBINE_FRAMES = 2;
   private static final String[] SIDECARS = new String[]{".mcmeta", ".dat"};

   public static File file(Link link) {
      return link == null ? null : BBSMod.getProvider().getFile(link);
   }

   public static boolean canModify(Link link) {
      File file = file(link);
      return file != null && file.exists();
   }

   public static boolean canDelete(Link link) {
      return canModify(link) || PlayerSkins.nickname(link) != null;
   }

   public static boolean isReadOnly(Link folder) {
      return folder != null && !folder.source.isEmpty() && !isFolder(folder);
   }

   public static boolean isFolder(Link link) {
      File file = file(link);
      return file != null && file.isDirectory();
   }

   public static boolean isTexture(Link link) {
      return link.path.endsWith(".png") || GifFrames.isGif(link);
   }

   public static Link rename(Link link, String newName) {
      File file = file(link);
      if (file != null && file.exists() && !newName.isEmpty()) {
         File target = new File(file.getParentFile(), newName);
         return target.exists() ? null : moveFile(link, file, target);
      } else {
         return null;
      }
   }

   private static Link moveFile(Link link, File file, File target) {
      try {
         Files.move(file.toPath(), target.toPath());
         moveSidecars(file, target);
      } catch (IOException var4) {
         var4.printStackTrace();
         return null;
      }

      return moved(link, done(target, link));
   }

   public static Link duplicate(Link link) {
      File file = file(link);
      if (file != null && file.isFile()) {
         File target = uniqueCopy(file);

         try {
            Files.copy(file.toPath(), target.toPath());
            copySidecars(file, target);
         } catch (IOException var4) {
            var4.printStackTrace();
            return null;
         }

         return done(target, link);
      } else {
         return null;
      }
   }

   public static Link move(Link link, Link folder) {
      File file = file(link);
      File into = file(folder);
      if (file != null && into != null && file.exists() && into.isDirectory()) {
         if (file.isDirectory() && into.toPath().startsWith(file.toPath())) {
            return null;
         } else {
            File target = new File(into, file.getName());
            return !target.exists() && !target.equals(file) ? moveFile(link, file, target) : null;
         }
      } else {
         return null;
      }
   }

   public static Link copyInto(Link link, Link folder) {
      File into = file(folder);
      if (link != null && !link.path.endsWith("/") && into != null && into.isDirectory()) {
         File target = new File(into, StringUtils.fileName(link.path));
         if (target.exists()) {
            target = uniqueCopy(target);
         }

         try {
            copyAsset(link, target);

            for (String extension : SIDECARS) {
               copyAsset(new Link(link.source, link.path + extension), sidecar(target, extension));
            }
         } catch (IOException var8) {
            var8.printStackTrace();
            return null;
         }

         return done(target, link);
      } else {
         return null;
      }
   }

   private static void copyAsset(Link link, File target) throws IOException {
      try (InputStream stream = BBSMod.getProvider().getAsset(link)) {
         Files.copy(stream, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
      } catch (NoSuchElementException | FileNotFoundException var7) {
      }
   }

   public static Link create(Link folder, String name, int width, int height) {
      File into = file(folder);
      if (into != null && into.isDirectory() && !name.isEmpty()) {
         File target = new File(into, name.endsWith(".png") ? name : name + ".png");
         if (target.exists()) {
            return null;
         } else {
            Pixels pixels = Pixels.fromSize(Math.max(1, width), Math.max(1, height));

            Object var8;
            try {
               PNGEncoder.writeToFile(pixels, target);
               return done(target, folder);
            } catch (IOException var12) {
               var12.printStackTrace();
               var8 = null;
            } finally {
               pixels.delete();
            }

            return (Link)var8;
         }
      } else {
         return null;
      }
   }

   public static Link combine(List<Link> frames, Link folder, String name, int frametime) {
      File into = file(folder);
      if (into != null && into.isDirectory() && frames.size() >= 2 && !name.isEmpty()) {
         File target = new File(into, name.endsWith(".png") ? name : name + ".png");
         if (target.exists()) {
            return null;
         } else {
            List<Pixels> pictures = readPictures(frames);
            if (pictures == null) {
               return null;
            } else {
               Link var7;
               try {
                  var7 = writeStrip(target, pictures, Math.max(1, frametime)) ? done(target, null) : null;
               } finally {
                  for (Pixels picture : pictures) {
                     picture.delete();
                  }
               }

               return var7;
            }
         }
      } else {
         return null;
      }
   }

   public static String freeName(Link folder, String name) {
      File into = file(folder);
      if (into != null && !name.isEmpty()) {
         String free = name;

         for (int i = 2; new File(into, free + ".png").exists(); i++) {
            free = name + "_" + i;
         }

         return free;
      } else {
         return name;
      }
   }

   private static List<Pixels> readPictures(List<Link> frames) {
      List<Pixels> pictures = new ArrayList<>();

      for (Link frame : frames) {
         try (InputStream stream = BBSMod.getProvider().getAsset(frame)) {
            pictures.add(Pixels.fromPNGStream(stream));
         } catch (Exception var9) {
            var9.printStackTrace();

            for (Pixels picture : pictures) {
               picture.delete();
            }

            return null;
         }
      }

      return pictures;
   }

   private static boolean writeStrip(File target, List<Pixels> pictures, int frametime) {
      int w = 1;
      int h = 1;

      for (Pixels picture : pictures) {
         w = Math.max(w, picture.width);
         h = Math.max(h, picture.height);
      }

      int stripHeight = h * pictures.size();
      Pixels strip = Pixels.fromSize(w, stripHeight);

      label94: {
         boolean picture;
         try {
            for (int i = 0; i < pictures.size(); i++) {
               Pixels picturex = pictures.get(i);

               for (int x = 0; x < picturex.width; x++) {
                  for (int y = 0; y < picturex.height; y++) {
                     strip.setColor(x, i * h + y, picturex.getColor(x, y));
                  }
               }
            }

            PNGEncoder.writeToFile(strip, target);
            break label94;
         } catch (IOException var14) {
            var14.printStackTrace();
            picture = false;
         } finally {
            strip.delete();
         }

         return picture;
      }

      TextureAnimation animation = new TextureAnimation();
      animation.frametime = frametime;
      animation.width = w;
      animation.height = h;
      animation.fillDefaultFrames(w, stripHeight);
      if (!animation.write(target, w, stripHeight)) {
         target.delete();
         return false;
      } else {
         return true;
      }
   }

   public static boolean delete(Link link) {
      String nickname = PlayerSkins.nickname(link);
      if (nickname != null) {
         PlayerSkins.forget(nickname);
         TexturePins.follow(link, null);
         return true;
      } else {
         File file = file(link);
         if (file != null && file.exists()) {
            try {
               if (file.isDirectory()) {
                  try (Stream<Path> walk = Files.walk(file.toPath())) {
                     walk.sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
                  }
               } else {
                  Files.delete(file.toPath());
                  deleteSidecars(file);
               }
            } catch (IOException var8) {
               var8.printStackTrace();
               return false;
            }

            BBSResources.markAssetsChanged();
            TexturePins.follow(link, null);
            return true;
         } else {
            return false;
         }
      }
   }

   public static Link newFolder(Link parent, String name) {
      File into = file(parent);
      if (into != null && into.isDirectory() && !name.isEmpty()) {
         File target = new File(into, name);
         return !target.mkdirs() ? null : TextureEntry.folderLink(done(target, parent));
      } else {
         return null;
      }
   }

   private static File uniqueCopy(File file) {
      String name = file.getName();
      String base = StringUtils.removeExtension(name);
      String extension = name.length() > base.length() ? name.substring(base.length()) : "";
      File target = new File(file.getParentFile(), base + "_copy" + extension);

      for (int i = 2; target.exists(); i++) {
         target = new File(file.getParentFile(), base + "_copy" + i + extension);
      }

      return target;
   }

   private static File sidecar(File file, String extension) {
      return new File(file.getParentFile(), file.getName() + extension);
   }

   private static void moveSidecars(File from, File to) throws IOException {
      for (String extension : SIDECARS) {
         File sidecar = sidecar(from, extension);
         if (sidecar.isFile()) {
            Files.move(sidecar.toPath(), sidecar(to, extension).toPath(), StandardCopyOption.REPLACE_EXISTING);
         }
      }
   }

   private static void copySidecars(File from, File to) throws IOException {
      for (String extension : SIDECARS) {
         File sidecar = sidecar(from, extension);
         if (sidecar.isFile()) {
            Files.copy(sidecar.toPath(), sidecar(to, extension).toPath(), StandardCopyOption.REPLACE_EXISTING);
         }
      }
   }

   private static void deleteSidecars(File file) throws IOException {
      for (String extension : SIDECARS) {
         File sidecar = sidecar(file, extension);
         if (sidecar.isFile()) {
            Files.delete(sidecar.toPath());
         }
      }
   }

   private static Link moved(Link from, Link to) {
      TexturePins.follow(from, to);
      return to;
   }

   private static Link done(File target, Link fallback) {
      BBSResources.markAssetsChanged();
      Link link = BBSMod.getProvider().getLink(target);
      return link == null ? fallback : link;
   }
}

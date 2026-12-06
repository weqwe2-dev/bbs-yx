package mchorse.bbs_mod.ui.utils;

import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.utils.OS;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

@Environment(EnvType.CLIENT)
public class UIFileDialogs {
   private static final AtomicBoolean OPEN = new AtomicBoolean();

   public static void pickFolder(IKey title, File folder, Consumer<File> callback) {
      String titleString = title.get();
      String path = path(folder);
      open(() -> {
         if (OS.CURRENT == OS.WINDOWS) {
            try {
               return WindowsFolderDialog.pick(titleString, path);
            } catch (Throwable var3x) {
               var3x.printStackTrace();
            }
         }

         utf8();
         return TinyFileDialogs.tinyfd_selectFolderDialog(titleString, path.isEmpty() ? path : path + File.separator);
      }, callback);
   }

   public static void pickFile(IKey title, File file, String[] patterns, IKey description, Consumer<File> callback) {
      String titleString = title.get();
      String descriptionString = description == null ? null : description.get();
      String path = path(file);
      open(() -> {
         utf8();
         MemoryStack stack = MemoryStack.stackPush();

         String var12;
         try {
            PointerBuffer filters = null;
            if (patterns != null && patterns.length > 0) {
               filters = stack.mallocPointer(patterns.length);

               for (String pattern : patterns) {
                  filters.put(stack.UTF8(pattern));
               }

               filters.flip();
            }

            var12 = TinyFileDialogs.tinyfd_openFileDialog(titleString, path, filters, descriptionString, false);
         } catch (Throwable var11) {
            if (stack != null) {
               try {
                  stack.close();
               } catch (Throwable var10) {
                  var11.addSuppressed(var10);
               }
            }

            throw var11;
         }

         if (stack != null) {
            stack.close();
         }

         return var12;
      }, callback);
   }

   private static void utf8() {
      TinyFileDialogs.tinyfd_setGlobalInt("tinyfd_winUtf8", 1);
   }

   private static String path(File file) {
      return file == null ? "" : file.getAbsolutePath();
   }

   private static void open(Supplier<String> dialog, Consumer<File> callback) {
      if (OPEN.compareAndSet(false, true)) {
         Thread thread = new Thread(() -> {
            String picked = null;

            try {
               picked = dialog.get();
            } catch (Throwable var7) {
               var7.printStackTrace();
            } finally {
               OPEN.set(false);
            }

            if (picked != null && !picked.isEmpty()) {
               File file = new File(picked);
               class_310.method_1551().execute(() -> callback.accept(file));
            }
         }, "BBS file dialog");
         thread.setDaemon(true);
         thread.start();
      }
   }
}

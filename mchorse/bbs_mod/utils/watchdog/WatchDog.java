package mchorse.bbs_mod.utils.watchdog;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.WatchEvent.Kind;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class WatchDog implements Runnable {
   private Path folder;
   private Consumer<Runnable> spawner;
   private WatchDogProxy proxy = new WatchDogProxy();
   private WatchService service;
   private Map<WatchKey, Path> keys = new HashMap<>();
   private Thread thread;
   private boolean stopThread;
   private boolean onlyTop;

   public WatchDog(File folder, boolean onlyTop, Consumer<Runnable> spawner) {
      this.folder = folder.toPath();
      this.spawner = spawner;
      this.onlyTop = onlyTop;
   }

   public WatchDogProxy getProxy() {
      return this.proxy;
   }

   public void registerFolder(Path path) {
      try {
         WatchKey key = path.register(
            this.service, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.ENTRY_DELETE
         );
         this.keys.put(key, path);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   private void registerFolderRecursive(Path path) throws IOException {
      if (this.onlyTop) {
         this.registerFolder(path);
      } else {
         Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
               WatchDog.this.registerFolder(dir);
               return FileVisitResult.CONTINUE;
            }
         });
      }
   }

   public void start() {
      this.thread = new Thread(this);
      this.thread.start();
   }

   public void stop() {
      this.stopThread = true;
   }

   @Override
   public void run() {
      try {
         this.service = FileSystems.getDefault().newWatchService();
         this.registerFolderRecursive(this.folder);
      } catch (IOException var2) {
         System.err.println("Failed to start a watch dog thread!");
         var2.printStackTrace();
      }

      while (!this.stopThread) {
         if (!this.pollEvents()) {
            return;
         }
      }
   }

   private boolean pollEvents() {
      WatchKey key;
      try {
         key = this.service.poll(1L, TimeUnit.SECONDS);
      } catch (InterruptedException var12) {
         return false;
      }

      if (key == null) {
         return true;
      } else {
         Path folder = this.keys.get(key);

         for (WatchEvent<?> event : key.pollEvents()) {
            Kind<?> kind = event.kind();
            if (kind == StandardWatchEventKinds.OVERFLOW) {
               return true;
            }

            Path filename = (Path)event.context();
            Path file = folder.resolve(filename);
            if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || file.toFile().length() != 0L) {
               if (kind == StandardWatchEventKinds.ENTRY_CREATE && Files.isDirectory(file, LinkOption.NOFOLLOW_LINKS) && !this.onlyTop) {
                  try {
                     this.registerFolderRecursive(file);
                  } catch (Exception var11) {
                     var11.printStackTrace();
                  }
               }

               WatchDogEvent type = WatchDogEvent.CREATED;
               if (kind == StandardWatchEventKinds.ENTRY_MODIFY) {
                  type = WatchDogEvent.MODIFIED;
               } else if (kind == StandardWatchEventKinds.ENTRY_DELETE) {
                  type = WatchDogEvent.DELETED;
               }

               WatchDogEvent finalType = type;
               this.spawner.accept(() -> this.proxy.accept(file, finalType));
            }
         }

         if (!key.reset()) {
            this.keys.remove(key);
            if (this.keys.isEmpty()) {
               return false;
            }
         }

         return true;
      }
   }
}

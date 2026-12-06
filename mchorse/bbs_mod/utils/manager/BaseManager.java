package mchorse.bbs_mod.utils.manager;

import com.mojang.logging.LogUtils;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.data.migration.IDataMigration;
import mchorse.bbs_mod.data.migration.SaveVersion;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.manager.storage.IDataStorage;
import mchorse.bbs_mod.utils.manager.storage.JSONLikeStorage;
import org.slf4j.Logger;

public abstract class BaseManager<T extends ValueGroup> extends FolderManager<T> {
   private static final Logger LOGGER = LogUtils.getLogger();
   protected IDataStorage storage = new JSONLikeStorage();
   protected boolean backUps;

   public BaseManager(Supplier<File> folder) {
      super(folder);
   }

   public final T create(String id, MapType data) {
      T object = this.createData(id, data);
      object.setId(id);
      return object;
   }

   protected abstract T createData(String var1, MapType var2);

   protected List<IDataMigration> getMigrations() {
      return Collections.emptyList();
   }

   public T load(String id) {
      try {
         MapType mapType = this.storage.load(this.getFile(id));
         return !this.upgrade(id, mapType) ? null : this.create(id, mapType);
      } catch (Exception var3) {
         LOGGER.error("Failed to load \"" + id + "\" from " + this.getFile(id) + "!", var3);
         return null;
      }
   }

   private boolean upgrade(String id, MapType data) {
      int version = SaveVersion.read(data);
      if (version > 2) {
         LOGGER.error(
            "Refusing to load \""
               + id
               + "\": it was saved by a newer version of BBS (format "
               + version
               + ", this build understands 2). Opening it here would drop everything this build doesn't know about. Update the mod to open it."
         );
         return false;
      } else {
         List<IDataMigration> migrations = this.getMigrations()
            .stream()
            .filter(migrationx -> migrationx.getVersion() >= version)
            .sorted(Comparator.comparingInt(IDataMigration::getVersion))
            .toList();
         if (!migrations.isEmpty()) {
            LOGGER.info("Converting \"" + id + "\" from format " + version + " to 2...");

            for (IDataMigration migration : migrations) {
               migration.migrate(data);
            }
         }

         return true;
      }
   }

   public List<String> getBackupKeys(String id) {
      if (!this.backUps) {
         return List.of();
      } else {
         File original = this.getFile(id);
         String name = original.getName().substring(0, original.getName().length() - this.getExtension().length());
         File folder = new File(original.getParentFile(), "_" + name);
         File[] files = folder.listFiles(file -> file.isFile() && file.getName().startsWith(name + ".") && this.isData(file));
         if (files == null) {
            return List.of();
         } else {
            String prefix = id.substring(0, id.length() - name.length()) + "_" + name + "/";
            return Arrays.stream(files)
               .map(file -> prefix + file.getName().substring(0, file.getName().length() - this.getExtension().length()))
               .sorted(Comparator.reverseOrder())
               .toList();
         }
      }
   }

   @Override
   public boolean save(String id, MapType data) {
      File file = this.getFile(id);
      SaveVersion.stamp(data);

      try {
         if (this.backUps) {
            String path = file.getParentFile().getAbsolutePath();
            Date date = new Date();
            String backupFileName = new SimpleDateFormat("yyyy_MM_dd_HH").format(date);
            if (BBSSettings.editorMinutesBackup.get()) {
               String minutes = new SimpleDateFormat("mm").format(date);
               int m = (int)Math.floor((double)((float)Integer.parseInt(minutes) / 10.0F));
               backupFileName = backupFileName + "_" + m + "0";
            }

            String filename = StringUtils.fileName(id);
            File backupFile = new File(path, "_" + filename + "/" + filename + "." + backupFileName + this.getExtension());
            backupFile.getParentFile().mkdirs();
            if (file.exists()) {
               Files.copy(file.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
         }
      } catch (Exception var10) {
         LOGGER.error("Failed to back up \"" + id + "\" before saving!", var10);
      }

      try {
         this.storage.save(file, data);
         return true;
      } catch (Exception var9) {
         LOGGER.error("Failed to save \"" + id + "\" to " + file + "!", var9);
         return false;
      }
   }
}

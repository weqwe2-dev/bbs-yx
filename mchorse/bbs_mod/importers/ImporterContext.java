package mchorse.bbs_mod.importers;

import java.io.File;
import java.util.List;
import mchorse.bbs_mod.importers.types.IImporter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ImporterContext {
   public List<File> files;
   private File destination;

   public ImporterContext(List<File> files, File destination) {
      this.files = files;
      this.destination = destination;
   }

   public File getDestination(IImporter importer) {
      return this.destination == null ? importer.getDefaultFolder() : this.destination;
   }
}

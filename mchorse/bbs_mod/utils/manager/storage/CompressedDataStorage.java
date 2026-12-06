package mchorse.bbs_mod.utils.manager.storage;

import java.io.File;
import java.io.IOException;
import mchorse.bbs_mod.data.storage.DataFileStorage;
import mchorse.bbs_mod.data.storage.DataGzipStorage;
import mchorse.bbs_mod.data.types.MapType;

public class CompressedDataStorage implements IDataStorage {
   @Override
   public MapType load(File file) throws IOException {
      return (MapType)this.createStorage(file).read();
   }

   @Override
   public void save(File file, MapType data) throws IOException {
      this.createStorage(file).write(data);
   }

   private DataGzipStorage createStorage(File file) {
      return new DataGzipStorage(new DataFileStorage(file));
   }
}

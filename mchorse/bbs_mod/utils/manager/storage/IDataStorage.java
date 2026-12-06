package mchorse.bbs_mod.utils.manager.storage;

import java.io.File;
import java.io.IOException;
import mchorse.bbs_mod.data.types.MapType;

public interface IDataStorage {
   MapType load(File var1) throws IOException;

   void save(File var1, MapType var2) throws IOException;
}

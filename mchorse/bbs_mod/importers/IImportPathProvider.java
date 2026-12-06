package mchorse.bbs_mod.importers;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IImportPathProvider {
   File getImporterPath();
}

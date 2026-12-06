package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.importers.Importers;
import mchorse.bbs_mod.importers.types.IImporter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterImportersEvent {
   public void register(IImporter importer) {
      Importers.register(importer);
   }
}

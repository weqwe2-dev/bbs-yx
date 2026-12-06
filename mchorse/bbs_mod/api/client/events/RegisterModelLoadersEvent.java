package mchorse.bbs_mod.api.client.events;

import java.util.function.Supplier;
import mchorse.bbs_mod.cubic.model.ModelManager;
import mchorse.bbs_mod.cubic.model.loaders.IModelLoader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RegisterModelLoadersEvent {
   public void register(Supplier<IModelLoader> loader) {
      ModelManager.registerLoader(loader);
   }
}

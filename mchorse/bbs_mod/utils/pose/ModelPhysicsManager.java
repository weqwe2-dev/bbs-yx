package mchorse.bbs_mod.utils.pose;

import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.presets.DataManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModelPhysicsManager extends DataManager {
   public static final ModelPhysicsManager INSTANCE = new ModelPhysicsManager();

   @Override
   protected Link getFile(String group) {
      return Link.assets("models/" + group + "/physics_presets.json");
   }
}

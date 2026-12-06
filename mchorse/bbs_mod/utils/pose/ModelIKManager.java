package mchorse.bbs_mod.utils.pose;

import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.presets.DataManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModelIKManager extends DataManager {
   public static final ModelIKManager INSTANCE = new ModelIKManager();

   @Override
   protected Link getFile(String group) {
      return Link.assets("models/" + group + "/ik_presets.json");
   }
}

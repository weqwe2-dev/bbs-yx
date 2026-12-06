package mchorse.bbs_mod.particles.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IComponentBase {
   default int getSortingIndex() {
      return 0;
   }
}

package mchorse.bbs_mod.ui.dashboard.panels;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IFlightSupported {
   default boolean supportsRollFOVControl() {
      return true;
   }
}

package mchorse.bbs_mod.ui.dashboard.panels.tabs;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DataTab {
   public String dataId;

   public DataTab(String dataId) {
      this.dataId = dataId;
   }
}

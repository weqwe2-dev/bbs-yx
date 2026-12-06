package mchorse.bbs_mod.ui.dashboard.panels.tabs;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IUITabsHost {
   void openTab(String var1);

   String getOpenId();

   default void saveOpen() {
   }

   IKey getNewTabLabel();

   Icon getTabIcon(String var1);

   default IKey getTabTooltip(String id) {
      return null;
   }
}

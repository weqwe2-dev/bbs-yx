package mchorse.bbs_mod.ui.dashboard.panels.tabs;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IUITabs {
   boolean areTabsEnabled();

   int getTabCount();

   int getCurrentTab();

   IKey getTabLabel(int var1);

   IKey getTabTooltip(int var1);

   Icon getTabIcon(int var1);

   IKey getNewTabLabel();

   boolean isNewTab(int var1);

   boolean canCloseTab(int var1);

   void addTab();

   void switchTab(int var1);

   void closeTab(int var1);

   void closeOtherTabs(int var1);

   void closeTabsLeft(int var1);

   void closeTabsRight(int var1);
}

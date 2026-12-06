package mchorse.bbs_mod.ui.dashboard.panels;

import java.util.Collection;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.dashboard.panels.bar.UIPanelActionBar;
import mchorse.bbs_mod.ui.dashboard.panels.bar.UIPanelTopBar;
import mchorse.bbs_mod.ui.dashboard.panels.landing.ILandingHost;
import mchorse.bbs_mod.ui.dashboard.panels.landing.UILandingScreen;
import mchorse.bbs_mod.ui.dashboard.panels.tabs.IUITabsHost;
import mchorse.bbs_mod.ui.dashboard.panels.tabs.UITabList;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UIEditorDashboardPanel extends UIDashboardPanel implements IUITabsHost, ILandingHost {
   public final UIPanelTopBar topBar;
   public final UIElement editor;
   public final UITabList tabs = new UITabList(this);
   public UILandingScreen landing;
   protected boolean update;

   public UIEditorDashboardPanel(UIDashboard dashboard) {
      super(dashboard);
      this.topBar = new UIPanelTopBar();
      this.topBar.relative(this).w(1.0F).h(18);
      this.tabs.setBar(this.topBar.enableTabs(this.tabs));
      this.editor = new UIElement();
      this.layoutUnderTopBar(this.editor);
      this.add(new IUIElement[]{this.topBar, this.editor});
      this.keys().register(Keys.OPEN_NEW_TAB, this.tabs::addTab);
      this.onOpen(() -> this.update = true);
      this.onAppear(this::requestNamesWhenStale);
   }

   private void requestNamesWhenStale() {
      if (this.update || this.landing != null && this.landing.isVisible()) {
         this.update = false;
         this.requestNames();
      }
   }

   public UIPanelActionBar actions() {
      return this.topBar.actions;
   }

   protected <T extends UIElement> T layoutUnderTopBar(T element) {
      element.relative(this).y(18).w(1.0F).h(1.0F, -18);
      return element;
   }

   protected void mountLanding() {
      this.landing = new UILandingScreen(this);
      this.add(this.layoutUnderTopBar(this.landing));
      this.syncLanding();
   }

   public void syncLanding() {
      if (this.landing != null) {
         this.landing.setVisible(this.tabs.getCurrentId() == null);
      }
   }

   @Override
   public final void openTab(String id) {
      this.showTab(id);
      this.syncLanding();
   }

   protected abstract void showTab(String var1);

   @Override
   public IKey getNewTabLabel() {
      return UIKeys.PANELS_TABS_NEW_TAB;
   }

   @Override
   public Icon getTabIcon(String id) {
      return id == null ? Icons.SEARCH : Icons.FOLDER;
   }

   @Override
   public void pickData(String id) {
      this.tabs.pick(id);
   }

   @Override
   public abstract void requestNames();

   public void fillNames(Collection<String> names) {
      if (this.landing != null) {
         this.landing.fillNames(names);
      }
   }
}

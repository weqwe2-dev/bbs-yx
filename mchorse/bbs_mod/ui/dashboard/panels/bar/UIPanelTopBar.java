package mchorse.bbs_mod.ui.dashboard.panels.bar;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.dashboard.panels.tabs.IUITabs;
import mchorse.bbs_mod.ui.dashboard.panels.tabs.UIDataTabs;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.UIRenderable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIPanelTopBar extends UIElement {
   public static final int HEIGHT = 18;
   public final UIPanelActionBar actions = new UIPanelActionBar();
   private UIDataTabs tabs;

   public UIPanelTopBar() {
      this.actions.relative(this).x(1.0F).h(18).anchorX(1.0F);
      this.add(new IUIElement[]{new UIRenderable(this::renderBackground), this.actions});
   }

   public UIDataTabs enableTabs(IUITabs host) {
      if (this.tabs == null) {
         this.tabs = new UIDataTabs(host);
         this.tabs.relative(this).h(18);
         this.addBefore(this.actions, this.tabs);
      }

      return this.tabs;
   }

   @Override
   protected void afterResizeApplied() {
      int width = this.actions.getContentWidth();
      this.actions.w(width);
      if (this.tabs != null) {
         this.tabs.w(1.0F, -width);
      }

      super.afterResizeApplied();
   }

   private void renderBackground(UIContext context) {
      context.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), BBSSettings.chromeSurface());
   }
}

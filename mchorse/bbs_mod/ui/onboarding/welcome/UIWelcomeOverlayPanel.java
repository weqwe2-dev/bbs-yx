package mchorse.bbs_mod.ui.onboarding.welcome;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.panels.landing.LandingBackdrop;
import mchorse.bbs_mod.ui.dashboard.panels.landing.UILandingScreen;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIClickable;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.UIRenderable;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;

@Environment(EnvType.CLIENT)
public class UIWelcomeOverlayPanel extends UIOverlayPanel {
   private static final int PAGE_W = 320;
   private static final int PAGE_H = 150;
   private static final int PAGE_SHIFT = 20;
   private static final int ARROW_SIZE = 32;
   private static final int ARROW_W = 44;
   private static final int ARROW_H = 80;
   private static final int ARROW_GAP = 8;
   private static final int TITLE_SCALE = 2;
   private static final int TITLE_GAP = 22;
   private static final int DOT = 6;
   private static final int DOT_GAP = 6;
   private static final int DOTS_Y = 16;
   private static final int DIMMED = Colors.setA(-1, 0.7F);
   private static final int MUTED = Colors.setA(-1, 0.35F);
   private final List<UIWelcomePage> pages = new ArrayList<>();
   private final UIElement host;
   private final UIWelcomeOverlayPanel.UIArrow prev;
   private final UIWelcomeOverlayPanel.UIArrow next;
   private final LandingBackdrop backdrop = new LandingBackdrop();
   private int index = -1;

   public UIWelcomeOverlayPanel() {
      super(UIKeys.ONBOARDING_WELCOME_TITLE);
      this.title.setVisible(false);
      this.icons.setVisible(false);
      this.content.resetFlex().relative(this).xy(0, 0).w(1.0F).h(1.0F);
      this.host = new UIElement();
      this.host.relative(this.content).x(0.5F).y(0.5F, 20).wh(320, 150).anchor(0.5F);
      this.prev = new UIWelcomeOverlayPanel.UIArrow(Icons.ARROW_LEFT, b -> this.show(this.index - 1));
      this.next = new UIWelcomeOverlayPanel.UIArrow(Icons.ARROW_RIGHT, b -> this.show(this.index + 1));
      this.prev.wh(44, 80).relative(this.host).x(0.0F, -52).y(0.5F).anchorY(0.5F);
      this.next.wh(44, 80).relative(this.host).x(1.0F, 8).y(0.5F).anchorY(0.5F);
      this.pages.add(new UIAppearancePage());
      this.pages.add(new UIEncoderPage());
      this.pages.add(new UILayoutPage());
      this.pages.add(new UINextStepsPage(this));
      this.content.add(new UIRenderable(this::renderFraming), this.host, this.prev, this.next);
      this.show(0);
   }

   public void show(int index) {
      index = MathUtils.clamp(index, 0, this.pages.size() - 1);
      if (index != this.index) {
         if (this.index >= 0) {
            this.pages.get(this.index).removeFromParent();
         }

         this.index = index;
         UIWelcomePage page = this.pages.get(index);
         page.resetFlex().relative(this.host).xy(0, 0).w(1.0F).h(1.0F);
         this.host.add(page);
         this.prev.setVisible(index > 0);
         this.next.setVisible(index < this.pages.size() - 1);
         this.host.resize();
         page.onShown();
      }
   }

   @Override
   public boolean isResizable() {
      return false;
   }

   @Override
   public boolean subKeyPressed(UIContext context) {
      if (!context.isFocused()) {
         if (context.isPressed(263)) {
            this.show(this.index - 1);
            return true;
         }

         if (context.isPressed(262)) {
            this.show(this.index + 1);
            return true;
         }
      }

      return super.subKeyPressed(context);
   }

   @Override
   protected void renderBackground(UIContext context) {
      this.backdrop.render(context, this.area);
   }

   private void renderFraming(UIContext context) {
      Area card = this.host.area;
      FontRenderer font = context.batcher.getFont();
      String title = UIKeys.ONBOARDING_WELCOME_TITLE.format(UILandingScreen.getVersion()).get();
      class_4587 stack = context.batcher.getContext().method_51448();
      int titleW = font.getWidth(title) * 2;
      int titleY = card.y - 22 - font.getHeight() * 2;
      stack.method_22903();
      stack.method_46416((float)card.mx() - (float)titleW / 2.0F, (float)titleY, 0.0F);
      stack.method_22905(2.0F, 2.0F, 1.0F);
      context.batcher.text(title, 0.0F, 0.0F, -1, true);
      stack.method_22909();
      int count = this.pages.size();
      int dotsW = count * 6 + (count - 1) * 6;
      int x = card.mx() - dotsW / 2;
      int y = card.ey() + 16;
      int primary = BBSSettings.primaryColor.get() & 16777215;

      for (int i = 0; i < count; i++) {
         context.batcher.box((float)x, (float)y, (float)(x + 6), (float)(y + 6), i == this.index ? 0xFF000000 | primary : MUTED);
         x += 12;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class UIArrow extends UIClickable<UIWelcomeOverlayPanel.UIArrow> {
      private final Icon icon;

      public UIArrow(Icon icon, Consumer<UIWelcomeOverlayPanel.UIArrow> callback) {
         super(callback);
         this.icon = icon;
      }

      protected UIWelcomeOverlayPanel.UIArrow get() {
         return this;
      }

      @Override
      protected void renderSkin(UIContext context) {
         int color = this.hover ? -1 : UIWelcomeOverlayPanel.DIMMED;
         context.batcher.scaledIcon(this.icon, color, (float)this.area.mx() - 16.0F, (float)this.area.my() - 16.0F, 32.0F);
      }
   }
}

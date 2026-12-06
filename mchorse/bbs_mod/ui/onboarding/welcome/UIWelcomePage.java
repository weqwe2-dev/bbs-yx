package mchorse.bbs_mod.ui.onboarding.welcome;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UIWelcomePage extends UIElement {
   protected static final int SLOGAN_H = 16;
   protected static final int BODY_Y = 28;
   protected static final int DIMMED = Colors.setA(-1, 0.7F);
   protected static final int MUTED = Colors.setA(-1, 0.5F);
   public final IKey name;
   protected final UIElement body;

   public UIWelcomePage(IKey name, IKey slogan) {
      this.name = name;
      UILabel label = UI.label(slogan, 16).color(DIMMED);
      label.labelAnchor(0.5F, 0.5F);
      label.relative(this).xy(0, 0).w(1.0F).h(16);
      this.body = new UIElement();
      this.body.relative(this).x(0.5F).y(28).w(1.0F).anchorX(0.5F);
      this.add(new IUIElement[]{label, this.body});
   }

   protected void narrow(int width) {
      this.body.w(width);
   }

   public void onShown() {
   }

   @Override
   public void resize() {
      super.resize();
      int room = this.area.h - 28;
      int y = 28 + Math.max(0, (room - this.body.area.h) / 2);
      if (this.body.getFlex().y.offset != y) {
         this.body.y(y);
         super.resize();
      }
   }
}

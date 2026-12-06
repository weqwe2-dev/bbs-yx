package mchorse.bbs_mod.ui.framework.elements.overlay;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.utils.UI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UIMessageBarOverlayPanel extends UIMessageOverlayPanel {
   public UIButton confirm = new UIButton(UIKeys.GENERAL_OK, b -> this.confirm());
   public UIElement bar = UI.row(this.confirm);

   public UIMessageBarOverlayPanel(IKey title, IKey message) {
      super(title, message);
      this.confirm.w(80);
      this.bar.relative(this.content).x(6).y(1.0F, -6).w(1.0F, -12).anchor(0.0F, 1.0F);
      this.content.add(this.bar);
      this.bottom = this.bar;
   }

   @Override
   public void confirm() {
      this.close();
   }
}

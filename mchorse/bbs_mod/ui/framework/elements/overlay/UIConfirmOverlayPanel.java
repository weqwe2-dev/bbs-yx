package mchorse.bbs_mod.ui.framework.elements.overlay;

import java.util.function.Consumer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIConfirmOverlayPanel extends UIMessageOverlayPanel {
   public UIButton confirm;
   public Consumer<Boolean> callback;
   private boolean result;

   public UIConfirmOverlayPanel(IKey title, IKey message, Consumer<Boolean> callback) {
      super(title, message);
      this.callback = callback;
      this.confirm = new UIButton(UIKeys.GENERAL_OK, b -> this.confirm());
      this.confirm.relative(this.content).x(0.5F).y(1.0F, -10).w(80).anchor(0.5F, 1.0F);
      this.content.add(this.confirm);
      this.bottom = this.confirm;
   }

   @Override
   public void confirm() {
      this.result = true;
      this.close();
   }

   @Override
   public void onClose() {
      super.onClose();
      if (this.callback != null) {
         this.callback.accept(this.result);
      }
   }
}

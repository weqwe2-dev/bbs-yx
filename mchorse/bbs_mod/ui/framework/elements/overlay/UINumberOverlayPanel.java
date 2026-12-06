package mchorse.bbs_mod.ui.framework.elements.overlay;

import java.util.function.Consumer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UINumberOverlayPanel extends UIMessageBarOverlayPanel {
   public UITrackpad value;
   public Consumer<Double> callback;

   public UINumberOverlayPanel(IKey title, IKey message, Consumer<Double> callback) {
      super(title, message);
      this.callback = callback;
      this.value = new UITrackpad();
      this.bar.prepend(this.value);
   }

   @Override
   protected void onAdd(UIElement parent) {
      super.onAdd(parent);
      parent.getContext().focus(this.value);
   }

   @Override
   public void confirm() {
      super.confirm();
      if (this.callback != null) {
         this.callback.accept(this.value.getValue());
      }
   }
}

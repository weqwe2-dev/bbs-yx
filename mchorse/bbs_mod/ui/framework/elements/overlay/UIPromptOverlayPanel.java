package mchorse.bbs_mod.ui.framework.elements.overlay;

import java.util.function.Consumer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIPromptOverlayPanel extends UIMessageBarOverlayPanel {
   public UITextbox text;
   public Consumer<String> callback;

   public UIPromptOverlayPanel(IKey title, IKey message) {
      this(title, message, null);
   }

   public UIPromptOverlayPanel(IKey title, IKey message, Consumer<String> callback) {
      super(title, message);
      this.callback = callback;
      this.text = new UITextbox(null);
      this.bar.prepend(this.text);
   }

   @Override
   protected void onAdd(UIElement parent) {
      super.onAdd(parent);
      this.text.textbox.moveCursorToEnd();
      parent.getContext().focus(this.text);
   }

   @Override
   public void confirm() {
      super.confirm();
      if (this.callback != null) {
         this.callback.accept(this.text.getText());
      }
   }
}

package mchorse.bbs_mod.ui.framework.elements.input.list;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UISearchList<T> extends UIElement {
   public UITextbox search = new UITextbox(100, str -> this.filter(str, false));
   public UIList<T> list;

   public UISearchList(UIList<T> list) {
      this.search.relative(this).set(0, 0, 0, 20).w(1.0F, 0);
      this.list = list;
      this.list.relative(this).set(0, 20, 0, 0).w(1.0F, 0).h(1.0F, -20);
      this.add(new IUIElement[]{this.search, this.list});
   }

   public UISearchList<T> label(IKey label) {
      this.search.textbox.setPlaceholder(label);
      return this;
   }

   public void filter(String str, boolean fill) {
      if (fill) {
         this.search.setText(str);
      }

      this.list.filter(str);
   }
}

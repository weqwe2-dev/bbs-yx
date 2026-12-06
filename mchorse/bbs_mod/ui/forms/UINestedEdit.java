package mchorse.bbs_mod.ui.forms;

import java.util.function.Consumer;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UINestedEdit extends UIElement {
   public UIButton pick;
   public UIButton edit;

   public UINestedEdit(Consumer<Boolean> callback) {
      this.edit = new UIButton(UIKeys.GENERAL_EDIT, b -> callback.accept(true));
      this.pick = new UIButton(UIKeys.GENERAL_PICK, b -> callback.accept(false));
      this.edit.relative(this).h(1.0F);
      this.pick.relative(this).h(1.0F);
      this.h(16).row(3);
      this.add(new IUIElement[]{this.pick, this.edit});
   }

   public UINestedEdit keybinds() {
      this.keys().register(Keys.FORMS_PICK, () -> this.pick.clickItself());
      this.keys().register(Keys.FORMS_EDIT, () -> this.edit.clickItself());
      return this;
   }

   public void setForm(Form form) {
      this.edit.setEnabled(form != null);
   }
}

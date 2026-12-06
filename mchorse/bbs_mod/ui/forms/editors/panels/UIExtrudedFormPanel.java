package mchorse.bbs_mod.ui.forms.editors.panels;

import mchorse.bbs_mod.forms.forms.ExtrudedForm;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.UITexturePicker;
import mchorse.bbs_mod.ui.utils.values.UIValues;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIExtrudedFormPanel extends UIFormPanel<ExtrudedForm> {
   public UIButton pick = new UIButton(
      UIKeys.FORMS_EDITORS_BILLBOARD_PICK_TEXTURE, b -> UITexturePicker.open(this.getContext(), this.form.texture.get(), l -> this.form.texture.set(l))
   );

   public UIExtrudedFormPanel(UIForm editor) {
      super(editor);
      this.options
         .add(
            new IUIElement[]{
               this.pick,
               UIValues.color(() -> this.form.color).withAlpha(),
               UIValues.toggle(UIKeys.FORMS_EDITORS_BILLBOARD_TITLE, () -> this.form.billboard),
               UIValues.toggle(UIKeys.FORMS_EDITORS_BILLBOARD_SHADING, () -> this.form.shading)
            }
         );
   }
}

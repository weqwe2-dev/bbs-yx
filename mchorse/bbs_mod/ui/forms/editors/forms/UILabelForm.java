package mchorse.bbs_mod.ui.forms.editors.forms;

import mchorse.bbs_mod.forms.forms.LabelForm;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.panels.UILabelFormPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UILabelForm extends UIForm<LabelForm> {
   public UILabelForm() {
      this.defaultPanel = new UILabelFormPanel(this);
      this.registerPanel(this.defaultPanel, UIKeys.FORMS_EDITORS_LABEL_TITLE, LabelForm.ICON);
      this.registerDefaultPanels();
   }
}

package mchorse.bbs_mod.ui.forms.editors.forms;

import mchorse.bbs_mod.forms.forms.ItemForm;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.panels.UIItemFormPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIItemForm extends UIForm<ItemForm> {
   public UIItemForm() {
      this.defaultPanel = new UIItemFormPanel(this);
      this.registerPanel(this.defaultPanel, UIKeys.FORMS_EDITORS_ITEM_TITLE, ItemForm.ICON);
      this.registerDefaultPanels();
   }
}

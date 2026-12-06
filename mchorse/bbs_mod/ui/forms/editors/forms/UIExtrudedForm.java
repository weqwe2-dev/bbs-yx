package mchorse.bbs_mod.ui.forms.editors.forms;

import mchorse.bbs_mod.forms.forms.ExtrudedForm;
import mchorse.bbs_mod.ui.Keys;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.panels.UIExtrudedFormPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIExtrudedForm extends UIForm<ExtrudedForm> {
   private UIExtrudedFormPanel extrudedFormPanel = new UIExtrudedFormPanel(this);

   public UIExtrudedForm() {
      this.defaultPanel = this.extrudedFormPanel;
      this.registerPanel(this.defaultPanel, UIKeys.FORMS_EDITORS_EXTRUDED_TITLE, ExtrudedForm.ICON);
      this.registerDefaultPanels();
      this.defaultPanel.keys().register(Keys.FORMS_PICK_TEXTURE, () -> {
         if (this.view != this.extrudedFormPanel) {
            this.setPanel(this.extrudedFormPanel);
         }

         this.extrudedFormPanel.pick.clickItself();
      });
   }
}

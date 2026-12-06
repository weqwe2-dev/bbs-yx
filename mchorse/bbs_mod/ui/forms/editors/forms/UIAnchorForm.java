package mchorse.bbs_mod.ui.forms.editors.forms;

import mchorse.bbs_mod.forms.forms.AnchorForm;
import mchorse.bbs_mod.ui.forms.editors.panels.UIFormPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIAnchorForm extends UIForm<AnchorForm> {
   public UIAnchorForm() {
      this.registerDefaultPanels();
      this.defaultPanel = (UIFormPanel<AnchorForm>)this.panels.get(0);
   }
}

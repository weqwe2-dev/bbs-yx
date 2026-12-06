package mchorse.bbs_mod.ui.forms.editors.forms;

import mchorse.bbs_mod.forms.forms.TrailForm;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.panels.UITrailFormPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITrailForm extends UIForm<TrailForm> {
   public UITrailFormPanel trailFormPanel = new UITrailFormPanel(this);

   public UITrailForm() {
      this.defaultPanel = this.trailFormPanel;
      this.registerPanel(this.trailFormPanel, UIKeys.FORMS_EDITORS_TRAIL_TITLE, TrailForm.ICON);
      this.registerDefaultPanels();
   }
}

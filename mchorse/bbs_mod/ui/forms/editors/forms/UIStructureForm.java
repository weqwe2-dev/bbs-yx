package mchorse.bbs_mod.ui.forms.editors.forms;

import mchorse.bbs_mod.forms.forms.StructureForm;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.ui.forms.editors.panels.UIStructureFormPanel;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIStructureForm extends UIForm<StructureForm> {
   public UIStructureForm() {
      this.defaultPanel = new UIStructureFormPanel(this);
      this.registerPanel(this.defaultPanel, L10n.lang("bbs.ui.forms.editors.structure.title"), Icons.TREE);
      this.registerDefaultPanels();
   }
}

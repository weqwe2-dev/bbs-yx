package mchorse.bbs_mod.ui.forms.editors.forms;

import mchorse.bbs_mod.forms.forms.VanillaParticleForm;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.panels.UIVanillaParticleFormPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIVanillaParticleForm extends UIForm<VanillaParticleForm> {
   public UIVanillaParticleForm() {
      this.defaultPanel = new UIVanillaParticleFormPanel(this);
      this.registerPanel(this.defaultPanel, UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_TITLE, VanillaParticleForm.ICON);
      this.registerDefaultPanels();
   }
}

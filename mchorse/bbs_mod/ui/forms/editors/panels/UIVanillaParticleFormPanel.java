package mchorse.bbs_mod.ui.forms.editors.panels;

import mchorse.bbs_mod.forms.forms.VanillaParticleForm;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.forms.editors.utils.UIParticleSettings;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.values.UIValues;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIVanillaParticleFormPanel extends UIFormPanel<VanillaParticleForm> {
   public UIParticleSettings settings = new UIParticleSettings();

   public UIVanillaParticleFormPanel(UIForm editor) {
      super(editor);
      UITrackpad count = UIValues.trackpad(() -> this.form.count).integer();
      UITrackpad frequency = UIValues.trackpad(() -> this.form.frequency).integer();
      UITrackpad scatteringYaw = UIValues.trackpad(() -> this.form.scatteringYaw);
      UITrackpad scatteringPitch = UIValues.trackpad(() -> this.form.scatteringPitch);
      UITrackpad offsetX = UIValues.trackpad(() -> this.form.offsetX);
      UITrackpad offsetY = UIValues.trackpad(() -> this.form.offsetY);
      UITrackpad offsetZ = UIValues.trackpad(() -> this.form.offsetZ);
      count.tooltip(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_COUNT);
      frequency.tooltip(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_FREQUENCY);
      scatteringYaw.tooltip(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_HORIZONTAL);
      scatteringPitch.tooltip(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_VERTICAL);
      offsetX.tooltip(UIKeys.GENERAL_X);
      offsetY.tooltip(UIKeys.GENERAL_Y);
      offsetZ.tooltip(UIKeys.GENERAL_Z);
      this.options
         .add(
            new IUIElement[]{
               this.settings,
               UIValues.toggle(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_PAUSED, () -> this.form.paused).marginTop(3),
               UIValues.toggle(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_LOCAL, () -> this.form.local),
               UI.labelRow(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_VELOCITY, UIValues.trackpad(() -> this.form.velocity)).marginTop(3)
            }
         );
      this.options.add(new IUIElement[]{UI.label(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_EMISSION).marginTop(3), UI.row(count, frequency)});
      this.options.add(new IUIElement[]{UI.label(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_SCATTER).marginTop(3), UI.row(scatteringYaw, scatteringPitch)});
      this.options.add(new IUIElement[]{UI.label(UIKeys.FORMS_EDITORS_VANILLA_PARTICLE_OFFSET).marginTop(3), UI.row(offsetX, offsetY, offsetZ)});
   }

   public void startEdit(VanillaParticleForm form) {
      super.startEdit(form);
      this.settings.setSettings(form.settings.get());
   }
}

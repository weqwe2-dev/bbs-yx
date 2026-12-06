package mchorse.bbs_mod.ui.film.clips;

import mchorse.bbs_mod.camera.clips.modifiers.AngleClip;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.clips.modules.UIAngleModule;
import mchorse.bbs_mod.ui.film.clips.widgets.UIBitToggle;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIAngleClip extends UIClip<AngleClip> {
   public UIAngleModule angle;
   public UIBitToggle active;

   public UIAngleClip(AngleClip clip, IUIClipsDelegate editor) {
      super(clip, editor);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.angle = (UIAngleModule)this.bind(new UIAngleModule(this.editor).contextMenu(), () -> this.angle.fill(this.clip.angle));
      this.active = (UIBitToggle)this.bind(new UIBitToggle(value -> this.clip.active.set(value)).angles(), () -> this.active.setValue(this.clip.active.get()));
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(new IUIElement[]{this.angle, this.active});
   }
}

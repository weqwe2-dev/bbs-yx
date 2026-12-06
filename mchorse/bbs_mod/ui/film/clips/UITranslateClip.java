package mchorse.bbs_mod.ui.film.clips;

import mchorse.bbs_mod.camera.clips.modifiers.TranslateClip;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.clips.modules.UIPointModule;
import mchorse.bbs_mod.ui.film.clips.widgets.UIBitToggle;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITranslateClip extends UIClip<TranslateClip> {
   public UIPointModule point;
   public UIBitToggle active;

   public UITranslateClip(TranslateClip clip, IUIClipsDelegate editor) {
      super(clip, editor);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.point = (UIPointModule)this.bind(new UIPointModule(this.editor), () -> this.point.fill(this.clip.translate));
      this.active = (UIBitToggle)this.bind(new UIBitToggle(value -> this.clip.active.set(value)).point(), () -> this.active.setValue(this.clip.active.get()));
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(new IUIElement[]{this.point, this.active});
   }
}

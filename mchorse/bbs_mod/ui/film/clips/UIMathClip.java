package mchorse.bbs_mod.ui.film.clips;

import mchorse.bbs_mod.camera.clips.modifiers.MathClip;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.clips.widgets.UIBitToggle;
import mchorse.bbs_mod.ui.film.utils.UITextboxHelp;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIMathClip extends UIClip<MathClip> {
   public UITextboxHelp expression;
   public UIBitToggle active;

   public UIMathClip(MathClip clip, IUIClipsDelegate editor) {
      super(clip, editor);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.expression = new UITextboxHelp(1000, str -> {
         this.clip.expression.setExpression(str);
         this.expression.setColor(!this.clip.expression.isErrored() ? -1 : 16728153);
      });
      this.expression.link("https://github.com/mchorse/aperture/wiki/Math-Expressions").tooltip(UIKeys.CAMERA_PANELS_MATH);
      this.bindOnDemand(this.expression, () -> {
         this.expression.setText(this.clip.expression.toString());
         this.expression.setColor(-1);
      });
      this.active = (UIBitToggle)this.bind(new UIBitToggle(value -> this.clip.active.set(value)).all(), () -> this.active.setValue(this.clip.active.get()));
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(UIKeys.CAMERA_PANELS_EXPRESSION, new UIElement[]{this.expression}));
      this.panels.add(this.active);
   }
}

package Glaxium.POV.actions.editor;

import Glaxium.POV.actions.clip.SemanticHudPovActionClip;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;

public class UISemanticHudActionClip extends UIPovActionClip<SemanticHudPovActionClip> {
   public UITrackpad opacity;
   public UITextbox state;

   public UISemanticHudActionClip(SemanticHudPovActionClip var1, IUIClipsDelegate var2) {
      super(var1, var2);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.opacity = new UITrackpad(var1 -> this.editor.editMultiple(this.clip.opacity, var1x -> {
            if (var1x.isEmpty()) {
               var1x.insert(0.0F, var1.floatValue());
            } else {
               var1x.get(0).setValue(var1.floatValue());
            }
         }));
      this.opacity.limit(0.0, 1.0, true).forcedLabel(IKey.constant("Opacity"));
      this.state = new UITextbox(10000, var1 -> this.editor.editMultiple(this.clip.state, var1x -> {
            if (var1x.isEmpty()) {
               var1x.insert(0.0F, var1);
            } else {
               var1x.get(0).setValue(var1);
            }
         }));
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(IKey.constant(this.clip.getActionType().title + " Settings"), new UIElement[]{this.opacity, this.state}));
   }

   @Override
   public void fillData() {
      super.fillData();
      this.opacity.setValue(this.clip.opacity.isEmpty() ? 1.0 : (double)this.clip.opacity.get(0).getValue().floatValue());
      this.state.setText(this.clip.state.isEmpty() ? "" : this.clip.state.get(0).getValue());
   }
}

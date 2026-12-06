package mchorse.bbs_mod.ui.film.clips.actions;

import mchorse.bbs_mod.actions.types.DamageActionClip;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIDamageActionClip extends UIActionClip<DamageActionClip> {
   public UITrackpad damage;

   public UIDamageActionClip(DamageActionClip clip, IUIClipsDelegate editor) {
      super(clip, editor);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.damage = this.trackpad(this.clip.damage).limit(0.0);
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(UIKeys.ACTIONS_ATTACK_DAMAGE, new UIElement[]{this.damage}));
   }
}

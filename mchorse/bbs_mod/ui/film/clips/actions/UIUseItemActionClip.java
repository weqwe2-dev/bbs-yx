package mchorse.bbs_mod.ui.film.clips.actions;

import mchorse.bbs_mod.actions.types.item.UseItemActionClip;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIItemStack;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIUseItemActionClip extends UIActionClip<UseItemActionClip> {
   public UIToggle hand;
   public UIItemStack itemStack;

   public UIUseItemActionClip(UseItemActionClip clip, IUIClipsDelegate editor) {
      super(clip, editor);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.hand = this.toggle(UIKeys.ACTIONS_ITEM_MAIN_HAND, this.clip.hand);
      this.itemStack = this.itemStack(this.clip.itemStack);
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.hand);
      this.panels.add(this.section(UIKeys.ACTIONS_ITEM_STACK, new UIElement[]{this.itemStack}));
   }
}

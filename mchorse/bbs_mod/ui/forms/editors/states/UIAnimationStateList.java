package mchorse.bbs_mod.ui.forms.editors.states;

import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.forms.states.AnimationState;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIAnimationStateList extends UIList<AnimationState> {
   public UIAnimationStateList(Consumer<List<AnimationState>> callback) {
      super(callback);
      this.scroll.scrollItemSize = 16;
   }

   protected String elementToString(UIContext context, int i, AnimationState element) {
      String s = element.customId.get();
      return !s.trim().isEmpty() ? s : element.id.get();
   }
}

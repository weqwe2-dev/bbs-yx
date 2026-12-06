package mchorse.bbs_mod.ui.film.clips.actions;

import mchorse.bbs_mod.actions.types.SwipeActionClip;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UISwipeActionClip extends UIActionClip<SwipeActionClip> {
   public UISwipeActionClip(SwipeActionClip clip, IUIClipsDelegate editor) {
      super(clip, editor);
   }
}

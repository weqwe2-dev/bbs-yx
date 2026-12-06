package mchorse.bbs_mod.ui.film.clips.renderer;

import mchorse.bbs_mod.ui.film.UIClips;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.clips.Clip;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IUIClipRenderer<T extends Clip> {
   void renderClip(UIContext var1, UIClips var2, T var3, Area var4, boolean var5, boolean var6);

   String getDefaultLabel(UIClips var1, T var2);
}

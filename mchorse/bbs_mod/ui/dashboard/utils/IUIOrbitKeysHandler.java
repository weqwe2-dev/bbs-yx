package mchorse.bbs_mod.ui.dashboard.utils;

import mchorse.bbs_mod.ui.framework.UIContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IUIOrbitKeysHandler {
   boolean handleKeyPressed(UIContext var1);
}

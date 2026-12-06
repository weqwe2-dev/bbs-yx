package mchorse.bbs_mod.ui.framework.elements;

import mchorse.bbs_mod.ui.framework.elements.utils.IViewportStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IViewport {
   void apply(IViewportStack var1);

   void unapply(IViewportStack var1);
}

package mchorse.bbs_mod.ui.framework.elements;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IUITreeEventListener {
   void onAddedToTree(UIElement var1);

   void onRemovedFromTree(UIElement var1);
}

package mchorse.bbs_mod.ui.utils.resizers;

import mchorse.bbs_mod.ui.utils.Area;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IParentResizer {
   default void apply(Area area, IResizer resizer, ChildResizer child) {
   }
}

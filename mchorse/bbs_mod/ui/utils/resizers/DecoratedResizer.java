package mchorse.bbs_mod.ui.utils.resizers;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class DecoratedResizer implements IResizer, IParentResizer {
   public IResizer resizer;

   public DecoratedResizer(IResizer resizer) {
      this.resizer = resizer;
   }
}

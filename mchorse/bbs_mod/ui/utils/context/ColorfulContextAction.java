package mchorse.bbs_mod.ui.utils.context;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ColorfulContextAction extends ContextAction {
   public int color;

   public ColorfulContextAction(Icon icon, IKey label, Runnable runnable, int color) {
      super(icon, label, runnable);
      this.color = color;
   }

   @Override
   protected void renderBackground(UIContext context, int x, int y, int w, int h, boolean hover, boolean selected) {
      super.renderBackground(context, x, y, w, h, hover, selected);
      context.batcher.box((float)x, (float)y, (float)(x + 2), (float)(y + h), 0xFF000000 | this.color);
      context.batcher.gradientHBox((float)(x + 2), (float)y, (float)(x + 24), (float)(y + h), 1140850688 | this.color, this.color);
   }
}

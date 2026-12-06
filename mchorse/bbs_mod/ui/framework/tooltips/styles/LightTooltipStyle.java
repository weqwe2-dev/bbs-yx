package mchorse.bbs_mod.ui.framework.tooltips.styles;

import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LightTooltipStyle extends TooltipStyle {
   @Override
   public void renderBackground(UIContext context, Area area) {
      context.batcher.dropShadow(area.x, area.y, area.ex(), area.ey(), 4, -2013265920, 0);
      area.render(context.batcher, -1);
   }

   @Override
   public int getTextColor() {
      return 0;
   }

   @Override
   public int getForegroundColor() {
      return 0;
   }
}

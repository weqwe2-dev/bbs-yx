package mchorse.bbs_mod.ui.framework.tooltips.styles;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DarkTooltipStyle extends TooltipStyle {
   @Override
   public void renderBackground(UIContext context, Area area) {
      int color = BBSSettings.primaryColor.get();
      context.batcher.dropShadow(area.x, area.y, area.ex(), area.ey(), 6, 1140850688 + color, color);
      area.render(context.batcher, -16777216);
   }

   @Override
   public int getTextColor() {
      return -1;
   }

   @Override
   public int getForegroundColor() {
      return BBSSettings.primaryColor.get();
   }
}

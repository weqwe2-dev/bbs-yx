package mchorse.bbs_mod.ui.framework.tooltips.styles;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class TooltipStyle {
   public static final TooltipStyle LIGHT = new LightTooltipStyle();
   public static final TooltipStyle DARK = new DarkTooltipStyle();

   public static TooltipStyle get() {
      return BBSSettings.lightSurfaces() ? LIGHT : DARK;
   }

   public abstract void renderBackground(UIContext var1, Area var2);

   public abstract int getTextColor();

   public abstract int getForegroundColor();
}

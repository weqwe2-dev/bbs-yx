package mchorse.bbs_mod.ui.utils.renderers;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EmptyStateRenderer {
   private static final double PERIOD = 80.0;
   private static final int TRAVEL = 70;

   public static void renderHint(UIContext context, Area area, IKey label) {
      FontRenderer font = context.batcher.getFont();
      int w = (int)((float)area.w / 1.5F);
      context.batcher.wallText(label.get(), area.mx() - w / 2, area.my() - font.getHeight(), Colors.setA(-1, 0.5F), w, 12, 0.5F, 0.0F, true);
   }

   public static void renderRightClickHere(UIContext context, Area area, IKey label, int background) {
      int primary = BBSSettings.primaryColor.get();
      double ticks = (double)context.getTickTransition() % 80.0;
      double factor = Math.abs(ticks / 80.0 * 2.0 - 1.0);
      factor = Interpolations.EXP_INOUT.interpolate(0.0, 1.0, factor);
      double factor2 = Lerps.envelope(ticks, 37.0, 40.0, 40.0, 43.0);
      factor2 = Interpolations.CUBIC_OUT.interpolate(0.0, 1.0, factor2);
      int offset = (int)(factor * 70.0 + factor2 * 2.0);
      context.batcher.dropCircleShadow(area.mx(), area.my() + (int)(factor * 70.0), 16, 0, 16, -2013265920 | primary, primary);
      InputRenderer.renderMouseButtons(context.batcher, area.mx() - 6, area.my() - 8 + offset, 0, false, factor2 > 0.0, false, false);
      int w = (int)((float)area.w / 1.1F);
      int color = Colors.lerp(background, 4473924, 1.0F - (float)factor);
      color = Colors.setA(color, MathUtils.clamp(1.0F - (float)factor, 0.039215688F, 1.0F));
      context.batcher.wallText(label.get(), area.mx() - w / 2, area.my() - 20, color, w, 12, 0.5F, 1.0F, true);
      int fadeTop = area.my() + 20;
      int fadeBottom = Math.min(area.ey(), fadeTop + 20);
      int maskBottom = Math.min(area.ey(), area.my() + 90);
      if (fadeBottom > fadeTop) {
         context.batcher.gradientVBox((float)area.x, (float)fadeTop, (float)area.ex(), (float)fadeBottom, background & 16777215, background);
      }

      if (maskBottom > fadeBottom) {
         context.batcher.box((float)area.x, (float)fadeBottom, (float)area.ex(), (float)maskBottom, background);
      }
   }
}

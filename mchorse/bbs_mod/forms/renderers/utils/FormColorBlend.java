package mchorse.bbs_mod.forms.renderers.utils;

import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FormColorBlend {
   public static void blend(Color base, Color overlay) {
      if (base != null && overlay != null) {
         base.r = base.r * MathUtils.clamp(overlay.r, 0.0F, 1.0F);
         base.g = base.g * MathUtils.clamp(overlay.g, 0.0F, 1.0F);
         base.b = base.b * MathUtils.clamp(overlay.b, 0.0F, 1.0F);
         base.a = base.a * MathUtils.clamp(overlay.a, 0.0F, 1.0F);
      }
   }
}

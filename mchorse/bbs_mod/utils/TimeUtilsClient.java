package mchorse.bbs_mod.utils;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TimeUtilsClient {
   public static void configure(UITrackpad element, int defaultValue) {
      if (BBSSettings.editorSeconds.get()) {
         element.values(0.1, 0.05, 0.25).limit((double)defaultValue / 20.0, Double.POSITIVE_INFINITY, false);
      } else {
         element.values(1.0).limit((double)defaultValue, Double.POSITIVE_INFINITY, true);
      }
   }
}

package mchorse.bbs_mod.camera.utils;

import java.util.Locale;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.utils.StringUtils;

public class TimeUtils {
   public static String formatCursorTime(float ticks) {
      return !BBSSettings.editorSeconds.get() && ticks != (float)((int)ticks) ? String.format(Locale.ROOT, "%.2f", ticks) : formatTime((double)ticks);
   }

   public static int toTick(float seconds) {
      return (int)(seconds * 20.0F);
   }

   public static float toSeconds(float tick) {
      return tick / 20.0F;
   }

   public static String formatTime(double ticks) {
      if (BBSSettings.editorSeconds.get()) {
         long seconds = (long)(ticks / 20.0);
         int milliseconds = (int)(ticks % 20.0 == 0.0 ? 0.0 : ticks % 20.0 * 5.0);
         return seconds + "." + StringUtils.leftPad(String.valueOf(milliseconds), 2, "0");
      } else {
         return String.valueOf((int)ticks);
      }
   }

   public static double toTime(double ticks) {
      return BBSSettings.editorSeconds.get() ? ticks / 20.0 : ticks;
   }

   public static double fromTime(double time) {
      return BBSSettings.editorSeconds.get() ? (double)Math.round(time * 20.0) : (double)((int)time);
   }
}

package mchorse.bbs_mod.ui.utils;

import java.util.function.Function;
import java.util.function.IntFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ScrollZoomAnchor {
   public static <T> void keep(Scroll scroll, int mouseY, IntFunction<T> itemAt, Function<T, ScrollZoomAnchor.Placement> placement, Runnable relayout) {
      int contentY = mouseY + (int)scroll.getScroll();
      T item = itemAt.apply(contentY);
      float within = 0.0F;
      if (item != null) {
         ScrollZoomAnchor.Placement before = placement.apply(item);
         within = before.height() > 0 ? (float)(contentY - before.top()) / (float)before.height() : 0.0F;
      }

      relayout.run();
      if (item != null) {
         ScrollZoomAnchor.Placement after = placement.apply(item);
         scroll.setScroll((double)((float)after.top() + within * (float)after.height() - (float)mouseY));
      }
   }

   @Environment(EnvType.CLIENT)
   public static record Placement(int top, int height) {
   }
}

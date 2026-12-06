package mchorse.bbs_mod.ui.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DoubleClick<T> {
   public static final long INTERVAL = 300L;
   private final boolean identity;
   private T last;
   private long time;

   public DoubleClick(boolean identity) {
      this.identity = identity;
   }

   public boolean hit(T item) {
      long now = System.currentTimeMillis();
      boolean same = item != null && this.last != null && (this.identity ? item == this.last : item.equals(this.last));
      boolean twice = same && now - this.time < 300L;
      this.last = twice ? null : item;
      this.time = now;
      return twice;
   }
}

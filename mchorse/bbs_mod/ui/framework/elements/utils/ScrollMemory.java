package mchorse.bbs_mod.ui.framework.elements.utils;

import java.util.HashMap;
import java.util.Map;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ScrollMemory<K> {
   private final Map<K, Double> scrolls = new HashMap<>();

   public void save(K key, UIScrollView view) {
      if (key != null && view != null) {
         this.save(key, view.scroll.getScroll());
      }
   }

   public void save(K key, double scroll) {
      if (key != null) {
         this.scrolls.put(key, scroll);
      }
   }

   public void restore(K key, UIScrollView view) {
      if (key != null && view != null) {
         view.scroll.setScroll((double)((int)this.get(key)));
      }
   }

   public boolean has(K key) {
      return key != null && this.scrolls.containsKey(key);
   }

   public double get(K key) {
      return key == null ? 0.0 : this.scrolls.getOrDefault(key, 0.0);
   }
}

package mchorse.bbs_mod.resources.packs;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public interface URLTextureErrorCallback {
   Event<URLTextureErrorCallback> EVENT = EventFactory.createArrayBacked(URLTextureErrorCallback.class, listeners -> (url, error) -> {
         for (URLTextureErrorCallback listener : listeners) {
            listener.onError(url, error);
         }
      });

   void onError(String var1, URLError var2);
}

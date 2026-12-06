package mchorse.bbs_mod.api.events;

import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public interface ModelBlockEntityUpdateCallback {
   Event<ModelBlockEntityUpdateCallback> EVENT = EventFactory.createArrayBacked(ModelBlockEntityUpdateCallback.class, listeners -> entity -> {
         for (ModelBlockEntityUpdateCallback listener : listeners) {
            listener.update(entity);
         }
      });

   void update(ModelBlockEntity var1);
}

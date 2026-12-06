package mchorse.bbs_mod.api.client.events;

import java.util.function.DoubleToIntFunction;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@Environment(EnvType.CLIENT)
public final class TimelineEvents {
   public static final Event<TimelineEvents.Overlay> OVERLAY = EventFactory.createArrayBacked(
      TimelineEvents.Overlay.class, listeners -> (film, context, area, toX) -> {
            for (TimelineEvents.Overlay listener : listeners) {
               listener.render(film, context, area, toX);
            }
         }
   );

   private TimelineEvents() {
   }

   @Environment(EnvType.CLIENT)
   public interface Overlay {
      void render(Film var1, UIContext var2, Area var3, DoubleToIntFunction var4);
   }
}

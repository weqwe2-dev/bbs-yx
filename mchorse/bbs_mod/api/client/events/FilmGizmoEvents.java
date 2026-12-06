package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.film.FilmControllerContext;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.class_4587;

@Environment(EnvType.CLIENT)
public final class FilmGizmoEvents {
   public static final Event<FilmGizmoEvents.Draw> DRAW = EventFactory.createArrayBacked(
      FilmGizmoEvents.Draw.class, listeners -> (context, stencil, stack) -> {
            for (FilmGizmoEvents.Draw listener : listeners) {
               if (listener.draw(context, stencil, stack)) {
                  return true;
               }
            }

            return false;
         }
   );

   private FilmGizmoEvents() {
   }

   @Environment(EnvType.CLIENT)
   public interface Draw {
      boolean draw(FilmControllerContext var1, StencilMap var2, class_4587 var3);
   }
}

package mchorse.bbs_mod.api.client.events;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@Environment(EnvType.CLIENT)
public final class FilmEditEvents {
   public static final Event<FilmEditEvents.Changed> CHANGED = EventFactory.createArrayBacked(
      FilmEditEvents.Changed.class, listeners -> (film, values, cause) -> {
            for (FilmEditEvents.Changed listener : listeners) {
               listener.changed(film, values, cause);
            }
         }
   );

   public static void notifyChanges(List<BaseValue> values, FilmEditEvents.Cause cause) {
      Map<Film, List<BaseValue>> films = new IdentityHashMap<>();

      for (BaseValue value : values) {
         for (BaseValue parent = value; parent != null; parent = parent.getParent()) {
            if (parent instanceof Film film) {
               films.computeIfAbsent(film, key -> new ArrayList<>()).add(value);
               break;
            }
         }
      }

      films.forEach((filmx, changes) -> ((FilmEditEvents.Changed)CHANGED.invoker()).changed(filmx, List.copyOf(changes), cause));
   }

   private FilmEditEvents() {
   }

   @Environment(EnvType.CLIENT)
   public static enum Cause {
      EDIT,
      UNDO,
      REDO;
   }

   @Environment(EnvType.CLIENT)
   public interface Changed {
      void changed(Film var1, List<BaseValue> var2, FilmEditEvents.Cause var3);
   }
}

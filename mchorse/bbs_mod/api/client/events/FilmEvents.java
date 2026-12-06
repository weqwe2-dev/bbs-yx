package mchorse.bbs_mod.api.client.events;

import mchorse.bbs_mod.film.BaseFilmController;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

@Environment(EnvType.CLIENT)
public class FilmEvents {
   public static final Event<FilmEvents.Created> CREATED = EventFactory.createArrayBacked(FilmEvents.Created.class, listeners -> controller -> {
         for (FilmEvents.Created listener : listeners) {
            listener.onFilmCreated(controller);
         }
      });
   public static final Event<FilmEvents.Tick> TICK_BEFORE = EventFactory.createArrayBacked(FilmEvents.Tick.class, listeners -> (controller, ticks) -> {
         for (FilmEvents.Tick listener : listeners) {
            listener.onFilmTick(controller, ticks);
         }
      });
   public static final Event<FilmEvents.Tick> TICK_AFTER = EventFactory.createArrayBacked(FilmEvents.Tick.class, listeners -> (controller, ticks) -> {
         for (FilmEvents.Tick listener : listeners) {
            listener.onFilmTick(controller, ticks);
         }
      });
   public static final Event<FilmEvents.Render> RENDER_AFTER = EventFactory.createArrayBacked(FilmEvents.Render.class, listeners -> (controller, context) -> {
         for (FilmEvents.Render listener : listeners) {
            listener.onFilmRender(controller, context);
         }
      });
   public static final Event<FilmEvents.Shutdown> SHUTDOWN = EventFactory.createArrayBacked(FilmEvents.Shutdown.class, listeners -> controller -> {
         for (FilmEvents.Shutdown listener : listeners) {
            listener.onFilmShutdown(controller);
         }
      });

   @Environment(EnvType.CLIENT)
   public interface Created {
      void onFilmCreated(BaseFilmController var1);
   }

   @Environment(EnvType.CLIENT)
   public interface Render {
      void onFilmRender(BaseFilmController var1, WorldRenderContext var2);
   }

   @Environment(EnvType.CLIENT)
   public interface Shutdown {
      void onFilmShutdown(BaseFilmController var1);
   }

   @Environment(EnvType.CLIENT)
   public interface Tick {
      void onFilmTick(BaseFilmController var1, int var2);
   }
}

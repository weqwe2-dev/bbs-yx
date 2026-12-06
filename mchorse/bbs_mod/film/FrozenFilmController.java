package mchorse.bbs_mod.film;

import java.util.Map;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.entities.IEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FrozenFilmController extends BaseFilmController {
   private final int tick;
   private final boolean animated;

   public FrozenFilmController(Film film, int tick, boolean animated) {
      super(film);
      this.tick = tick;
      this.animated = animated;
      this.createEntities();
   }

   @Override
   public Map<String, Integer> getActors() {
      return null;
   }

   @Override
   public int getTick() {
      return this.tick;
   }

   @Override
   protected void updateEntityAndForm(IEntity entity, int tick) {
      if (this.animated) {
         super.updateEntityAndForm(entity, tick);
      }
   }

   @Override
   protected void applyReplay(Replay replay, int ticks, IEntity entity) {
      super.applyReplay(replay, ticks, entity);
      if (!this.animated) {
         entity.setPrevX(entity.getX());
         entity.setPrevY(entity.getY());
         entity.setPrevZ(entity.getZ());
         entity.setPrevYaw(entity.getYaw());
         entity.setPrevHeadYaw(entity.getHeadYaw());
         entity.setPrevBodyYaw(entity.getBodyYaw());
         entity.setPrevPitch(entity.getPitch());
      }
   }

   @Override
   protected float getTransition(IEntity entity, float transition) {
      return this.animated ? transition : 0.0F;
   }
}

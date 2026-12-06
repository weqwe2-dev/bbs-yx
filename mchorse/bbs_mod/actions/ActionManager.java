package mchorse.bbs_mod.actions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import mchorse.bbs_mod.actions.types.ActionClip;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.utils.DataPath;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public class ActionManager {
   private List<ActionPlayer> players = new ArrayList<>();
   private Map<class_3222, ActionRecorder> recorders = new HashMap<>();
   private Map<class_3218, DamageControl> dc = new HashMap<>();

   public void reset() {
      for (ActionPlayer player : this.players) {
         player.stop();
      }

      for (ActionRecorder recorder : this.recorders.values()) {
         this.stopDamage(recorder.getWorld(), recorder);
      }

      this.players.clear();
      this.recorders.clear();
      List<DamageControl> remaining = new ArrayList<>(this.dc.values());
      this.dc.clear();

      for (DamageControl control : remaining) {
         control.restore();
      }
   }

   public void stopFor(class_3222 player) {
      this.players.removeIf(next -> {
         if (next.isPlayedBy(player)) {
            next.stop();
            return true;
         } else {
            return false;
         }
      });
      ActionRecorder recorder = this.recorders.remove(player);
      if (recorder != null) {
         this.stopDamage(recorder.getWorld(), recorder);
      }
   }

   public void tick() {
      this.players.removeIf(player -> {
         boolean tick = player.tick();
         if (tick) {
            player.stop();
         }

         return tick;
      });

      for (Entry<class_3222, ActionRecorder> entry : this.recorders.entrySet()) {
         entry.getValue().tick(entry.getKey());
      }
   }

   public void syncData(String filmId, DataPath key, BaseType data) {
      for (ActionPlayer player : this.players) {
         if (player.film.getId().equals(filmId)) {
            player.syncData(key, data);
         }
      }
   }

   public ActionPlayer getPlayer(String filmId) {
      for (ActionPlayer player : this.players) {
         if (player.film.getId().equals(filmId)) {
            return player;
         }
      }

      return null;
   }

   public ActionPlayer play(class_3222 serverPlayer, class_3218 world, Film film, int tick) {
      return this.play(serverPlayer, world, film, tick, 0, -1, PlayerType.NORMAL);
   }

   public ActionPlayer play(class_3222 serverPlayer, class_3218 world, Film film, int tick, PlayerType type) {
      return this.play(serverPlayer, world, film, tick, 0, -1, type);
   }

   public ActionPlayer play(class_3222 serverPlayer, class_3218 world, Film film, int tick, int countdown, int exception, PlayerType type) {
      if (film != null) {
         this.stop(film.getId());
         ActionPlayer player = new ActionPlayer(serverPlayer, world, film, tick, countdown, exception, type);
         this.players.add(player);
         this.trackDamage(world, player);
         return player;
      } else {
         return null;
      }
   }

   public void stop(String filmId) {
      Iterator<ActionPlayer> it = this.players.iterator();

      while (it.hasNext()) {
         ActionPlayer next = it.next();
         if (next.film.getId().equals(filmId)) {
            next.stop();
            it.remove();
         }
      }
   }

   public void startRecording(Film film, class_3222 entity, int tick, int countdown, int replayId) {
      ActionRecorder recorder = new ActionRecorder(film, entity, tick, countdown);
      this.play(entity, entity.method_51469(), film, tick, countdown, replayId, PlayerType.RECORDING);
      this.trackDamage(recorder.getWorld(), recorder);
      this.recorders.put(entity, recorder);
   }

   public void addAction(class_3222 entity, Supplier<ActionClip> supplier) {
      ActionRecorder recorder = this.recorders.get(entity);
      if (recorder != null && supplier != null) {
         ActionClip actionClip = supplier.get();
         if (actionClip != null) {
            recorder.add(actionClip);
         }
      }
   }

   public ActionRecorder stopRecording(class_3222 entity) {
      ActionRecorder remove = this.recorders.remove(entity);
      if (remove == null) {
         return null;
      } else {
         this.stop(remove.getFilm().getId());
         this.stopDamage(remove.getWorld(), remove);
         return remove;
      }
   }

   public boolean isTracking() {
      return !this.dc.isEmpty();
   }

   public void trackDamage(class_3218 world) {
      this.trackDamage(world, null);
   }

   public void trackDamage(class_3218 world, Object owner) {
      this.dc.computeIfAbsent(world, DamageControl::new).acquire(owner);
   }

   public void stopDamage(class_3218 world) {
      this.stopDamage(world, null);
   }

   public void stopDamage(class_3218 world, Object owner) {
      DamageControl damageControl = this.dc.get(world);
      if (damageControl != null && damageControl.release(owner)) {
         this.dc.remove(world);
         damageControl.restore();
      }
   }

   public void resetDamage(class_3218 world) {
      DamageControl dc = this.dc.remove(world);
      if (dc != null) {
         dc.restore();
      }
   }

   public void restoreDamage(class_3218 world) {
      DamageControl damageControl = this.dc.remove(world);
      if (damageControl != null) {
         damageControl.restore();
         this.dc.put(world, damageControl);
      }
   }

   public void changedBlock(class_2338 pos, class_2680 state, class_2487 blockEntity) {
      for (DamageControl control : this.dc.values()) {
         control.addBlock(pos, state, blockEntity);
      }
   }

   public void forgetBlocks(class_2338 min, class_2338 max) {
      for (DamageControl control : this.dc.values()) {
         control.forget(min, max);
      }
   }

   public void spawnedEntity(class_1297 entity) {
      for (DamageControl control : this.dc.values()) {
         control.addEntity(entity);
      }
   }
}

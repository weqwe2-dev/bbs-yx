package mchorse.bbs_mod.actions;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.entity.ActorEntity;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.entities.EntityState;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.MCEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.mixin.EntityInvoker;
import mchorse.bbs_mod.mixin.LivingEntityRollAccessor;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.network.ServerNetwork;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.utils.DataPath;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1313;
import net.minecraft.class_1661;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_1297.class_5529;

public class ActionPlayer {
   public Film film;
   public int tick;
   public boolean playing = true;
   public int countdown;
   public int exception;
   public PlayerType type;
   public boolean syncing;
   private boolean pendingResync;
   private class_3222 serverPlayer;
   private class_3218 world;
   private int duration;
   private Map<String, class_1309> actors = new HashMap<>();
   private Form cachedForm;
   private boolean borrowedEquipment;
   private List<class_1799> cachedHotbar = new ArrayList<>();
   private Map<class_1304, class_1799> cachedEquipment = new EnumMap<>(class_1304.class);
   private int cacheSelectedSlot;
   private IEntity fpEntity;
   private float cacheHp;
   private int cacheHunger;
   private int cacheXpLevel;
   private float cacheXpProgress;
   private static final class_1304[] BORROWED_SLOTS = new class_1304[]{
      class_1304.field_6171, class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166
   };

   public ActionPlayer(class_3222 serverPlayer, class_3218 world, Film film, int tick, int countdown, int exception, PlayerType type) {
      this.world = world;
      this.film = film;
      this.tick = tick;
      this.countdown = countdown;
      this.exception = exception;
      this.type = type;
      this.serverPlayer = serverPlayer;
      this.duration = film.calculateDuration();
      this.updateReplayEntities();
      Replay fpReplay = film.getFirstPersonReplay();
      if (this.type == PlayerType.NORMAL && this.serverPlayer != null && fpReplay != null) {
         this.borrowEquipment(fpReplay.keyframes);
         Morph morph = Morph.getMorph(this.serverPlayer);
         if (morph != null) {
            this.cachedForm = FormUtils.copy(morph.getForm());
         }

         ServerNetwork.sendMorphToTracked(this.serverPlayer, fpReplay.form.get());
         this.cacheHp = this.serverPlayer.method_6032();
         this.cacheHunger = this.serverPlayer.method_7344().method_7586();
         this.cacheXpLevel = this.serverPlayer.field_7520;
         this.cacheXpProgress = this.serverPlayer.field_7510;
         applyFilmPlayerSettingsTo(this.serverPlayer, this.film.hp.get(), this.film.hunger.get(), this.film.xpLevel.get(), this.film.xpProgress.get());
      }
   }

   private void borrowEquipment(ReplayKeyframes keyframes) {
      class_1661 inventory = this.serverPlayer.method_31548();
      this.borrowedEquipment = true;
      this.cacheSelectedSlot = inventory.field_7545;
      this.fpEntity = new MCEntity(this.serverPlayer);

      for (int i = 0; i < 9; i++) {
         this.cachedHotbar.add(inventory.method_5438(i).method_7972());
         if (!keyframes.drivesHotbarSlot(i)) {
            inventory.method_5447(i, class_1799.field_8037);
         }
      }

      for (class_1304 slot : BORROWED_SLOTS) {
         this.cachedEquipment.put(slot, this.serverPlayer.method_6118(slot).method_7972());
         if (keyframes.getEquipmentChannel(slot).isEmpty()) {
            this.serverPlayer.method_5673(slot, class_1799.field_8037);
         }
      }
   }

   private void returnEquipment() {
      class_1661 inventory = this.serverPlayer.method_31548();
      this.borrowedEquipment = false;

      for (int i = 0; i < this.cachedHotbar.size(); i++) {
         inventory.method_5447(i, this.cachedHotbar.get(i));
      }

      for (Entry<class_1304, class_1799> entry : this.cachedEquipment.entrySet()) {
         this.serverPlayer.method_5673(entry.getKey(), entry.getValue());
      }

      ServerNetwork.sendSelectedSlot(this.serverPlayer, this.cacheSelectedSlot);
   }

   public static void applyFilmPlayerSettingsTo(class_3222 player, float hp, float hunger, int xpLevel, float xpProgress) {
      player.method_6033(hp);
      player.method_7344().method_7580((int)hunger);
      player.method_14252(xpLevel);
      player.field_7510 = xpProgress;
   }

   public void updateReplayEntities() {
      Map<String, class_1309> previous = new HashMap<>(this.actors);
      this.actors.clear();
      List<Replay> list = this.film.replays.getList();

      for (int i = 0; i < list.size(); i++) {
         Replay replay = list.get(i);
         boolean isActor = replay.actor.get() || replay.fp.get();
         if (i != this.exception && isActor && replay.enabled.get()) {
            if (!replay.fp.get() || this.serverPlayer == null) {
               class_1309 kept = previous.remove(replay.getId());
               if (kept instanceof ActorEntity) {
                  ActorEntity actor = (ActorEntity)kept;
                  if (!actor.method_31481()) {
                     this.actors.put(replay.getId(), actor);
                     continue;
                  }
               }

               this.actors.put(replay.getId(), this.spawnActor(replay));
            } else if (this.type == PlayerType.NORMAL) {
               this.actors.put(replay.getId(), this.serverPlayer);
            }
         }
      }

      for (class_1309 entity : previous.values()) {
         if (!entity.method_31747()) {
            if (entity instanceof ActorEntity actor) {
               actor.dropPickedUp();
            }

            entity.method_31472();
         }
      }

      this.broadcastActors();
   }

   private ActorEntity spawnActor(Replay replay) {
      ActorEntity actor = new ActorEntity(BBSMod.ACTOR_ENTITY, this.world);
      actor.setReplay(this.film.getId(), replay.getId());
      actor.setPickUpItems(replay.actorPickup.get());
      actor.setForm(FormUtils.copy(replay.form.get()));
      this.apply(actor, replay, (float)this.tick, false);
      this.world.method_8649(actor);
      return actor;
   }

   private void broadcastActors() {
      for (class_3222 player : this.world.method_18456()) {
         ServerNetwork.sendActors(player, this.film.getId(), this.actors);
      }
   }

   private void reviveLostActors() {
      List<String> lost = null;

      for (Entry<String, class_1309> entry : this.actors.entrySet()) {
         class_1309 actor = entry.getValue();
         if (!actor.method_31747() && actor.method_31481()) {
            if (lost == null) {
               lost = new ArrayList<>();
            }

            lost.add(entry.getKey());
         }
      }

      if (lost != null) {
         for (String id : lost) {
            Replay replay = (Replay)this.film.replays.get(id);
            class_1309 previous = this.actors.get(id);
            boolean killed = previous != null && previous.method_35049() == class_5529.field_26998;
            if (!killed && replay != null && replay.enabled.get()) {
               this.actors.put(id, this.spawnActor(replay));
            } else {
               this.actors.remove(id);
            }
         }

         this.broadcastActors();
      }
   }

   public class_3218 getWorld() {
      return this.world;
   }

   public boolean isPlayedBy(class_3222 player) {
      return this.serverPlayer != null && player != null && this.serverPlayer.method_5667().equals(player.method_5667());
   }

   private void refreshPlayer() {
      if (this.serverPlayer != null) {
         class_3222 live = this.world.method_8503().method_3760().method_14602(this.serverPlayer.method_5667());
         if (live != null) {
            this.serverPlayer = live;
         }
      }
   }

   public void apply(class_1309 actor, Replay replay, float tick, boolean ticking) {
      tick = (float)replay.getTick((int)tick);
      double x = replay.keyframes.x.interpolate(tick);
      double y = replay.keyframes.y.interpolate(tick);
      double z = replay.keyframes.z.interpolate(tick);
      float yawHead = replay.keyframes.headYaw.interpolate(tick).floatValue();
      float yawBody = replay.keyframes.bodyYaw.interpolate(tick).floatValue();
      float pitch = replay.keyframes.pitch.interpolate(tick).floatValue();
      class_243 pos = actor.method_19538();
      boolean grounded = replay.keyframes.grounded.interpolate(tick) > 0.0;
      if (ticking) {
         double dY = y - pos.field_1351 - (grounded ? 0.0784 : 0.0);
         actor.method_5784(class_1313.field_6308, new class_243(x - pos.field_1352, dY, z - pos.field_1350));
      }

      actor.method_5814(x, y, z);
      actor.method_36456(yawHead);
      actor.method_5847(yawHead);
      actor.method_36457(pitch);
      actor.method_5636(yawBody);
      boolean sneaking = EntityState.isOn(replay.keyframes.state(EntityState.SNEAKING).interpolate(tick));
      boolean swimming = EntityState.isOn(replay.keyframes.state(EntityState.SWIMMING).interpolate(tick));
      boolean gliding = EntityState.isOn(replay.keyframes.state(EntityState.GLIDING).interpolate(tick));
      actor.method_5660(sneaking);
      actor.method_24830(grounded);
      actor.method_5728(EntityState.isOn(replay.keyframes.state(EntityState.SPRINTING).interpolate(tick)));
      actor.method_5796(swimming);
      ((EntityInvoker)actor).bbs$setFlag(7, gliding);
      actor.method_18380(EntityState.pose(gliding, swimming, sneaking));
      ((LivingEntityRollAccessor)actor).bbs$setRoll(replay.keyframes.roll.interpolate(tick).intValue());
      if (actor instanceof class_3222 player) {
         if (this.borrowedEquipment) {
            this.dressPlayer(player, replay.keyframes, tick);
         }
      } else {
         actor.method_5673(class_1304.field_6173, replay.keyframes.getMainHandStack(tick));
         actor.method_5673(class_1304.field_6171, replay.keyframes.offHand.interpolate(tick, class_1799.field_8037));
         actor.method_5673(class_1304.field_6169, replay.keyframes.armorHead.interpolate(tick, class_1799.field_8037));
         actor.method_5673(class_1304.field_6174, replay.keyframes.armorChest.interpolate(tick, class_1799.field_8037));
         actor.method_5673(class_1304.field_6172, replay.keyframes.armorLegs.interpolate(tick, class_1799.field_8037));
         actor.method_5673(class_1304.field_6166, replay.keyframes.armorFeet.interpolate(tick, class_1799.field_8037));
      }

      double vx = x - replay.keyframes.x.interpolate(tick - 1.0F);
      double vy = y - replay.keyframes.y.interpolate(tick - 1.0F);
      double vz = z - replay.keyframes.z.interpolate(tick - 1.0F);
      if (vy == 0.0) {
         vy = -0.0784;
      }

      actor.method_18800(vx, vy, vz);
      actor.field_6017 = replay.keyframes.fall.interpolate(tick).floatValue();
   }

   private void dressPlayer(class_3222 player, ReplayKeyframes keyframes, float tick) {
      int slot = keyframes.getSelectedSlot(tick);
      if (player.method_31548().field_7545 != slot) {
         ServerNetwork.sendSelectedSlot(player, slot);
      }

      keyframes.applyEquipment(tick, this.fpEntity);
   }

   public boolean tick() {
      if (this.countdown > 0) {
         this.countdown--;
         return false;
      } else {
         this.reviveLostActors();

         for (Entry<String, class_1309> entry : this.actors.entrySet()) {
            Replay replay = (Replay)this.film.replays.get(entry.getKey());
            if (replay != null) {
               this.apply(entry.getValue(), replay, (float)this.tick, true);
            }
         }

         if (!this.playing) {
            return false;
         } else {
            if (this.tick >= 0) {
               this.applyAction();
            }

            this.tick++;
            return !this.syncing && this.tick >= this.duration;
         }
      }
   }

   private void applyAction() {
      SuperFakePlayer fakePlayer = SuperFakePlayer.get(this.world);
      List<Replay> list = this.film.replays.getList();

      for (int i = 0; i < list.size(); i++) {
         if (i != this.exception) {
            Replay replay = list.get(i);
            if (replay.enabled.get()) {
               class_1309 actor = this.actors.get(replay.getId());
               replay.applyActions(actor, fakePlayer, this.film, replay.getTick(this.tick));
            }
         }
      }

      fakePlayer.flushLids();
   }

   public void syncData(DataPath key, BaseType data) {
      BaseValue baseValue = this.film.findRecursively(key);
      if (baseValue != null) {
         this.pendingResync = false;
         baseValue.fromData(data);
         this.duration = this.film.calculateDuration();
         if (baseValue != this.film
            && !baseValue.getId().equals("actor")
            && !baseValue.getId().equals("fp")
            && !baseValue.getId().equals("enabled")
            && !baseValue.getId().equals("replays")) {
            if (baseValue.getId().equals("actor_pickup") && baseValue.getParent() instanceof Replay replay) {
               if (this.actors.get(replay.getId()) instanceof ActorEntity actor) {
                  actor.setPickUpItems(replay.actorPickup.get());
               }
            } else if (baseValue.getId().equals("form")
               && baseValue.getParent() instanceof Replay replayx
               && this.actors.get(replayx.getId()) instanceof ActorEntity actor) {
               actor.setForm(FormUtils.copy(replayx.form.get()));
            }
         } else {
            this.updateReplayEntities();
         }
      } else if (!this.pendingResync && this.serverPlayer != null) {
         this.pendingResync = true;
         ServerNetwork.requestFilmResync(this.serverPlayer, this.film.getId());
      }
   }

   public void goTo(int tick) {
      this.goTo(this.tick, tick);
   }

   public void goTo(int from, int tick) {
      if (from != tick) {
         this.tick = from;

         while (this.tick != tick) {
            this.tick = this.tick + (this.tick > tick ? -1 : 1);
            this.applyAction();
         }
      } else {
         this.tick = tick;
      }

      for (Entry<String, class_1309> entry : this.actors.entrySet()) {
         Replay replay = (Replay)this.film.replays.get(entry.getKey());
         if (replay != null) {
            this.apply(entry.getValue(), replay, (float)this.tick, false);
         }
      }
   }

   public void stop() {
      SuperFakePlayer fakePlayer = SuperFakePlayer.getIfPresent(this.world);
      if (fakePlayer != null) {
         fakePlayer.flushLids();
      }

      for (class_1309 value : this.actors.values()) {
         if (!value.method_31747()) {
            if (value instanceof ActorEntity actor) {
               actor.dropPickedUp();
            }

            value.method_31472();
         }
      }

      BBSMod.getActions().stopDamage(this.world, this);
      if (this.borrowedEquipment) {
         this.refreshPlayer();
         this.returnEquipment();
         ServerNetwork.sendMorphToTracked(this.serverPlayer, this.cachedForm);
         this.serverPlayer.method_6033(this.cacheHp);
         this.serverPlayer.method_7344().method_7580(this.cacheHunger);
         this.serverPlayer.field_7510 = this.cacheXpProgress;
         this.serverPlayer.method_14252(this.cacheXpLevel);
      }
   }

   public void toggle() {
      this.playing = !this.playing;
   }
}

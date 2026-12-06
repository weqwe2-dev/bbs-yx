package mchorse.bbs_mod.actions;

import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.actions.types.ActionClip;
import mchorse.bbs_mod.actions.types.AttackActionClip;
import mchorse.bbs_mod.actions.types.SwipeActionClip;
import mchorse.bbs_mod.actions.types.blocks.InteractBlockActionClip;
import mchorse.bbs_mod.actions.types.item.UseItemActionClip;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.utils.clips.Clips;
import net.minecraft.class_1268;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public class ActionRecorder {
   private Film film;
   private class_3222 entity;
   private class_3218 world;
   private Clips clips = new Clips("...", BBSMod.getFactoryActionClips());
   private int tick;
   private int countdown;
   private int initialTick;
   private UseItemActionClip useClip;
   private InteractBlockActionClip interactClip;

   public ActionRecorder(Film film, class_3222 entity, int tick, int countdown) {
      this.film = film;
      this.entity = entity;
      this.world = entity.method_51469();
      this.tick = tick;
      this.countdown = countdown;
      this.initialTick = tick;
   }

   public Film getFilm() {
      return this.film;
   }

   public class_3218 getWorld() {
      return this.world;
   }

   public Clips getClips() {
      return this.clips;
   }

   public int getInitialTick() {
      return this.initialTick;
   }

   public Clips composeClips() {
      Clips clips = this.clips;
      clips.sortLayers();
      return clips;
   }

   public void add(ActionClip clip) {
      if (this.countdown <= 0) {
         clip.tick.set(Integer.valueOf(this.tick));
         clip.duration.set(Integer.valueOf(1));
         this.clips.addClip(clip);
         if (clip instanceof UseItemActionClip useClip) {
            this.useClip = useClip;
         } else if (clip instanceof InteractBlockActionClip interactClip) {
            this.interactClip = interactClip;
         }
      }
   }

   public void tick(class_3222 player) {
      if (this.countdown > 0) {
         this.countdown--;
      } else {
         this.trackItemUse(player);
         this.trackContainer(player);
         if (player.field_6279 == -1) {
            this.add(new SwipeActionClip());
            if (BBSSettings.recordingSwipeDamage.get()) {
               AttackActionClip clip = new AttackActionClip();
               clip.damage.set(Float.valueOf(2.0F));
               this.add(clip);
            }
         }

         this.tick++;
      }
   }

   private void trackItemUse(class_3222 player) {
      if (this.useClip != null) {
         boolean sameHand = player.method_6058() == (this.useClip.hand.get() ? class_1268.field_5808 : class_1268.field_5810);
         if (player.method_6115() && sameHand) {
            this.useClip.duration.set(Integer.valueOf(Math.max(1, this.tick - this.useClip.tick.get() + 1)));
         } else {
            this.useClip = null;
         }
      }
   }

   private void trackContainer(class_3222 player) {
      if (this.interactClip != null) {
         if (player.field_7512 != player.field_7498) {
            this.interactClip.duration.set(Integer.valueOf(Math.max(1, this.tick - this.interactClip.tick.get() + 1)));
         } else {
            this.interactClip = null;
         }
      }
   }
}

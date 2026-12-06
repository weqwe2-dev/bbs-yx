package mchorse.bbs_mod.actions.types.item;

import mchorse.bbs_mod.actions.SuperFakePlayer;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.settings.values.mc.ValueItemStack;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.utils.clips.Clip;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1890;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_6880;
import net.minecraft.class_9701;

public class ReleaseUseItemActionClip extends ItemActionClip {
   public final ValueInt charge = new ValueInt("charge", 0, 0, 72000);
   public final ValueItemStack projectile = new ValueItemStack("projectile");
   public final ValueBoolean riptide = new ValueBoolean("riptide", false);

   public ReleaseUseItemActionClip() {
      this.add(this.charge);
      this.add(this.projectile);
      this.add(this.riptide);
   }

   @Override
   public void applyAction(class_1309 actor, SuperFakePlayer player, Film film, Replay replay, int tick) {
      class_1268 hand = this.hand.get() ? class_1268.field_5808 : class_1268.field_5810;
      class_1268 other = this.hand.get() ? class_1268.field_5810 : class_1268.field_5808;
      class_1799 stack = this.itemStack.get().method_7972();
      class_1799 projectile = this.projectile.get();
      this.applyPositionRotation(player, replay, tick);
      if (this.riptide.get()) {
         this.applyRiptide(actor, player, stack);
      } else {
         player.method_6021();
         player.method_6122(hand, stack);
         if (!projectile.method_7960()) {
            player.method_6122(other, projectile.method_7972());
         }

         player.method_6019(hand);
         stack.method_7930(player.method_37908(), player, Math.max(0, stack.method_7935(player) - this.charge.get()));
         player.method_6021();
         player.method_6122(hand, class_1799.field_8037);
         player.method_6122(other, class_1799.field_8037);
      }
   }

   private void applyRiptide(class_1309 actor, SuperFakePlayer player, class_1799 stack) {
      class_6880<class_3414> sound = class_1890.method_60165(stack, class_9701.field_51654).orElse(class_3417.field_15001);
      if (actor instanceof class_1657 playerActor) {
         playerActor.method_40126(20, 8.0F, stack);
      } else if (actor != null) {
         actor.field_6261 = 20;
         actor.method_6085(4, true);
      }

      player.method_37908().method_60511(null, player.method_23317(), player.method_23318(), player.method_23321(), sound, class_3419.field_15248, 1.0F, 1.0F);
   }

   @Override
   protected Clip create() {
      return new ReleaseUseItemActionClip();
   }
}

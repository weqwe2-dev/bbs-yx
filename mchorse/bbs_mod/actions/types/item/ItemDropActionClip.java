package mchorse.bbs_mod.actions.types.item;

import mchorse.bbs_mod.actions.SuperFakePlayer;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueDouble;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.utils.clips.Clip;
import net.minecraft.class_1309;
import net.minecraft.class_1542;

public class ItemDropActionClip extends ItemActionClip {
   public final ValueDouble posX = new ValueDouble("x", 0.0);
   public final ValueDouble posY = new ValueDouble("y", 0.0);
   public final ValueDouble posZ = new ValueDouble("z", 0.0);
   public final ValueFloat velocityX = new ValueFloat("vx", 0.0F);
   public final ValueFloat velocityY = new ValueFloat("vy", 0.0F);
   public final ValueFloat velocityZ = new ValueFloat("vz", 0.0F);
   public final ValueBoolean relative = new ValueBoolean("relative", false);

   public ItemDropActionClip() {
      this.add(this.posX);
      this.add(this.posY);
      this.add(this.posZ);
      this.add(this.velocityX);
      this.add(this.velocityY);
      this.add(this.velocityZ);
      this.add(this.relative);
   }

   @Override
   public void shift(double dx, double dy, double dz) {
      this.posX.set(Double.valueOf(this.posX.get() + dx));
      this.posY.set(Double.valueOf(this.posY.get() + dy));
      this.posZ.set(Double.valueOf(this.posZ.get() + dz));
   }

   @Override
   public void applyAction(class_1309 actor, SuperFakePlayer player, Film film, Replay replay, int tick) {
      this.applyPositionRotation(player, replay, tick);
      double x = this.relative.get() ? this.posX.get() + player.method_19538().field_1352 : this.posX.get();
      double y = this.relative.get() ? this.posY.get() + player.method_19538().field_1351 : this.posY.get();
      double z = this.relative.get() ? this.posZ.get() + player.method_19538().field_1350 : this.posZ.get();
      class_1542 entity = new class_1542(
         player.method_51469(),
         x,
         y,
         z,
         this.itemStack.get().method_7972(),
         (double)this.velocityX.get().floatValue(),
         (double)this.velocityY.get().floatValue(),
         (double)this.velocityZ.get().floatValue()
      );
      entity.method_6988();
      player.method_37908().method_8649(entity);
   }

   @Override
   protected Clip create() {
      return new ItemDropActionClip();
   }
}

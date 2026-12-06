package mchorse.bbs_mod.mixin;

import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.actions.types.AttackActionClip;
import mchorse.bbs_mod.actions.types.item.ReleaseUseItemActionClip;
import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1811;
import net.minecraft.class_1890;
import net.minecraft.class_3222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_1309.class})
public class LivingEntityMixin {
   @Inject(
      method = {"method_6074"},
      at = {@At("HEAD")}
   )
   public void onApplyDamage(class_1282 source, float amount, CallbackInfo info) {
      class_1297 attacker = source.method_5529();
      if (source.method_60489() && attacker != null && attacker.getClass() == class_3222.class) {
         BBSMod.getActions().addAction((class_3222)attacker, () -> {
            AttackActionClip clip = new AttackActionClip();
            clip.damage.set(Float.valueOf(amount));
            return clip;
         });
      }
   }

   @Inject(
      method = {"method_6075"},
      at = {@At("HEAD")}
   )
   public void onStopUsingItem(CallbackInfo info) {
      if (this instanceof class_3222 player && player.getClass() == class_3222.class) {
         class_1799 active = player.method_6030();
         if (active.method_7960()) {
            return;
         }

         boolean mainHand = player.method_6058() == class_1268.field_5808;
         int charge = active.method_7935(player) - player.method_6014();
         class_1799 stack = active.method_7972();
         class_1799 recordedProjectile = player.method_18808(active).method_7972();
         if (recordedProjectile.method_7960() && stack.method_7909() instanceof class_1811 && player.method_31549().field_7477) {
            recordedProjectile = new class_1799(class_1802.field_8107);
         }

         class_1799 projectile = recordedProjectile;
         boolean riptide = charge >= 10 && class_1890.method_60123(active, player) > 0.0F && player.method_5721();
         BBSMod.getActions().addAction(player, () -> {
            ReleaseUseItemActionClip clip = new ReleaseUseItemActionClip();
            clip.itemStack.set(stack);
            clip.hand.set(Boolean.valueOf(mainHand));
            clip.charge.set(Integer.valueOf(charge));
            clip.projectile.set(projectile);
            clip.riptide.set(Boolean.valueOf(riptide));
            return clip;
         });
      }
   }
}

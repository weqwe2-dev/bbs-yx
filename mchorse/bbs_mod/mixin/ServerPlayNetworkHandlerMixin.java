package mchorse.bbs_mod.mixin;

import com.mojang.brigadier.ParseResults;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.actions.types.blocks.InteractBlockActionClip;
import mchorse.bbs_mod.actions.types.chat.CommandActionClip;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2168;
import net.minecraft.class_3222;
import net.minecraft.class_3225;
import net.minecraft.class_3244;
import net.minecraft.class_3965;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_3244.class})
public class ServerPlayNetworkHandlerMixin {
   @Shadow
   public class_3222 field_14140;

   @Inject(
      method = {"method_45003"},
      at = {@At("HEAD")}
   )
   public void onParse(String command, CallbackInfoReturnable<ParseResults<class_2168>> info) {
      BBSMod.getActions().addAction(this.field_14140, () -> {
         CommandActionClip clip = new CommandActionClip();
         clip.command.set(command);
         return clip;
      });
   }

   @Redirect(
      method = {"method_12046"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_3225;method_14262(Lnet/minecraft/class_3222;Lnet/minecraft/class_1937;Lnet/minecraft/class_1799;Lnet/minecraft/class_1268;Lnet/minecraft/class_3965;)Lnet/minecraft/class_1269;"
      )
   )
   private class_1269 redirectOnBlockInteract(class_3225 manager, class_3222 player, class_1937 world, class_1799 stack, class_1268 hand, class_3965 hitResult) {
      BBSMod.getActions().addAction(this.field_14140, () -> {
         InteractBlockActionClip clip = new InteractBlockActionClip();
         clip.hit.setHitResult(hitResult);
         clip.hand.set(Boolean.valueOf(hand == class_1268.field_5808));
         return clip;
      });
      return manager.method_14262(player, world, stack, hand, hitResult);
   }
}

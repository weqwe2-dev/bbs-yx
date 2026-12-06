package mchorse.bbs_mod.mixin;

import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.actions.types.blocks.PlaceBlockActionClip;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_1747.class})
public class BlockItemMixin {
   @Inject(
      method = {"method_7708"},
      at = {@At("HEAD")}
   )
   public void onPlace(class_1750 context, class_2680 state, CallbackInfoReturnable<Boolean> info) {
      if (context.method_8036() instanceof class_3222 player) {
         BBSMod.getActions().addAction(player, () -> {
            PlaceBlockActionClip clip = new PlaceBlockActionClip();
            class_2338 pos = context.method_8037();
            clip.x.set(Integer.valueOf(pos.method_10263()));
            clip.y.set(Integer.valueOf(pos.method_10264()));
            clip.z.set(Integer.valueOf(pos.method_10260()));
            clip.state.set(state);
            return clip;
         });
      }
   }
}

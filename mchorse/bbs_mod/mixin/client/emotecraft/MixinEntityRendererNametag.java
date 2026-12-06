package mchorse.bbs_mod.mixin.client.emotecraft;

import mchorse.bbs_mod.entity.ActorEntity;
import net.minecraft.class_1297;
import net.minecraft.class_897;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_897.class})
public abstract class MixinEntityRendererNametag {
   @Shadow
   @Final
   protected class_898 field_4676;

   @Inject(
      method = {"method_3921"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbs$renderActorNametag(class_1297 var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 instanceof ActorEntity var3 && var3.method_16914()) {
         double var4 = this.field_4676.method_23168(var3);
         float var6 = var3.method_5715() ? 32.0F : 64.0F;
         if (var4 < (double)(var6 * var6)) {
            var2.setReturnValue(true);
         }
      }
   }
}

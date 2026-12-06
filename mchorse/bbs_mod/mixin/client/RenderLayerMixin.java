package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1921;
import net.minecraft.class_9801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_1921.class})
public class RenderLayerMixin {
   @Inject(
      method = {"method_60895"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_1921;method_23516()V",
         ordinal = 0,
         shift = Shift.AFTER
      )}
   )
   public void onDraw(class_9801 buffer, CallbackInfo info) {
      CustomVertexConsumerProvider.drawLayer((class_1921)this);
   }
}

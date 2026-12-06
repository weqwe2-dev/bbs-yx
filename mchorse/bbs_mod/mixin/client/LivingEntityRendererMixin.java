package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.forms.renderers.mob.MobRenderContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1309;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_922;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_922.class})
public abstract class LivingEntityRendererMixin {
   @Inject(
      method = {"method_4054"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/class_583;method_2819(Lnet/minecraft/class_1297;FFFFF)V",
         ordinal = 0,
         shift = Shift.AFTER
      )}
   )
   public void onSetAngles(class_1309 livingEntity, float f, float g, class_4587 matrixStack, class_4597 vertexConsumerProvider, int i, CallbackInfo info) {
      MobRenderContext context = MobRenderContext.current();
      if (context != null) {
         context.applyPose();
      }
   }

   @Inject(
      method = {"method_4054"},
      at = {@At("TAIL")}
   )
   public void onRenderEnd(class_1309 livingEntity, float f, float g, class_4587 matrixStack, class_4597 vertexConsumerProvider, int i, CallbackInfo info) {
      MobRenderContext context = MobRenderContext.current();
      if (context != null) {
         context.restorePose();
      }
   }
}

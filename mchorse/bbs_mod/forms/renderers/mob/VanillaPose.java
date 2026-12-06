package mchorse.bbs_mod.forms.renderers.mob;

import mchorse.bbs_mod.mixin.client.LivingEntityRendererInvoker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_583;
import net.minecraft.class_922;

@Environment(EnvType.CLIENT)
public class VanillaPose {
   public static class_922 renderer(class_1297 entity) {
      if (MobRenderContext.current() == null && entity instanceof class_1309) {
         return class_310.method_1551().method_1561().method_3953(entity) instanceof class_922 renderer ? renderer : null;
      } else {
         return null;
      }
   }

   public static void animate(class_922 renderer, class_1309 living, float transition) {
      class_583 model = renderer.method_4038();
      LivingEntityRendererInvoker invoker = (LivingEntityRendererInvoker)renderer;
      model.field_3447 = invoker.bbs$getHandSwingProgress(living, transition);
      model.field_3449 = living.method_5765();
      model.field_3448 = living.method_6109();
      float bodyYaw = class_3532.method_17821(transition, living.field_6220, living.field_6283);
      float headYaw = class_3532.method_17821(transition, living.field_6259, living.field_6241);
      float pitch = class_3532.method_16439(transition, living.field_6004, living.method_36455());
      float animationProgress = invoker.bbs$getAnimationCounter(living, transition);
      float limbDistance = 0.0F;
      float limbAngle = 0.0F;
      if (!living.method_5765() && living.method_5805()) {
         limbDistance = Math.min(living.field_42108.method_48570(transition), 1.0F);
         limbAngle = living.field_42108.method_48572(transition) * (living.method_6109() ? 3.0F : 1.0F);
      }

      model.method_2816(living, limbAngle, limbDistance, transition);
      model.method_2819(living, limbAngle, limbDistance, animationProgress, headYaw - bodyYaw, pitch);
   }
}

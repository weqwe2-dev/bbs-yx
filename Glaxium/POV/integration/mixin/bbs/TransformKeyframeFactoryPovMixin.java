package Glaxium.POV.integration.mixin.bbs;

import mchorse.bbs_mod.data.DataStorageUtils;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.utils.keyframes.factories.TransformKeyframeFactory;
import mchorse.bbs_mod.utils.pose.Transform;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {TransformKeyframeFactory.class},
   remap = false
)
public abstract class TransformKeyframeFactoryPovMixin {
   @Inject(
      method = {"fromData(Lmchorse/bbs_mod/data/types/BaseType;)Lmchorse/bbs_mod/utils/pose/Transform;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$readLegacyLayout(BaseType var1, CallbackInfoReturnable<Transform> var2) {
      if (var1 != null && var1.isList()) {
         ListType var3 = var1.asList();
         if (var3.size() >= 4) {
            for (int var4 = 0; var4 < 4; var4++) {
               BaseType var5 = var3.get(var4);
               if (var5 == null || !var5.isNumeric()) {
                  return;
               }
            }

            Vector4f var9 = DataStorageUtils.vector4fFromData(var3);
            Transform var10 = new Transform();
            boolean var6 = var9.z == 0.0F && var9.w == 1.0F;
            float var7 = var6 ? 1.0F : var9.z;
            float var8 = var6 ? 0.0F : (float)Math.toRadians((double)var9.w);
            var10.translate.set(var9.x, var9.y, 0.0F);
            var10.scale.set(var7, var7, 1.0F);
            var10.rotate.set(0.0F, 0.0F, var8);
            var2.setReturnValue(var10);
         }
      }
   }
}

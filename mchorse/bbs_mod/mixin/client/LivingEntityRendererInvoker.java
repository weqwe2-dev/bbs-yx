package mchorse.bbs_mod.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1309;
import net.minecraft.class_4587;
import net.minecraft.class_922;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(EnvType.CLIENT)
@Mixin({class_922.class})
public interface LivingEntityRendererInvoker {
   @Invoker("method_23185")
   float bbs$getAnimationCounter(class_1309 var1, float var2);

   @Invoker("method_4044")
   float bbs$getHandSwingProgress(class_1309 var1, float var2);

   @Invoker("method_4058")
   void bbs$setupTransforms(class_1309 var1, class_4587 var2, float var3, float var4, float var5, float var6);

   @Invoker("method_4042")
   void bbs$scale(class_1309 var1, class_4587 var2, float var3);
}

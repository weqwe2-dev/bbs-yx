package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.screeneffect.render.PovBlindnessHelper;
import Glaxium.POV.actions.screeneffect.render.PovDarknessHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_6854;
import net.minecraft.class_758;
import net.minecraft.class_758.class_4596;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_758.class})
public abstract class BackgroundRendererPovMixin {
   @Shadow
   private static float field_4034;
   @Shadow
   private static float field_4033;
   @Shadow
   private static float field_4032;

   @Inject(
      method = {"method_3210"},
      at = {@At("TAIL")}
   )
   private static void bbsPov$darkenFogColor(class_4184 var0, float var1, class_638 var2, int var3, float var4, CallbackInfo var5) {
      float var6 = PovDarknessHelper.resolveDarknessFactor(var1);
      float var7 = PovBlindnessHelper.resolveBlindnessFactor(var1);
      float var8 = Math.max(Math.max(0.0F, var6), Math.max(0.0F, var7));
      if (var8 > 0.001F) {
         float var9 = 1.0F - var8;
         RenderSystem.clearColor(field_4034 *= var9, field_4033 *= var9, field_4032 *= var9, 0.0F);
      }
   }

   @Inject(
      method = {"method_3211"},
      at = {@At("TAIL")}
   )
   private static void bbsPov$applyDarknessOrBlindnessFog(class_4184 var0, class_4596 var1, float var2, boolean var3, float var4, CallbackInfo var5) {
      float var6 = PovBlindnessHelper.resolveBlindnessFactor(var4);
      if (var6 > 0.001F) {
         float var12 = PovBlindnessHelper.resolveBlindnessRadius(var4);
         float var13 = class_3532.method_16439(var6, var2 * 0.75F, var12);
         float var14 = var1 == class_4596.field_20945 ? 0.0F : var13 * 0.25F;
         RenderSystem.setShaderFogStart(var14);
         RenderSystem.setShaderFogEnd(var13);
         RenderSystem.setShaderFogShape(class_6854.field_36350);
      } else {
         float var7 = PovDarknessHelper.resolveDarknessFactor(var4);
         if (var7 > 0.001F) {
            float var8 = PovDarknessHelper.resolveDarknessRadius(var4);
            float var9 = class_3532.method_16439(var7, var2, var8);
            float var10 = var1 == class_4596.field_20945 ? 0.0F : var9 * 0.75F;
            RenderSystem.setShaderFogStart(var10);
            RenderSystem.setShaderFogEnd(var9);
            RenderSystem.setShaderFogShape(class_6854.field_36350);
         }
      }
   }
}

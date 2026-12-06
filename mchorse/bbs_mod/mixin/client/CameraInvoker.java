package mchorse.bbs_mod.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(EnvType.CLIENT)
@Mixin({class_4184.class})
public interface CameraInvoker {
   @Invoker("method_19327")
   void bbs$setPos(double var1, double var3, double var5);

   @Invoker("method_19325")
   void bbs$setRotation(float var1, float var2);
}

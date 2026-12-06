package mchorse.bbs_mod.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.BooleanSupplier;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.utils.VideoRecorder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1132;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin({class_1132.class})
public class IntegratedServerMixin {
   @WrapOperation(
      method = {"method_3748"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/MinecraftServer;method_3748(Ljava/util/function/BooleanSupplier;)V"
      )}
   )
   private void onTick(class_1132 server, BooleanSupplier supplier, Operation<Void> original) {
      VideoRecorder videoRecorder = BBSModClient.getVideoRecorder();
      if (videoRecorder.isRecording()) {
         while (videoRecorder.lastServerTicks < videoRecorder.serverTicks) {
            original.call(new Object[]{server, supplier});
            videoRecorder.lastServerTicks++;
         }
      } else {
         original.call(new Object[]{server, supplier});
      }
   }
}

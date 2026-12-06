package mchorse.bbs_mod.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.actions.ActionManager;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_2818.class})
public class WorldChunkMixin {
   private static final String SET_BLOCK_STATE = "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Z)Lnet/minecraft/block/BlockState;";

   @Inject(
      method = {"method_12010"},
      at = {@At("HEAD")}
   )
   private void captureReplacedBlockEntity(
      class_2338 pos, class_2680 state, boolean moved, CallbackInfoReturnable<class_2680> info, @Share("replaced") LocalRef<class_2487> replaced
   ) {
      class_2818 chunk = (class_2818)this;
      if (chunk.method_12200() instanceof class_3218 world) {
         if (!isTracking()) {
            return;
         }

         class_2586 blockEntity = chunk.method_8321(pos);
         if (blockEntity != null) {
            replaced.set(blockEntity.method_38243(world.method_30349()));
         }
      }
   }

   @Inject(
      method = {"method_12010"},
      at = {@At("RETURN")}
   )
   private void recordChangedBlock(
      class_2338 pos, class_2680 state, boolean moved, CallbackInfoReturnable<class_2680> info, @Share("replaced") LocalRef<class_2487> replaced
   ) {
      class_2680 previous = (class_2680)info.getReturnValue();
      class_2818 chunk = (class_2818)this;
      if (previous != null && isTracking() && chunk.method_12200() instanceof class_3218) {
         BBSMod.getActions().changedBlock(pos, previous, (class_2487)replaced.get());
      }
   }

   private static boolean isTracking() {
      ActionManager actions = BBSMod.getActions();
      return actions != null && actions.isTracking();
   }
}

package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.recording.ActiveRecordingRange;
import java.util.List;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {KeyframeChannel.class},
   remap = false
)
public abstract class KeyframeChannelPovMixin {
   @Inject(
      method = {"copyOver"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bbsPov$copyOverRange(KeyframeChannel var1, int var2, CallbackInfo var3) {
      if (ActiveRecordingRange.isActive()) {
         KeyframeChannel var4 = (KeyframeChannel)this;
         if (var4.getFactory() != var1.getFactory() || var1.isEmpty()) {
            var3.cancel();
            return;
         }

         var4.preNotify();
         int[] var5 = ActiveRecordingRange.get();
         double var6 = (double)(var5[0] + var2);
         double var8 = (double)(var5[1] + var2);
         List var10 = ((ValueListPovAccessor)var4).bbsPov$getList();
         var10.removeIf(var4x -> {
            Keyframe var5x = (Keyframe)var4x;
            return (double)var5x.getTick() >= var6 - 1.0E-4 && (double)var5x.getTick() <= var8 + 1.0E-4;
         });

         for (Object var12 : var1.getKeyframes()) {
            Keyframe var13 = (Keyframe)var12;
            Keyframe var14 = new Keyframe(var13.getId(), var13.getFactory());
            var14.fromData(var13.toData());
            var14.setTick((float)var2 + var14.getTick());
            var10.add(var14);
         }

         var10.sort((var0, var1x) -> Float.compare(((Keyframe)var0).getTick(), ((Keyframe)var1x).getTick()));
         var4.sync();
         var4.postNotify();
         var3.cancel();
      }
   }

   @Inject(
      method = {"remove"},
      at = {@At("HEAD")}
   )
   private void bbsPov$removeGroupedSlotKeyframes(int var1, CallbackInfo var2) {
      KeyframeChannel var5 = (KeyframeChannel)this;
      GuiPovActionClip var3;
      BaseValue var4;
      if (var1 >= 0
         && var1 < var5.getKeyframes().size()
         && (var4 = var5.getParent()) instanceof GuiPovActionClip
         && (var3 = (GuiPovActionClip)var4).isSlotAnchor(var5)) {
         float var6 = var5.get(var1).getTick();
         int var7 = 0;

         for (Object var9 : var5.getKeyframes()) {
            Keyframe var10 = (Keyframe)var9;
            if (Math.abs(var10.getTick() - var6) < 1.0E-4F) {
               var7++;
            }
         }

         if (var7 <= 1) {
            var3.removeSlotKeyframes(var5, var6);
         }
      }
   }

   @Inject(
      method = {"fromData"},
      at = {@At("HEAD")}
   )
   private void bbsPov$upgradeLayoutFactory(BaseType var1, CallbackInfo var2) {
      KeyframeChannel var3 = (KeyframeChannel)this;
      if (var3.getId() != null && var3.getId().contains("layout") && var1 != null && var1.isMap()) {
         var1.asMap().putString("type", "transform");
      }
   }
}

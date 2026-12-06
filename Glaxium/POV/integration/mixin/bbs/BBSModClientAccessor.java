package Glaxium.POV.integration.mixin.bbs;

import mchorse.bbs_mod.BBSModClient;
import net.minecraft.class_304;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   value = {BBSModClient.class},
   remap = false
)
public interface BBSModClientAccessor {
   @Accessor("keyPlayFilm")
   static class_304 bbsPov$getKeyPlayFilm() {
      throw new AssertionError();
   }

   @Accessor("keyRecordVideo")
   static class_304 bbsPov$getKeyRecordVideo() {
      throw new AssertionError();
   }
}

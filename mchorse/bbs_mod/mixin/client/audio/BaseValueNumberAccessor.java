package mchorse.bbs_mod.mixin.client.audio;

import mchorse.bbs_mod.settings.values.base.BaseValueNumber;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   value = {BaseValueNumber.class},
   remap = false
)
public interface BaseValueNumberAccessor {
   @Accessor("max")
   void bbs$setMax(Number var1);
}

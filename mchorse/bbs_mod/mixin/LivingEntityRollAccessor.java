package mchorse.bbs_mod.mixin;

import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1309.class})
public interface LivingEntityRollAccessor {
   @Accessor("field_6239")
   void bbs$setRoll(int var1);
}

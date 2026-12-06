package Glaxium.POV.integration.mixin.minecraft;

import net.minecraft.class_367;
import net.minecraft.class_8779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_367.class})
public interface AdvancementToastPovAccessor {
   @Accessor("field_2205")
   class_8779 bbsPov$getAdvancement();
}

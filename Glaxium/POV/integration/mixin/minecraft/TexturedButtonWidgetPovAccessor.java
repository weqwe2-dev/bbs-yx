package Glaxium.POV.integration.mixin.minecraft;

import net.minecraft.class_344;
import net.minecraft.class_8666;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_344.class})
public interface TexturedButtonWidgetPovAccessor {
   @Accessor("field_45356")
   class_8666 bbsPov$getTextures();
}

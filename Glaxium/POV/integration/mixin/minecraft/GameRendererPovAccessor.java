package Glaxium.POV.integration.mixin.minecraft;

import net.minecraft.class_2960;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_757.class})
public interface GameRendererPovAccessor {
   @Invoker("method_3168")
   void bbsPov$loadPostProcessor(class_2960 var1);
}

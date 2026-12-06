package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.HorseEntityPovAccess;
import net.minecraft.class_1498;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_1498.class})
public interface HorseEntityPovAccessor extends HorseEntityPovAccess {
   @Invoker("method_6783")
   @Override
   void bbsPov$setHorseVariant(int var1);
}

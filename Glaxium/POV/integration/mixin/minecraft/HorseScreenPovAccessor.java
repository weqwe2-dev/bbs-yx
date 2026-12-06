package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.HorseScreenPovAccess;
import net.minecraft.class_1496;
import net.minecraft.class_491;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_491.class})
public interface HorseScreenPovAccessor extends HorseScreenPovAccess {
   @Accessor("field_2941")
   @Override
   class_1496 bbsPov$getEntity();
}

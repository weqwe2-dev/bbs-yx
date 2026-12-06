package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.BeaconScreenPovAccess;
import net.minecraft.class_1291;
import net.minecraft.class_466;
import net.minecraft.class_6880;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_466.class})
public interface BeaconScreenPovAccessor extends BeaconScreenPovAccess {
   @Accessor("field_17412")
   @Override
   class_6880<class_1291> bbsPov$getPrimaryEffect();

   @Accessor("field_17413")
   @Override
   class_6880<class_1291> bbsPov$getSecondaryEffect();
}

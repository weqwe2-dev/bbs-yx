package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.AbstractHorseEntityPovAccess;
import net.minecraft.class_1277;
import net.minecraft.class_1496;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_1496.class})
public interface AbstractHorseEntityPovAccessor extends AbstractHorseEntityPovAccess {
   @Accessor("field_6962")
   @Override
   class_1277 bbsPov$getItems();

   @Invoker("method_6769")
   @Override
   void bbsPov$setHorseFlag(int var1, boolean var2);
}

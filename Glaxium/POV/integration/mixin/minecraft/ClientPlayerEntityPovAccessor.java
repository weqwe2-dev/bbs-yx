package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.ClientPlayerEntityPovAccess;
import net.minecraft.class_1268;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_746.class})
public interface ClientPlayerEntityPovAccessor extends ClientPlayerEntityPovAccess {
   @Accessor("field_3915")
   @Override
   boolean bbsPov$isUsingItem();

   @Accessor("field_3915")
   @Override
   void bbsPov$setUsingItem(boolean var1);

   @Accessor("field_3945")
   @Override
   class_1268 bbsPov$getClientActiveHand();

   @Accessor("field_3945")
   @Override
   void bbsPov$setClientActiveHand(class_1268 var1);
}

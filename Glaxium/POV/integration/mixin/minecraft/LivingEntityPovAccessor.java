package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.LivingEntityPovAccess;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_1309.class})
public interface LivingEntityPovAccessor extends LivingEntityPovAccess {
   @Accessor("field_6277")
   @Override
   class_1799 bbsPov$getActiveItemStack();

   @Accessor("field_6277")
   @Override
   void bbsPov$setActiveItemStack(class_1799 var1);

   @Accessor("field_6222")
   @Override
   int bbsPov$getItemUseTimeLeft();

   @Accessor("field_6222")
   @Override
   void bbsPov$setItemUseTimeLeft(int var1);

   @Invoker("method_6085")
   @Override
   void bbsPov$setLivingFlag(int var1, boolean var2);
}

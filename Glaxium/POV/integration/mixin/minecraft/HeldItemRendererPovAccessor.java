package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.HeldItemRendererPovAccess;
import net.minecraft.class_1306;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_759.class})
public interface HeldItemRendererPovAccessor extends HeldItemRendererPovAccess {
   @Accessor("field_4047")
   @Override
   class_1799 bbsPov$getMainHand();

   @Accessor("field_4047")
   @Override
   void bbsPov$setMainHand(class_1799 var1);

   @Accessor("field_4048")
   @Override
   class_1799 bbsPov$getOffHand();

   @Accessor("field_4048")
   @Override
   void bbsPov$setOffHand(class_1799 var1);

   @Accessor("field_4043")
   @Override
   float bbsPov$getEquipProgressMainHand();

   @Accessor("field_4043")
   @Override
   void bbsPov$setEquipProgressMainHand(float var1);

   @Accessor("field_4053")
   @Override
   float bbsPov$getPrevEquipProgressMainHand();

   @Accessor("field_4053")
   @Override
   void bbsPov$setPrevEquipProgressMainHand(float var1);

   @Accessor("field_4052")
   @Override
   float bbsPov$getEquipProgressOffHand();

   @Accessor("field_4052")
   @Override
   void bbsPov$setEquipProgressOffHand(float var1);

   @Accessor("field_4051")
   @Override
   float bbsPov$getPrevEquipProgressOffHand();

   @Accessor("field_4051")
   @Override
   void bbsPov$setPrevEquipProgressOffHand(float var1);

   @Invoker("method_3219")
   @Override
   void bbsPov$renderArmHoldingItem(class_4587 var1, class_4597 var2, int var3, float var4, float var5, class_1306 var6);
}

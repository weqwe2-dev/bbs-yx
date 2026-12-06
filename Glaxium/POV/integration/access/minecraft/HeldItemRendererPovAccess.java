package Glaxium.POV.integration.access.minecraft;

import net.minecraft.class_1306;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_4597;

public interface HeldItemRendererPovAccess {
   class_1799 bbsPov$getMainHand();

   void bbsPov$setMainHand(class_1799 var1);

   class_1799 bbsPov$getOffHand();

   void bbsPov$setOffHand(class_1799 var1);

   float bbsPov$getEquipProgressMainHand();

   void bbsPov$setEquipProgressMainHand(float var1);

   float bbsPov$getPrevEquipProgressMainHand();

   void bbsPov$setPrevEquipProgressMainHand(float var1);

   float bbsPov$getEquipProgressOffHand();

   void bbsPov$setEquipProgressOffHand(float var1);

   float bbsPov$getPrevEquipProgressOffHand();

   void bbsPov$setPrevEquipProgressOffHand(float var1);

   void bbsPov$renderArmHoldingItem(class_4587 var1, class_4597 var2, int var3, float var4, float var5, class_1306 var6);
}

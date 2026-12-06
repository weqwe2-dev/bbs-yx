package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.InGameHudHeldItemPovAccess;
import net.minecraft.class_1799;
import net.minecraft.class_329;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_329.class})
public interface InGameHudHeldItemPovAccessor extends InGameHudHeldItemPovAccess {
   @Accessor("field_2040")
   @Override
   int bbsPov$getHeldItemTooltipFade();

   @Accessor("field_2031")
   @Override
   class_1799 bbsPov$getHeldItemTooltipStack();
}

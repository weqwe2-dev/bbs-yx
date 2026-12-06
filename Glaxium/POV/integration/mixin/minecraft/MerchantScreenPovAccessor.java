package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.MerchantScreenPovAccess;
import net.minecraft.class_492;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_492.class})
public interface MerchantScreenPovAccessor extends MerchantScreenPovAccess {
   @Accessor("field_19161")
   @Override
   int bbsPov$getSelectedIndex();

   @Accessor("field_19163")
   @Override
   int bbsPov$getIndexStartOffset();
}

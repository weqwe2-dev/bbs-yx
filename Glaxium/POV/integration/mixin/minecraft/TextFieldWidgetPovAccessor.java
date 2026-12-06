package Glaxium.POV.integration.mixin.minecraft;

import net.minecraft.class_342;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_342.class})
public interface TextFieldWidgetPovAccessor {
   @Accessor("field_2102")
   int bbsPov$getSelectionStart();

   @Accessor("field_2101")
   int bbsPov$getSelectionEnd();
}

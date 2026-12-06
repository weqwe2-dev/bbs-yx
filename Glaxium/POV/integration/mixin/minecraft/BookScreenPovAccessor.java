package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.BookScreenPovAccess;
import net.minecraft.class_3872;
import net.minecraft.class_3872.class_3931;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_3872.class})
public interface BookScreenPovAccessor extends BookScreenPovAccess {
   @Accessor("field_17418")
   @Override
   class_3931 bbsPov$getContents();

   @Accessor("field_17119")
   @Override
   int bbsPov$getPageIndex();
}

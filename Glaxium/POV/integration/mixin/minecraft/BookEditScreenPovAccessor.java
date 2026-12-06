package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.BookEditScreenPovAccess;
import java.util.List;
import net.minecraft.class_3728;
import net.minecraft.class_473;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_473.class})
public interface BookEditScreenPovAccessor extends BookEditScreenPovAccess {
   @Accessor("field_17116")
   @Override
   List<String> bbsPov$getPages();

   @Accessor("field_2840")
   @Override
   int bbsPov$getCurrentPage();

   @Accessor("field_2828")
   @Override
   boolean bbsPov$isSigning();

   @Accessor("field_2847")
   @Override
   String bbsPov$getTitle();

   @Accessor("field_24269")
   @Override
   class_3728 bbsPov$getPageSelection();

   @Accessor("field_24270")
   @Override
   class_3728 bbsPov$getTitleSelection();
}

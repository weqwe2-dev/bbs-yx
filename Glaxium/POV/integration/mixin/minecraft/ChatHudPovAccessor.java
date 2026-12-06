package Glaxium.POV.integration.mixin.minecraft;

import java.util.List;
import net.minecraft.class_338;
import net.minecraft.class_303.class_7590;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_338.class})
public interface ChatHudPovAccessor {
   @Accessor("field_2066")
   int bbsPov$getScrolledLines();

   @Accessor("field_2064")
   List<class_7590> bbsPov$getVisibleMessages();
}

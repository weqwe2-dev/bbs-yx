package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.HandledScreenPovAccess;
import java.util.Set;
import net.minecraft.class_1735;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_465.class})
public interface HandledScreenPovAccessor extends HandledScreenPovAccess {
   @Accessor("field_2793")
   @Override
   Set<class_1735> bbsPov$getCursorDragSlots();

   @Accessor("field_2794")
   @Override
   boolean bbsPov$isCursorDragging();

   @Accessor("field_2803")
   @Override
   int bbsPov$getDraggedStackRemainder();

   @Accessor("field_2790")
   @Override
   int bbsPov$getHeldButtonType();
}

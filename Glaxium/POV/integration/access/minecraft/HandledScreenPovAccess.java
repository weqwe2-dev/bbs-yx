package Glaxium.POV.integration.access.minecraft;

import java.util.Set;
import net.minecraft.class_1735;

public interface HandledScreenPovAccess {
   Set<class_1735> bbsPov$getCursorDragSlots();

   boolean bbsPov$isCursorDragging();

   int bbsPov$getDraggedStackRemainder();

   int bbsPov$getHeldButtonType();
}

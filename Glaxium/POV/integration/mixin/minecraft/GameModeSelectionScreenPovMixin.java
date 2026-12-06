package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.GameModeSelectionScreenPovAccess;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraft.class_5289;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({class_5289.class})
public class GameModeSelectionScreenPovMixin implements GameModeSelectionScreenPovAccess {
   private static Field FIELD;

   @Override
   public Object bbsPov$getGameMode() {
      try {
         if (FIELD == null) {
            for (Field var4 : class_5289.class.getDeclaredFields()) {
               if (var4.getType().isEnum() && !Modifier.isFinal(var4.getModifiers())) {
                  var4.setAccessible(true);
                  FIELD = var4;
                  break;
               }
            }
         }

         if (FIELD != null) {
            return FIELD.get(this);
         }
      } catch (Exception var5) {
      }

      return null;
   }
}

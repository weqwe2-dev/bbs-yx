package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.DeathScreenPovAccess;
import net.minecraft.class_2561;
import net.minecraft.class_418;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_418.class})
public interface DeathScreenPovAccessor extends DeathScreenPovAccess {
   @Accessor("field_2450")
   @Override
   class_2561 bbsPov$getDeathMessage();

   @Accessor("field_26537")
   @Override
   class_2561 bbsPov$getScoreText();

   @Accessor("field_2451")
   @Override
   int bbsPov$getTicksSinceDeath();
}

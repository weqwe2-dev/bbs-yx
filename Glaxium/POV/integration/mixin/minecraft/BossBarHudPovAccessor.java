package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.BossBarHudPovAccess;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_337;
import net.minecraft.class_345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_337.class})
public interface BossBarHudPovAccessor extends BossBarHudPovAccess {
   @Accessor("field_2060")
   @Override
   Map<UUID, class_345> bbsPov$getBossBars();
}

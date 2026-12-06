package mchorse.bbs_mod.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_9779.class_9781;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({class_9781.class})
public interface RenderTickCounterAccessor {
   @Accessor("field_51959")
   float bbs$getTickDelta();
}

package mchorse.bbs_mod.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({class_746.class})
public interface ClientPlayerEntityAccessor {
   @Accessor("field_23093")
   void bbs$setIsSneakingPose(boolean var1);
}

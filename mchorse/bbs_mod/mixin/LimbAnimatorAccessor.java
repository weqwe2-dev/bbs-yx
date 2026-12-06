package mchorse.bbs_mod.mixin;

import net.minecraft.class_8080;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_8080.class})
public interface LimbAnimatorAccessor {
   @Accessor("field_42109")
   float getPrevSpeed();

   @Accessor("field_42109")
   void setPrevSpeed(float var1);

   @Accessor("field_42110")
   float getSpeed();

   @Accessor("field_42110")
   void setSpeed(float var1);

   @Accessor("field_42111")
   float getPos();

   @Accessor("field_42111")
   void setPos(float var1);
}

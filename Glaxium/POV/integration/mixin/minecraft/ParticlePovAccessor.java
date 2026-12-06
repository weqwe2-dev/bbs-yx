package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.integration.access.minecraft.ParticlePovAccess;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_703.class})
public interface ParticlePovAccessor extends ParticlePovAccess {
   @Accessor("field_3874")
   @Override
   double bbsPov$getX();

   @Accessor("field_3854")
   @Override
   double bbsPov$getY();

   @Accessor("field_3871")
   @Override
   double bbsPov$getZ();

   @Accessor("field_3874")
   @Override
   void bbsPov$setX(double var1);

   @Accessor("field_3854")
   @Override
   void bbsPov$setY(double var1);

   @Accessor("field_3871")
   @Override
   void bbsPov$setZ(double var1);

   @Accessor("field_3858")
   @Override
   void bbsPov$setPrevPosX(double var1);

   @Accessor("field_3838")
   @Override
   void bbsPov$setPrevPosY(double var1);

   @Accessor("field_3856")
   @Override
   void bbsPov$setPrevPosZ(double var1);

   @Accessor("field_3844")
   @Override
   float bbsPov$getGravityStrength();

   @Accessor("field_28786")
   @Override
   float bbsPov$getVelocityMultiplier();

   @Accessor("field_3847")
   @Override
   int bbsPov$getMaxAge();

   @Accessor("field_3866")
   @Override
   void bbsPov$setAge(int var1);
}

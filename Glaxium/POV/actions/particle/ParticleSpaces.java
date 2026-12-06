package Glaxium.POV.actions.particle;

import java.util.Random;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.entities.MCEntity;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_243;

public final class ParticleSpaces {
   private ParticleSpaces() {
   }

   public static class_243 lerpPos(IEntity var0, float var1) {
      return new class_243(
         Lerps.lerp(var0.getPrevX(), var0.getX(), (double)var1),
         Lerps.lerp(var0.getPrevY(), var0.getY(), (double)var1),
         Lerps.lerp(var0.getPrevZ(), var0.getZ(), (double)var1)
      );
   }

   public static float lerpYaw(IEntity var0, float var1) {
      return (float)Lerps.lerpYaw((double)var0.getPrevHeadYaw(), (double)var0.getHeadYaw(), (double)var1);
   }

   public static float width(IEntity var0) {
      MCEntity var1;
      class_1297 var2;
      if (var0 instanceof MCEntity && (var2 = (var1 = (MCEntity)var0).getMcEntity()) instanceof class_1309) {
         class_1309 var3 = (class_1309)var2;
         return var3.method_17681();
      } else {
         return 0.6F;
      }
   }

   public static float height(IEntity var0) {
      MCEntity var1;
      class_1297 var2;
      if (var0 instanceof MCEntity && (var2 = (var1 = (MCEntity)var0).getMcEntity()) instanceof class_1309) {
         class_1309 var3 = (class_1309)var2;
         return var3.method_17682();
      } else {
         return 1.8F;
      }
   }

   public static class_243 entityToWorld(IEntity var0, double var1, double var3, double var5, float var7) {
      float var8 = lerpYaw(var0, var7) * (float) (Math.PI / 180.0);
      return lerpPos(var0, var7).method_1019(new class_243(var1, var3, var5).method_1024(-var8));
   }

   public static class_243 worldToEntity(double var0, double var2, double var4, float var6, class_243 var7) {
      return var7.method_1023(var0, var2, var4).method_1024(var6 * (float) (Math.PI / 180.0));
   }

   public static class_243 pointInActorAabb(class_243 var0, float var1, float var2, Random var3) {
      return var0.method_1031((var3.nextDouble() - 0.5) * (double)var1, var3.nextDouble() * (double)var2, (var3.nextDouble() - 0.5) * (double)var1);
   }
}

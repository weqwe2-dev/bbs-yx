package Glaxium.POV.actions.particle;

import Glaxium.POV.actions.clip.ParticleEffectPovActionClip;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2392;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2398;
import net.minecraft.class_2400;
import net.minecraft.class_2960;
import net.minecraft.class_7923;
import net.minecraft.class_9381;
import org.joml.Vector3f;

final class ParticleEffects {
   private ParticleEffects() {
   }

   static class_2394 fromClip(ParticleEffectPovActionClip var0) {
      class_2960 var1 = class_2960.method_12829(var0.particle.get());
      class_2396 var2 = var1 == null ? null : (class_2396)class_7923.field_41180.method_10223(var1);
      if (var2 == null) {
         return class_2398.field_11203;
      } else if (var2 instanceof class_2400) {
         return (class_2400)var2;
      } else if (var2 == class_2398.field_11217 || var2 == class_2398.field_35434 || var2 == class_2398.field_11206) {
         return new class_2388(var2, resolveBlock(var0.blockId.get()).method_9564());
      } else if (var2 == class_2398.field_11218) {
         return new class_2392(class_2398.field_11218, var0.extraItem());
      } else if (var2 == class_2398.field_11226) {
         return class_9381.method_58255(class_2398.field_11226, var0.dustR.get(), var0.dustG.get(), var0.dustB.get());
      } else {
         return (class_2394)(var2 == class_2398.field_11212
            ? new class_2390(new Vector3f(var0.dustR.get(), var0.dustG.get(), var0.dustB.get()), var0.dustScale.get())
            : class_2398.field_11203);
      }
   }

   private static class_2248 resolveBlock(String var0) {
      class_2960 var1 = class_2960.method_12829(var0);
      class_2248 var2 = var1 == null ? class_2246.field_10340 : (class_2248)class_7923.field_41175.method_10223(var1);
      return var2 == null ? class_2246.field_10340 : var2;
   }
}

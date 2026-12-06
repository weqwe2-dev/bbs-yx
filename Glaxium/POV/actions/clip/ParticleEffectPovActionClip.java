package Glaxium.POV.actions.clip;

import Glaxium.POV.actions.PovActionType;
import mchorse.bbs_mod.settings.values.core.ValueString;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.utils.clips.Clip;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public final class ParticleEffectPovActionClip extends ViewParticlePovActionClip {
   public final ValueString particle = new ValueString("particle", "minecraft:poof");
   public final ValueString blockId = new ValueString("block", "minecraft:stone");
   public final ValueString itemId = new ValueString("item", "minecraft:apple");
   public final ValueFloat dustR = new ValueFloat("dust_r", 1.0F, 0.0F, 1.0F);
   public final ValueFloat dustG = new ValueFloat("dust_g", 0.0F, 0.0F, 1.0F);
   public final ValueFloat dustB = new ValueFloat("dust_b", 0.0F, 0.0F, 1.0F);
   public final ValueFloat dustScale = new ValueFloat("dust_scale", 1.0F, 0.01F, 4.0F);

   public ParticleEffectPovActionClip() {
      this.add(this.particle);
      this.add(this.blockId);
      this.add(this.itemId);
      this.add(this.dustR);
      this.add(this.dustG);
      this.add(this.dustB);
      this.add(this.dustScale);
   }

   public class_1799 extraItem() {
      return parseItem(this.itemId.get(), class_1802.field_8279);
   }

   static class_1799 parseItem(String var0, class_1792 var1) {
      class_2960 var3 = class_2960.method_12829(var0);
      class_1792 var2 = var3 == null ? var1 : (class_1792)class_7923.field_41178.method_10223(var3);
      if (var2 == null || var2 == class_1802.field_8162) {
         var2 = var1 != null && var1 != class_1802.field_8162 ? var1 : class_1802.field_8279;
      }

      return new class_1799(var2);
   }

   @Override
   public PovActionType getActionType() {
      return PovActionType.PARTICLE_EFFECT;
   }

   @Override
   protected Clip create() {
      return new ParticleEffectPovActionClip();
   }
}

package Glaxium.POV.actions.statuseffect;

import java.util.Optional;
import mchorse.bbs_mod.data.types.MapType;
import net.minecraft.class_1291;
import net.minecraft.class_1294;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_6880;
import net.minecraft.class_7923;

public final class StatusEffectEntry {
   private String effectId = "minecraft:speed";
   private boolean unlimited = false;
   private int durationSeconds = 100;
   private int amplifier = 0;

   public StatusEffectEntry() {
   }

   public StatusEffectEntry(String var1, boolean var2, int var3, int var4) {
      this.effectId = var1 != null ? var1 : "minecraft:speed";
      this.unlimited = var2;
      this.durationSeconds = Math.max(1, var3);
      this.amplifier = Math.max(0, var4);
   }

   public String getEffectId() {
      return this.effectId;
   }

   public void setEffectId(String var1) {
      this.effectId = var1 != null ? var1 : "minecraft:speed";
   }

   public boolean isUnlimited() {
      return this.unlimited;
   }

   public void setUnlimited(boolean var1) {
      this.unlimited = var1;
   }

   public int getDurationSeconds() {
      return this.durationSeconds;
   }

   public void setDurationSeconds(int var1) {
      this.durationSeconds = Math.max(1, var1);
   }

   public int getAmplifier() {
      return this.amplifier;
   }

   public void setAmplifier(int var1) {
      this.amplifier = Math.max(0, var1);
   }

   public class_6880<class_1291> getStatusEffectEntry() {
      class_2960 var2 = class_2960.method_12829(this.effectId);
      Optional var1;
      return var2 != null && (var1 = class_7923.field_41174.method_55841(var2)).isPresent() ? (class_6880)var1.get() : class_1294.field_5904;
   }

   public class_1291 getStatusEffect() {
      return (class_1291)this.getStatusEffectEntry().comp_349();
   }

   public String getDisplayName() {
      class_1291 var2 = this.getStatusEffect();
      class_2561 var1;
      return var2 != null && (var1 = var2.method_5560()) != null ? var1.getString() : this.effectId;
   }

   public int getRemainingSeconds(float var1) {
      if (this.unlimited) {
         return -1;
      } else {
         int var2 = (int)Math.floor((double)(var1 / 20.0F));
         return Math.max(0, this.durationSeconds - var2);
      }
   }

   public boolean isExpired(float var1) {
      return this.unlimited ? false : var1 >= (float)this.durationSeconds * 20.0F;
   }

   public String formatDuration(float var1) {
      if (this.unlimited) {
         return "∞";
      } else {
         int var2 = this.getRemainingSeconds(var1);
         int var3 = var2 / 60;
         int var4 = var2 % 60;
         return String.format("%d:%02d", var3, var4);
      }
   }

   public String formatDurationSecondsOnly(int var1) {
      if (this.unlimited) {
         return "∞";
      } else {
         int var2 = var1 / 60;
         int var3 = var1 % 60;
         return var2 > 0 ? String.format("%dmin %02ds (%d:%02d)", var2, var3, var2, var3) : String.format("%ds (0:%02d)", var3, var3);
      }
   }

   public StatusEffectEntry copy() {
      return new StatusEffectEntry(this.effectId, this.unlimited, this.durationSeconds, this.amplifier);
   }

   public void toData(MapType var1) {
      var1.putString("id", this.effectId);
      var1.putBool("unlimited", this.unlimited);
      var1.putInt("duration", this.durationSeconds);
      var1.putInt("amplifier", this.amplifier);
   }

   public void fromData(MapType var1) {
      if (var1.has("id")) {
         this.effectId = var1.getString("id");
      }

      if (var1.has("unlimited")) {
         this.unlimited = var1.getBool("unlimited");
      }

      if (var1.has("duration")) {
         this.durationSeconds = var1.getInt("duration");
      }

      if (var1.has("amplifier")) {
         this.amplifier = var1.getInt("amplifier");
      }
   }
}

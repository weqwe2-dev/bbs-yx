package Glaxium.POV.actions.screeneffect;

import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.resources.Link;
import net.minecraft.class_1799;
import net.minecraft.class_3532;

public class ScreenEffectEntry {
   private String effectId = "fire";
   private float intensity = 1.0F;
   private int fadeIn = 0;
   private int fadeOut = 0;
   private Link customTexture = null;
   private int customColor = -16777216;
   private String blockOrItem = "";

   public ScreenEffectEntry() {
   }

   public ScreenEffectEntry(String var1) {
      this.effectId = var1;
      ScreenEffectPresetEntry var2 = ScreenEffectPresets.getById(var1);
      if (var2 != null) {
         this.intensity = var2.defaultIntensity;
      }
   }

   public String getEffectId() {
      return this.effectId;
   }

   public void setEffectId(String var1) {
      this.effectId = var1 == null ? "fire" : var1;
   }

   public float getIntensity() {
      return this.intensity;
   }

   public void setIntensity(float var1) {
      this.intensity = class_3532.method_15363(var1, 0.0F, 1.0F);
   }

   public int getFadeIn() {
      return this.fadeIn;
   }

   public void setFadeIn(int var1) {
      this.fadeIn = Math.max(0, var1);
   }

   public int getFadeOut() {
      return this.fadeOut;
   }

   public void setFadeOut(int var1) {
      this.fadeOut = Math.max(0, var1);
   }

   public Link getCustomTexture() {
      return this.customTexture;
   }

   public void setCustomTexture(Link var1) {
      this.customTexture = var1;
   }

   public int getCustomColor() {
      return this.customColor;
   }

   public void setCustomColor(int var1) {
      this.customColor = var1;
   }

   public String getBlockOrItem() {
      return this.blockOrItem;
   }

   public void setBlockOrItem(String var1) {
      this.blockOrItem = var1 == null ? "" : var1;
   }

   public String getDisplayName() {
      ScreenEffectPresetEntry var1 = ScreenEffectPresets.getById(this.effectId);
      return var1 != null ? var1.name : this.effectId;
   }

   public String getDescription() {
      ScreenEffectPresetEntry var1 = ScreenEffectPresets.getById(this.effectId);
      return var1 != null ? var1.description : "";
   }

   public int getVanillaRenderOrder() {
      ScreenEffectPresetEntry var1 = ScreenEffectPresets.getById(this.effectId);
      return var1 != null ? var1.vanillaRenderOrder : 10;
   }

   public class_1799 createIconStack() {
      ScreenEffectPresetEntry var1 = ScreenEffectPresets.getById(this.effectId);
      return var1 != null ? var1.createIconStack() : class_1799.field_8037;
   }

   public float getEffectiveIntensity(float var1, int var2) {
      if (var2 > 0 && !(this.intensity <= 0.001F)) {
         int var3 = Math.min(this.fadeIn, var2 / 2);
         int var4 = Math.min(this.fadeOut, var2 / 2);
         float var5 = 1.0F;
         if (var3 > 0 && var1 < (float)var3) {
            var5 = var1 / (float)var3;
         } else if (var4 > 0 && var1 > (float)(var2 - var4)) {
            var5 = ((float)var2 - var1) / (float)var4;
         }

         return class_3532.method_15363(this.intensity * var5, 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   public ScreenEffectEntry copy() {
      ScreenEffectEntry var1 = new ScreenEffectEntry(this.effectId);
      var1.intensity = this.intensity;
      var1.fadeIn = this.fadeIn;
      var1.fadeOut = this.fadeOut;
      var1.customTexture = this.customTexture;
      var1.customColor = this.customColor;
      var1.blockOrItem = this.blockOrItem;
      return var1;
   }

   public void toData(MapType var1) {
      var1.putString("id", this.effectId);
      var1.putFloat("intensity", this.intensity);
      var1.putInt("fade_in", this.fadeIn);
      var1.putInt("fade_out", this.fadeOut);
      if (this.customTexture != null) {
         var1.putString("texture", this.customTexture.toString());
      }

      var1.putInt("color", this.customColor);
      if (this.blockOrItem != null && !this.blockOrItem.isEmpty()) {
         var1.putString("item_block", this.blockOrItem);
      }
   }

   public void fromData(MapType var1) {
      if (var1.has("id")) {
         this.effectId = var1.getString("id");
      }

      if (var1.has("intensity")) {
         this.intensity = var1.getFloat("intensity");
      }

      if (var1.has("fade_in")) {
         this.fadeIn = var1.getInt("fade_in");
      }

      if (var1.has("fade_out")) {
         this.fadeOut = var1.getInt("fade_out");
      }

      this.customTexture = var1.has("texture") ? Link.create(var1.getString("texture")) : null;
      if (var1.has("color")) {
         this.customColor = var1.getInt("color");
      }

      this.blockOrItem = var1.has("item_block") ? var1.getString("item_block") : "";
   }

   @Override
   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         ScreenEffectEntry var2 = (ScreenEffectEntry)var1;
         return this.effectId != null && this.effectId.equalsIgnoreCase(var2.effectId);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.effectId != null ? this.effectId.toLowerCase().hashCode() : 0;
   }
}

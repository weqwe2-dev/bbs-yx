package Glaxium.POV.actions.clip;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.toast.ToastPresets;
import Glaxium.POV.actions.toast.ToastTypeEntry;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.core.ValueLink;
import mchorse.bbs_mod.settings.values.core.ValueString;
import mchorse.bbs_mod.utils.clips.Clip;

public final class ToastPovActionClip extends PovActionClip {
   public final ValueString presetId = new ValueString("preset_id", "adv_stone_age");
   public final ValueString customTitle = new ValueString("custom_title", "");
   public final ValueString customDescription = new ValueString("custom_description", "");
   public final ValueString customIcon = new ValueString("custom_icon", "");
   public final ValueLink customTexture = new ValueLink("custom_texture", null);
   public final ValueString frameType = new ValueString("frame_type", "task");

   public ToastPovActionClip() {
      this.add(this.presetId);
      this.add(this.customTitle);
      this.add(this.customDescription);
      this.add(this.customIcon);
      this.add(this.customTexture);
      this.add(this.frameType);
   }

   @Override
   public Clip create() {
      ToastPovActionClip var1 = new ToastPovActionClip();
      var1.copy(this);
      return var1;
   }

   @Override
   public PovActionType getActionType() {
      return PovActionType.TOASTS;
   }

   public void trimToRecording(int var1) {
      int var2 = this.tick.get();
      if (var1 > var2 && var2 + this.duration.get() > var1) {
         this.duration.set(Integer.valueOf(Math.max(1, var1 - var2)));
      }
   }

   public void ensureBakingBounds() {
      if (this.duration.get() < 1) {
         this.duration.set(Integer.valueOf(1));
      }
   }

   public String getPresetId() {
      return this.presetId.get();
   }

   public void setPresetId(String var1) {
      this.presetId.set(var1 == null ? "adv_stone_age" : var1);
      ToastTypeEntry var2 = ToastPresets.getById(this.presetId.get());
      if (var2 != null) {
         this.frameType.set(var2.frameType);
      }
   }

   public void applyPreset(ToastTypeEntry var1) {
      if (var1 != null) {
         this.presetId.set(var1.id);
         this.customTitle.set("");
         this.customDescription.set("");
         this.customIcon.set("");
         this.customTexture.set(null);
         this.frameType.set(var1.frameType);
      }
   }

   public String getEffectiveTitle() {
      String var1 = this.customTitle.get();
      if (var1 != null && !var1.trim().isEmpty()) {
         return var1;
      } else {
         ToastTypeEntry var2 = ToastPresets.getById(this.presetId.get());
         return var2 != null ? var2.title : "Advancement Made!";
      }
   }

   public String getEffectiveDescription() {
      String var1 = this.customDescription.get();
      if (var1 != null && !var1.trim().isEmpty()) {
         return var1;
      } else {
         ToastTypeEntry var2 = ToastPresets.getById(this.presetId.get());
         return var2 != null ? var2.description : "Stone Age";
      }
   }

   public String getEffectiveIcon() {
      String var1 = this.customIcon.get();
      if (var1 != null && !var1.trim().isEmpty()) {
         return var1;
      } else {
         ToastTypeEntry var2 = ToastPresets.getById(this.presetId.get());
         return var2 != null ? var2.iconItemId : "minecraft:wooden_pickaxe";
      }
   }

   public Link getCustomTexture() {
      return this.customTexture.get();
   }

   public void setCustomTexture(Link var1) {
      this.customTexture.set(var1);
   }

   public String getEffectiveFrameType() {
      String var1 = this.frameType.get();
      if (var1 != null && !var1.trim().isEmpty()) {
         return var1;
      } else {
         ToastTypeEntry var2 = ToastPresets.getById(this.presetId.get());
         return var2 != null ? var2.frameType : "task";
      }
   }

   public String getCustomTitle() {
      return this.customTitle.get();
   }

   public void setCustomTitle(String var1) {
      this.customTitle.set(var1 == null ? "" : var1);
   }

   public String getCustomDescription() {
      return this.customDescription.get();
   }

   public void setCustomDescription(String var1) {
      this.customDescription.set(var1 == null ? "" : var1);
   }

   public String getCustomIcon() {
      return this.customIcon.get();
   }

   public void setCustomIcon(String var1) {
      this.customIcon.set(var1 == null ? "" : var1);
   }

   public String getFrameType() {
      return this.frameType.get();
   }

   public void setFrameType(String var1) {
      this.frameType.set(var1 == null ? "task" : var1);
   }
}

package Glaxium.POV.actions.clip;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.screeneffect.ScreenEffectEntry;
import Glaxium.POV.actions.screeneffect.ScreenEffectPresets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import mchorse.bbs_mod.settings.values.core.ValueColor;
import mchorse.bbs_mod.settings.values.core.ValueString;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

public class ScreenEffectPovActionClip extends PovActionClip {
   public final ValueString activeEffects = new ValueString("active_effects", "");
   public final KeyframeChannel<Boolean> vignetteVisible = this.channel("vignette_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> vignetteOpacity = this.channel("vignette_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Color> vignetteColor = this.channel("vignette_color", KeyframeFactories.COLOR);
   public final KeyframeChannel<Boolean> fireVisible = this.channel("fire_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> frostVisible = this.channel("frost_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> frostProgress = this.channel("frost_progress", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> frostZoom = this.channel("frost_zoom", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> portalVisible = this.channel("portal_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> portalOpacity = this.channel("portal_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> pumpkinVisible = this.channel("pumpkin_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> pumpkinOpacity = this.channel("pumpkin_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> spyglassVisible = this.channel("spyglass_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> spyglassScale = this.channel("spyglass_scale", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> spyglassZoom = this.channel("spyglass_zoom", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> suffocationVisible = this.channel("suffocation_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<String> suffocationBlock = this.channel("suffocation_block", KeyframeFactories.STRING);
   public final KeyframeChannel<Float> suffocationOpacity = this.channel("suffocation_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> nightVisionVisible = this.channel("night_vision_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> nightVisionOpacity = this.channel("night_vision_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> nightVisionFlash = this.channel("night_vision_flash", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> blindnessVisible = this.channel("blindness_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> blindnessOpacity = this.channel("blindness_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> blindnessRadius = this.channel("blindness_radius", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> underwaterVisible = this.channel("underwater_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> underwaterOpacity = this.channel("underwater_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> totemVisible = this.channel("totem_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> totemProgress = this.channel("totem_progress", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> totemFlipped = this.channel("totem_flipped", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> totemParticles = this.channel("totem_particles", KeyframeFactories.BOOLEAN);
   public final ValueString totemItem = new ValueString("totem_item", "minecraft:totem_of_undying");
   public transient int lastTotemParticleTick = Integer.MIN_VALUE;
   public final KeyframeChannel<Boolean> nauseaVisible = this.channel("nausea_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> nauseaDistortion = this.channel("nausea_distortion", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> nauseaOpacity = this.channel("nausea_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> darknessVisible = this.channel("darkness_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> darknessOpacity = this.channel("darkness_opacity", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Float> darknessRadius = this.channel("darkness_radius", KeyframeFactories.FLOAT);
   public final ValueColor fireColor = new ValueColor("fire_color", new Color(1.0F, 1.0F, 1.0F, 1.0F));
   public final ValueColor portalColor = new ValueColor("portal_color", new Color(1.0F, 1.0F, 1.0F, 1.0F));
   public final ValueColor frostColor = new ValueColor("frost_color", new Color(1.0F, 1.0F, 1.0F, 1.0F));
   public final ValueColor underwaterColor = new ValueColor("underwater_color", new Color(1.0F, 1.0F, 1.0F, 1.0F));

   public ScreenEffectPovActionClip() {
      this.add(this.activeEffects);
      this.add(this.totemItem);
      this.add(this.fireColor);
      this.add(this.portalColor);
      this.add(this.frostColor);
      this.add(this.underwaterColor);
   }

   @Override
   public Clip create() {
      ScreenEffectPovActionClip var1 = new ScreenEffectPovActionClip();
      var1.copy(this);
      return var1;
   }

   @Override
   public PovActionType getActionType() {
      return PovActionType.SCREEN_EFFECT;
   }

   @Override
   public void normalize() {
      super.normalize();
      constant(this.vignetteVisible);
      clamp(this.vignetteOpacity, 0.0F, 1.0F);
      constant(this.fireVisible);
      constant(this.frostVisible);
      clamp(this.frostProgress, 0.0F, 1.0F);
      clamp(this.frostZoom, 0.1F, 2.0F);
      constant(this.portalVisible);
      clamp(this.portalOpacity, 0.0F, 1.0F);
      constant(this.pumpkinVisible);
      clamp(this.pumpkinOpacity, 0.0F, 1.0F);
      constant(this.spyglassVisible);
      clamp(this.spyglassScale, 0.1F, 10.0F);
      clamp(this.spyglassZoom, 0.001F, 1000.0F);
      constant(this.suffocationVisible);
      constant(this.suffocationBlock);
      clamp(this.suffocationOpacity, 0.0F, 1.0F);
      constant(this.nightVisionVisible);
      clamp(this.nightVisionOpacity, 0.0F, 1.0F);
      clamp(this.nightVisionFlash, 0.0F, 1.0F);
      constant(this.blindnessVisible);
      clamp(this.blindnessOpacity, 0.0F, 1.0F);
      clamp(this.blindnessRadius, 0.5F, 128.0F);
      constant(this.underwaterVisible);
      clamp(this.underwaterOpacity, 0.0F, 1.0F);
      constant(this.totemVisible);
      constant(this.totemFlipped);
      constant(this.totemParticles);
      clamp(this.totemProgress, 0.0F, 1.0F);
      constant(this.nauseaVisible);
      clamp(this.nauseaDistortion, 0.0F, 1.0F);
      clamp(this.nauseaOpacity, 0.0F, 1.0F);
      constant(this.darknessVisible);
      clamp(this.darknessOpacity, 0.0F, 1.0F);
      clamp(this.darknessRadius, 1.0F, 128.0F);
   }

   public List<String> getActiveEffectList() {
      String var1 = this.activeEffects.get();
      if (var1 != null && !var1.trim().isEmpty()) {
         ArrayList var2 = new ArrayList();

         for (String var6 : var1.split(",")) {
            String var7 = var6.trim().toLowerCase();
            if (!var7.isEmpty() && !var2.contains(var7)) {
               var2.add(var7);
            }
         }

         var2.sort(Comparator.comparingInt(var0 -> ScreenEffectPresets.getById(var0).vanillaRenderOrder));
         return var2;
      } else {
         return new ArrayList<>();
      }
   }

   public boolean hasEffect(String var1) {
      return this.getActiveEffectList().contains(var1.toLowerCase());
   }

   public void addEffect(String var1) {
      this.addEffect(var1, true);
   }

   public void addEffect(String var1, boolean var2) {
      if (var1 != null) {
         String var3 = var1.toLowerCase();
         List var4 = this.getActiveEffectList();
         if (!var4.contains(var3)) {
            var4.add(var3);
            var4.sort(Comparator.comparingInt(var0 -> ScreenEffectPresets.getById(var0).vanillaRenderOrder));
            this.activeEffects.set(String.join(",", var4));
            if (var2) {
               this.seedDefaultKeyframes(var3);
            }
         }
      }
   }

   public List<ScreenEffectEntry> getEffects() {
      ArrayList var1 = new ArrayList();

      for (String var3 : this.getActiveEffectList()) {
         var1.add(new ScreenEffectEntry(var3));
      }

      return var1;
   }

   public void addEffect(ScreenEffectEntry var1) {
      if (var1 != null) {
         this.addEffect(var1.getEffectId());
      }
   }

   public void removeEffect(ScreenEffectEntry var1) {
      if (var1 != null) {
         this.removeEffect(var1.getEffectId());
      }
   }

   public void removeEffect(String var1) {
      if (var1 != null) {
         String var2 = var1.toLowerCase();
         List var3 = this.getActiveEffectList();
         if (var3.remove(var2)) {
            this.activeEffects.set(String.join(",", var3));
            this.clearEffectKeyframes(var2);
         }
      }
   }

   private static <T> void clearChannel(KeyframeChannel<T> var0) {
      while (!var0.isEmpty()) {
         var0.remove(0);
      }
   }

   public void clearEffectKeyframes(String var1) {
      switch (var1) {
         case "vignette":
            clearChannel(this.vignetteVisible);
            clearChannel(this.vignetteOpacity);
            clearChannel(this.vignetteColor);
            break;
         case "fire":
            clearChannel(this.fireVisible);
            break;
         case "frost":
            clearChannel(this.frostVisible);
            clearChannel(this.frostProgress);
            clearChannel(this.frostZoom);
            break;
         case "portal":
            clearChannel(this.portalVisible);
            clearChannel(this.portalOpacity);
            break;
         case "pumpkin":
            clearChannel(this.pumpkinVisible);
            clearChannel(this.pumpkinOpacity);
            break;
         case "spyglass":
            clearChannel(this.spyglassVisible);
            clearChannel(this.spyglassScale);
            clearChannel(this.spyglassZoom);
            break;
         case "suffocation":
            clearChannel(this.suffocationVisible);
            clearChannel(this.suffocationBlock);
            clearChannel(this.suffocationOpacity);
            break;
         case "night_vision":
            clearChannel(this.nightVisionVisible);
            clearChannel(this.nightVisionOpacity);
            clearChannel(this.nightVisionFlash);
            break;
         case "blindness":
            clearChannel(this.blindnessVisible);
            clearChannel(this.blindnessOpacity);
            clearChannel(this.blindnessRadius);
            break;
         case "totem":
            clearChannel(this.totemVisible);
            clearChannel(this.totemProgress);
            clearChannel(this.totemFlipped);
            clearChannel(this.totemParticles);
            break;
         case "nausea":
            clearChannel(this.nauseaVisible);
            clearChannel(this.nauseaDistortion);
            clearChannel(this.nauseaOpacity);
            break;
         case "darkness":
            clearChannel(this.darknessVisible);
            clearChannel(this.darknessOpacity);
            clearChannel(this.darknessRadius);
            break;
         case "underwater":
            clearChannel(this.underwaterVisible);
            clearChannel(this.underwaterOpacity);
      }
   }

   public void seedDefaultKeyframes(String var1) {
      switch (var1) {
         case "vignette":
            if (this.vignetteVisible.isEmpty()) {
               this.vignetteVisible.insert(0.0F, true);
            }

            if (this.vignetteOpacity.isEmpty()) {
               this.vignetteOpacity.insert(0.0F, 0.5F);
            }

            if (this.vignetteColor.isEmpty()) {
               this.vignetteColor.insert(0.0F, new Color(0.0F, 0.0F, 0.0F, 1.0F));
            }
            break;
         case "fire":
            if (this.fireVisible.isEmpty()) {
               this.fireVisible.insert(0.0F, true);
            }
            break;
         case "frost":
            if (this.frostVisible.isEmpty()) {
               this.frostVisible.insert(0.0F, true);
            }

            if (this.frostProgress.isEmpty()) {
               this.frostProgress.insert(0.0F, 1.0F);
            }

            if (this.frostZoom.isEmpty()) {
               this.frostZoom.insert(0.0F, 1.0F);
            }
            break;
         case "portal":
            if (this.portalVisible.isEmpty()) {
               this.portalVisible.insert(0.0F, true);
            }

            if (this.portalOpacity.isEmpty()) {
               this.portalOpacity.insert(0.0F, 1.0F);
            }
            break;
         case "pumpkin":
            if (this.pumpkinVisible.isEmpty()) {
               this.pumpkinVisible.insert(0.0F, true);
            }

            if (this.pumpkinOpacity.isEmpty()) {
               this.pumpkinOpacity.insert(0.0F, 1.0F);
            }
            break;
         case "spyglass":
            if (this.spyglassVisible.isEmpty()) {
               this.spyglassVisible.insert(0.0F, true);
            }

            if (this.spyglassScale.isEmpty()) {
               this.spyglassScale.insert(0.0F, 1.12F);
            }

            if (this.spyglassZoom.isEmpty()) {
               this.spyglassZoom.insert(0.0F, 0.102F);
            }
            break;
         case "suffocation":
            if (this.suffocationVisible.isEmpty()) {
               this.suffocationVisible.insert(0.0F, true);
            }

            if (this.suffocationBlock.isEmpty()) {
               this.suffocationBlock.insert(0.0F, "minecraft:stone");
            }
            break;
         case "night_vision":
            if (this.nightVisionVisible.isEmpty()) {
               this.nightVisionVisible.insert(0.0F, true);
            }

            if (this.nightVisionOpacity.isEmpty()) {
               this.nightVisionOpacity.insert(0.0F, 1.0F);
            }

            if (this.nightVisionFlash.isEmpty()) {
               this.nightVisionFlash.insert(0.0F, 0.0F);
            }
            break;
         case "blindness":
            if (this.blindnessVisible.isEmpty()) {
               this.blindnessVisible.insert(0.0F, true);
            }

            if (this.blindnessOpacity.isEmpty()) {
               this.blindnessOpacity.insert(0.0F, 1.0F);
            }

            if (this.blindnessRadius.isEmpty()) {
               this.blindnessRadius.insert(0.0F, 5.0F);
            }
            break;
         case "totem":
            if (this.totemVisible.isEmpty()) {
               this.totemVisible.insert(0.0F, true);
            }

            if (this.totemFlipped.isEmpty()) {
               this.totemFlipped.insert(0.0F, false);
            }

            if (this.totemParticles.isEmpty()) {
               this.totemParticles.insert(0.0F, true);
            }

            if (this.totemProgress.isEmpty()) {
               this.totemProgress.insert(0.0F, 0.0F);
               this.totemProgress.insert((float)Math.min(40, this.duration.get()), 1.0F);
            }
            break;
         case "nausea":
            if (this.nauseaVisible.isEmpty()) {
               this.nauseaVisible.insert(0.0F, true);
            }

            if (this.nauseaDistortion.isEmpty()) {
               this.nauseaDistortion.insert(0.0F, 1.0F);
            }

            if (this.nauseaOpacity.isEmpty()) {
               this.nauseaOpacity.insert(0.0F, 1.0F);
            }
            break;
         case "darkness":
            if (this.darknessVisible.isEmpty()) {
               this.darknessVisible.insert(0.0F, true);
            }

            if (this.darknessOpacity.isEmpty()) {
               this.darknessOpacity.insert(0.0F, 1.0F);
            }

            if (this.darknessRadius.isEmpty()) {
               this.darknessRadius.insert(0.0F, 15.0F);
            }
            break;
         case "underwater":
            if (this.underwaterVisible.isEmpty()) {
               this.underwaterVisible.insert(0.0F, true);
            }

            if (this.underwaterOpacity.isEmpty()) {
               this.underwaterOpacity.insert(0.0F, 0.1F);
            }
      }
   }

   public void trimToRecording(int var1) {
      int var2 = this.tick.get();
      if (var1 > var2 && var2 + this.duration.get() > var1) {
         this.duration.set(Integer.valueOf(Math.max(1, var1 - var2)));
      }
   }

   public void ensureBakingBounds() {
      this.padChannels((float)this.duration.get().intValue());
   }

   public void padChannelsToEnd(float var1) {
      this.padChannels(var1);
   }

   public void padChannels(float var1) {
      padChannel(this.vignetteVisible, var1, false);
      padChannel(this.vignetteOpacity, var1, 0.0F);
      padChannel(this.vignetteColor, var1, new Color(0.0F, 0.0F, 0.0F, 0.0F));
      padChannel(this.fireVisible, var1, false);
      padChannel(this.frostVisible, var1, false);
      padChannel(this.frostProgress, var1, 0.0F);
      padChannel(this.frostZoom, var1, 1.0F);
      padChannel(this.portalVisible, var1, false);
      padChannel(this.portalOpacity, var1, 0.0F);
      padChannel(this.nauseaVisible, var1, false);
      padChannel(this.nauseaDistortion, var1, 0.0F);
      padChannel(this.nauseaOpacity, var1, 0.0F);
      padChannel(this.pumpkinVisible, var1, false);
      padChannel(this.pumpkinOpacity, var1, 0.0F);
      padChannel(this.spyglassVisible, var1, false);
      padChannel(this.spyglassScale, var1, 1.12F);
      padChannel(this.spyglassZoom, var1, 1.0F);
      padChannel(this.suffocationVisible, var1, false);
      padChannel(this.suffocationBlock, var1, "minecraft:stone");
      padChannel(this.suffocationOpacity, var1, 0.0F);
      padChannel(this.nightVisionVisible, var1, false);
      padChannel(this.nightVisionOpacity, var1, 0.0F);
      padChannel(this.nightVisionFlash, var1, 0.0F);
      padChannel(this.blindnessVisible, var1, false);
      padChannel(this.blindnessOpacity, var1, 0.0F);
      padChannel(this.blindnessRadius, var1, 5.0F);
      padChannel(this.totemVisible, var1, false);
      padChannel(this.totemFlipped, var1, false);
      padChannel(this.totemParticles, var1, false);
      padChannel(this.totemProgress, var1, 0.0F);
      padChannel(this.nauseaVisible, var1, false);
      padChannel(this.nauseaDistortion, var1, 0.0F);
      padChannel(this.nauseaOpacity, var1, 0.0F);
      padChannel(this.darknessVisible, var1, false);
      padChannel(this.darknessOpacity, var1, 0.0F);
      padChannel(this.darknessRadius, var1, 15.0F);
      padChannel(this.underwaterVisible, var1, false);
      padChannel(this.underwaterOpacity, var1, 0.0F);
   }

   private static <T> void padChannel(KeyframeChannel<T> var0, float var1, T var2) {
      if (var0 != null && !var0.isEmpty() && !(var1 <= 0.0F)) {
         List var3 = var0.getKeyframes();
         Keyframe var4 = (Keyframe)var3.get(0);
         Keyframe var5 = (Keyframe)var3.get(var3.size() - 1);
         if (var4.getTick() > 0.0F) {
            var0.insert(0.0F, var2);
            if (var4.getTick() > 1.0F) {
               var0.insert(var4.getTick() - 1.0F, var2);
            }
         }

         if (var5.getTick() < var1) {
            var0.insert(var1, var5.getValue());
         }
      }
   }
}

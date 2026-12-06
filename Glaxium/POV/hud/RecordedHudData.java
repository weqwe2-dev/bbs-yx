package Glaxium.POV.hud;

import Glaxium.POV.actions.clip.PovActionClip;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.hud.recording.HudRecorder;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.settings.values.ui.ValueStringKeys;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1799;

public final class RecordedHudData {
   public final KeyframeChannel<Integer> health = channel("health", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> previousHealth = channel("previous_health", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> healthContainer = channel("health_container", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> absorption = channel("absorption", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> absorptionContainer = channel("absorption_container", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> heartType = channel("heart_type", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Boolean> hardcore = channel("hardcore", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> regeneration = channel("regeneration", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Integer> armor = channel("armor", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> hunger = channel("hunger", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Boolean> hungerEffect = channel("hunger_effect", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Integer> mountHealth = channel("mount_health", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> mountHealthContainer = channel("mount_health_container", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Integer> air = channel("air", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Double> experience = channel("experience", KeyframeFactories.DOUBLE);
   public final KeyframeChannel<Integer> experienceLevel = channel("experience_level", KeyframeFactories.INTEGER);
   public final KeyframeChannel<Boolean> heartFlash = channel("heart_flash", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Float> attackCooldown = channel("attack_cooldown", KeyframeFactories.FLOAT);
   public final KeyframeChannel<Boolean> inventoryAnchor = channel("inventory_slots", KeyframeFactories.BOOLEAN);
   public final List<KeyframeChannel<class_1799>> inventory = new ArrayList<>();
   public final KeyframeChannel<Boolean> absorptionFlash = channel("absorption_flash", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Transform> layout = channel("layout", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Transform> slotsLayout = channel("slots_layout", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Transform> heartsLayout = channel("hearts_layout", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Transform> foodLayout = channel("food_layout", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Transform> expLayout = channel("exp_layout", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Boolean> visible = channel("visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> statusBarsVisible = channel("status_bars_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Boolean> crosshair = channel("crosshair", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<Transform> cursorLayout = channel("cursor_layout", KeyframeFactories.TRANSFORM);
   public final KeyframeChannel<Boolean> cursorVisible = channel("cursor_visible", KeyframeFactories.BOOLEAN);
   public final KeyframeChannel<class_1799> cursorItem = channel("cursor_item", KeyframeFactories.ITEM_STACK);
   public final ValueStringKeys disabledTracks = new ValueStringKeys("pov_disabled_tracks");
   public final HudRecorder recording = new HudRecorder();

   public RecordedHudData() {
      for (int var1 = 0; var1 < 27; var1++) {
         this.inventory.add(channel("inv_" + var1, KeyframeFactories.ITEM_STACK));
      }
   }

   private static <T> KeyframeChannel<T> channel(String var0, IKeyframeFactory<T> var1) {
      return new KeyframeChannel<>("hotbar_" + var0, var1);
   }

   public void initializeReplayPreset(ReplayKeyframes var1) {
      this.insertBakedHudPreset(var1);
   }

   public void ensureNativeSlotDefaults(ReplayKeyframes var1) {
      for (KeyframeChannel var3 : var1.hotbar) {
         if (var3.isEmpty()) {
            var3.insert(0.0F, class_1799.field_8037);
         }
      }

      for (KeyframeChannel var5 : this.inventory) {
         if (var5.isEmpty()) {
            var5.insert(0.0F, class_1799.field_8037);
         }
      }

      if (this.inventoryAnchor.isEmpty()) {
         this.inventoryAnchor.insert(0.0F, true);
      }

      if (var1.selectedSlot.isEmpty()) {
         var1.selectedSlot.insert(0.0F, 0);
      }

      if (PovSettings.isBakeActions()) {
         if (this.cursorVisible.isEmpty()) {
            this.cursorVisible.insert(0.0F, false);
         }

         if (this.cursorLayout.isEmpty()) {
            this.cursorLayout.insert(0.0F, new Transform());
         }

         if (this.cursorItem.isEmpty()) {
            this.cursorItem.insert(0.0F, class_1799.field_8037);
         }
      }
   }

   public void ensureStartRecordingBounds(float var1, ReplayKeyframes var2) {
      if (PovSettings.isBakeActions()) {
         float var5 = Math.max(0.0F, var1);
         Transform var6 = new Transform();
         ReplayKeyframesPovAccess var3;
         RecordedHudData var4;
         if (var2 instanceof ReplayKeyframesPovAccess
            && (var4 = (var3 = (ReplayKeyframesPovAccess)var2).bbsPov$getHud()) != null
            && !var4.cursorLayout.isEmpty()) {
            var6 = var4.cursorLayout.interpolate(var5, new Transform()).copy();
         }

         this.cursorVisible.insert(var5, false);
         PovActionClip.constant(this.cursorVisible);
         this.cursorLayout.insert(var5, var6);
         this.cursorItem.insert(var5, class_1799.field_8037);
      }
   }

   public void ensureEndRecordingBounds(float var1) {
      if (!(var1 <= 0.0F) && PovSettings.isBakeActions()) {
         if (!this.cursorVisible.isEmpty()) {
            List var2 = this.cursorVisible.getKeyframes();
            if (((Keyframe)var2.get(var2.size() - 1)).getTick() < var1) {
               this.cursorVisible.insert(var1, false);
            }
         } else {
            this.cursorVisible.insert(var1, false);
         }

         PovActionClip.constant(this.cursorVisible);
         if (!this.cursorLayout.isEmpty()) {
            List var4 = this.cursorLayout.getKeyframes();
            Keyframe var3 = (Keyframe)var4.get(var4.size() - 1);
            if (var3.getTick() < var1) {
               this.cursorLayout.insert(var1, ((Transform)var3.getValue()).copy());
            }
         } else {
            this.cursorLayout.insert(var1, new Transform());
         }

         if (!this.cursorItem.isEmpty()) {
            List var5 = this.cursorItem.getKeyframes();
            if (((Keyframe)var5.get(var5.size() - 1)).getTick() < var1) {
               this.cursorItem.insert(var1, class_1799.field_8037);
            }
         } else {
            this.cursorItem.insert(var1, class_1799.field_8037);
         }
      }
   }

   public void trimCursorForRecordingRange(float var1, float var2) {
      trimChannelRange(this.cursorLayout, var1, var2);
      trimChannelRange(this.cursorVisible, var1, var2);
      trimChannelRange(this.cursorItem, var1, var2);
   }

   public void trimCursorForRecordingAt(float var1) {
      this.trimCursorForRecordingRange(var1, Float.MAX_VALUE);
   }

   private static <T> void trimChannelRange(KeyframeChannel<T> var0, float var1, float var2) {
      List var3 = var0.getKeyframes();

      for (int var4 = var3.size() - 1; var4 >= 0; var4--) {
         float var5 = ((Keyframe)var3.get(var4)).getTick();
         if (var5 >= var1 - 1.0E-4F && var5 <= var2 + 1.0E-4F) {
            var0.remove(var4);
         }
      }
   }

   private void insertBakedHudPreset(ReplayKeyframes var1) {
      this.recording.reset();
      this.ensureNativeSlotDefaults(var1);

      for (KeyframeChannel var3 : this.inventory) {
         var3.removeAll();
         var3.insert(0.0F, class_1799.field_8037);
      }

      this.inventoryAnchor.removeAll();
      this.inventoryAnchor.insert(0.0F, true);
      reset(this.health, 20);
      reset(this.previousHealth, 20);
      reset(this.healthContainer, 20);
      reset(this.absorption, 0);
      reset(this.absorptionContainer, 0);
      reset(this.heartType, 0);
      reset(this.hardcore, false);
      reset(this.regeneration, false);
      reset(this.armor, 0);
      reset(this.hunger, 20);
      reset(this.hungerEffect, false);
      reset(this.mountHealth, 0);
      reset(this.mountHealthContainer, 0);
      reset(this.air, 300);
      reset(this.experience, 0.0);
      reset(this.experienceLevel, 0);
      reset(this.heartFlash, false);
      reset(this.absorptionFlash, false);
      reset(this.statusBarsVisible, true);
   }

   public void addTo(ValueGroup var1) {
      var1.add(this.disabledTracks);
      var1.add(this.health);
      var1.add(this.previousHealth);
      var1.add(this.healthContainer);
      var1.add(this.absorption);
      var1.add(this.absorptionContainer);
      var1.add(this.heartType);
      var1.add(this.hardcore);
      var1.add(this.regeneration);
      var1.add(this.armor);
      var1.add(this.hunger);
      var1.add(this.hungerEffect);
      var1.add(this.mountHealth);
      var1.add(this.mountHealthContainer);
      var1.add(this.air);
      var1.add(this.experience);
      var1.add(this.experienceLevel);
      var1.add(this.heartFlash);
      var1.add(this.attackCooldown);
      var1.add(this.absorptionFlash);
      var1.add(this.layout);
      var1.add(this.slotsLayout);
      var1.add(this.heartsLayout);
      var1.add(this.foodLayout);
      var1.add(this.expLayout);
      var1.add(this.visible);
      var1.add(this.statusBarsVisible);
      var1.add(this.crosshair);
      var1.add(this.cursorLayout);
      var1.add(this.cursorVisible);
      var1.add(this.cursorItem);
      var1.add(this.inventoryAnchor);

      for (KeyframeChannel var3 : this.inventory) {
         var1.add(var3);
      }
   }

   public boolean hasRecordedData() {
      return !this.health.isEmpty() || !this.crosshair.isEmpty() || !this.cursorVisible.isEmpty() || !this.cursorLayout.isEmpty() || !this.cursorItem.isEmpty();
   }

   public int getDuration(ReplayKeyframes var1) {
      float var2 = Math.max(lastTick(var1.selectedSlot), lastTick(var1.offHand));

      for (KeyframeChannel var4 : var1.hotbar) {
         var2 = Math.max(var2, lastTick(var4));
      }

      for (KeyframeChannel var9 : this.inventory) {
         var2 = Math.max(var2, lastTick(var9));
      }

      for (KeyframeChannel var6 : this.getOwnedChannels()) {
         var2 = Math.max(var2, lastTick(var6));
      }

      return Math.max(1, (int)Math.ceil((double)var2) + 1);
   }

   public void addRecordingEndKeyframes(ReplayKeyframes var1, int var2) {
      int var3 = Math.max(0, var2);
      addEndKeyframe(this.health, var3, 20);
      addEndKeyframe(this.previousHealth, var3, 20);
      addEndKeyframe(this.healthContainer, var3, 20);
      addEndKeyframe(this.absorption, var3, 0);
      addEndKeyframe(this.absorptionContainer, var3, 0);
      addEndKeyframe(this.heartType, var3, 0);
      addEndKeyframe(this.hardcore, var3, false);
      addEndKeyframe(this.regeneration, var3, false);
      addEndKeyframe(this.armor, var3, 0);
      addEndKeyframe(this.hunger, var3, 20);
      addEndKeyframe(this.hungerEffect, var3, false);
      addEndKeyframe(this.mountHealth, var3, 0);
      addEndKeyframe(this.mountHealthContainer, var3, 0);
      addEndKeyframe(this.air, var3, 300);
      addEndKeyframe(this.experience, var3, 0.0);
      addEndKeyframe(this.experienceLevel, var3, 0);
      addEndKeyframe(this.heartFlash, var3, false);
      addEndKeyframe(this.attackCooldown, var3, 1.0F);
      addEndKeyframe(this.absorptionFlash, var3, false);
      addEndKeyframe(this.statusBarsVisible, var3, true);
      addEndKeyframe(this.inventoryAnchor, var3, true);

      for (KeyframeChannel var5 : this.inventory) {
         addEndKeyframe(var5, var3, class_1799.field_8037);
      }
   }

   public void addNativeItemBoundaryKeyframes(ReplayKeyframes var1, int var2, int var3) {
      int var4 = Math.max(0, var2);
      int var5 = Math.max(var4, var3);

      for (KeyframeChannel var7 : var1.hotbar) {
         addBoundaryKeyframes(var7, var4, var5);
      }

      for (KeyframeChannel var9 : this.inventory) {
         addBoundaryKeyframes(var9, var4, var5);
      }

      addBoundaryKeyframes(this.inventoryAnchor, var4, var5, true);
      addBoundaryKeyframes(var1.offHand, var4, var5);
      addBoundaryKeyframes(var1.selectedSlot, var4, var5, 0);
   }

   public KeyframeChannel<?>[] getOwnedChannels() {
      ArrayList var1 = new ArrayList();
      var1.add(this.layout);
      var1.add(this.slotsLayout);
      var1.add(this.heartsLayout);
      var1.add(this.foodLayout);
      var1.add(this.expLayout);
      var1.add(this.visible);
      var1.add(this.statusBarsVisible);
      var1.add(this.crosshair);
      var1.add(this.health);
      var1.add(this.previousHealth);
      var1.add(this.healthContainer);
      var1.add(this.absorption);
      var1.add(this.absorptionContainer);
      var1.add(this.heartType);
      var1.add(this.hardcore);
      var1.add(this.regeneration);
      var1.add(this.armor);
      var1.add(this.hunger);
      var1.add(this.hungerEffect);
      var1.add(this.mountHealth);
      var1.add(this.mountHealthContainer);
      var1.add(this.air);
      var1.add(this.experience);
      var1.add(this.experienceLevel);
      var1.add(this.heartFlash);
      var1.add(this.attackCooldown);
      var1.add(this.absorptionFlash);
      var1.add(this.inventoryAnchor);
      var1.addAll(this.inventory);
      return var1.toArray(new KeyframeChannel[0]);
   }

   private static class_1799 copyItem(class_1799 var0) {
      return var0 == null ? class_1799.field_8037 : var0.method_7972();
   }

   private static <T> void addEndKeyframe(KeyframeChannel<T> var0, int var1, T var2) {
      Object var3 = var0.interpolate((float)var1, var2);
      if (var3 instanceof class_1799 var4) {
         var3 = var4.method_7972();
      }

      var0.insert((float)var1, var3);
   }

   private static void addBoundaryKeyframes(KeyframeChannel<class_1799> var0, int var1, int var2) {
      class_1799 var3 = copyItem(var0.interpolate((float)var1, class_1799.field_8037));
      var0.insert((float)var1, var3);
      class_1799 var4 = copyItem(var0.interpolate((float)var2, var3));
      var0.insert((float)var2, var4);
   }

   private static <T> void addBoundaryKeyframes(KeyframeChannel<T> var0, int var1, int var2, T var3) {
      Object var4 = var0.interpolate((float)var1, var3);
      var0.insert((float)var1, var4);
      var0.insert((float)var2, var0.interpolate((float)var2, var4));
   }

   private static <T> void reset(KeyframeChannel<T> var0, T var1) {
      var0.insert(0.0F, var1);
   }

   private static float lastTick(KeyframeChannel<?> var0) {
      List var1 = var0.getKeyframes();
      return var1.isEmpty() ? 0.0F : ((Keyframe)var1.get(var1.size() - 1)).getTick();
   }
}

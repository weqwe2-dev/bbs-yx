package Glaxium.POV.hud.recording;

import Glaxium.POV.hud.HudMount;
import Glaxium.POV.hud.RecordedHudData;
import java.util.Arrays;
import java.util.Objects;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_310;

public final class HudRecorder {
   private static final int HEALTH_STABLE_TICKS = 20;
   private static final int DAMAGE_FLASH_TICKS = 20;
   private static final int HEAL_FLASH_TICKS = 10;
   private int lastRecordedTick = Integer.MIN_VALUE;
   private int lastRecordedHealth;
   private int recordedRenderHealth;
   private int lastHealthChangeTick;
   private int healthFlashEndTick;
   private Integer lastHealth = null;
   private Integer lastPrevHealth = null;
   private Integer lastHealthContainer = null;
   private Integer lastAbsorption = null;
   private Integer lastAbsorptionContainer = null;
   private Integer lastHeartType = null;
   private Boolean lastHardcore = null;
   private Boolean lastRegeneration = null;
   private Integer lastArmor = null;
   private Integer lastHunger = null;
   private Boolean lastHungerEffect = null;
   private Integer lastMountHealthContainer = null;
   private Integer lastMountHealth = null;
   private Integer lastAir = null;
   private Double lastExperience = null;
   private Integer lastExperienceLevel = null;
   private Boolean lastHeartFlash = null;
   private Float lastAttackCooldown = null;
   private Boolean lastStatusBarsVisible = null;
   private final class_1799[] lastInventory = new class_1799[27];

   public void reset() {
      this.lastRecordedTick = Integer.MIN_VALUE;
      this.lastRecordedHealth = 20;
      this.recordedRenderHealth = 20;
      this.lastHealthChangeTick = 0;
      this.healthFlashEndTick = 0;
      this.lastHealth = null;
      this.lastPrevHealth = null;
      this.lastHealthContainer = null;
      this.lastAbsorption = null;
      this.lastAbsorptionContainer = null;
      this.lastHeartType = null;
      this.lastHardcore = null;
      this.lastRegeneration = null;
      this.lastArmor = null;
      this.lastHunger = null;
      this.lastHungerEffect = null;
      this.lastMountHealthContainer = null;
      this.lastMountHealth = null;
      this.lastAir = null;
      this.lastExperience = null;
      this.lastExperienceLevel = null;
      this.lastHeartFlash = null;
      this.lastAttackCooldown = null;
      this.lastStatusBarsVisible = null;
      Arrays.fill(this.lastInventory, null);
   }

   public void record(RecordedHudData var1, int var2, class_1657 var3) {
      int var5 = Math.max(0, Math.round(var3.method_6067()));
      int var6 = Math.max(0, (int)Math.ceil((double)var3.method_6032()));
      boolean var4 = this.lastRecordedTick == Integer.MIN_VALUE || var2 <= this.lastRecordedTick;
      if (var4) {
         this.lastRecordedHealth = var6;
         this.recordedRenderHealth = var6;
         this.lastHealthChangeTick = var2;
         this.healthFlashEndTick = var2;
      } else if (var6 != this.lastRecordedHealth) {
         this.lastHealthChangeTick = var2;
         this.healthFlashEndTick = var2 + (var6 < this.lastRecordedHealth ? 20 : 10);
      } else if (var2 - this.lastHealthChangeTick > 20) {
         this.recordedRenderHealth = var6;
      }

      boolean var8 = var2 < this.healthFlashEndTick;
      int var9 = Math.round(var3.method_6063());
      int var10 = var3.method_6059(class_1294.field_5899) ? 1 : (var3.method_6059(class_1294.field_5920) ? 2 : (var3.method_32314() ? 4 : 0));
      boolean var11 = var3.method_37908().method_8401().method_152();
      boolean var12 = var3.method_6059(class_1294.field_5924);
      int var13 = var3.method_6096();
      int var14 = var3.method_7344().method_7586();
      boolean var15 = var3.method_6059(class_1294.field_5903);
      class_1309 var16 = HudMount.jumpingMount(var3);
      int var17 = HudMount.heartSlots(var16);
      int var18 = var17 * 2;
      int var19 = var16 == null ? 0 : Math.max(0, (int)Math.ceil((double)var16.method_6032()));
      int var20 = Math.max(0, Math.min(300, var3.method_5669()));
      double var21 = (double)var3.field_7510;
      int var23 = var3.field_7520;
      class_310 var24 = class_310.method_1551();
      float var25 = var24 != null && var24.field_1755 != null ? 1.0F : var3.method_7261(0.0F);
      boolean var26 = var24.field_1761 == null || var24.field_1761.method_2908();
      recordValue(var1.health, var6, (float)var2, this.lastHealth);
      this.lastHealth = var6;
      recordValue(var1.previousHealth, this.recordedRenderHealth, (float)var2, this.lastPrevHealth);
      this.lastPrevHealth = this.recordedRenderHealth;
      recordValue(var1.healthContainer, var9, (float)var2, this.lastHealthContainer);
      this.lastHealthContainer = var9;
      recordValue(var1.absorption, var5, (float)var2, this.lastAbsorption);
      this.lastAbsorption = var5;
      recordValue(var1.absorptionContainer, var5, (float)var2, this.lastAbsorptionContainer);
      this.lastAbsorptionContainer = var5;
      recordValue(var1.heartType, var10, (float)var2, this.lastHeartType);
      this.lastHeartType = var10;
      recordValue(var1.hardcore, var11, (float)var2, this.lastHardcore);
      this.lastHardcore = var11;
      recordValue(var1.regeneration, var12, (float)var2, this.lastRegeneration);
      this.lastRegeneration = var12;
      recordValue(var1.armor, var13, (float)var2, this.lastArmor);
      this.lastArmor = var13;
      recordValue(var1.hunger, var14, (float)var2, this.lastHunger);
      this.lastHunger = var14;
      recordValue(var1.hungerEffect, var15, (float)var2, this.lastHungerEffect);
      this.lastHungerEffect = var15;
      recordValue(var1.mountHealthContainer, var18, (float)var2, this.lastMountHealthContainer);
      this.lastMountHealthContainer = var18;
      recordValue(var1.mountHealth, var19, (float)var2, this.lastMountHealth);
      this.lastMountHealth = var19;
      recordValue(var1.air, var20, (float)var2, this.lastAir);
      this.lastAir = var20;
      if (this.lastExperience == null || Math.abs(var21 - this.lastExperience) > 1.0E-4) {
         recordValue(var1.experience, var21, (float)var2, this.lastExperience);
         this.lastExperience = var21;
      }

      recordValue(var1.experienceLevel, var23, (float)var2, this.lastExperienceLevel);
      this.lastExperienceLevel = var23;
      recordValue(var1.heartFlash, var8, (float)var2, this.lastHeartFlash);
      this.lastHeartFlash = var8;
      if (this.lastAttackCooldown == null || Math.abs(var25 - this.lastAttackCooldown) > 0.001F) {
         if (this.lastAttackCooldown != null && this.lastAttackCooldown >= 0.999F && var25 < 0.999F && var2 > 0) {
            recordValue(var1.attackCooldown, 1.0F, (float)(var2 - 1), this.lastAttackCooldown);
         }

         recordValue(var1.attackCooldown, var25, (float)var2, this.lastAttackCooldown);
         this.lastAttackCooldown = var25;
      }

      recordValue(var1.statusBarsVisible, var26, (float)var2, this.lastStatusBarsVisible);
      this.lastStatusBarsVisible = var26;
      boolean var27 = false;

      for (int var28 = 0; var28 < 27; var28++) {
         class_1799 var30 = (class_1799)var3.method_31548().field_7547.get(9 + var28);
         class_1799 var29 = var30 == null ? class_1799.field_8037 : var30;
         if (this.lastInventory[var28] == null || !class_1799.method_7973(var29, this.lastInventory[var28])) {
            var1.inventory.get(var28).insert((float)var2, var29.method_7972());
            this.lastInventory[var28] = var29.method_7972();
            var27 = true;
         }
      }

      if (var4 || var27) {
         var1.inventoryAnchor.insert((float)var2, true);
      }

      this.lastRecordedTick = var2;
      this.lastRecordedHealth = var6;
   }

   private static <T> void recordValue(KeyframeChannel<T> var0, T var1, float var2, T var3) {
      if (var0 != null) {
         if (var0.isEmpty() || !Objects.equals(var1, var3)) {
            var0.insert(var2, var1);
         }
      }
   }
}

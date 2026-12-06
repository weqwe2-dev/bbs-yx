package Glaxium.POV.hand.recording;

import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.integration.access.minecraft.HeldItemRendererPovAccess;
import mchorse.bbs_mod.forms.forms.Form;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1839;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class HandRecorder {
   private int lastRecordedTick = Integer.MIN_VALUE;
   private boolean suppressRejectedConsumeSwing;
   private int spyglassCooldown = 0;

   public void reset() {
      this.lastRecordedTick = Integer.MIN_VALUE;
      this.suppressRejectedConsumeSwing = false;
      this.spyglassCooldown = 0;
   }

   public boolean hasRecorded() {
      return this.lastRecordedTick != Integer.MIN_VALUE;
   }

   public void record(RecordedHandData var1, int var2, class_746 var3, Form var4) {
      class_310 var7 = class_310.method_1551();
      boolean var8 = var3.method_6115();
      boolean var6 = !var8 && var7.field_1690.field_1904.method_1434() && (hasConsumeAction(var3.method_6047()) || hasConsumeAction(var3.method_6079()));
      if (var8) {
         this.suppressRejectedConsumeSwing = false;
      } else if (var6) {
         this.suppressRejectedConsumeSwing = true;
      } else if (!var3.field_6252) {
         this.suppressRejectedConsumeSwing = false;
      }

      boolean var5 = var8 && (var3.method_6030().method_31574(class_1802.field_27070) || var3.method_31550());
      if (var5) {
         this.spyglassCooldown = 4;
      } else if (this.spyglassCooldown > 0) {
         this.spyglassCooldown--;
      }

      float var11 = this.suppressRejectedConsumeSwing ? 0.0F : clamp(var3.method_6055(1.0F), 0.0F, 1.0F);
      boolean var12 = var3.field_6266 == class_1268.field_5810;
      boolean var13 = var3.method_6068() == class_1306.field_6182 && !var12 || var3.method_6068() == class_1306.field_6183 && var12;
      float var14 = var3.field_6252 && !var13 ? var11 : 0.0F;
      float var15 = var3.field_6252 && var13 ? var11 : 0.0F;
      var1.rightSwingProgress.insert((float)var2, var14);
      var1.leftSwingProgress.insert((float)var2, var15);
      HeldItemRendererPovAccess var16 = (HeldItemRendererPovAccess)var7.field_1773.field_4012;
      float var17 = clamp(1.0F - var16.bbsPov$getEquipProgressMainHand(), 0.0F, 1.0F);
      float var18 = clamp(1.0F - var16.bbsPov$getEquipProgressOffHand(), 0.0F, 1.0F);
      if (var5 || this.spyglassCooldown > 0 && var3.method_6047().method_31574(class_1802.field_27070)) {
         var17 = 0.0F;
      }

      if (var5 || this.spyglassCooldown > 0 && var3.method_6079().method_31574(class_1802.field_27070)) {
         var18 = 0.0F;
      }

      var1.mainEquipProgress.insert((float)var2, var17);
      var1.offEquipProgress.insert((float)var2, var18);
      var1.activeHand.insert((float)var2, var8 ? (var3.method_6058() == class_1268.field_5810 ? 2 : 1) : 0);
      var1.activeItem.insert((float)var2, var8 ? var3.method_6030().method_7972() : class_1799.field_8037);
      var1.showUseParticles.insert((float)var2, var8);
      var1.useTime.insert((float)var2, Math.max(0, var3.method_6048()));
      var1.bobPhase.insert((float)var2, var3.field_5973);
      var1.bobStrength.insert((float)var2, Math.max(0.0F, var3.field_7483));
      var1.renderYaw.insert((float)var2, var3.field_3932);
      var1.renderPitch.insert((float)var2, var3.field_3916);
      this.lastRecordedTick = var2;
   }

   private static boolean hasConsumeAction(class_1799 var0) {
      class_1839 var1 = var0.method_7976();
      return var1 == class_1839.field_8950 || var1 == class_1839.field_8946;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }
}

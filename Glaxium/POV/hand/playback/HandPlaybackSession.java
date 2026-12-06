package Glaxium.POV.hand.playback;

import Glaxium.POV.bodypart.PovBodyPartPlayback;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.HandState;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.integration.access.bbs.MorphPovAccess;
import Glaxium.POV.integration.access.minecraft.ClientPlayerEntityPovAccess;
import Glaxium.POV.integration.access.minecraft.HeldItemRendererPovAccess;
import Glaxium.POV.integration.access.minecraft.LivingEntityPovAccess;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.ui.framework.elements.utils.StencilMap;
import mchorse.bbs_mod.utils.pose.Pose;
import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_746;
import net.minecraft.class_759;

public final class HandPlaybackSession {
   final class_746 player;
   private final class_759 renderer;
   final HandState state;
   private final RecordedHandData data;
   private final float tick;
   private final boolean isPlaying;
   final float transition;
   Pose renderPose;
   private final HeldItemRendererPovAccess held;
   private final ClientPlayerEntityPovAccess clientPlayer;
   private final LivingEntityPovAccess living;
   private final Morph morph;
   private final class_1799 playerMain;
   private final class_1799 playerOff;
   private final class_1799 cachedMain;
   private final class_1799 cachedOff;
   private final float equipMain;
   private final float prevEquipMain;
   private final float equipOff;
   private final float prevEquipOff;
   private final boolean handSwinging;
   private final class_1268 preferredHand;
   private final int handSwingTicks;
   private final float lastHandSwingProgress;
   private final float handSwingProgress;
   private final boolean usingItem;
   private final class_1268 clientActiveHand;
   private final class_1799 activeItem;
   private final int useTimeLeft;
   private final class_1306 mainArm;
   private final float horizontalSpeed;
   private final float prevHorizontalSpeed;
   private final float strideDistance;
   private final float prevStrideDistance;
   private final float yaw;
   private final float previousYaw;
   private final float pitch;
   private final float previousPitch;
   private final float renderYaw;
   private final float lastRenderYaw;
   private final float renderPitch;
   private final float lastRenderPitch;
   private final float bodyYaw;
   private final float previousBodyYaw;
   private final float headYaw;
   private final float previousHeadYaw;
   private final Form originalForm;
   ModelForm povForm;

   HandPlaybackSession(class_746 var1, class_759 var2, HandState var3, RecordedHandData var4, float var5, boolean var6, float var7) {
      this.player = var1;
      this.renderer = var2;
      this.state = var3;
      this.data = var4;
      this.tick = var5;
      this.isPlaying = var6;
      this.transition = var7;
      this.renderPose = var3.pose.copy();
      this.held = (HeldItemRendererPovAccess)var2;
      this.clientPlayer = (ClientPlayerEntityPovAccess)var1;
      this.living = (LivingEntityPovAccess)var1;
      this.morph = Morph.getMorph(var1);
      this.playerMain = var1.method_6047();
      this.playerOff = var1.method_6079();
      this.cachedMain = this.held.bbsPov$getMainHand();
      this.cachedOff = this.held.bbsPov$getOffHand();
      this.equipMain = this.held.bbsPov$getEquipProgressMainHand();
      this.prevEquipMain = this.held.bbsPov$getPrevEquipProgressMainHand();
      this.equipOff = this.held.bbsPov$getEquipProgressOffHand();
      this.prevEquipOff = this.held.bbsPov$getPrevEquipProgressOffHand();
      this.handSwinging = var1.field_6252;
      this.preferredHand = var1.field_6266;
      this.handSwingTicks = var1.field_6279;
      this.lastHandSwingProgress = var1.field_6229;
      this.handSwingProgress = var1.field_6251;
      this.usingItem = this.clientPlayer.bbsPov$isUsingItem();
      this.clientActiveHand = this.clientPlayer.bbsPov$getClientActiveHand();
      this.activeItem = this.living.bbsPov$getActiveItemStack();
      this.useTimeLeft = this.living.bbsPov$getItemUseTimeLeft();
      this.mainArm = var1.method_6068();
      this.horizontalSpeed = var1.field_5973;
      this.prevHorizontalSpeed = var1.field_6039;
      this.strideDistance = var1.field_7483;
      this.prevStrideDistance = var1.field_7505;
      this.yaw = var1.method_36454();
      this.previousYaw = var1.field_5982;
      this.pitch = var1.method_36455();
      this.previousPitch = var1.field_6004;
      this.renderYaw = var1.field_3932;
      this.lastRenderYaw = var1.field_3931;
      this.renderPitch = var1.field_3916;
      this.lastRenderPitch = var1.field_3914;
      this.bodyYaw = var1.field_6283;
      this.previousBodyYaw = var1.field_6220;
      this.headYaw = var1.field_6241;
      this.previousHeadYaw = var1.field_6259;
      this.originalForm = this.morph == null ? null : this.morph.getForm();
   }

   void apply(Replay var1) {
      class_1799 var2 = this.state.activeHand == class_1268.field_5810 ? this.state.offHand : this.state.mainHand;
      class_1799 var3 = this.state.activeItem.method_7960() ? var2 : this.state.activeItem;
      class_1799 var4 = this.state.usingItem && this.state.activeHand == class_1268.field_5808 ? var3 : this.state.mainHand;
      class_1799 var5 = this.state.usingItem && this.state.activeHand == class_1268.field_5810 ? var3 : this.state.offHand;
      this.player.method_6122(class_1268.field_5808, var4);
      this.player.method_6122(class_1268.field_5810, var5);
      this.held.bbsPov$setMainHand(var4);
      this.held.bbsPov$setOffHand(var5);
      if (UIPovHandEditor.isActive()) {
         this.held.bbsPov$setEquipProgressMainHand(1.0F);
         this.held.bbsPov$setPrevEquipProgressMainHand(1.0F);
         this.held.bbsPov$setEquipProgressOffHand(1.0F);
         this.held.bbsPov$setPrevEquipProgressOffHand(1.0F);
         this.player.field_6252 = false;
         this.player.field_6279 = 0;
         this.player.field_6229 = 0.0F;
         this.player.field_6251 = 0.0F;
      } else {
         float var8;
         float var9 = var8 = 1.0F - this.state.mainEquipProgress;
         float var7;
         float var10 = var7 = 1.0F - this.state.offEquipProgress;
         if (this.state.usingItem && !var3.method_7960() && var3.method_31574(class_1802.field_27070)) {
            if (this.state.activeHand == class_1268.field_5808) {
               var8 = 1.0F;
               var9 = 1.0F;
            } else {
               var7 = 1.0F;
               var10 = 1.0F;
            }
         }

         this.held.bbsPov$setEquipProgressMainHand(var8);
         this.held.bbsPov$setPrevEquipProgressMainHand(var9);
         this.held.bbsPov$setEquipProgressOffHand(var7);
         this.held.bbsPov$setPrevEquipProgressOffHand(var10);
         boolean var11 = this.state.rightSwingProgress > 0.0F;
         boolean var12 = this.state.leftSwingProgress > 0.0F;
         boolean var13 = this.player.field_6252 = var11 || var12;
         boolean var14 = this.state.mainArm == class_1306.field_6183 ? var12 && !var11 : var11 && !var12;
         this.player.field_6266 = var14 ? class_1268.field_5810 : class_1268.field_5808;
         this.player.field_6279 = 0;
         float var15 = var11 ? this.state.rightSwingProgress : this.state.leftSwingProgress;
         this.player.field_6229 = var11 ? this.state.previousRightSwingProgress : this.state.previousLeftSwingProgress;
         this.player.field_6251 = var15;
         boolean var16 = this.state.usingItem && !var3.method_7960();
         this.clientPlayer.bbsPov$setUsingItem(var16);
         this.clientPlayer.bbsPov$setClientActiveHand(this.state.activeHand);
         this.living.bbsPov$setLivingFlag(1, var16);
         this.living.bbsPov$setLivingFlag(2, this.state.activeHand == class_1268.field_5810);
         this.living.bbsPov$setActiveItemStack(var3);
         int var17 = !var3.method_7960() ? var3.method_7935(this.player) : 32;
         int var18 = Math.max(1, (int)Math.floor((double)((float)var17 - this.state.useTime)));
         this.living.bbsPov$setItemUseTimeLeft(var16 ? var18 : 0);
         this.player.field_5973 = 0.0F;
         this.player.field_6039 = 0.0F;
         this.player.field_7483 = 0.0F;
         this.player.field_7505 = 0.0F;
         this.player.method_36456(this.state.viewYaw);
         this.player.field_5982 = this.state.viewYaw;
         this.player.field_3932 = this.state.viewYaw;
         this.player.field_3931 = this.state.viewYaw;
         this.player.field_6283 = this.state.viewYaw;
         this.player.field_6220 = this.state.viewYaw;
         this.player.field_6241 = this.state.viewYaw;
         this.player.field_6259 = this.state.viewYaw;
         this.player.method_36457(this.state.viewPitch);
         this.player.field_6004 = this.state.viewPitch;
         this.player.field_3916 = this.state.viewPitch;
         this.player.field_3914 = this.state.viewPitch;
      }

      if (this.morph != null) {
         ModelForm var6 = HandFormCache.get(var1);
         HandStateApplier.applyForm(var6, this.state, this.data, this.tick);
         if (!UIPovHandEditor.isActive() && (this.data == null || this.data.baseForm.get() == null)) {
            Form var19 = this.originalForm != null ? this.originalForm : (var1 != null ? var1.form.get() : null);
            Form var21 = var19 == null ? null : FormUtils.getRoot(var19);
            HandStateApplier.syncActions(var6, var21 instanceof ModelForm ? (ModelForm)var21 : null);
         }

         this.povForm = var6;
         HandFormCache.updateIfNeeded(var6, this.morph.entity, var1, this.tick, this.isPlaying);
         if (FormUtilsClient.getRenderer(var6) instanceof ModelFormRenderer var22) {
            var22.ensureAnimator(this.isPlaying ? this.transition : 0.0F);
            this.renderPose = var22.getPose();
         }

         ((MorphPovAccess)this.morph).bbsPov$setFormRaw(var6);
      }
   }

   void renderBodyParts(int var1) {
      PovBodyPartPlayback.render(this.povForm, var1);
   }

   void renderBodyParts(int var1, StencilMap var2) {
      PovBodyPartPlayback.render(this.povForm, var1, var2);
   }

   float getTransition() {
      return this.transition;
   }

   float getItemRenderTickDelta() {
      if (!this.state.usingItem) {
         return 1.0F;
      } else {
         class_1799 var1 = this.state.activeHand == class_1268.field_5810 ? this.state.offHand : this.state.mainHand;
         class_1799 var2 = this.state.activeItem.method_7960() ? var1 : this.state.activeItem;
         int var3 = !var2.method_7960() ? var2.method_7935(this.player) : 32;
         float var4 = Math.max(1.0F, (float)var3 - this.state.useTime);
         int var5 = Math.max(1, (int)Math.floor((double)var4));
         return Math.max(0.0F, Math.min(1.0F, (float)var5 + 1.0F - var4));
      }
   }

   void restore() {
      this.player.method_6122(class_1268.field_5808, this.playerMain);
      this.player.method_6122(class_1268.field_5810, this.playerOff);
      this.held.bbsPov$setMainHand(this.cachedMain);
      this.held.bbsPov$setOffHand(this.cachedOff);
      this.held.bbsPov$setEquipProgressMainHand(this.equipMain);
      this.held.bbsPov$setPrevEquipProgressMainHand(this.prevEquipMain);
      this.held.bbsPov$setEquipProgressOffHand(this.equipOff);
      this.held.bbsPov$setPrevEquipProgressOffHand(this.prevEquipOff);
      this.player.field_6252 = this.handSwinging;
      this.player.field_6266 = this.preferredHand;
      this.player.field_6279 = this.handSwingTicks;
      this.player.field_6229 = this.lastHandSwingProgress;
      this.player.field_6251 = this.handSwingProgress;
      this.player.method_7283(this.mainArm);
      this.clientPlayer.bbsPov$setUsingItem(this.usingItem);
      this.clientPlayer.bbsPov$setClientActiveHand(this.clientActiveHand);
      this.living.bbsPov$setLivingFlag(1, this.usingItem);
      this.living.bbsPov$setLivingFlag(2, this.clientActiveHand == class_1268.field_5810);
      this.living.bbsPov$setActiveItemStack(this.activeItem);
      this.living.bbsPov$setItemUseTimeLeft(this.useTimeLeft);
      if (!UIPovHandEditor.isActive()) {
         this.player.field_5973 = this.horizontalSpeed;
         this.player.field_6039 = this.prevHorizontalSpeed;
         this.player.field_7483 = this.strideDistance;
         this.player.field_7505 = this.prevStrideDistance;
         this.player.method_36456(this.yaw);
         this.player.field_5982 = this.previousYaw;
         this.player.method_36457(this.pitch);
         this.player.field_6004 = this.previousPitch;
         this.player.field_3932 = this.renderYaw;
         this.player.field_3931 = this.lastRenderYaw;
         this.player.field_3916 = this.renderPitch;
         this.player.field_3914 = this.lastRenderPitch;
         this.player.field_6283 = this.bodyYaw;
         this.player.field_6220 = this.previousBodyYaw;
         this.player.field_6241 = this.headYaw;
         this.player.field_6259 = this.previousHeadYaw;
      }

      if (this.morph != null) {
         ((MorphPovAccess)this.morph).bbsPov$setFormRaw(this.originalForm);
      }
   }
}

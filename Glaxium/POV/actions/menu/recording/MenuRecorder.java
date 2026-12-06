package Glaxium.POV.actions.menu.recording;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.clip.MenuPovActionClip;
import Glaxium.POV.actions.menu.render.MenuSleepOverlay;
import Glaxium.POV.actions.menu.schema.MenuTypeResolver;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.access.minecraft.DeathScreenPovAccess;
import java.util.List;
import java.util.Objects;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_418;
import net.minecraft.class_423;
import net.minecraft.class_437;
import net.minecraft.class_746;

public final class MenuRecorder {
   private MenuPovActionClip recordingClip;
   private float lastRecordedCurTx = Float.NaN;
   private float lastRecordedCurTy = Float.NaN;
   private float lastCursorKeyTick = Float.NaN;
   private boolean cursorWasMoving;

   public void reset() {
      this.recordingClip = null;
      this.lastRecordedCurTx = Float.NaN;
      this.lastRecordedCurTy = Float.NaN;
      this.lastCursorKeyTick = Float.NaN;
      this.cursorWasMoving = false;
   }

   public void finish(ReplayKeyframesPovAccess var1, int var2) {
      this.finalizeClip(var1, var2);
   }

   public void record(ReplayKeyframesPovAccess var1, Recorder var2) {
      if (PovSettings.isBakeMenu()) {
         if (!var2.hasNotStarted() && var2.tick >= 0) {
            class_310 var4 = class_310.method_1551();
            class_437 var5 = var4.field_1755;
            String var6 = MenuTypeResolver.resolve(var5);
            String var7 = this.recordingClip != null && !this.recordingClip.state.isEmpty() ? this.recordingClip.state.get(0).getValue() : null;
            int var3 = var4.field_1724 == null ? 0 : var4.field_1724.method_7297();
            if (var6 == null && "sleep".equals(var7) && var3 > 0) {
               var6 = "sleep";
            }

            if (var6 == null) {
               if ("sleep".equals(var7) && this.recordingClip != null) {
                  float var13 = (float)(var2.tick - this.recordingClip.tick.get());
                  this.recordValue(this.recordingClip.opacity, 0.0F, var13);
                  this.recordValue(this.recordingClip.leaveBed, false, var13);
               }

               this.finalizeClip(var1, var2.tick);
            } else {
               if (var7 != null && !var7.equals(var6)) {
                  this.finalizeClip(var1, var2.tick);
               }

               if (this.recordingClip == null) {
                  this.recordingClip = (MenuPovActionClip)var1.bbsPov$getActions().add(PovActionType.MENU, var2.tick, 1);
                  this.recordingClip.state.insert(0.0F, var6);
                  this.recordingClip.cursorVisible.insert(0.0F, true);
                  RecordedHudData var9 = var1.bbsPov$getHud();
                  if (var9 != null) {
                     var9.cursorVisible.insert((float)var2.tick, true);
                  }
               }

               float var12 = (float)(var2.tick - this.recordingClip.tick.get());
               this.recordingClip.duration.set(Integer.valueOf(Math.max(1, (int)var12 + 1)));
               if (var5 != null) {
                  this.recordCursorMotion(var1, var2, 0.0F);
                  this.recordValue(this.recordingClip.cursorVisible, true, var12);
               } else {
                  this.recordValue(this.recordingClip.cursorVisible, false, var12);
                  RecordedHudData var10 = var1 == null ? null : var1.bbsPov$getHud();
                  if (var10 != null && class_310.method_1551().field_1755 == null) {
                     this.recordValue(var10.cursorVisible, false, (float)var2.tick);
                  }
               }

               this.recordTypeFields(var5, var6, var12, var4.field_1724);
            }
         }
      }
   }

   private void recordTypeFields(class_437 var1, String var2, float var3, class_746 var4) {
      if ("death".equals(var2) && var1 instanceof class_418) {
         String var10 = "";
         String var6 = "Score: 0";
         if (var1 instanceof DeathScreenPovAccess var7) {
            class_2561 var8 = var7.bbsPov$getDeathMessage();
            class_2561 var9 = var7.bbsPov$getScoreText();
            if (var8 != null) {
               var10 = var8.getString();
            }

            if (var9 != null) {
               var6 = var9.getString();
            }
         }

         this.recordValue(this.recordingClip.deathMessage, var10, var3);
         this.recordValue(this.recordingClip.score, var6, var3);
         this.recordValue(this.recordingClip.bgOpacity, 1.0F, var3);
         boolean var11 = true;
         if (var1 instanceof DeathScreenPovAccess var12) {
            var11 = var12.bbsPov$getTicksSinceDeath() >= 20;
         } else if (var3 < 20.0F) {
            var11 = false;
         }

         this.recordValue(this.recordingClip.buttonsActive, var11, var3);
      } else if ("sleep".equals(var2)) {
         int var5 = var4 == null ? 0 : var4.method_7297();
         this.recordValue(this.recordingClip.opacity, MenuSleepOverlay.progress(var5), var3);
         this.recordValue(this.recordingClip.leaveBed, var1 instanceof class_423, var3);
      }
   }

   public void sampleCursor(ReplayKeyframesPovAccess var1, Recorder var2, float var3) {
      if (this.recordingClip != null && !var2.hasNotStarted() && var2.tick >= 0) {
         class_310 var4 = class_310.method_1551();
         if (var4.field_1755 != null) {
            this.recordCursorMotion(var1, var2, var3);
         }
      }
   }

   private void recordCursorMotion(ReplayKeyframesPovAccess var1, Recorder var2, float var3) {
      class_310 var5 = class_310.method_1551();
      double var6 = var5.field_1729.method_1603() * (double)var5.method_22683().method_4486() / (double)var5.method_22683().method_4480();
      double var8 = var5.field_1729.method_1604() * (double)var5.method_22683().method_4502() / (double)var5.method_22683().method_4507();
      double var10 = (double)var5.method_22683().method_4486() / 2.0;
      double var12 = (double)var5.method_22683().method_4502() / 2.0;
      float var14 = (float)((var6 - var10) / 2.0);
      float var15 = (float)((var12 - var8) / 2.0);
      float var16 = Math.max(0.0F, Math.min(1.0F, var3));
      float var17 = (float)var2.tick + var16;
      float var18 = var17 - (float)this.recordingClip.tick.get().intValue();
      RecordedHudData var19 = var1 == null ? null : var1.bbsPov$getHud();
      KeyframeChannel var20 = this.recordingClip.cursorLayout;
      KeyframeChannel var21 = var19 == null ? null : var19.cursorLayout;
      boolean var4 = Math.abs(var14 - this.lastRecordedCurTx) > 0.005F || Math.abs(var15 - this.lastRecordedCurTy) > 0.005F;
      if (Float.isNaN(this.lastCursorKeyTick)) {
         if (var21 != null && !var21.getKeyframes().isEmpty()) {
            int var23 = var21.getKeyframes().size() - 1;
            ((Keyframe)var21.getKeyframes().get(var23)).getInterpolation().setInterp(Interpolations.CONST);
         }

         this.insertCursorKey(var20, var18, var14, var15);
         if (var21 != null) {
            this.insertCursorKey(var21, var17, var14, var15);
         }

         this.lastRecordedCurTx = var14;
         this.lastRecordedCurTy = var15;
         this.lastCursorKeyTick = var17;
         this.cursorWasMoving = false;
      } else if (var4) {
         if (var17 > this.lastCursorKeyTick + 0.05F) {
            if (var17 - this.lastCursorKeyTick > 0.5F && !this.cursorWasMoving) {
               this.insertCursorKey(var20, var18 - 0.05F, this.lastRecordedCurTx, this.lastRecordedCurTy);
               if (var21 != null) {
                  this.insertCursorKey(var21, var17 - 0.05F, this.lastRecordedCurTx, this.lastRecordedCurTy);
               }
            }

            this.insertCursorKey(var20, var18, var14, var15);
            if (var21 != null) {
               this.insertCursorKey(var21, var17, var14, var15);
            }

            this.lastRecordedCurTx = var14;
            this.lastRecordedCurTy = var15;
            this.lastCursorKeyTick = var17;
            this.cursorWasMoving = true;
         }
      } else if (this.cursorWasMoving) {
         this.insertCursorKey(var20, var18, var14, var15);
         if (var21 != null) {
            this.insertCursorKey(var21, var17, var14, var15);
         }

         this.lastRecordedCurTx = var14;
         this.lastRecordedCurTy = var15;
         this.lastCursorKeyTick = var17;
         this.cursorWasMoving = false;
      }
   }

   private void finalizeClip(ReplayKeyframesPovAccess var1, int var2) {
      if (this.recordingClip != null) {
         float var4 = (float)(var2 - this.recordingClip.tick.get());
         if (!Float.isNaN(this.lastRecordedCurTx) && !Float.isNaN(this.lastCursorKeyTick)) {
            this.insertCursorKey(this.recordingClip.cursorLayout, var4, this.lastRecordedCurTx, this.lastRecordedCurTy);
         }

         this.recordingClip.cursorVisible.insert(var4, false);
         RecordedHudData var3 = var1 == null ? null : var1.bbsPov$getHud();
         if (var3 != null) {
            float var6 = (float)var2;
            if (!Float.isNaN(this.lastRecordedCurTx) && !Float.isNaN(this.lastCursorKeyTick) && var6 > this.lastCursorKeyTick) {
               this.insertCursorKey(var3.cursorLayout, var6, this.lastRecordedCurTx, this.lastRecordedCurTy);
            }

            if (class_310.method_1551().field_1755 == null) {
               var3.cursorVisible.insert(var6, false);
            }
         }

         this.recordingClip.ensureBakingBounds();
         this.recordingClip = null;
         this.lastRecordedCurTx = Float.NaN;
         this.lastRecordedCurTy = Float.NaN;
         this.lastCursorKeyTick = Float.NaN;
      }
   }

   private <T> void recordValue(KeyframeChannel<T> var1, T var2, float var3) {
      if (var1 != null) {
         if (var1.isEmpty()) {
            var1.insert(0.0F, var2);
         } else {
            List var4 = var1.getKeyframes();
            Keyframe var5 = (Keyframe)var4.get(var4.size() - 1);
            if (!Objects.equals(var5.getValue(), var2)) {
               if (var3 - var5.getTick() > 1.0F) {
                  var1.insert(var3 - 1.0F, var5.getValue());
               }

               var1.insert(var3, var2);
            }
         }
      }
   }

   private void insertCursorKey(KeyframeChannel<Transform> var1, float var2, float var3, float var4) {
      if (var1 != null) {
         Transform var5 = new Transform();
         var5.translate.set(var3, var4, 0.0F);
         int var6 = var1.insert(var2, var5);
         if (var6 >= 0 && var6 < var1.getKeyframes().size()) {
            ((Keyframe)var1.getKeyframes().get(var6)).getInterpolation().setInterp(Interpolations.LINEAR);
         }
      }
   }
}

package Glaxium.POV.actions.chat.recording;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.clip.ChatPovActionClip;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.mixin.minecraft.ChatHudPovAccessor;
import Glaxium.POV.integration.mixin.minecraft.ChatScreenPovAccessor;
import Glaxium.POV.integration.mixin.minecraft.TextFieldWidgetPovAccessor;
import java.util.Objects;
import java.util.Optional;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_342;
import net.minecraft.class_408;
import net.minecraft.class_437;

public final class ChatRecorder {
   private ChatPovActionClip recordingChatClip;
   private String lastText = null;
   private Boolean lastBarVisible = null;
   private Integer lastCursor = null;
   private Integer lastSelStart = null;
   private Integer lastSelEnd = null;
   private Integer lastScroll = null;
   private float lastRecordedCurTx = Float.NaN;
   private float lastRecordedCurTy = Float.NaN;
   private float lastCursorKeyTick = Float.NaN;
   private static ChatRecorder activeInstance = null;
   private static int currentRecorderTick = 0;
   private static float lastExecutedLocalTick = -1.0F;
   private static int executedTextCounter = 0;
   private static boolean replayingExternalMessage = false;

   public static void setReplayingExternalMessage(boolean var0) {
      replayingExternalMessage = var0;
   }

   public void reset() {
      activeInstance = null;
      this.recordingChatClip = null;
      this.lastText = null;
      this.lastBarVisible = null;
      this.lastCursor = null;
      this.lastSelStart = null;
      this.lastSelEnd = null;
      this.lastScroll = null;
      this.lastRecordedCurTx = Float.NaN;
      this.lastRecordedCurTy = Float.NaN;
      this.lastCursorKeyTick = Float.NaN;
      lastExecutedLocalTick = -1.0F;
      executedTextCounter = 0;
      replayingExternalMessage = false;
   }

   public static void onChatMessageReceived(class_2561 var0) {
      if (!replayingExternalMessage && activeInstance != null && activeInstance.recordingChatClip != null && var0 != null) {
         String var2 = toFormattedString(var0);
         if (var2 != null && !var2.trim().isEmpty()) {
            float var3 = (float)(currentRecorderTick - activeInstance.recordingChatClip.tick.get());
            if (var3 < 0.0F) {
               var3 = 0.0F;
            }

            activeInstance.recordingChatClip.duration.set(Integer.valueOf(Math.max(activeInstance.recordingChatClip.duration.get(), (int)var3 + 1)));

            for (String var7 : var2.split("\n")) {
               if (var7 != null && !var7.trim().isEmpty()) {
                  if (Math.abs(var3 - lastExecutedLocalTick) < 1.0E-4F) {
                     executedTextCounter++;
                  } else {
                     lastExecutedLocalTick = var3;
                     executedTextCounter = 0;
                  }

                  float var8 = var3 + (float)executedTextCounter * 0.001F;
                  activeInstance.recordingChatClip.executedText.insert(var8, var7);
               }
            }
         }
      }
   }

   public static String toFormattedString(class_2561 var0) {
      if (var0 == null) {
         return "";
      } else {
         StringBuilder var1 = new StringBuilder();
         var0.method_27658((var1x, var2) -> {
            if (var1x != null) {
               if (var1x.method_10973() != null) {
                  class_124 var3 = class_124.method_533(var1x.method_10973().method_27721());
                  if (var3 != null) {
                     var1.append(var3.toString());
                  } else {
                     var1.append("§f");
                  }
               }

               if (var1x.method_10984()) {
                  var1.append("§l");
               }

               if (var1x.method_10966()) {
                  var1.append("§o");
               }

               if (var1x.method_10965()) {
                  var1.append("§n");
               }

               if (var1x.method_10986()) {
                  var1.append("§m");
               }

               if (var1x.method_10987()) {
                  var1.append("§k");
               }
            }

            var1.append(var2);
            return Optional.empty();
         }, class_2583.field_24360);
         return var1.toString();
      }
   }

   public void finish(ReplayKeyframesPovAccess var1, int var2) {
      if (this.recordingChatClip != null) {
         if (this.lastBarVisible != null && this.lastBarVisible) {
            float var4 = (float)(var2 - this.recordingChatClip.tick.get());
            this.recordValue(this.recordingChatClip.barVisible, false, var4, this.lastBarVisible);
            this.lastBarVisible = false;
            this.recordingChatClip.duration.set(Integer.valueOf(Math.max(this.recordingChatClip.duration.get(), (int)var4 + 1)));
         }

         this.recordingChatClip.duration.set(Integer.valueOf(Math.max(1, this.recordingChatClip.duration.get())));
         this.recordingChatClip = null;
      }

      RecordedHudData var3 = var1 != null ? var1.bbsPov$getHud() : null;
      if (var3 != null && this.lastBarVisible != null && this.lastBarVisible && class_310.method_1551().field_1755 == null) {
         var3.cursorVisible.insert((float)var2, false);
      }
   }

   public void record(ReplayKeyframesPovAccess var1, Recorder var2) {
      if (PovSettings.isBakeActions()) {
         if (!var2.hasNotStarted() && var2.tick >= 0) {
            activeInstance = this;
            currentRecorderTick = var2.tick;
            class_437 var4 = class_310.method_1551().field_1755;
            RecordedHudData var3 = var1 != null ? var1.bbsPov$getHud() : null;
            if (var4 instanceof class_408 var6) {
               if (this.recordingChatClip == null) {
                  this.recordingChatClip = (ChatPovActionClip)var1.bbsPov$getActions().add(PovActionType.CHAT, var2.tick, 1);
                  this.recordingChatClip.createDefaultKeyframes();
                  this.lastText = null;
                  this.lastBarVisible = null;
                  this.lastCursor = null;
                  this.lastSelStart = null;
                  this.lastSelEnd = null;
                  if (var3 != null) {
                     var3.cursorVisible.insert((float)var2.tick, true);
                  }
               }

               float var7 = (float)(var2.tick - this.recordingChatClip.tick.get());
               this.recordingChatClip.duration.set(Integer.valueOf(Math.max(1, (int)var7 + 1)));
               class_342 var8 = ((ChatScreenPovAccessor)var6).bbsPov$getChatField();
               if (var8 != null) {
                  String var9 = var8.method_1882();
                  int var10 = var8.method_1881();
                  int var11 = ((TextFieldWidgetPovAccessor)var8).bbsPov$getSelectionStart();
                  int var12 = ((TextFieldWidgetPovAccessor)var8).bbsPov$getSelectionEnd();
                  if (this.lastBarVisible == null || !this.lastBarVisible) {
                     this.recordValue(this.recordingChatClip.barVisible, true, var7, this.lastBarVisible);
                     this.lastBarVisible = true;
                     if (var3 != null) {
                        var3.cursorVisible.insert((float)var2.tick, true);
                     }
                  }

                  this.recordValue(this.recordingChatClip.text, var9, var7, this.lastText);
                  this.lastText = var9;
                  this.recordValue(this.recordingChatClip.cursorPos, var10, var7, this.lastCursor);
                  this.lastCursor = var10;
                  this.recordValue(this.recordingChatClip.selStart, var11, var7, this.lastSelStart);
                  this.lastSelStart = var11;
                  this.recordValue(this.recordingChatClip.selEnd, var12, var7, this.lastSelEnd);
                  this.lastSelEnd = var12;
                  int var13 = 0;
                  if (class_310.method_1551().field_1705 != null && class_310.method_1551().field_1705.method_1743() != null) {
                     var13 = ((ChatHudPovAccessor)class_310.method_1551().field_1705.method_1743()).bbsPov$getScrolledLines();
                  }

                  this.recordValue(this.recordingChatClip.chatScroll, var13, var7, this.lastScroll);
                  this.lastScroll = var13;
               }
            } else if (this.recordingChatClip != null && (this.lastBarVisible == null || this.lastBarVisible)) {
               float var14 = (float)(var2.tick - this.recordingChatClip.tick.get());
               this.recordValue(this.recordingChatClip.barVisible, false, var14, this.lastBarVisible);
               this.lastBarVisible = false;
               this.recordingChatClip.duration.set(Integer.valueOf(Math.max(this.recordingChatClip.duration.get(), (int)var14 + 1)));
               if (var3 != null && class_310.method_1551().field_1755 == null) {
                  var3.cursorVisible.insert((float)var2.tick, false);
               }
            }
         }
      }
   }

   public void sampleCursor(ReplayKeyframesPovAccess var1, Recorder var2, float var3) {
      if (this.recordingChatClip != null && !var2.hasNotStarted() && var2.tick >= 0) {
         class_437 var5 = class_310.method_1551().field_1755;
         if (var5 instanceof class_408) {
            RecordedHudData var4 = var1 != null ? var1.bbsPov$getHud() : null;
            if (var4 != null) {
               class_310 var7 = class_310.method_1551();
               double var8 = var7.field_1729.method_1603() * (double)var7.method_22683().method_4486() / (double)var7.method_22683().method_4480();
               double var10 = var7.field_1729.method_1604() * (double)var7.method_22683().method_4502() / (double)var7.method_22683().method_4507();
               double var12 = (double)var7.method_22683().method_4486() / 2.0;
               double var14 = (double)var7.method_22683().method_4502() / 2.0;
               float var16 = (float)((var8 - var12) / 2.0);
               float var17 = (float)((var14 - var10) / 2.0);
               float var18 = Math.max(0.0F, Math.min(1.0F, var3));
               float var19 = (float)var2.tick + var18;
               KeyframeChannel var20 = var4.cursorLayout;
               if (Float.isNaN(this.lastCursorKeyTick)) {
                  if (var20 != null && !var20.getKeyframes().isEmpty()) {
                     int var21 = var20.getKeyframes().size() - 1;
                     ((Keyframe)var20.getKeyframes().get(var21)).getInterpolation().setInterp(Interpolations.CONST);
                  }

                  var4.cursorVisible.insert(var19, true);
                  this.insertCursorKey(var20, var19, var16, var17);
                  this.lastRecordedCurTx = var16;
                  this.lastRecordedCurTy = var17;
                  this.lastCursorKeyTick = var19;
               } else if (var19 > this.lastCursorKeyTick + 0.35F
                  && (Math.abs(var16 - this.lastRecordedCurTx) > 0.03F || Math.abs(var17 - this.lastRecordedCurTy) > 0.03F)) {
                  if (var19 - this.lastCursorKeyTick > 0.8F) {
                     this.insertCursorKey(var20, var19 - 0.1F, this.lastRecordedCurTx, this.lastRecordedCurTy);
                  }

                  this.insertCursorKey(var20, var19, var16, var17);
                  this.lastRecordedCurTx = var16;
                  this.lastRecordedCurTy = var17;
                  this.lastCursorKeyTick = var19;
               }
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

   private <T> void recordValue(KeyframeChannel<T> var1, T var2, float var3, T var4) {
      if (var1.isEmpty() || !Objects.equals(var2, var4)) {
         var1.insert(var3, var2);
      }
   }
}

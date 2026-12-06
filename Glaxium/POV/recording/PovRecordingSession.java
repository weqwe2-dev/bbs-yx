package Glaxium.POV.recording;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.bossbar.recording.BossBarRecorder;
import Glaxium.POV.actions.camera.recording.CameraShakeRecorder;
import Glaxium.POV.actions.chat.editor.UIExecutedTextKeyframeFactory;
import Glaxium.POV.actions.chat.recording.ChatRecorder;
import Glaxium.POV.actions.clip.ChatPovActionClip;
import Glaxium.POV.actions.gui.recording.GuiRecorder;
import Glaxium.POV.actions.menu.recording.MenuRecorder;
import Glaxium.POV.actions.particle.recording.ParticleRecorder;
import Glaxium.POV.actions.screeneffect.recording.ScreenEffectRecorder;
import Glaxium.POV.actions.statuseffect.recording.StatusEffectRecorder;
import Glaxium.POV.actions.toast.recording.ToastRecorder;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class PovRecordingSession {
   private static PovRecordingSession current;
   private final Form recordingForm;
   private Film film;
   private int replayIndex;
   private int lastDispatchedTick = -1;
   private final GuiRecorder gui = new GuiRecorder();
   private final CameraShakeRecorder cameraShake = new CameraShakeRecorder();
   private final MenuRecorder menu = new MenuRecorder();
   private final ParticleRecorder particles = new ParticleRecorder();
   private final BossBarRecorder bossBars = new BossBarRecorder();
   private final ChatRecorder chat = new ChatRecorder();
   private final StatusEffectRecorder statusEffects = new StatusEffectRecorder();
   private final ScreenEffectRecorder screenEffects = new ScreenEffectRecorder();

   private PovRecordingSession(Form var1) {
      this.recordingForm = var1;
      this.gui.reset();
      this.cameraShake.reset();
      this.menu.reset();
      this.particles.reset();
      this.bossBars.reset();
      this.chat.reset();
      this.statusEffects.reset();
      this.screenEffects.reset();
   }

   public static PovRecordingSession start(Recorder var0, Film var1, Form var2, int var3, int var4) {
      PovRecordingSession var9 = new PovRecordingSession(var2);
      var9.film = var1;
      var9.replayIndex = var3;
      var9.lastDispatchedTick = var4 - 1;
      var9.particles.arm();
      current = var9;
      Replay var10 = null;
      if (var1 != null && var1.replays.getList().size() > var3) {
         var10 = var1.replays.getList().get(var3);
      }

      ReplayKeyframes var8 = var0.keyframes;
      ReplayKeyframesPovAccess var6;
      RecordedHudData var7;
      if (var0.keyframes instanceof ReplayKeyframesPovAccess && (var7 = (var6 = (ReplayKeyframesPovAccess)var8).bbsPov$getHud()) != null) {
         if (PovSettings.isBakeActions()) {
            var7.ensureStartRecordingBounds((float)var4, var10 != null ? var10.keyframes : null);
         } else {
            var7.cursorLayout.removeAll();
            var7.cursorVisible.removeAll();
            var7.cursorItem.removeAll();
         }
      }

      if (!PovSettings.isBakeAnyActions()) {
         ReplayKeyframes var12 = var0.keyframes;
         RecordedPovActions var5;
         if (var0.keyframes instanceof ReplayKeyframesPovAccess && (var5 = (var6 = (ReplayKeyframesPovAccess)var12).bbsPov$getActions()) != null) {
            var5.clearAll();
         }
      }

      return var9;
   }

   public void recordFrame(Recorder var1) {
      if (!var1.hasNotStarted() && var1.tick >= 0) {
         if (var1.keyframes instanceof ReplayKeyframesPovAccess var3) {
            int var4 = var1.tick;
            if (this.film != null && this.film.replays != null && var4 > this.lastDispatchedTick) {
               for (int var6 = Math.max(0, this.lastDispatchedTick + 1); var6 <= var4; var6++) {
                  dispatchExternalChatMessages(this.film, this.replayIndex, var6);
               }

               this.lastDispatchedTick = var4;
            }

            class_746 var5 = class_310.method_1551().field_1724;
            RecordedHudData var8 = var3.bbsPov$getHud();
            if (var5 != null && var8 != null) {
               var8.recording.record(var8, var1.tick, var5);
            }

            RecordedHandData var7 = var3.bbsPov$getHand();
            if (var5 != null && var7 != null) {
               var7.recording.record(var7, var1.tick, var5, this.recordingForm);
            }

            this.gui.record(var3, var1);
            this.cameraShake.record(var3, var1, var5);
            this.menu.record(var3, var1);
            this.particles.record(var3, var1, var5);
            this.bossBars.record(var3, var1);
            this.chat.record(var3, var1);
            this.statusEffects.record(var3, var1);
            this.screenEffects.record(var3, var1);
         }
      }
   }

   public static void dispatchExternalChatMessages(Film var0, int var1, int var2) {
      if (var0 != null && var0.replays != null) {
         class_310 var3 = class_310.method_1551();
         if (var3 != null && var3.field_1705 != null && var3.field_1705.method_1743() != null) {
            List var4 = var0.replays.getList();

            for (int var5 = 0; var5 < var4.size(); var5++) {
               Replay var9;
               if ((var5 != var1 || var1 < 0) && (var9 = (Replay)var4.get(var5)) != null) {
                  ReplayKeyframes var8 = var9.keyframes;
                  ReplayKeyframesPovAccess var6;
                  RecordedPovActions var7;
                  if (var9.keyframes instanceof ReplayKeyframesPovAccess && (var7 = (var6 = (ReplayKeyframesPovAccess)var8).bbsPov$getActions()) != null) {
                     int var10 = var9.looping.get();
                     int var11 = var10 > 0 ? var2 % var10 : var2;

                     for (ChatPovActionClip var13 : var7.getClips(ChatPovActionClip.class)) {
                        if (var13 != null && var13.executedText != null && !var13.executedText.isEmpty()) {
                           float var14 = (float)var13.tick.get().intValue();

                           for (Keyframe var16 : var13.executedText.getList()) {
                              if (var16 != null
                                 && var16.getValue() != null
                                 && !((String)var16.getValue()).trim().isEmpty()
                                 && (int)Math.floor((double)(var14 + var16.getTick())) == var11) {
                                 String var19 = UIExecutedTextKeyframeFactory.getRawText((String)var16.getValue()).replace("\r", "");

                                 for (String var23 : var19.split("\n")) {
                                    if (var23 != null && !var23.trim().isEmpty()) {
                                       try {
                                          ChatRecorder.setReplayingExternalMessage(true);
                                          var3.field_1705.method_1743().method_44811(class_2561.method_43470(var23), null, null);
                                       } finally {
                                          ChatRecorder.setReplayingExternalMessage(false);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void sampleCursor(float var0) {
      PovRecordingSession var1 = current;
      Recorder var2 = BBSModClient.getFilms().getRecorder();
      if (var1 != null && var2 != null && !var2.hasNotStarted() && var2.tick >= 0) {
         if (var2.keyframes instanceof ReplayKeyframesPovAccess var4) {
            var1.gui.sampleCursor(var4, var2, var0);
            var1.menu.sampleCursor(var4, var2, var0);
            var1.chat.sampleCursor(var4, var2, var0);
         }
      }
   }

   public void finish(Recorder var1) {
      try {
         if (var1.keyframes instanceof ReplayKeyframesPovAccess var3) {
            this.gui.finish(var3, var1.tick);
            this.cameraShake.finish(var3, var1.tick);
            this.menu.finish(var3, var1.tick);
            this.particles.finish(var1.tick);
            this.bossBars.finish(var3, var1.tick);
            this.chat.finish(var3, var1.tick);
            this.statusEffects.finish(var3, var1.tick);
            this.screenEffects.finish(var3, var1.tick);
            ToastRecorder.finish(var3, var1.tick);
            RecordedHudData var4 = var3.bbsPov$getHud();
            if (var4 != null) {
               var4.ensureEndRecordingBounds((float)var1.tick);
            }

            return;
         }
      } finally {
         if (current == this) {
            current = null;
         }
      }
   }

   public static PovRecordingSession getCurrent() {
      return current;
   }

   public Film getFilm() {
      return this.film;
   }

   public int getReplayIndex() {
      return this.replayIndex;
   }

   public Replay getReplay() {
      return this.film != null && this.film.replays != null && this.replayIndex >= 0 && this.film.replays.getList().size() > this.replayIndex
         ? this.film.replays.getList().get(this.replayIndex)
         : null;
   }
}

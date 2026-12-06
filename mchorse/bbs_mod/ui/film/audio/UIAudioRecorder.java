package mchorse.bbs_mod.ui.film.audio;

import java.io.File;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.audio.Wave;
import mchorse.bbs_mod.audio.wav.WaveWriter;
import mchorse.bbs_mod.camera.clips.misc.AudioClientClip;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIPromptOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.EventPropagation;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class UIAudioRecorder extends UIElement {
   private static String lastInput = "";
   private static final long COUNT_IN_MS = 1000L;
   private static final long HOLD_MS = 500L;
   private static final int HOLD_SQUARE = 60;
   private final OpenALRecorder recorder;
   private final UIFilmPanel filmPanel;
   private final int originCursor;
   private float volume;
   private float[][] waveform;
   private final long startTime = System.currentTimeMillis();
   private boolean recording;
   private boolean ended;
   private int holdButton = -1;
   private long holdStart;

   public UIAudioRecorder(UIFilmPanel filmPanel, OpenALRecorder recorder, int originCursor) {
      this.filmPanel = filmPanel;
      this.recorder = recorder;
      this.originCursor = originCursor;
      this.eventPropagataion(EventPropagation.BLOCK);
   }

   public static void addOption(UIFilmPanel filmPanel, ContextMenuManager menu) {
      UIContext context = filmPanel.getContext();
      String suggestion = suggestAudioName(filmPanel);
      String value = lastInput.isEmpty() ? suggestion : lastInput;
      menu.action(
         Icons.SOUND,
         UIKeys.CAMERA_TIMELINE_CONTEXT_RECORD_MICROPHONE,
         () -> {
            UIPromptOverlayPanel panel = new UIPromptOverlayPanel(
               UIKeys.CAMERA_TIMELINE_CONTEXT_RECORD_MICROPHONE_TITLE, UIKeys.CAMERA_TIMELINE_CONTEXT_RECORD_MICROPHONE_DESCRIPTION, t -> {
                  String newT = t.isEmpty() ? suggestion : t;
                  int origin = filmPanel.getCursor();
                  UIElement overlay = context.menu.overlay;
                  OpenALRecorder recorder = new OpenALRecorder(
                     wave -> class_310.method_1551().execute(() -> saveRecording(filmPanel, newT, value, origin, wave))
                  );
                  UIAudioRecorder audioRecorder = new UIAudioRecorder(filmPanel, recorder, origin);
                  audioRecorder.full(overlay);
                  audioRecorder.resize();
                  overlay.add(audioRecorder);
               }
            );
            panel.text.setText(value);
            panel.text.path();
            UIOverlay.addOverlay(context, panel);
         }
      );
   }

   private static String suggestAudioName(UIFilmPanel filmPanel) {
      Film film = filmPanel.getData();
      String base = film == null ? null : film.getId();
      if (base != null && !base.isEmpty()) {
         File folder = BBSMod.getAudioFolder();
         int number = 1;

         while (new File(folder, base + "/" + number + ".wav").exists()) {
            number++;
         }

         return base + "/" + number;
      } else {
         return StringUtils.createTimestampFilename();
      }
   }

   private static void saveRecording(UIFilmPanel filmPanel, String name, String defaultName, int tick, Wave wave) {
      try {
         File file = new File(BBSMod.getAudioFolder(), name + ".wav");
         Clips clips = filmPanel.cameraEditor.clips.getClips();
         AudioClientClip clip = new AudioClientClip();
         file.getParentFile().mkdirs();
         WaveWriter.write(file, wave);
         clip.audio.set(Link.assets("audio/" + name + ".wav"));
         clip.tick.set(Integer.valueOf(tick));
         clip.duration.set(Integer.valueOf((int)(wave.getDuration() * 20.0F)));
         clip.layer.set(Integer.valueOf(clips.getTopLayer() + 1));
         clips.addClip(clip);
         filmPanel.cameraEditor.clips.clearSelection();
         filmPanel.cameraEditor.clips.pickClip(clip);
         lastInput = name.equals(defaultName) ? "" : name;
      } catch (Exception var8) {
      }
   }

   private void startRecording() {
      this.recording = true;
      new Thread(this.recorder, "BBS microphone recorder").start();
      if (!this.filmPanel.isRunning()) {
         this.filmPanel.togglePlayback();
      }
   }

   private void end(UIContext context, boolean cancel) {
      if (!this.ended) {
         this.ended = true;
         if (this.recording && !cancel) {
            this.recorder.stop();
         } else {
            this.recorder.cancel();
         }

         if (this.filmPanel.isRunning()) {
            this.filmPanel.togglePlayback();
         }

         this.filmPanel.setCursor(this.originCursor);
         context.render.postRunnable(this::removeFromParent);
      }
   }

   @Override
   protected boolean subMouseClicked(UIContext context) {
      if (this.ended || context.mouseButton != 0 && context.mouseButton != 1) {
         return super.subMouseClicked(context);
      } else {
         this.holdButton = context.mouseButton;
         this.holdStart = System.currentTimeMillis();
         return true;
      }
   }

   @Override
   protected boolean subKeyPressed(UIContext context) {
      if (context.isPressed(256)) {
         this.end(context, true);
         return true;
      } else {
         return super.subKeyPressed(context);
      }
   }

   private void renderHold(UIContext context) {
      if (!Window.isMouseButtonPressed(this.holdButton)) {
         this.holdButton = -1;
      } else {
         float progress = Math.min(1.0F, (float)(System.currentTimeMillis() - this.holdStart) / 500.0F);
         int color = this.holdButton == 1 ? 16728153 : 5888320;
         int cx = context.mouseX;
         int cy = context.mouseY;
         int half = 30;
         int fill = (int)((float)half * progress);
         context.batcher.box((float)(cx - half), (float)(cy - half), (float)(cx + half), (float)(cy + half), -2013265920 | color);
         context.batcher.box((float)(cx - fill), (float)(cy - fill), (float)(cx + fill), (float)(cy + fill), 0xFF000000 | color);
         if (progress >= 1.0F) {
            boolean cancel = this.holdButton == 1;
            this.holdButton = -1;
            this.end(context, cancel);
         }
      }
   }

   @Override
   public void render(UIContext context) {
      long elapsed = System.currentTimeMillis() - this.startTime;
      if (!this.recording && !this.ended && elapsed >= 1000L) {
         this.startRecording();
      }

      context.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -2013265920);
      if (this.recording) {
         this.renderRecording(context);
      } else {
         this.renderCountdown(context, elapsed);
      }

      if (this.holdButton != -1) {
         this.renderHold(context);
      }

      super.render(context);
   }

   private void renderCountdown(UIContext context, long elapsed) {
      float remaining = Math.max(0.0F, (float)(1000L - elapsed) / 1000.0F);
      String label = UIKeys.CAMERA_TIMELINE_CONTEXT_RECORD_MICROPHONE_COUNTDOWN.format(remaining).get();
      int x = this.area.mx();
      int y = this.area.my();
      int w = context.batcher.getFont().getWidth(label);
      context.batcher
         .icon(Icons.SPHERE, Colors.setA(16728153, 0.5F), (float)(x - w / 2 - 12), (float)(y + context.batcher.getFont().getHeight() / 2), 0.5F, 0.5F);
      context.batcher.textShadow(label, (float)(x - w / 2), (float)y);
   }

   private void renderRecording(UIContext context) {
      this.volume = Lerps.lerp(this.volume, Interpolations.CUBIC_OUT.interpolate(0.0F, 1.0F, this.recorder.getVolume()), 0.5F);
      String label = UIKeys.CAMERA_TIMELINE_CONTEXT_RECORD_MICROPHONE_LABEL.format((float)this.recorder.getTime() / 1000.0F).get();
      int x = this.area.mx();
      int y = this.area.my();
      int w = context.batcher.getFont().getWidth(label);
      double volume = (double)Interpolations.EXP_OUT.interpolate(0.0F, 1.0F, this.volume);
      context.batcher.icon(Icons.SPHERE, -49063, (float)(x - w / 2 - 12), (float)(y + context.batcher.getFont().getHeight() / 2), 0.5F, 0.5F);
      context.batcher.textShadow(label, (float)(x - w / 2), (float)y);
      label = UIKeys.CAMERA_TIMELINE_CONTEXT_RECORD_MICROPHONE_SUBLABEL.get();
      w = context.batcher.getFont().getWidth(label);
      context.batcher.textShadow(label, (float)(x - w / 2), (float)this.area.y(0.75F));
      x -= w / 2;
      context.batcher.box((float)x, (float)(y + 16), (float)(x + w), (float)(y + 20), -16777216);
      context.batcher.box((float)x, (float)(y + 16), (float)(x + (int)((double)w * volume)), (float)(y + 20), -1);
      this.renderWaveform(context, x, y + 24, w, 28);
   }

   private void renderWaveform(UIContext context, int x, int top, int w, int h) {
      if (w > 0) {
         this.waveform = this.recorder.getWaveform(this.waveform);
         float[] peak = this.waveform[0];
         float[] average = this.waveform[1];
         int n = peak.length;
         int mid = top + h / 2;
         int half = h / 2;
         int averageColor = Colors.mulRGB(-1, 0.8F);
         context.batcher.box((float)x, (float)top, (float)(x + w), (float)(top + h), -2013265920);

         for (int px = 0; px < w; px++) {
            int idx = Math.min(n - 1, (int)((float)px / (float)w * (float)n));
            int cx = x + px;
            int peakAmp = (int)(Interpolations.EXP_OUT.interpolate(0.0F, 1.0F, Math.min(1.0F, peak[idx])) * (float)half);
            int avgAmp = (int)(Interpolations.EXP_OUT.interpolate(0.0F, 1.0F, Math.min(1.0F, average[idx])) * (float)half);
            context.batcher.box((float)cx, (float)(mid - peakAmp), (float)(cx + 1), (float)(mid + peakAmp + 1), -1);
            context.batcher.box((float)cx, (float)(mid - avgAmp), (float)(cx + 1), (float)(mid + avgAmp + 1), averageColor);
         }
      }
   }
}

package mchorse.bbs_mod.camera.controller;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.utils.clips.Clip;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RunnerCameraController extends CameraWorkCameraController {
   public int ticks;
   private float cursorFraction;
   private float lastTransition;
   private Position manual;
   private UIFilmPanel panel;
   private Consumer<Boolean> callback;

   public RunnerCameraController(UIFilmPanel panel, Consumer<Boolean> callback) {
      this.panel = panel;
      this.callback = callback;
      this.context.playing = false;
   }

   public boolean isRunning() {
      return this.context.playing;
   }

   public void setPlaying(boolean playing) {
      if (this.context.playing && !playing) {
         this.cursorFraction = BBSSettings.editorSnapToTicks.get() ? 0.0F : this.getTransition(this.lastTransition);
      }

      this.context.playing = playing;
      if (this.callback != null) {
         this.callback.accept(this.context.playing);
      }
   }

   public void toggle(int ticks) {
      if (ticks != this.ticks) {
         this.setCursor((float)ticks);
      }

      this.setPlaying(!this.context.playing);
   }

   public void setCursor(float tick) {
      tick = Math.max(0.0F, tick);
      this.ticks = (int)tick;
      this.cursorFraction = tick - (float)this.ticks;
      this.lastTransition = this.cursorFraction;
   }

   public float getTransition(float transition) {
      return this.context.playing ? Math.max(this.cursorFraction, transition) : this.cursorFraction;
   }

   public float getCursor(float transition) {
      return (float)this.ticks + this.getTransition(transition);
   }

   public void setManual(Position manual) {
      this.manual = manual;
   }

   @Override
   public void update() {
      if (this.context.playing && this.manual == null) {
         if (this.context.clips == null) {
            this.setPlaying(false);
            return;
         }

         this.ticks++;
         this.cursorFraction = 0.0F;
         this.lastTransition = 0.0F;
         if (this.ticks >= this.context.clips.calculateDuration()) {
            this.setPlaying(false);
         }
      }
   }

   @Override
   protected void applyEditedClipEnd(int ticks) {
      if (!this.context.playing && this.cursorFraction == 0.0F) {
         Clip clip = this.panel.cameraEditor.getClip();
         if (clip instanceof CameraClip cameraClip && ticks == clip.tick.get() + clip.duration.get()) {
            cameraClip.applyLast(this.context, this.position);
         }
      }
   }

   @Override
   public void setup(Camera camera, float transition) {
      this.lastTransition = transition;
      if (this.manual != null) {
         this.manual.apply(camera);
      } else if (this.context.clips != null) {
         boolean free = this.panel.getController().getPovMode() == 1;
         this.apply(free ? null : camera, this.ticks, this.getTransition(transition));
      }

      this.panel.getController().handleCamera(camera, transition);
   }
}

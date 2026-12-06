package mchorse.bbs_mod.film;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.audio.AudioRenderer;
import mchorse.bbs_mod.camera.clips.misc.AudioClip;
import mchorse.bbs_mod.camera.controller.PlayCameraController;
import mchorse.bbs_mod.camera.controller.RunnerCameraController;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.ui.ContentType;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.PlayerUtils;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_310;
import org.joml.Vector3d;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class Films {
   private static final int TELEPORT_GRACE = 6;
   private List<BaseFilmController> controllers = new ArrayList<>();
   private Recorder recorder;
   public Map<String, Map<String, Integer>> actors = new HashMap<>();
   private Set<Integer> drawnActors = new HashSet<>();
   private Set<Integer> drawingActors = new HashSet<>();

   public static void playFilm(String filmId, boolean withCamera) {
      if (ClientNetwork.isIsBBSModOnServer()) {
         ClientNetwork.sendToggleFilm(filmId, withCamera);
      } else if (BBSModClient.getFilms().has(filmId)) {
         stopFilm(filmId);
      } else {
         ContentType.FILMS.getRepository().load(filmId, data -> class_310.method_1551().execute(() -> playFilm((Film)data, withCamera)));
      }
   }

   public static void playFilm(Film film, boolean withCamera) {
      FirstPersonFilmController filmController = new FirstPersonFilmController(film);
      if (withCamera && !film.hasFirstPerson()) {
         PlayCameraController controller = new PlayCameraController(film.camera);
         controller.getContext().entities.putAll(filmController.getEntities());
         BBSModClient.getCameraController().add(controller);
      }

      BBSModClient.getFilms().add(filmController);
   }

   public static void pauseFilm(String filmId) {
      if (ClientNetwork.isIsBBSModOnServer()) {
         ClientNetwork.sendPauseFilm(filmId);
      } else if (BBSModClient.getFilms().has(filmId)) {
         togglePauseFilm(filmId);
      }
   }

   public static void togglePauseFilm(String filmId) {
      BaseFilmController controller = BBSModClient.getFilms().getController(filmId);
      if (controller != null) {
         controller.togglePause();
      }
   }

   public static void stopFilm(String filmId) {
      Film film = BBSModClient.getFilms().remove(filmId);
      if (film != null
         && BBSModClient.getCameraController().getCurrent() instanceof PlayCameraController play
         && play.getContext().clips == film.camera
         && BBSModClient.getCameraController().remove(play) instanceof RunnerCameraController controller) {
         controller.getContext().shutdown();
      }
   }

   public BaseFilmController getController(String filmId) {
      for (BaseFilmController controller : this.controllers) {
         if (controller.film.getId().equals(filmId)) {
            return controller;
         }
      }

      return null;
   }

   public List<BaseFilmController> getControllers() {
      return Collections.unmodifiableList(this.controllers);
   }

   public Recorder getRecorder() {
      return this.recorder;
   }

   public void startRecording(Film film, int replayId, int tick) {
      this.startRecording(film, replayId, tick, false);
   }

   public void startRecording(Film film, int replayId, int tick, boolean onMark) {
      Morph morph = Morph.getMorph(class_310.method_1551().field_1724);
      Replay replay = CollectionUtils.getSafe(film.replays.getList(), replayId);
      this.recorder = new Recorder(film, morph == null ? null : morph.getForm(), replayId, tick);
      Vector3d mark = onMark && replay != null && BBSSettings.recordingTeleport.get() ? PlayerUtils.teleportToReplay(replay, tick) : null;
      if (mark != null) {
         this.recorder.countdown = Math.max(this.recorder.countdown, 6);
         this.recorder.awaitMark(mark);
      }

      if (ClientNetwork.isIsBBSModOnServer()) {
         ClientNetwork.sendActionRecording(film.getId(), replayId, this.recorder.getTick(), this.recorder.countdown, true);
      }

      if (replay != null) {
         ClientNetwork.sendPlayerForm(replay.form.get());
      }
   }

   public Recorder stopRecording() {
      Recorder recorder = this.recorder;
      this.recorder = null;
      if (recorder != null) {
         for (KeyframeChannel<?> channel : recorder.keyframes.getChannels()) {
            channel.simplify();
         }

         for (Recorder.RecordedMob mob : recorder.mobs) {
            for (KeyframeChannel<?> channel : mob.keyframes.getChannels()) {
               channel.simplify();
            }
         }

         if (ClientNetwork.isIsBBSModOnServer()) {
            ClientNetwork.sendActionRecording(recorder.film.getId(), recorder.exception, recorder.initialTick, 0, false);
         }

         recorder.shutdown();
      }

      return recorder;
   }

   public void add(BaseFilmController controller) {
      this.controllers.add(controller);
   }

   public void freeze(Film film, int tick, boolean animated) {
      this.unfreeze(film.getId());
      this.controllers.add(new FrozenFilmController(film, tick, animated));
   }

   public void unfreeze(String filmId) {
      this.controllers.removeIf(controller -> {
         boolean frozen = controller instanceof FrozenFilmController && controller.film.getId().equals(filmId);
         if (frozen) {
            controller.shutdown();
         }

         return frozen;
      });
   }

   public boolean has(String filmId) {
      for (BaseFilmController controller : this.controllers) {
         if (controller.film.getId().equals(filmId)) {
            return true;
         }
      }

      return false;
   }

   public Film remove(String id) {
      Iterator<BaseFilmController> it = this.controllers.iterator();
      this.actors.remove(id);

      while (it.hasNext()) {
         BaseFilmController next = it.next();
         if (next.film.getId().equals(id)) {
            next.shutdown();
            it.remove();
            return next.film;
         }
      }

      return null;
   }

   public void updateActors(String filmId, Map<String, Integer> actors, boolean merge) {
      if (merge) {
         this.actors.computeIfAbsent(filmId, key -> new HashMap<>()).putAll(actors);
      } else {
         this.actors.put(filmId, new HashMap<>(actors));
      }
   }

   public Map<String, Integer> getActors(String filmId) {
      return this.actors.get(filmId);
   }

   public void markActorDrawn(int entityId) {
      this.drawingActors.add(entityId);
   }

   public boolean isActorDrawn(int entityId) {
      return this.drawnActors.contains(entityId);
   }

   public void startRenderFrame(float transition) {
      Set<Integer> drawn = this.drawnActors;
      this.drawnActors = this.drawingActors;
      this.drawingActors = drawn;
      this.drawingActors.clear();
      if (this.recorder != null) {
         this.recorder.startRenderFrame(transition);
      }

      for (BaseFilmController controller : this.controllers) {
         controller.startRenderFrame(transition);
      }
   }

   public void update() {
      this.controllers.removeIf(film -> {
         film.update();
         if (film.hasFinished()) {
            film.shutdown();
         }

         return film.hasFinished();
      });
      if (this.recorder != null) {
         this.recorder.update();
      }
   }

   public void updateEndWorld() {
      for (BaseFilmController controller : this.controllers) {
         controller.updateEndWorld();
      }
   }

   public void render(WorldRenderContext context) {
      RenderSystem.enableDepthTest();

      for (BaseFilmController controller : this.controllers) {
         controller.render(context);
      }

      if (this.recorder != null) {
         this.recorder.render(context);
      }

      RenderSystem.disableDepthTest();
   }

   public void renderHud(Batcher2D batcher2D, float tickDelta) {
      Recorder recorder = BBSModClient.getFilms().getRecorder();
      if (recorder != null && BBSSettings.recordingOverlays.get()) {
         String label = recorder.hasNotStarted()
            ? String.valueOf(TimeUtils.toSeconds((float)recorder.countdown))
            : UIKeys.FILM_RECORDING.format(recorder.getTick()).get();
         int x = 5;
         int y = 5;
         int w = batcher2D.getFont().getWidth(label);
         batcher2D.box((float)x, (float)y, (float)(x + 18 + w + 3), (float)(y + 16), -2013265920);
         batcher2D.icon(Icons.SPHERE, -49063, (float)x, (float)y);
         batcher2D.textShadow(label, (float)(x + 18), (float)(y + 4));
         if (BBSSettings.audioWaveformVisibleInPreview.get()) {
            List<AudioClip> audioClips = new ArrayList<>();

            for (Clip clip : recorder.film.camera.get()) {
               if (clip instanceof AudioClip) {
                  audioClips.add((AudioClip)clip);
               }
            }

            int sw = class_310.method_1551().method_22683().method_4486();
            int sh = class_310.method_1551().method_22683().method_4502();
            w = (int)((float)sw * BBSSettings.audioWaveformWidth.get());
            x = sw / 2 - w / 2;
            y = sh / 2 + 100;
            int barH = BBSSettings.audioWaveformHeight.get();
            float playTick = (float)recorder.getTick() + tickDelta;
            if (BBSSettings.audioWaveformPreviewCombined.get()) {
               AudioRenderer.renderPreviewCombined(batcher2D, audioClips, playTick, x, y, w, barH, sw, sh);
            } else {
               AudioRenderer.renderAll(batcher2D, audioClips, playTick, x, y, w, barH, sw, sh);
            }
         }
      }
   }

   public void reset() {
      Set<BaseFilmController> closing = Collections.newSetFromMap(new IdentityHashMap<>());
      closing.addAll(this.controllers);
      if (this.recorder != null) {
         closing.add(this.recorder);
      }

      this.controllers.clear();
      this.actors.clear();
      this.recorder = null;

      for (BaseFilmController controller : closing) {
         try {
            controller.shutdown();
         } catch (RuntimeException var5) {
            LoggerFactory.getLogger(Films.class).error("Failed to close film controller", var5);
         }
      }
   }
}

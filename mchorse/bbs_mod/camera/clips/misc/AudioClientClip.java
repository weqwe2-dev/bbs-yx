package mchorse.bbs_mod.camera.clips.misc;

import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.audio.SoundPlayer;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AudioClientClip extends AudioClip {
   public static Map<Object, AudioClientClip.Playback> getPlayback(ClipContext context) {
      return context.clipData.get("audio", ConcurrentHashMap::new);
   }

   public static void manageSounds(ClipContext context) {
      Map<Object, AudioClientClip.Playback> playback = getPlayback(context);
      boolean muteFilmAudioDuringVideoCapture = BBSSettings.videoMuteAudioWhileRender.get() && BBSModClient.getVideoRecorder().isRecording();

      for (Entry<Object, AudioClientClip.Playback> entry : playback.entrySet()) {
         AudioClientClip.Playback state = entry.getValue();
         float tickTime = state.seconds;
         SoundPlayer player = BBSModClient.getSounds().playUnique(entry.getKey(), state.link);
         if (player != null) {
            player.setVolume(muteFilmAudioDuringVideoCapture ? 0.0F : state.gain);
            if (!(tickTime < 0.0F) && !(tickTime >= player.getBuffer().getDuration())) {
               float time = player.getPlaybackPosition();
               float diff = Math.abs(tickTime - time);
               if (context.playing && !player.isPlaying()) {
                  player.play();
               } else if (!context.playing && player.isPlaying()) {
                  player.pause();
               }

               if (diff > 0.05F) {
                  player.setPlaybackPosition(tickTime);
               }
            } else if (player.isPlaying()) {
               player.pause();
            }
         }
      }
   }

   @Override
   public boolean isGlobal() {
      return true;
   }

   @Override
   public void shutdown(ClipContext context) {
      BBSModClient.getSounds().stopOwned(this);
   }

   public static void scheduleAudio(ClipContext context, AudioClip clip, float gain) {
      scheduleAudio(context, clip, gain, 0.0F);
   }

   public static void scheduleAudio(ClipContext context, AudioClip clip, float gain, float loopSeconds) {
      Link link = clip.audio.get();
      if (link != null) {
         SoundPlayer player = BBSModClient.getSounds().playUnique(clip, link);
         if (player == null) {
            return;
         }

         float tickTime = ((float)context.relativeTick + context.transition) / 20.0F;
         Map<Object, AudioClientClip.Playback> playback = getPlayback(context);
         if (context.relativeTick < clip.duration.get() && !(tickTime < 0.0F)) {
            float position = TimeUtils.toSeconds((float)clip.offset.get().intValue()) + tickTime;
            if (loopSeconds > 0.0F) {
               position %= loopSeconds;
               if (position < 0.0F) {
                  position += loopSeconds;
               }
            }

            playback.put(clip, new AudioClientClip.Playback(link, position, gain));
         } else {
            playback.putIfAbsent(clip, new AudioClientClip.Playback(link, -1.0F, gain));
         }
      }
   }

   @Override
   protected void applyClip(ClipContext context, Position position) {
      scheduleAudio(context, this, this.volume.get());
   }

   @Override
   protected Clip create() {
      return new AudioClientClip();
   }

   @Environment(EnvType.CLIENT)
   static final class Playback {
      final Link link;
      final float seconds;
      final float gain;

      Playback(Link link, float seconds, float gain) {
         this.link = link;
         this.seconds = seconds;
         this.gain = gain;
      }
   }
}

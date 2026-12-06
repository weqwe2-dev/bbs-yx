package mchorse.bbs_mod.camera.clips.misc;

import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.video.VideoPlayer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VideoClientClip extends VideoClip {
   @Override
   public boolean isGlobal() {
      return true;
   }

   @Override
   public void shutdown(ClipContext context) {
      BBSModClient.getSounds().stopOwned(this);
      BBSModClient.getVideos().release(this.overlay);
   }

   @Override
   protected void applyClip(ClipContext context, Position position) {
      Link link = this.audio.get();
      if (link != null) {
         float factor = this.envelope.factorEnabled(this.duration.get(), (float)context.relativeTick + context.transition);
         float tickTime = ((float)context.relativeTick + context.transition) / 20.0F;
         boolean inside = tickTime >= 0.0F && context.relativeTick < this.duration.get();
         float loopSeconds = 0.0F;
         if (this.loop.get() && inside) {
            VideoPlayer player = BBSModClient.getVideos().getPlayer(this.overlay, link);
            if (player != null && player.isValid()) {
               loopSeconds = player.getDuration();
            }
         }

         AudioClientClip.scheduleAudio(context, this, this.volume.get() * factor, loopSeconds);
         if (inside) {
            List<ImageOverlay> images = ImageClip.getImages(context);
            int color = Colors.setA(this.color.get(), factor * Colors.getA(this.color.get()));
            float seconds = TimeUtils.toSeconds((float)this.offset.get().intValue()) + tickTime;
            if (loopSeconds > 0.0F) {
               seconds %= loopSeconds;
               if (seconds < 0.0F) {
                  seconds += loopSeconds;
               }
            }

            this.overlay.update(null, this.placement.get(), color, this.fullscreen.get(), this.smooth.get());
            this.overlay.updateTransform(this.transform.get(), factor);
            this.overlay.updateVideo(link, seconds);
            images.add(this.overlay);
         }
      }
   }

   @Override
   protected Clip create() {
      return new VideoClientClip();
   }
}

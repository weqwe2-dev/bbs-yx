package mchorse.bbs_mod.ui.film.clips.renderer;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.audio.SoundBuffer;
import mchorse.bbs_mod.camera.clips.misc.AudioClip;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.film.UIClips;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIAudioClipRenderer extends UIClipRenderer<AudioClip> {
   protected void renderBackground(UIContext context, int color, AudioClip clip, Area area, boolean selected, boolean current) {
      Link link = clip.audio.get();
      if (link != null) {
         SoundBuffer player = BBSModClient.getSounds().get(link, true);
         if (player != null && player.getWaveform() != null) {
            int offset = clip.offset.get();
            context.batcher.box((float)area.x, (float)area.y, (float)area.ex(), (float)area.ey(), Colors.mulRGB(color, 0.6F));
            player.getWaveform()
               .render(
                  context.batcher,
                  -1,
                  area.x,
                  area.y,
                  area.w,
                  area.h,
                  TimeUtils.toSeconds((float)offset),
                  TimeUtils.toSeconds((float)(offset + clip.duration.get()))
               );
            return;
         }
      }

      super.renderBackground(context, color, clip, area, selected, current);
   }

   public String getDefaultLabel(UIClips clips, AudioClip clip) {
      Link link = clip.audio.get();
      if (link != null) {
         String name = StringUtils.fileName(link.path);
         if (!name.isEmpty()) {
            return name;
         }
      }

      return super.getDefaultLabel(clips, clip);
   }
}

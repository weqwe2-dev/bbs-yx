package mchorse.bbs_mod.forms.renderers;

import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.forms.forms.VideoForm;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.video.VideoPlayer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VideoFormRenderer extends BillboardFormRenderer<VideoForm> {
   private final Object uiPlayerKey = new Object();
   private float seconds;
   private boolean still;

   public VideoFormRenderer(VideoForm form) {
      super(form);
   }

   @Override
   public void render3D(FormRenderingContext context) {
      VideoForm form = this.form;
      int age = context.entity == null ? 0 : context.entity.getAge();
      this.seconds = ((float)age + context.getTransition()) / 20.0F + form.videoOffset.get();
      this.still = false;
      super.render3D(context);
   }

   @Override
   public void renderInUI(UIContext context, int x1, int y1, int x2, int y2) {
      this.seconds = this.form.videoOffset.get();
      this.still = true;
      super.renderInUI(context, x1, y1, x2, y2);
      if (this.getTexture() == null) {
         int size = 32;
         context.batcher.scaledIcon(Icons.VIDEO_CAMERA, -1, (float)((x1 + x2 - size) / 2), (float)((y1 + y2 - size) / 2), (float)size);
      }
   }

   @Override
   protected Texture getTexture() {
      VideoForm form = this.form;
      Link link = form.video.get();
      if (link == null) {
         return null;
      } else {
         VideoPlayer player = BBSModClient.getVideos().getPlayer(this.still ? this.uiPlayerKey : this, link);
         if (player == null) {
            return null;
         } else {
            float time = this.seconds;
            if (form.loop.get() && player.getDuration() > 0.0F) {
               time %= player.getDuration();
               if (time < 0.0F) {
                  time += player.getDuration();
               }
            }

            Texture texture = player.getFrame(time);
            if (texture != null && this.still) {
               player.stop();
            }

            return texture;
         }
      }
   }
}

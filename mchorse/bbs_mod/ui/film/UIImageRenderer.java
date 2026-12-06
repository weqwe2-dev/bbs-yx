package mchorse.bbs_mod.ui.film;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.camera.clips.misc.ImageOverlay;
import mchorse.bbs_mod.camera.clips.misc.VideoOverlay;
import mchorse.bbs_mod.camera.data.Placement;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.pose.Transform;
import mchorse.bbs_mod.video.VideoPlayer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_8251;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class UIImageRenderer {
   public static float getUnitWidth() {
      class_276 fb = class_310.method_1551().method_1522();
      return (float)fb.field_1482 * 1080.0F / (float)fb.field_1481;
   }

   public static void renderImages(class_4587 stack, Batcher2D batcher, List<ImageOverlay> images) {
      if (!images.isEmpty()) {
         float width = getUnitWidth();
         float height = 1080.0F;
         Matrix4f cache = new Matrix4f(RenderSystem.getProjectionMatrix());
         RenderSystem.setProjectionMatrix(new Matrix4f().ortho(0.0F, width, height, 0.0F, -100.0F, 100.0F), class_8251.field_43361);
         RenderSystem.depthFunc(519);
         RenderSystem.disableCull();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();

         for (ImageOverlay image : images) {
            float alpha = Colors.getA(image.color);
            if (!(alpha <= 0.0F)) {
               Texture texture;
               if (image instanceof VideoOverlay) {
                  VideoOverlay video = (VideoOverlay)image;
                  VideoPlayer player = video.video == null ? null : BBSModClient.getVideos().getPlayer(video, video.video);
                  texture = player == null ? null : player.getFrame(video.seconds);
                  if (texture == null) {
                     continue;
                  }
               } else {
                  if (image.texture == null || !BBSModClient.getTextures().has(image.texture)) {
                     continue;
                  }

                  texture = BBSModClient.getTextures().getTexture(image.texture);
                  if (texture == BBSModClient.getTextures().getError()) {
                     continue;
                  }
               }

               texture.bind();
               texture.setFilter(image.smooth ? 9729 : 9728);
               texture.setWrap(33071);
               Placement placement = image.placement;
               float h;
               float x;
               float y;
               float anchorX;
               float anchorY;
               float w;
               if (image.fullscreen) {
                  w = width;
                  h = height;
                  x = width / 2.0F;
                  y = height / 2.0F;
                  anchorX = 0.5F;
                  anchorY = 0.5F;
               } else {
                  w = (float)texture.width * placement.scaleX;
                  h = (float)texture.height * placement.scaleY;
                  x = width * placement.windowX + placement.offsetX;
                  y = height * placement.windowY + placement.offsetY;
                  anchorX = placement.anchorX;
                  anchorY = placement.anchorY;
               }

               image.box.set(x - w * anchorX, y - h * anchorY, w, h, width);
               Transform transform = new Transform();
               transform.lerp(image.transform, 1.0F - image.factor);
               stack.method_22903();
               stack.method_46416(x, y, 0.0F);
               MatrixStackUtils.applyTransform(stack, transform);
               batcher.texturedBox(
                  texture,
                  image.color,
                  -w * anchorX,
                  -h * anchorY,
                  w,
                  h,
                  0.0F,
                  0.0F,
                  (float)texture.width,
                  (float)texture.height,
                  texture.width,
                  texture.height
               );
               stack.method_22909();
            }
         }

         RenderSystem.setProjectionMatrix(cache, class_8251.field_43361);
         RenderSystem.enableCull();
      }
   }
}

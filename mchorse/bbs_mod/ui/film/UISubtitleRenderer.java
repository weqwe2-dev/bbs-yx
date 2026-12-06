package mchorse.bbs_mod.ui.film;

import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.camera.clips.misc.Subtitle;
import mchorse.bbs_mod.camera.data.Placement;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.graphics.Framebuffer;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.utils.MatrixStackUtils;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_276;
import net.minecraft.class_284;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_5944;
import net.minecraft.class_8251;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class UISubtitleRenderer {
   private static Framebuffer getTextFramebuffer() {
      return BBSModClient.getFramebuffers().getFramebuffer(Link.bbs("camera_subtitles"), f -> {
         Texture texture = BBSModClient.getTextures().createTexture(Link.bbs("test"));
         texture.setFilter(9728);
         texture.setWrap(33071);
         f.deleteTextures();
         f.attach(texture, 36064);
         f.unbind();
      });
   }

   public static void renderSubtitles(class_4587 stack, Batcher2D batcher, List<Subtitle> subtitles) {
      if (!subtitles.isEmpty()) {
         class_5944 program = BBSShaders.getSubtitlesProgram();
         class_284 blur = program.method_34582("Blur");
         class_284 textureSize = program.method_34582("TextureSize");
         Supplier<class_5944> supplier = () -> program;
         class_276 fb = class_310.method_1551().method_1522();
         float width = UIImageRenderer.getUnitWidth();
         float height = 1080.0F;
         Matrix4f cache = new Matrix4f(RenderSystem.getProjectionMatrix());
         Framebuffer framebuffer = getTextFramebuffer();
         Texture texture = framebuffer.getMainTexture();
         Matrix4f ortho = new Matrix4f().ortho(0.0F, width, height, 0.0F, -100.0F, 100.0F);
         RenderSystem.depthFunc(519);
         RenderSystem.disableCull();

         for (Subtitle subtitle : subtitles) {
            float alpha = Colors.getA(subtitle.color);
            if (!(alpha <= 0.0F)) {
               String label = StringUtils.processColoredText(subtitle.label);
               FontRenderer font = BBSModClient.getFonts().get(subtitle.font, subtitle.fontSize, subtitle.placement.scaleX);
               if (font == null) {
                  font = Batcher2D.getDefaultTextRenderer();
               }

               int lineHeight = subtitle.lineHeight > 0 ? subtitle.lineHeight : font.getLineHeight();
               Placement placement = subtitle.placement;
               int w = 0;
               int h = 0;
               float x = width * placement.windowX + placement.offsetX;
               float y = height * placement.windowY + placement.offsetY;
               float scaleX = placement.scaleX;
               float scaleY = placement.scaleY;
               int subColor = subtitle.color;
               List<String> strings = subtitle.maxWidth <= 10 ? Arrays.asList(label) : font.wrap(label, subtitle.maxWidth);

               for (String string : strings) {
                  w = Math.max(w, font.getWidth(string.trim()));
               }

               h = (strings.size() - 1) * lineHeight + font.getHeight();
               Texture imgTex = null;
               float gap = 6.0F;
               float imgW = 0.0F;
               float imgH = 0.0F;
               if (subtitle.image != null && BBSModClient.getTextures().has(subtitle.image)) {
                  imgTex = BBSModClient.getTextures().getTexture(subtitle.image);
                  if (imgTex != BBSModClient.getTextures().getError()) {
                     imgH = (float)lineHeight * subtitle.imageScale;
                     if (imgH <= 0.0F) {
                        imgH = 0.0F;
                     }

                     if (imgTex.height > 0) {
                        imgW = (float)imgTex.width * (imgH / (float)imgTex.height);
                     }
                  }
               }

               float contentW = (float)w + (imgTex != null && imgH > 0.0F ? gap + imgW : 0.0F);
               float contentH = Math.max((float)h, imgH);
               int fw = (int)((contentW + 10.0F) * scaleX);
               int fh = (int)((contentH + 10.0F) * scaleY);
               RenderSystem.setProjectionMatrix(new Matrix4f().ortho(0.0F, contentW + 10.0F, 0.0F, contentH + 10.0F, -100.0F, 100.0F), class_8251.field_43361);
               framebuffer.resize(fw, fh);
               framebuffer.applyClear();
               float baseX = 5.0F;
               float baseY = 5.0F;
               float textLeft = baseX + (imgTex != null && imgH > 0.0F && !subtitle.imageRight ? imgW + gap : 0.0F);
               float textAreaW = (float)w;
               float yy = baseY + (contentH - (float)h) / 2.0F;
               if (Colors.getA(subtitle.backgroundColor) > 0.0F) {
                  float o = subtitle.backgroundOffset;
                  float bgX1 = baseX - o;
                  float bgY1 = yy - o;
                  float bgX2 = baseX + contentW + o - 1.0F;
                  float bgY2 = yy + (float)h + o;
                  batcher.box(bgX1, bgY1, bgX2, bgY2, Colors.mulA(subtitle.backgroundColor, alpha));
               }

               if (imgTex != null && imgH > 0.0F) {
                  float imgX = subtitle.imageRight ? baseX + contentW - imgW : baseX;
                  float imgY = baseY + (contentH - imgH) / 2.0F;
                  batcher.texturedBox(
                     imgTex, Colors.setA(-1, 1.0F), imgX, imgY, imgW, imgH, 0.0F, 0.0F, (float)imgTex.width, (float)imgTex.height, imgTex.width, imgTex.height
                  );
               }

               FontRenderer previousFont = batcher.setFont(font);

               try {
                  for (String string : strings) {
                     string = string.trim();
                     int xx = (int)(textLeft + (textAreaW - (float)font.getWidth(string)) / 2.0F);
                     batcher.text(string, (float)xx, (float)((int)yy), Colors.setA(subColor, 1.0F), subtitle.textShadow);
                     yy += (float)lineHeight;
                  }
               } finally {
                  batcher.setFont(previousFont);
               }

               fb.method_1235(true);
               subtitle.box.set(x - (float)fw * placement.anchorX, y - (float)fh * placement.anchorY, (float)fw, (float)fh, width);
               RenderSystem.setProjectionMatrix(ortho, class_8251.field_43361);
               Transform transform = new Transform();
               transform.lerp(subtitle.transform, 1.0F - subtitle.factor);
               stack.method_22903();
               stack.method_46416(x, y, 0.0F);
               MatrixStackUtils.applyTransform(stack, transform);
               if (blur != null) {
                  blur.method_1255(subtitle.shadow, subtitle.shadowOpaque ? 1.0F : 0.0F);
               }

               if (textureSize != null) {
                  textureSize.method_1255((float)texture.width, (float)texture.height);
               }

               RenderSystem.enableBlend();
               RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ONE, class_4534.ONE_MINUS_SRC_ALPHA);
               batcher.texturedBox(
                  supplier,
                  texture.id,
                  Colors.setA(-1, alpha),
                  (float)(-fw) * placement.anchorX,
                  (float)(-fh) * placement.anchorY,
                  (float)texture.width,
                  (float)texture.height,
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

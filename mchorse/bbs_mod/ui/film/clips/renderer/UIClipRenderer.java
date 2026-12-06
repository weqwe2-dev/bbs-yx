package mchorse.bbs_mod.ui.film.clips.renderer;

import mchorse.bbs_mod.camera.clips.ClipFactoryData;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.UIClips;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.Envelope;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Vector2f;

@Environment(EnvType.CLIENT)
public class UIClipRenderer<T extends Clip> implements IUIClipRenderer<T> {
   private static final Color ENVELOPE_COLOR = new Color(0.0F, 0.0F, 0.0F, 0.25F);
   private static Vector2f vector = new Vector2f();
   private static Vector2f previous = new Vector2f();

   @Override
   public void renderClip(UIContext context, UIClips clips, T clip, Area area, boolean selected, boolean current) {
      int y = area.y;
      int h = area.h;
      int left = area.x;
      int right = area.ex();
      ClipFactoryData data = clips.getFactory().getData(clip);
      int color = 0xFF000000 | data.color;
      if (current) {
         int shadow = data.color & 16777215;
         context.batcher.dropShadow(left + 2, y + 2, right - 2, y + h - 2, 8, -1157627904 | shadow, shadow);
      }

      if (clip.enabled.get()) {
         this.renderBackground(context, color, clip, area, selected, current);
      } else {
         context.batcher.iconArea(Icons.DISABLED, color, (float)left, (float)y, (float)(right - left), (float)h);
      }

      context.batcher.outline((float)left, (float)y, (float)right, (float)(y + h), selected ? -1 : -2013265920);
      if (right - left > 10 && clip.envelope.enabled.get()) {
         this.renderEnvelope(context, clip.envelope, clip.duration.get(), left + 1, y + 1, right - 1, y + h - 1);
      }

      FontRenderer font = context.batcher.getFont();
      boolean hasIcon = right - left >= 20;
      int labelX = left + (hasIcon ? 20 : 5);
      String label = font.limitToWidth(clips.getClipDisplayName(clip), right - 2 - labelX);
      boolean alignTop = h >= 28;
      int labelY = alignTop ? y + 3 : y + (h - font.getHeight()) / 2;
      float iconAnchorY = alignTop ? 0.0F : 0.5F;
      int iconY = alignTop ? y + 3 : y + h / 2;
      if (hasIcon) {
         context.batcher.icon(data.icon, (float)(left + 2), (float)iconY, 0.0F, iconAnchorY);
      }

      if (!label.isEmpty()) {
         context.batcher.textShadow(label, (float)labelX, (float)labelY);
      }
   }

   protected void renderBackground(UIContext context, int color, T clip, Area area, boolean selected, boolean current) {
      context.batcher.box((float)area.x, (float)area.y, (float)area.ex(), (float)area.ey(), color);
   }

   private void renderEnvelope(UIContext context, Envelope envelope, int duration, int x1, int y1, int x2, int y2) {
      Matrix4f matrix = context.batcher.getContext().method_51448().method_23760().method_23761();
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      if (envelope.keyframes.get()) {
         if (!envelope.channel.isEmpty()) {
            this.renderEnvelopesKeyframes(builder, matrix, envelope.channel, duration, x1, y1, x2, y2);
         }
      } else {
         this.renderSimpleEnvelope(builder, matrix, envelope, duration, x1, y1, x2, y2);
      }

      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }
   }

   private void renderEnvelopesKeyframes(class_287 builder, Matrix4f matrix, KeyframeChannel<Double> channel, int duration, int x1, int y1, int x2, int y2) {
      Keyframe<Double> prevKeyframe = null;
      int c = ENVELOPE_COLOR.getARGBColor();

      for (Keyframe<Double> keyframe : channel.getKeyframes()) {
         if (prevKeyframe != null) {
            Vector2f point = this.calculateEnvelopePoint(vector, (int)keyframe.getTick(), keyframe.getValue().floatValue(), duration, x1, y1, x2, y2);
            Vector2f prevPoint = this.calculateEnvelopePoint(
               previous, (int)prevKeyframe.getTick(), prevKeyframe.getValue().floatValue(), duration, x1, y1, x2, y2
            );
            builder.method_22918(matrix, prevPoint.x, (float)y2, 0.0F).method_39415(c);
            builder.method_22918(matrix, point.x, point.y, 0.0F).method_39415(c);
            builder.method_22918(matrix, prevPoint.x, prevPoint.y, 0.0F).method_39415(c);
            builder.method_22918(matrix, point.x, (float)y2, 0.0F).method_39415(c);
            builder.method_22918(matrix, point.x, point.y, 0.0F).method_39415(c);
            builder.method_22918(matrix, prevPoint.x, (float)y2, 0.0F).method_39415(c);
         }

         prevKeyframe = keyframe;
      }

      if (prevKeyframe != null && prevKeyframe.getTick() < (float)duration) {
         Vector2f point = this.calculateEnvelopePoint(vector, (int)prevKeyframe.getTick(), prevKeyframe.getValue().floatValue(), duration, x1, y1, x2, y2);
         builder.method_22918(matrix, point.x, (float)y2, 0.0F).method_39415(c);
         builder.method_22918(matrix, (float)x2, point.y, 0.0F).method_39415(c);
         builder.method_22918(matrix, point.x, point.y, 0.0F).method_39415(c);
         builder.method_22918(matrix, (float)x2, (float)y2, 0.0F).method_39415(c);
         builder.method_22918(matrix, (float)x2, point.y, 0.0F).method_39415(c);
         builder.method_22918(matrix, point.x, (float)y2, 0.0F).method_39415(c);
      }
   }

   protected void renderSimpleEnvelope(class_287 builder, Matrix4f matrix, Envelope envelope, int duration, int x1, int y1, int x2, int y2) {
      int width = x2 - x1;
      int height = y2 - y1;
      if (width > 0) {
         int c = ENVELOPE_COLOR.getARGBColor();
         int steps = Math.min(width, 200);
         float prevX = (float)x1;
         float prevY = (float)y1 + (float)height * (1.0F - MathUtils.clamp(envelope.factor(duration, 0.0F), 0.0F, 1.0F));

         for (int i = 1; i <= steps; i++) {
            float f = (float)i / (float)steps;
            float x = (float)x1 + (float)width * f;
            float y = (float)y1 + (float)height * (1.0F - MathUtils.clamp(envelope.factor(duration, (float)duration * f), 0.0F, 1.0F));
            builder.method_22918(matrix, prevX, prevY, 0.0F).method_39415(c);
            builder.method_22918(matrix, prevX, (float)y2, 0.0F).method_39415(c);
            builder.method_22918(matrix, x, (float)y2, 0.0F).method_39415(c);
            builder.method_22918(matrix, prevX, prevY, 0.0F).method_39415(c);
            builder.method_22918(matrix, x, (float)y2, 0.0F).method_39415(c);
            builder.method_22918(matrix, x, y, 0.0F).method_39415(c);
            prevX = x;
            prevY = y;
         }
      }
   }

   protected Vector2f calculateEnvelopePoint(Vector2f vector, int tick, float value, int duration, int x1, int y1, int x2, int y2) {
      int width = x2 - x1;
      int height = y2 - y1;
      vector.x = MathUtils.clamp((float)tick / (float)duration * (float)width + (float)x1, (float)x1, (float)x2);
      vector.y = (1.0F - MathUtils.clamp(value, 0.0F, 1.0F)) * (float)height + (float)y1;
      return vector;
   }

   @Override
   public String getDefaultLabel(UIClips clips, T clip) {
      Link type = clips.getFactory().getType(clip);
      return UIKeys.C_CLIP.get(type).get();
   }
}

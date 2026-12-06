package mchorse.bbs_mod.camera.clips.misc;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.camera.clips.CameraClip;
import mchorse.bbs_mod.camera.clips.IPlaceableClip;
import mchorse.bbs_mod.camera.data.Placement;
import mchorse.bbs_mod.camera.data.Position;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.settings.values.core.ValueLink;
import mchorse.bbs_mod.settings.values.core.ValuePlacement;
import mchorse.bbs_mod.settings.values.core.ValueTransform;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.ClipContext;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.pose.Transform;

public class SubtitleClip extends CameraClip implements IPlaceableClip {
   public static final float DEFAULT_SCALE = 20.0F;
   public ValuePlacement placement = new ValuePlacement("placement", new Placement(20.0F));
   public ValueInt color = new ValueInt("color", -1);
   public ValueBoolean textShadow = new ValueBoolean("textShadow", true);
   public ValueInt background = new ValueInt("background", 0);
   public ValueFloat backgroundOffset = new ValueFloat("backgroundOffset", 2.0F);
   public ValueFloat shadow = new ValueFloat("shadow", 0.0F);
   public ValueBoolean shadowOpaque = new ValueBoolean("shadowOpaque", false);
   public ValueTransform transform = new ValueTransform("transform", new Transform());
   public ValueInt lineHeight = new ValueInt("lineHeight", 12);
   public ValueInt maxWidth = new ValueInt("maxWidth", 0);
   public ValueLink font = new ValueLink("font", null);
   public ValueInt fontSize = new ValueInt("fontSize", 9);
   public ValueLink image = new ValueLink("image", null);
   public ValueBoolean imageRight = new ValueBoolean("imageRight", true);
   public ValueFloat imageScale = new ValueFloat("imageScale", 1.0F);
   private Subtitle subtitle = new Subtitle();

   public static List<Subtitle> getSubtitles(ClipContext context) {
      return context.clipData.get("subtitles", ArrayList::new);
   }

   public Subtitle getSubtitle() {
      return this.subtitle;
   }

   @Override
   public ValuePlacement getPlacement() {
      return this.placement;
   }

   @Override
   public OverlayBox getOverlayBox() {
      return this.subtitle.box;
   }

   public SubtitleClip() {
      this.add(this.placement);
      this.add(this.color);
      this.add(this.textShadow);
      this.add(this.background);
      this.add(this.backgroundOffset);
      this.add(this.shadow);
      this.add(this.shadowOpaque);
      this.add(this.transform);
      this.add(this.lineHeight);
      this.add(this.maxWidth);
      this.add(this.font);
      this.add(this.fontSize);
      this.add(this.image);
      this.add(this.imageRight);
      this.add(this.imageScale);
   }

   @Override
   public void fromData(BaseType data) {
      super.fromData(data);
      if (data.isMap() && (data.asMap().has("windowX") || data.asMap().has("x") || data.asMap().has("size"))) {
         this.placement.set(Placement.fromLegacy(data.asMap(), "size", 10.0F));
         Transform transform = this.transform.get();
         transform.translate.x *= 2.0F;
         transform.translate.y *= 2.0F;
      }
   }

   @Override
   protected void applyClip(ClipContext context, Position position) {
      List<Subtitle> subtitles = getSubtitles(context);
      float factor = this.envelope.factorEnabled(this.duration.get(), (float)context.relativeTick + context.transition);
      int color = Colors.setA(this.color.get(), factor * Colors.getA(this.color.get()));
      this.subtitle.update(this.title.get(), this.placement.get(), color, this.textShadow.get());
      this.subtitle.updateBackground(this.background.get(), this.backgroundOffset.get(), this.shadow.get(), this.shadowOpaque.get());
      this.subtitle.updateTransform(this.transform.get(), factor);
      this.subtitle.updateConstraints(this.lineHeight.get(), this.maxWidth.get());
      this.subtitle.updateFont(this.font.get(), this.fontSize.get());
      this.subtitle.updateImage(this.image.get(), this.imageRight.get(), this.imageScale.get());
      subtitles.add(this.subtitle);
   }

   @Override
   protected Clip create() {
      return new SubtitleClip();
   }
}

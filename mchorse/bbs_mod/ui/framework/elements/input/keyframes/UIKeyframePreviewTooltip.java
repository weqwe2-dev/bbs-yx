package mchorse.bbs_mod.ui.framework.elements.input.keyframes;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.film.replays.FormProperties;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.film.replays.tracks.TrackKind;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.IPosedForm;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.UINumericInput;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.KeyframeType;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.tooltips.ITooltip;
import mchorse.bbs_mod.ui.framework.tooltips.TooltipPlacement;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class UIKeyframePreviewTooltip implements ITooltip {
   private static final Area AREA = new Area();
   private static final float EPSILON = 1.0E-4F;
   private static final int COLOR_SIZE = 48;
   private static final int TEXTURE_SIZE = 96;
   private static final int TEXTURE_MIN_SIZE = 48;
   private static final int FORM_SIZE = 80;
   private static final int CURSOR_OFFSET = 12;
   private final UIKeyframes keyframes;
   private Keyframe poseKeyframe;
   private float poseTick;
   private Object poseValue;
   private Form poseForm;

   public UIKeyframePreviewTooltip(UIKeyframes keyframes) {
      this.keyframes = keyframes;
   }

   @Override
   public IKey getLabel() {
      return IKey.EMPTY;
   }

   @Override
   public void renderTooltip(UIContext context) {
      Pair<Keyframe, KeyframeType> pair = this.findKeyframe(context);
      if (pair == null) {
         this.clearPoseCache();
      } else {
         Keyframe keyframe = pair.a;
         IKeyframeFactory factory = keyframe.getFactory();
         Object value = keyframe.getValue();
         if (factory == KeyframeFactories.COLOR) {
            this.renderColor(context, (Color)value);
         } else if (factory == KeyframeFactories.LINK) {
            this.renderLink(context, (Link)value);
         } else if (factory != KeyframeFactories.POSE && factory != KeyframeFactories.POSE_TRANSFORM) {
            List<String> lines = this.getLines(factory, value);
            if (!lines.isEmpty()) {
               this.renderLines(context, lines);
            }
         } else {
            this.renderPose(context, keyframe);
         }
      }
   }

   private Pair<Keyframe, KeyframeType> findKeyframe(UIContext context) {
      if (!BBSSettings.keyframePreview.get()) {
         return null;
      } else if (this.keyframes.isInteracting() || Window.isCtrlPressed() || Window.isAltPressed()) {
         return null;
      } else if (!this.keyframes.graphArea.isInside(context)) {
         return null;
      } else {
         Pair<Keyframe, KeyframeType> pair = this.keyframes.getGraph().findKeyframe(context.mouseX, context.mouseY);
         return pair != null && pair.b == KeyframeType.REGULAR ? pair : null;
      }
   }

   private Area start(UIContext context, int w, int h) {
      TooltipPlacement.nearMouse(context, w, h, 12, false, 6, AREA);
      AREA.offset(3);
      int color = BBSSettings.primaryColor.get();
      context.batcher.dropShadow(AREA.x, AREA.y, AREA.ex(), AREA.ey(), 6, 1140850688 + color, color);
      AREA.render(context.batcher, BBSSettings.raisedSurface());
      AREA.offset(-3);
      return AREA;
   }

   private void renderColor(UIContext context, Color color) {
      FontRenderer font = context.batcher.getFont();
      String label = color.stringify(true);
      int w = Math.max(48, font.getWidth(label));
      int h = 52 + font.getHeight();
      Area area = this.start(context, w, h);
      int x = area.mx() - 24;
      if (color.a < 1.0F) {
         context.batcher.iconArea(Icons.CHECKBOARD, (float)x, (float)area.y, 48.0F, 48.0F);
      }

      context.batcher.box((float)x, (float)area.y, (float)(x + 48), (float)(area.y + 48), color.getARGBColor());
      context.batcher.textShadow(label, (float)(area.mx() - font.getWidth(label) / 2), (float)(area.ey() - font.getHeight()), -1);
   }

   private void renderLink(UIContext context, Link link) {
      if (link != null) {
         Texture texture = context.render.getTextures().getTexture(link);
         FontRenderer font = context.batcher.getFont();
         int fw = texture.width;
         int fh = texture.height;
         if (fw > 0 && fh > 0) {
            if (fw > 96 || fh > 96) {
               float scale = 96.0F / (float)Math.max(fw, fh);
               fw = Math.max(1, (int)((float)fw * scale));
               fh = Math.max(1, (int)((float)fh * scale));
            } else if (fw < 48 && fh < 48) {
               int factor = Math.max(1, 48 / Math.max(fw, fh));
               fw *= factor;
               fh *= factor;
            }

            String label = link.toString();
            if (font.getWidth(label) > 160) {
               label = label.substring(label.lastIndexOf(47) + 1);
            }

            int w = Math.max(fw, font.getWidth(label));
            int h = fh + 4 + font.getHeight();
            Area area = this.start(context, w, h);
            int x = area.mx() - fw / 2;
            context.batcher.iconArea(Icons.CHECKBOARD, (float)x, (float)area.y, (float)fw, (float)fh);
            context.batcher.fullTexturedBox(texture, (float)x, (float)area.y, (float)fw, (float)fh);
            context.batcher.textShadow(label, (float)(area.mx() - font.getWidth(label) / 2), (float)(area.ey() - font.getHeight()), -1);
         }
      }
   }

   private void renderPose(UIContext context, Keyframe keyframe) {
      UIKeyframeSheet sheet = this.keyframes.getGraph().getSheet(keyframe);
      if (sheet != null) {
         Form form = this.getPoseForm(sheet, keyframe);
         if (form != null) {
            FontRenderer font = context.batcher.getFont();
            TrackId path = keyframe.getFactory() == KeyframeFactories.POSE_TRANSFORM ? TrackId.parse(sheet.id, TrackKind.BONE) : null;
            String label = path == null ? null : path.subject();
            int w = 80;
            int h = 80;
            if (label != null) {
               w = Math.max(w, font.getWidth(label));
               h += 4 + font.getHeight();
            }

            Area area = this.start(context, w, h);
            int x = area.mx() - 40;
            context.batcher.clip(x, area.y, x + 80, area.y + 80, context);
            FormUtilsClient.renderUI(form, context, x, area.y, x + 80, area.y + 80);
            context.batcher.unclip(context);
            if (label != null) {
               context.batcher.textShadow(label, (float)(area.mx() - font.getWidth(label) / 2), (float)(area.ey() - font.getHeight()), -1);
            }
         }
      }
   }

   private void clearPoseCache() {
      this.poseKeyframe = null;
      this.poseValue = null;
      this.poseForm = null;
   }

   private Form getPoseForm(UIKeyframeSheet sheet, Keyframe keyframe) {
      IKeyframeFactory factory = keyframe.getFactory();
      Object value = keyframe.getValue();
      if (this.poseKeyframe == keyframe && this.poseTick == keyframe.getTick() && this.poseValue != null && factory.compare(this.poseValue, value)) {
         return this.poseForm;
      } else {
         this.poseKeyframe = keyframe;
         this.poseTick = keyframe.getTick();
         this.poseValue = factory.copy(value);
         this.poseForm = this.createPoseForm(sheet, factory, value, keyframe);
         return this.poseForm;
      }
   }

   private Form createPoseForm(UIKeyframeSheet sheet, IKeyframeFactory factory, Object value, Keyframe keyframe) {
      Form owner = sheet.form;
      if (owner == null && sheet.property != null) {
         owner = FormUtils.getForm(sheet.property);
      }

      if (owner == null) {
         return null;
      } else {
         Form evaluated = this.evaluateAtTick(sheet, owner, keyframe);
         if (evaluated != null) {
            return evaluated;
         } else {
            Form copy = FormUtils.copy(owner);
            if (copy == null) {
               return null;
            } else if (factory == KeyframeFactories.POSE) {
               String id = sheet.property == null ? "pose" : sheet.property.getId();
               if (copy.get(id) instanceof ValuePose pose && value instanceof Pose newPose) {
                  pose.set(newPose.copy());
                  return copy;
               }

               return null;
            } else {
               TrackId path = TrackId.parse(sheet.id, TrackKind.BONE);
               if (path != null && copy instanceof IPosedForm posedForm && value instanceof Transform boneValue) {
                  Pose pose = posedForm.getPose().get();
                  PoseTransform transform = pose.transforms.get(path.subject());
                  if (transform == null) {
                     transform = new PoseTransform();
                     pose.transforms.put(path.subject(), transform);
                  }

                  transform.add(boneValue);
                  return copy;
               }

               return null;
            }
         }
      }
   }

   private Form evaluateAtTick(UIKeyframeSheet sheet, Form owner, Keyframe keyframe) {
      if (sheet.channel.getParent() instanceof FormProperties properties) {
         Form copy = FormUtils.copy(FormUtils.getRoot(owner));
         if (copy == null) {
            return null;
         } else {
            properties.applyProperties(copy, keyframe.getTick());
            String path = FormUtils.getPath(owner);
            return path.isEmpty() ? copy : FormUtils.getForm(copy, path);
         }
      } else {
         return null;
      }
   }

   private List<String> getLines(IKeyframeFactory factory, Object value) {
      List<String> lines = new ArrayList<>();
      if (factory == KeyframeFactories.TRANSFORM && value instanceof Transform transform) {
         Vector3f t = transform.translate;
         Vector3f r = transform.getEulerRotation(new Vector3f());
         Vector3f s = transform.scale;
         float rx = MathUtils.toDeg(r.x);
         float ry = MathUtils.toDeg(r.y);
         float rz = MathUtils.toDeg(r.z);
         if (!this.isZero(t.x) || !this.isZero(t.y) || !this.isZero(t.z)) {
            lines.add("T " + this.format(t.x, t.y, t.z));
         }

         if (!this.isZero(rx) || !this.isZero(ry) || !this.isZero(rz)) {
            lines.add("R " + this.format(rx, ry, rz) + "°");
         }

         if (!this.isZero(s.x - 1.0F) || !this.isZero(s.y - 1.0F) || !this.isZero(s.z - 1.0F)) {
            lines.add("S " + this.format(s.x, s.y, s.z));
         }

         if (lines.isEmpty()) {
            lines.add("default");
         }
      } else if (value instanceof Vector3f v) {
         lines.add(this.format(v.x, v.y, v.z));
      } else if (value instanceof Vector4f v) {
         lines.add(this.format(v.x, v.y, v.z) + " " + UINumericInput.format((double)v.w));
      } else if (value instanceof Number number) {
         lines.add(UINumericInput.format(number.doubleValue()));
      } else if (value instanceof Boolean b) {
         lines.add(b.toString());
      } else if (factory == KeyframeFactories.STRING && value instanceof String sx && !sx.isEmpty()) {
         lines.add(sx);
      }

      return lines;
   }

   private void renderLines(UIContext context, List<String> lines) {
      FontRenderer font = context.batcher.getFont();
      int w = 0;
      int h = lines.size() * (font.getHeight() + 4) - 4;

      for (String line : lines) {
         w = Math.max(w, font.getWidth(line));
      }

      Area area = this.start(context, w, h);
      int y = area.y;

      for (String line : lines) {
         context.batcher.textShadow(line, (float)area.x, (float)y, -1);
         y += font.getHeight() + 4;
      }
   }

   private boolean isZero(float value) {
      return Math.abs(value) < 1.0E-4F;
   }

   private String format(float x, float y, float z) {
      return UINumericInput.format((double)x) + " " + UINumericInput.format((double)y) + " " + UINumericInput.format((double)z);
   }
}

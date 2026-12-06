package mchorse.bbs_mod.ui.framework.elements.input.keyframes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.film.replays.tracks.TrackDescriptor;
import mchorse.bbs_mod.film.replays.tracks.TrackKind;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.IPosedForm;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.base.BaseValueBasic;
import mchorse.bbs_mod.settings.values.ui.ValueTrackStyles;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.interps.Interpolation;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIKeyframeSheet {
   public IKey title;
   public int color;
   public final String id;
   public UIKeyframeSheet.Section section;
   private Icon icon;
   public final IKey defaultTitle;
   public final int defaultColor;
   private final String filterKey;
   public final KeyframeChannel channel;
   public final KeyframeSelection selection;
   public final BaseValueBasic property;
   public final boolean isBoneTrack;
   public Form form;
   public Supplier<Object> seed;
   public final TrackDescriptor descriptor;
   public UIKeyframeSheet parent;
   public final List<UIKeyframeSheet> children = new ArrayList<>();

   public UIKeyframeSheet(TrackDescriptor track) {
      this(track.key(), track.title(), track.color(), track.channel(), track.property(), track.kind() == TrackKind.BONE, track);
      this.icon(track.icon());
      this.form(track.owner());
      if (track.seed() != null) {
         this.seed(track.seed());
      }
   }

   public UIKeyframeSheet(int color, KeyframeChannel channel, BaseValueBasic property) {
      this(
         channel.getId(),
         IKey.constant(property != null ? FormUtils.getForm(property).getTrackName(channel.getId()) : channel.getId()),
         color,
         channel,
         property,
         false
      );
   }

   public UIKeyframeSheet(String id, IKey title, int color, KeyframeChannel channel, BaseValueBasic property) {
      this(id, title, color, channel, property, false);
   }

   public UIKeyframeSheet(String id, IKey title, int color, KeyframeChannel channel, BaseValueBasic property, boolean isBoneTrack) {
      this(id, title, color, channel, property, isBoneTrack, null);
   }

   public UIKeyframeSheet(String id, IKey title, int color, KeyframeChannel channel, BaseValueBasic property, boolean isBoneTrack, TrackDescriptor descriptor) {
      this.title = title;
      this.color = color;
      this.descriptor = descriptor;
      this.id = id;
      this.channel = channel;
      this.selection = new KeyframeSelection(channel);
      this.property = property;
      this.isBoneTrack = isBoneTrack;
      this.defaultTitle = title;
      this.defaultColor = color;
      this.filterKey = descriptor != null ? descriptor.filterKey() : (isBoneTrack ? title.get() : StringUtils.fileName(id));
      this.applyStyle();
   }

   public ModelForm getPoseForm() {
      return this.getPosedForm() instanceof ModelForm modelForm ? modelForm : null;
   }

   public IPosedForm getPosedForm() {
      boolean isPose = this.channel.getFactory() == KeyframeFactories.POSE
         && (this.id.equals("pose") || this.id.endsWith("/pose"))
         && !this.id.contains("pose_overlay");
      if (isPose && this.property != null) {
         return FormUtils.getForm(this.property) instanceof IPosedForm posedForm ? posedForm : null;
      } else {
         return null;
      }
   }

   public String getFilterKey() {
      return this.filterKey;
   }

   public void applyStyle() {
      ValueTrackStyles styles = BBSSettings.trackStyles;
      String name = styles == null ? "" : styles.name(this.filterKey, "");
      this.title = name.isEmpty() ? this.defaultTitle : IKey.constant(name);
      this.color = styles == null ? this.defaultColor : styles.color(this.filterKey, this.defaultColor);
   }

   public void setParent(UIKeyframeSheet parent) {
      this.parent = parent;
      if (parent != null) {
         parent.children.add(this);
      }
   }

   public int getDepth() {
      int depth = 0;

      for (UIKeyframeSheet sheet = this.parent; sheet != null; sheet = sheet.parent) {
         depth++;
      }

      return depth;
   }

   public UIKeyframeSheet icon(Icon icon) {
      this.icon = icon;
      return this;
   }

   public UIKeyframeSheet form(Form form) {
      this.form = form;
      return this;
   }

   public UIKeyframeSheet seed(Supplier<Object> seed) {
      this.seed = seed;
      return this;
   }

   public Icon getIcon() {
      return this.icon;
   }

   public <T> Keyframe<T> ensureKeyframe(float tick) {
      tick = this.channel.getSourceTick(tick);
      this.channel.preNotify(3);

      for (Keyframe<T> keyframe : this.channel.getKeyframes()) {
         if (keyframe.getTick() == tick) {
            return keyframe;
         }
      }

      KeyframeSegment<T> segment = this.channel.find(tick);
      Keyframe<T> template = null;
      T value;
      if (segment != null) {
         value = segment.createInterpolated();
         template = segment.a;
      } else if (this.property != null) {
         value = (T)this.channel.getFactory().copy(this.property.get());
      } else if (this.seed != null) {
         value = (T)this.seed.get();
      } else {
         value = (T)this.channel.getFactory().createEmpty();
      }

      int index = this.channel.insert(tick, value);
      Keyframe<T> keyframex = this.channel.get(index);
      this.selection.shiftAfterInsert(index);
      if (template != null && template != keyframex) {
         keyframex.copyOverExtra(template);
      }

      return keyframex;
   }

   public List<Integer> sort() {
      List<Keyframe> selected = this.selection.getSelected();
      List<Integer> lastSelection = new ArrayList<>(this.selection.getIndices());
      this.channel.sort();
      this.selection.clear();
      List keyframes = this.channel.getKeyframes();

      for (Keyframe keyframe : selected) {
         this.selection.add(keyframes.indexOf(keyframe));
      }

      return lastSelection;
   }

   public void setTickBy(float diff, boolean dirty) {
      for (Keyframe keyframe : this.selection.getSelected()) {
         keyframe.setTick(this.channel.constrainKeyframeTick(keyframe, keyframe.getTick() + diff), dirty);
      }
   }

   public void setDuration(float duration) {
      for (Keyframe keyframe : this.selection.getSelected()) {
         keyframe.setDuration(duration);
      }
   }

   public void setValue(Object value, Object selectedValue, boolean dirty) {
      for (Keyframe keyframe : this.selection.getSelected()) {
         this.setValueOn(keyframe, value, selectedValue, dirty);
      }
   }

   public void setValueOn(Keyframe keyframe, Object value, Object selectedValue, boolean dirty) {
      Number valueNumber = (Number)(value instanceof Number ? (Number)value : 0.0);
      if (selectedValue instanceof Double) {
         keyframe.setValue((Double)keyframe.getValue() + valueNumber.doubleValue() - (Double)selectedValue, dirty);
      } else if (selectedValue instanceof Float) {
         keyframe.setValue((Float)keyframe.getValue() + valueNumber.floatValue() - (Float)selectedValue, dirty);
      } else if (selectedValue instanceof Integer) {
         keyframe.setValue((Integer)keyframe.getValue() + valueNumber.intValue() - (Integer)selectedValue, dirty);
      } else if (selectedValue instanceof Long) {
         keyframe.setValue((Long)keyframe.getValue() + valueNumber.longValue() - (Long)selectedValue, dirty);
      } else {
         keyframe.setValue(this.channel.getFactory().copy(value), dirty);
      }
   }

   public void setInterpolation(Interpolation interpolation) {
      List<Keyframe> selected = this.selection.getSelected();
      if (!selected.isEmpty()) {
         this.channel.preNotify(1);

         for (Keyframe keyframe : selected) {
            keyframe.getInterpolation().copy(interpolation);
         }

         this.channel.postNotify(1);
      }
   }

   public void remove(Keyframe keyframe) {
      int index = this.channel.getKeyframes().indexOf(keyframe);
      if (index >= 0) {
         this.selection.remove(index);
         this.channel.remove(index);
      }
   }

   @Environment(EnvType.CLIENT)
   public static record Section(String id, IKey title, Icon icon, int color) {
   }
}

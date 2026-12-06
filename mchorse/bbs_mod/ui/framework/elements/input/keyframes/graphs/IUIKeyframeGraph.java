package mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs;

import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.settings.values.base.BaseValueBasic;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.interps.Interpolation;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IUIKeyframeGraph {
   int TOP_MARGIN = 21;

   void resetView();

   default void updateZoom() {
   }

   default void stopZoom() {
   }

   UIKeyframes getKeyframes();

   default Float getAutoKeyframeTick() {
      UIKeyframes keyframes = this.getKeyframes();
      return keyframes == null ? null : keyframes.getAutoKeyframeTick();
   }

   default <T> Keyframe<T> getEditTarget(Keyframe<T> keyframe) {
      Float tick = this.getAutoKeyframeTick();
      UIKeyframeSheet sheet = tick == null ? null : this.getSheet(keyframe);
      if (sheet == null) {
         return keyframe;
      } else {
         Keyframe<T> target = sheet.ensureKeyframe(tick);
         return target == null ? keyframe : target;
      }
   }

   UIKeyframeSheet getLastSheet();

   List<UIKeyframeSheet> getSheets();

   default void clearSelection() {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         sheet.selection.clear();
      }

      this.pickKeyframe(null);
   }

   default void selectAll() {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         sheet.selection.all();
      }

      this.pickSelected();
   }

   default void selectAfter(float tick, int direction) {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         sheet.selection.after(tick, direction);
      }

      this.pickSelected();
   }

   void selectByX(int var1);

   void selectInArea(Area var1);

   default Keyframe getSelected() {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         Keyframe first = sheet.selection.getFirst();
         if (first != null) {
            return first;
         }
      }

      return null;
   }

   default UIKeyframeSheet getSheet(Keyframe keyframe) {
      if (keyframe == null) {
         return null;
      } else {
         KeyframeChannel channel = (KeyframeChannel)keyframe.getParent();

         for (UIKeyframeSheet sheet : this.getSheets()) {
            if (sheet.channel == channel) {
               return sheet;
            }
         }

         return null;
      }
   }

   default UIKeyframeSheet getSheet(String id) {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         if (sheet.id.equals(id)) {
            return sheet;
         }
      }

      return null;
   }

   UIKeyframeSheet getSheet(int var1);

   default UIKeyframeSheet getFirstTrackSheet() {
      List<UIKeyframeSheet> sheets = this.getSheets();
      return sheets.isEmpty() ? null : sheets.get(0);
   }

   boolean addKeyframe(int var1, int var2);

   boolean addKeyframeAt(float var1, int var2);

   default Keyframe addKeyframe(UIKeyframeSheet sheet, float tick, Object value) {
      KeyframeSegment segment = sheet.channel.find(tick);
      Keyframe extra = null;
      BaseValueBasic property = sheet.property;
      if (value == null) {
         if (segment != null) {
            value = segment.createInterpolated();
            extra = segment.a;
         } else if (sheet.seed != null) {
            value = sheet.seed.get();
         } else if (property != null) {
            value = sheet.channel.getFactory().copy(property.get());
         } else {
            value = sheet.channel.getFactory().createEmpty();
         }
      }

      sheet.channel.preNotify(1);
      int index = sheet.channel.insert(tick, value);
      Keyframe keyframe = sheet.channel.get(index);
      if (extra != null) {
         keyframe.copyOverExtra(extra);
      }

      this.clearSelection();
      this.pickKeyframe(keyframe);
      sheet.selection.add(index);
      return keyframe;
   }

   default Keyframe addKeyframeManually(UIKeyframeSheet sheet, float tick, Object value) {
      boolean inherits = value == null && !sheet.channel.isEmpty();
      Keyframe keyframe = this.addKeyframe(sheet, tick, value);
      if (keyframe != null && !inherits) {
         keyframe.getInterpolation().setInterp(BBSSettings.getDefaultKeyframeInterpolation());
      }

      return keyframe;
   }

   default void removeKeyframe(Keyframe keyframe) {
      UIKeyframeSheet sheet = this.getSheet(keyframe);
      sheet.remove(keyframe);
      sheet.channel.preNotify(1);
      this.clearSelection();
      this.pickKeyframe(null);
   }

   default void removeSelected() {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         sheet.selection.removeSelected();
      }

      this.pickKeyframe(null);
   }

   Pair<Keyframe, KeyframeType> findKeyframe(int var1, int var2);

   default void pickSelected() {
      this.pickKeyframe(this.getSelected());
   }

   default void onCallback(Keyframe keyframe) {
   }

   default void pickKeyframe(Keyframe keyframe) {
      this.getKeyframes().pickKeyframe(keyframe);
   }

   void selectKeyframe(Keyframe var1);

   default void setTick(float tick, boolean dirty) {
      Keyframe selected = this.getSelected();
      if (selected != null) {
         float diff = tick - selected.getTick();

         for (UIKeyframeSheet sheet : this.getSheets()) {
            sheet.setTickBy(diff, dirty);
         }
      }
   }

   default void moveSelectedBy(float diff, boolean dirty) {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         sheet.setTickBy(diff, dirty);
      }
   }

   default void setDuration(float duration) {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         sheet.setDuration(duration);
      }
   }

   default void setMotionShift(float shift, boolean dirty) {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         for (Keyframe keyframe : sheet.selection.getSelected()) {
            if (keyframe.supportsMotionShift()) {
               keyframe.setMotionShift(shift, dirty);
            }
         }
      }

      this.getKeyframes().triggerChange();
   }

   default void setInterpolation(Interpolation interpolation) {
      for (UIKeyframeSheet sheet : this.getSheets()) {
         sheet.setInterpolation(interpolation);
      }
   }

   default void setValue(Object value, boolean unmergeable) {
      this.setValue(value, unmergeable, false);
   }

   default void setValue(Object value, boolean unmergeable, boolean fromEditor) {
      Keyframe selected = this.getSelected();
      if (selected != null) {
         IKeyframeFactory factory = selected.getFactory();
         this.applyValue(factory, value, selected, unmergeable, fromEditor);
      }
   }

   default void applyValue(IKeyframeFactory factory, Object value, Keyframe primary, boolean unmergeable, boolean fromEditor) {
      Float tick = fromEditor ? this.getAutoKeyframeTick() : null;
      Object before = factory.copy((tick == null ? primary : this.getEditTarget(primary)).getValue());

      for (UIKeyframeSheet sheet : this.getSheets()) {
         if (sheet.channel.getFactory() == factory) {
            if (tick == null) {
               sheet.setValue(value, before, unmergeable);
            } else if (!sheet.selection.getSelected().isEmpty()) {
               Keyframe target = sheet.ensureKeyframe(tick);
               if (target != null) {
                  sheet.setValueOn(target, value, before, unmergeable);
               }
            }
         }
      }
   }

   void resize();

   boolean mouseClicked(UIContext var1);

   void mouseReleased(UIContext var1);

   void mouseScrolled(UIContext var1);

   void handleMouse(UIContext var1, int var2, int var3);

   void dragKeyframes(UIContext var1, Pair<Keyframe, KeyframeType> var2, int var3, int var4, float var5, Object var6);

   void render(UIContext var1);

   void postRender(UIContext var1);

   default void renderTopmostKeyframes(UIContext context) {
   }

   void saveState(MapType var1);

   void restoreState(MapType var1);
}

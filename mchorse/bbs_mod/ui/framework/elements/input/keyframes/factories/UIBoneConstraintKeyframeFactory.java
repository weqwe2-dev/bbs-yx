package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import mchorse.bbs_mod.cubic.constraints.BoneConstraint;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIBoneConstraintKeyframeFactory extends UIKeyframeFactory<BoneConstraint> {
   public UIToggle limitX;
   public UIToggle limitY;
   public UIToggle limitZ;
   public UISliderTrackpad minX;
   public UISliderTrackpad minY;
   public UISliderTrackpad minZ;
   public UISliderTrackpad maxX;
   public UISliderTrackpad maxY;
   public UISliderTrackpad maxZ;
   private UIElement limitRowX;
   private UIElement limitRowY;
   private UIElement limitRowZ;
   private boolean syncing;

   public UIBoneConstraintKeyframeFactory(Keyframe<BoneConstraint> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
      IKey axis = IKey.constant("%s (%s)");
      this.limitX = this.axisToggle(UIKeys.GENERAL_X, (c, v) -> c.limitX = v);
      this.limitY = this.axisToggle(UIKeys.GENERAL_Y, (c, v) -> c.limitY = v);
      this.limitZ = this.axisToggle(UIKeys.GENERAL_Z, (c, v) -> c.limitZ = v);
      this.minX = this.axisTrackpad(
         v -> this.edit(c -> c.minX = v.floatValue()), 16728153, axis.format(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_MIN, UIKeys.GENERAL_X)
      );
      this.minY = this.axisTrackpad(
         v -> this.edit(c -> c.minY = v.floatValue()), 5888320, axis.format(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_MIN, UIKeys.GENERAL_Y)
      );
      this.minZ = this.axisTrackpad(
         v -> this.edit(c -> c.minZ = v.floatValue()), 4223999, axis.format(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_MIN, UIKeys.GENERAL_Z)
      );
      this.maxX = this.axisTrackpad(
         v -> this.edit(c -> c.maxX = v.floatValue()), 16728153, axis.format(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_MAX, UIKeys.GENERAL_X)
      );
      this.maxY = this.axisTrackpad(
         v -> this.edit(c -> c.maxY = v.floatValue()), 5888320, axis.format(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_MAX, UIKeys.GENERAL_Y)
      );
      this.maxZ = this.axisTrackpad(
         v -> this.edit(c -> c.maxZ = v.floatValue()), 4223999, axis.format(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_MAX, UIKeys.GENERAL_Z)
      );
      this.limitRowX = UI.row(this.minX, this.maxX);
      this.limitRowY = UI.row(this.minY, this.maxY);
      this.limitRowZ = UI.row(this.minZ, this.maxZ);
      this.scroll
         .add(
            UI.column(
               this.axisHeader(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_AXIS.format(UIKeys.GENERAL_X), this.limitX).marginTop(3),
               this.limitRowX,
               this.axisHeader(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_AXIS.format(UIKeys.GENERAL_Y), this.limitY),
               this.limitRowY,
               this.axisHeader(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_AXIS.format(UIKeys.GENERAL_Z), this.limitZ),
               this.limitRowZ
            )
         );
      this.display();
   }

   private void display() {
      BoneConstraint c = this.keyframe.getValue();
      if (c == null) {
         c = BoneConstraint.DEFAULT;
      }

      this.syncing = true;

      try {
         this.limitX.setValue(c.limitX);
         this.limitY.setValue(c.limitY);
         this.limitZ.setValue(c.limitZ);
         this.limitRowX.setVisible(c.limitX);
         this.limitRowY.setVisible(c.limitY);
         this.limitRowZ.setVisible(c.limitZ);
         this.resize();
         this.minX.setValue((double)c.minX);
         this.minY.setValue((double)c.minY);
         this.minZ.setValue((double)c.minZ);
         this.maxX.setValue((double)c.maxX);
         this.maxY.setValue((double)c.maxY);
         this.maxZ.setValue((double)c.maxZ);
      } finally {
         this.syncing = false;
      }
   }

   private void edit(Consumer<BoneConstraint> consumer) {
      if (!this.syncing) {
         UIReplaysEditorUtils.forEachSelectedKeyframe(this.editor, this.keyframe, selected -> {
            BoneConstraint c = (BoneConstraint)selected.getValue();
            if (c != null) {
               selected.preNotify();
               consumer.accept(c);
               selected.postNotify();
            }
         });
      }
   }

   private UIToggle axisToggle(IKey axis, BiConsumer<BoneConstraint, Boolean> setter) {
      UIToggle toggle = new UIToggle(IKey.EMPTY, b -> {
         this.edit(c -> setter.accept(c, b.getValue()));
         this.display();
      });
      toggle.tooltip(UIKeys.FORMS_EDITORS_MODEL_CONSTRAINTS_LIMIT.format(axis));
      return toggle;
   }

   private UIElement axisHeader(IKey label, UIToggle limit) {
      UIElement row = new UIElement();
      row.row(3).preferred(0).height(16);
      row.add(UI.label(label, 16).labelAnchor(0.0F, 0.5F), limit.w(26));
      return row;
   }

   private UISliderTrackpad axisTrackpad(Consumer<Double> callback, int color, IKey tooltip) {
      UISliderTrackpad trackpad = new UISliderTrackpad(callback).angle180();
      trackpad.textbox.setColor(color);
      trackpad.tooltip(tooltip);
      return trackpad;
   }
}

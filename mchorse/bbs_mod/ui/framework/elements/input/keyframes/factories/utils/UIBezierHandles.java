package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.utils;

import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIBezierHandles {
   private UITrackpad lx;
   private UITrackpad ly;
   private UITrackpad rx;
   private UITrackpad ry;
   private Keyframe<?> keyframe;

   public UIBezierHandles(Keyframe<?> keyframe) {
      this.keyframe = keyframe;
      this.lx = new UITrackpad(v -> BaseValue.edit(this.keyframe, kf -> kf.lx = (float)TimeUtils.fromTime((double)v.floatValue())));
      this.ly = new UITrackpad(v -> BaseValue.edit(this.keyframe, kf -> kf.ly = v.floatValue()));
      this.rx = new UITrackpad(v -> BaseValue.edit(this.keyframe, kf -> kf.rx = (float)TimeUtils.fromTime((double)v.floatValue())));
      this.ry = new UITrackpad(v -> BaseValue.edit(this.keyframe, kf -> kf.ry = v.floatValue()));
      this.update();
   }

   public UIElement createColumn() {
      UIIcon leftIcon = new UIIcon(Icons.LEFT_HANDLE, null);
      leftIcon.tooltip(UIKeys.KEYFRAMES_LEFT_HANDLE);
      leftIcon.wh(16, 16);
      UIIcon rightIcon = new UIIcon(Icons.RIGHT_HANDLE, null);
      rightIcon.tooltip(UIKeys.KEYFRAMES_RIGHT_HANDLE);
      rightIcon.wh(16, 16);
      int rowMargin = 4;
      return UI.column(3, UI.row(rowMargin, 0, 16, leftIcon, this.lx, this.ly), UI.row(rowMargin, 0, 16, rightIcon, this.rx, this.ry));
   }

   public void update() {
      this.lx.setValue(TimeUtils.toTime((double)this.keyframe.lx));
      this.ly.setValue((double)this.keyframe.ly);
      this.rx.setValue(TimeUtils.toTime((double)this.keyframe.rx));
      this.ry.setValue((double)this.keyframe.ry);
   }
}

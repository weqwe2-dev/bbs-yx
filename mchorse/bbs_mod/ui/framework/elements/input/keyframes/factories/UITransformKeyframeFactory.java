package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import java.util.function.Consumer;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITransformKeyframeFactory extends UIKeyframeFactory<Transform> {
   public UIPropTransform transform = new UITransformKeyframeFactory.UIPoseTransforms(this);

   public UITransformKeyframeFactory(Keyframe<Transform> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
      this.transform.enableHotkeys();
      this.transform.setTransform(keyframe.getValue());
      this.scroll.add(this.transform);
   }

   @Environment(EnvType.CLIENT)
   public static class UIPoseTransforms extends UIKeyframePropTransform {
      private UITransformKeyframeFactory editor;

      public UIPoseTransforms(UITransformKeyframeFactory editor) {
         this.editor = editor;
      }

      @Override
      protected UIKeyframes getKeyframes() {
         return this.editor.editor;
      }

      @Override
      protected void applyToSelection(Consumer<Transform> consumer) {
         apply(this.editor.editor, this.editor.keyframe, consumer);
      }

      @Override
      protected Transform getAutoKeyTransform(float tick) {
         UIKeyframeSheet sheet = this.editor.editor.getGraph().getSheet(this.editor.keyframe);
         Keyframe<Transform> target = sheet == null ? null : sheet.ensureKeyframe(tick);
         return target == null ? null : target.getValue();
      }

      public static void apply(UIKeyframes editor, Keyframe keyframe, Consumer<Transform> consumer) {
         UIReplaysEditorUtils.forEachSelectedKeyframe(editor, keyframe, selected -> {
            Transform transform = (Transform)selected.getValue();
            selected.preNotify();
            consumer.accept(transform);
            selected.postNotify();
         });
      }
   }
}

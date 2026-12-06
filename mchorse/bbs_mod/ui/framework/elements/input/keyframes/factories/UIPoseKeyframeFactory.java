package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.MobForm;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.MobFormRenderer;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.forms.renderers.mob.MobRig;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.utils.pose.UIPoseEditor;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIPoseKeyframeFactory extends UIKeyframeFactory<Pose> {
   public UIPoseKeyframeFactory.UIPoseFactoryEditor poseEditor;
   private Boolean wide;

   public UIPoseKeyframeFactory(Keyframe<Pose> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
      this.poseEditor = new UIPoseKeyframeFactory.UIPoseFactoryEditor(editor, keyframe);
      UIKeyframeSheet sheet = editor.getGraph().getSheet(keyframe);
      if (FormUtils.getForm(sheet.property) instanceof ModelForm modelForm) {
         ModelInstance model = ((ModelFormRenderer)FormUtilsClient.getRenderer(modelForm)).getModel();
         if (model != null) {
            this.poseEditor.setPose(keyframe.getValue(), model.getPoseGroup());
            this.poseEditor.fillGroups(model.model, model.getFlippedParts(), false, model.getDisabledBones());
         }
      } else if (FormUtils.getForm(sheet.property) instanceof MobForm mobForm) {
         MobRig rig = MobFormRenderer.getRig(mobForm);
         this.poseEditor.setPose(keyframe.getValue(), mobForm.mobID.get());
         if (rig == null) {
            this.poseEditor.fillGroups(FormUtilsClient.getRenderer(mobForm).getBones(), false);
         } else {
            this.poseEditor.fillGroups(rig, null, false, null);
         }
      }

      this.scroll.add(this.poseEditor);
   }

   @Override
   public void resize() {
      boolean wide = this.getFlex().getW() > 340;
      if (this.wide == null || this.wide != wide) {
         this.wide = wide;
         this.poseEditor.buildLayout(wide);

         for (UIElement child : this.scroll.getChildren(UIElement.class)) {
            child.noCulling();
         }
      }

      super.resize();
   }

   @Environment(EnvType.CLIENT)
   public static class UIPoseFactoryEditor extends UIPoseEditor {
      private UIKeyframes editor;
      private Keyframe<Pose> keyframe;

      public static void apply(UIKeyframes editor, Keyframe keyframe, Consumer<Pose> consumer) {
         UIReplaysEditorUtils.forEachSelectedKeyframe(editor, keyframe, selected -> {
            Pose pose = (Pose)selected.getValue();
            selected.preNotify();
            consumer.accept(pose);
            selected.postNotify();
         });
      }

      public static void apply(UIKeyframes editor, Keyframe keyframe, String group, Consumer<PoseTransform> consumer) {
         apply(editor, keyframe, pose -> consumer.accept(pose.getOrCreate(group)));
      }

      public static void apply(UIKeyframes editor, Keyframe keyframe, List<String> boneNames, Consumer<PoseTransform> consumer) {
         if (boneNames != null && !boneNames.isEmpty()) {
            apply(editor, keyframe, pose -> {
               for (String bone : boneNames) {
                  consumer.accept(pose.getOrCreate(bone));
               }
            });
         }
      }

      public static void applyBones(UIKeyframes editor, Keyframe keyframe, List<String> boneNames, BiConsumer<String, PoseTransform> consumer) {
         if (boneNames != null && !boneNames.isEmpty()) {
            apply(editor, keyframe, pose -> {
               for (String bone : boneNames) {
                  consumer.accept(bone, pose.getOrCreate(bone));
               }
            });
         }
      }

      public UIPoseFactoryEditor(UIKeyframes editor, Keyframe<Pose> keyframe) {
         this.editor = editor;
         this.keyframe = keyframe;
         this.groups.list.h(56);
         ((UIPoseKeyframeFactory.UIPoseTransforms)this.transform).setKeyframe(this);
      }

      @Override
      protected UIElement selectionAnchor() {
         return this.editor;
      }

      private String getGroup(PoseTransform transform) {
         return CollectionUtils.getKey(this.getPose().transforms, transform);
      }

      @Override
      protected UIPropTransform createTransformEditor() {
         return new UIPoseKeyframeFactory.UIPoseTransforms().enableHotkeys();
      }

      @Override
      protected void pastePose(MapType data) {
         List<String> current = new ArrayList<>(this.groups.list.getCurrent());
         apply(this.editor, this.keyframe, pose -> pose.fromData(data));
         this.groups.list.setCurrent(current);
         this.pickBones(this.groups.list.getCurrent());
      }

      @Override
      protected void flipPose() {
         List<String> current = new ArrayList<>(this.groups.list.getCurrent());
         apply(this.editor, this.keyframe, pose -> pose.flip(this.flippedParts));
         this.groups.list.setCurrent(current);
         this.pickBones(this.groups.list.getCurrent());
      }

      @Override
      protected void setFix(PoseTransform transform, float value) {
         apply(this.editor, this.keyframe, this.getGroup(transform), poseT -> poseT.fix = value);
      }

      @Override
      protected void setBoneVisible(PoseTransform transform, boolean value) {
         apply(this.editor, this.keyframe, this.getGroup(transform), poseT -> poseT.visible = value);
      }

      @Override
      protected void setColor(PoseTransform transform, int value) {
         apply(this.editor, this.keyframe, this.getGroup(transform), poseT -> poseT.color.set(value));
      }

      @Override
      protected void setLighting(PoseTransform poseTransform, float value) {
         apply(this.editor, this.keyframe, this.getGroup(poseTransform), poseT -> poseT.lighting = value);
      }

      @Override
      protected void setOverlay(PoseTransform poseTransform, int value) {
         apply(this.editor, this.keyframe, this.getGroup(poseTransform), poseT -> poseT.overlay.set(value));
      }
   }

   @Environment(EnvType.CLIENT)
   public static class UIPoseTransforms extends UIKeyframePropTransform {
      private UIPoseKeyframeFactory.UIPoseFactoryEditor editor;

      public void setKeyframe(UIPoseKeyframeFactory.UIPoseFactoryEditor editor) {
         this.editor = editor;
      }

      @Override
      protected boolean supportsMirror() {
         return true;
      }

      @Override
      protected void applyToSelection(Consumer<Transform> consumer) {
         Map<String, UIPoseEditor.BoneEdit> targets = this.editor.resolveBoneEdits(this.isMirrorEdit(), this.isAlternateInvert());
         UIPoseKeyframeFactory.UIPoseFactoryEditor.applyBones(
            this.editor.editor,
            this.editor.keyframe,
            new ArrayList<>(targets.keySet()),
            (bone, poseT) -> this.editor.applyToBone(targets.get(bone), poseT, consumer)
         );
      }

      @Override
      protected UIKeyframes getKeyframes() {
         return this.editor.editor;
      }

      @Override
      protected Transform getAutoKeyTransform(float tick) {
         UIKeyframeSheet sheet = this.editor.editor.getGraph().getSheet(this.editor.keyframe);
         Keyframe<Pose> target = sheet == null ? null : sheet.ensureKeyframe(tick);
         String bone = this.editor.getGroup();
         return target != null && bone != null ? target.getValue().getOrCreate(bone) : null;
      }

      @Override
      protected void reset() {
         this.applyToTarget(poseT -> {
            poseT.translate.set(0.0F, 0.0F, 0.0F);
            poseT.scale.set(1.0F, 1.0F, 1.0F);
            poseT.resetRotation();
         });
         this.refillTransform();
      }

      @Override
      public void endGesture() {
         UIReplaysEditorUtils.forEachSelectedKeyframe(this.editor.editor, this.editor.keyframe, selected -> selected.preNotify(1));
      }
   }
}

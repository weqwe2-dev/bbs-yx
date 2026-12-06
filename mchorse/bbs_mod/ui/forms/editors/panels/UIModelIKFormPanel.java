package mchorse.bbs_mod.ui.forms.editors.panels;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.cubic.IModel;
import mchorse.bbs_mod.cubic.ik.BoneIKIO;
import mchorse.bbs_mod.cubic.ik.IKControl;
import mchorse.bbs_mod.cubic.ik.JointDoF;
import mchorse.bbs_mod.cubic.ik.ModelIKRuntime;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.forms.utils.FormBone;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.forms.editors.utils.UIDebugOverlayContextMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UISliderTrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.bones.UIBonePicker;
import mchorse.bbs_mod.ui.utils.bones.UIBonePickerContextMenu;
import mchorse.bbs_mod.ui.utils.bones.UIBoneTreeList;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.pose.ModelIKManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIModelIKFormPanel extends UIBoneListFormPanel {
   private static final int MARKER_CHAIN = -205;
   private static final int MARKER_TARGET = -13369345;
   private static final int MARKER_POLE = -39169;
   private static final int MARKER_JOINT = -30686;
   private static final int MARKER_OFF = -7829368;
   public UIToggle debug;
   public UIToggle enabled;
   public UIBonePicker target;
   public UITrackpad chainLength;
   public UILabel chainPreview;
   public UIToggle pole;
   public UIBonePicker poleTarget;
   public UISliderTrackpad poleAngle;
   public UISliderTrackpad softness;
   public UISliderTrackpad weight;
   public UIToggle tipRotation;
   public UIToggle classic;
   public UIIcon lockX;
   public UIIcon lockY;
   public UIIcon lockZ;
   public UIToggle limitX;
   public UIToggle limitY;
   public UIToggle limitZ;
   public UISliderTrackpad limitMinX;
   public UISliderTrackpad limitMaxX;
   public UISliderTrackpad limitMinY;
   public UISliderTrackpad limitMaxY;
   public UISliderTrackpad limitMinZ;
   public UISliderTrackpad limitMaxZ;
   public UISliderTrackpad stiffnessX;
   public UISliderTrackpad stiffnessY;
   public UISliderTrackpad stiffnessZ;
   public UIToggle stretch;
   public UIToggle squash;
   private UIElement poleRow;
   private UIElement chainLengthRow;
   private UIElement weightRow;
   private UISection advancedSection;
   private UIElement limitRowX;
   private UIElement limitRowY;
   private UIElement limitRowZ;
   private final Map<String, UIBoneTreeList.Marker[]> boneMarkers = new HashMap<>();

   public UIModelIKFormPanel(UIForm editor) {
      super(editor);
      this.bones.markers(this.boneMarkers::get, UIKeys.FORMS_EDITORS_MODEL_IK_BONES_TOOLTIP);
      this.bonePresets(
         ModelIKManager.INSTANCE,
         "_CopyModelIK",
         UIKeys.FORMS_EDITORS_MODEL_IK_CONTEXT_COPY,
         UIKeys.FORMS_EDITORS_MODEL_IK_CONTEXT_PASTE,
         UIKeys.FORMS_EDITORS_MODEL_IK_CONTEXT_RESET,
         UIKeys.FORMS_EDITORS_MODEL_IK_CONTEXT_SAVE,
         UIKeys.FORMS_EDITORS_MODEL_IK_CONTEXT_NAME
      );
      this.debug = new UIToggle(UIKeys.FORMS_EDITORS_MODEL_IK_DEBUG, b -> BBSSettings.ikDebug.enabled.set(Boolean.valueOf(b.getValue())));
      this.debug.setValue(BBSSettings.ikDebug.enabled.get());
      this.debug.context(() -> new UIDebugOverlayContextMenu(BBSSettings.ikDebug));
      this.enabled = new UIToggle(UIKeys.FORMS_EDITORS_MODEL_IK_ENABLED, b -> {
         this.editControl(c -> c.enabled = b.getValue());
         this.updateFields();
      });
      this.enabled.h(16);
      this.target = new UIBonePicker(bone -> {
         if (this.form != null && !this.selectedBone.isEmpty()) {
            if (!this.isCyclic(bone)) {
               this.form.bones.getOrCreate(this.selectedBone).ikTarget.set(bone);
               this.updateFields();
            }
         }
      });
      this.target.menu(picker -> {
         if (!this.selectedBone.isEmpty()) {
            this.fillBoneMenu(picker, this.readBone(b -> b.ikTarget.get(), ""), this::isCyclic);
         }
      });
      this.target.viewport(this.viewportBonePicking());
      this.target.tooltip(UIKeys.FORMS_EDITORS_MODEL_IK_TARGET);
      this.resetBone(this.target, bone -> bone.ikTarget);
      this.chainLength = new UITrackpad(v -> {
         this.editBone(bone -> bone.ikChainLength.set(Integer.valueOf(Math.max(0, (int)v.floatValue()))));
         this.updateFields();
      });
      this.chainLength.limit(0.0).integer();
      this.chainLength.tooltip(UIKeys.FORMS_EDITORS_MODEL_IK_CHAIN_LENGTH);
      this.resetBone(this.chainLength, bone -> bone.ikChainLength);
      this.chainPreview = UI.label(IKey.EMPTY, 14, -5592406);
      this.chainPreview.labelAnchor(0.0F, 0.5F);
      this.pole = new UIToggle(UIKeys.FORMS_EDITORS_MODEL_IK_POLE, b -> {
         this.editControl(c -> c.pole = b.getValue());
         this.updateFields();
      });
      this.pole.h(16);
      this.poleTarget = new UIBonePicker(bone -> {
         if (this.form != null && !this.selectedBone.isEmpty()) {
            this.form.bones.getOrCreate(this.selectedBone).ikPoleTarget.set(bone);
            this.updateFields();
         }
      });
      this.poleTarget.menu(picker -> {
         if (!this.selectedBone.isEmpty()) {
            this.fillBoneMenu(picker, this.readBone(b -> b.ikPoleTarget.get(), ""), null);
         }
      });
      this.poleTarget.viewport(this.viewportBonePicking());
      this.poleTarget.tooltip(UIKeys.FORMS_EDITORS_MODEL_IK_POLE_TARGET);
      this.resetBone(this.poleTarget, bone -> bone.ikPoleTarget);
      this.poleAngle = new UISliderTrackpad(v -> this.editControl(c -> c.poleAngle = v.floatValue()));
      this.poleAngle.angle180();
      this.poleAngle.tooltip(UIKeys.FORMS_EDITORS_MODEL_IK_POLE_ANGLE);
      this.softness = new UISliderTrackpad(v -> this.editControl(c -> c.softness = v.floatValue()));
      this.softness.normalized();
      this.softness.tooltip(UIKeys.FORMS_EDITORS_MODEL_IK_SOFTNESS);
      this.weight = new UISliderTrackpad(v -> this.editControl(c -> c.weight = v.floatValue()));
      this.weight.normalized();
      this.weight.tooltip(UIKeys.FORMS_EDITORS_MODEL_IK_WEIGHT);
      this.tipRotation = new UIToggle(
         UIKeys.FORMS_EDITORS_MODEL_IK_TIP_ROTATION, b -> this.editBone(bone -> bone.ikTipRotation.set(Boolean.valueOf(b.getValue())))
      );
      this.stretch = new UIToggle(UIKeys.FORMS_EDITORS_MODEL_IK_STRETCH, b -> this.editBone(bone -> bone.ikStretch.set(Boolean.valueOf(b.getValue()))));
      this.stretch.tooltip(UIKeys.FORMS_EDITORS_MODEL_IK_STRETCH_TOOLTIP);
      this.squash = new UIToggle(UIKeys.FORMS_EDITORS_MODEL_IK_SQUASH, b -> this.editBone(bone -> bone.ikSquash.set(Boolean.valueOf(b.getValue()))));
      this.squash.tooltip(UIKeys.FORMS_EDITORS_MODEL_IK_SQUASH_TOOLTIP);
      this.classic = new UIToggle(UIKeys.FORMS_EDITORS_MODEL_IK_CLASSIC, b -> {
         this.editBone(bone -> bone.ikClassic.set(Boolean.valueOf(b.getValue())));
         this.updateFields();
      });
      this.classic.tooltip(UIKeys.FORMS_EDITORS_MODEL_IK_CLASSIC_TOOLTIP);
      this.resetBone(this.tipRotation, bone -> bone.ikTipRotation);
      this.resetBone(this.stretch, bone -> bone.ikStretch);
      this.resetBone(this.squash, bone -> bone.ikSquash);
      this.resetBone(this.classic, bone -> bone.ikClassic);
      UISection settings = this.section(UIKeys.FORMS_EDITORS_MODEL_IK_SETTINGS, "ik.chain", true);
      this.poleRow = UI.labelRow(this.pole, this.poleTarget);
      this.chainLengthRow = UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_IK_CHAIN_LENGTH, this.chainLength);
      this.weightRow = UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_IK_WEIGHT, this.weight);
      settings.fields.add(UI.labelRow(this.enabled, this.target), this.poleRow, this.chainLengthRow, this.chainPreview, this.weightRow);
      this.advancedSection = this.section(UIKeys.FORMS_EDITORS_MODEL_IK_ADVANCED, "ik.advanced", false);
      this.advancedSection
         .fields
         .add(
            UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_IK_POLE_ANGLE, this.poleAngle),
            UI.labelRow(UIKeys.FORMS_EDITORS_MODEL_IK_SOFTNESS, this.softness),
            this.tipRotation,
            this.stretch,
            this.squash,
            this.classic
         );
      this.lockX = this.jointLock(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_LOCK.format("X"), j -> j.lockX, (j, v) -> j.lockX = v);
      this.lockY = this.jointLock(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_LOCK.format("Y"), j -> j.lockY, (j, v) -> j.lockY = v);
      this.lockZ = this.jointLock(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_LOCK.format("Z"), j -> j.lockZ, (j, v) -> j.lockZ = v);
      this.limitX = this.jointToggle(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_LIMIT.format("X"), (j, v) -> j.limitX = v);
      this.limitY = this.jointToggle(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_LIMIT.format("Y"), (j, v) -> j.limitY = v);
      this.limitZ = this.jointToggle(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_LIMIT.format("Z"), (j, v) -> j.limitZ = v);
      this.limitMinX = this.jointDegrees(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_MIN.format("X"), 16728153, (j, v) -> j.minX = v);
      this.limitMaxX = this.jointDegrees(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_MAX.format("X"), 16728153, (j, v) -> j.maxX = v);
      this.limitMinY = this.jointDegrees(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_MIN.format("Y"), 5888320, (j, v) -> j.minY = v);
      this.limitMaxY = this.jointDegrees(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_MAX.format("Y"), 5888320, (j, v) -> j.maxY = v);
      this.limitMinZ = this.jointDegrees(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_MIN.format("Z"), 4223999, (j, v) -> j.minZ = v);
      this.limitMaxZ = this.jointDegrees(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_MAX.format("Z"), 4223999, (j, v) -> j.maxZ = v);
      this.stiffnessX = this.jointStiffness(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_STIFFNESS.format("X"), 16728153, (j, v) -> j.stiffnessX = v);
      this.stiffnessY = this.jointStiffness(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_STIFFNESS.format("Y"), 5888320, (j, v) -> j.stiffnessY = v);
      this.stiffnessZ = this.jointStiffness(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_STIFFNESS.format("Z"), 4223999, (j, v) -> j.stiffnessZ = v);
      UISection joint = this.section(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT, "ik.joint", false);
      this.limitRowX = UI.row(this.limitMinX, this.limitMaxX);
      this.limitRowY = UI.row(this.limitMinY, this.limitMaxY);
      this.limitRowZ = UI.row(this.limitMinZ, this.limitMaxZ);
      joint.fields
         .add(
            this.jointAxisHeader(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_AXIS.format(UIKeys.GENERAL_X), this.lockX, this.limitX),
            this.limitRowX,
            this.jointAxisHeader(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_AXIS.format(UIKeys.GENERAL_Y), this.lockY, this.limitY),
            this.limitRowY,
            this.jointAxisHeader(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_AXIS.format(UIKeys.GENERAL_Z), this.lockZ, this.limitZ),
            this.limitRowZ,
            UI.label(UIKeys.FORMS_EDITORS_MODEL_IK_JOINT_STIFFNESS_TITLE),
            UI.row(this.stiffnessX, this.stiffnessY, this.stiffnessZ)
         );
      this.options.add(new IUIElement[]{this.debugRow(this.debug, BBSSettings.ikDebug), this.bonesSearch, settings, this.advancedSection, joint});
   }

   private UIElement jointAxisHeader(IKey label, UIIcon lock, UIToggle limit) {
      UIElement row = new UIElement();
      row.row(3).preferred(0).height(16);
      row.add(UI.label(label, 16).labelAnchor(0.0F, 0.5F), lock.w(20), limit.w(26));
      return row;
   }

   private UIIcon jointLock(IKey tooltip, Predicate<JointDoF> getter, BiConsumer<JointDoF, Boolean> setter) {
      UIIcon icon = new UIIcon(() -> getter.test(this.currentJoint()) ? Icons.LOCKED : Icons.UNLOCKED, b -> {
         this.editJoint(j -> setter.accept(j, !getter.test(j)));
         this.updateFields();
      }) {
         @Override
         protected void renderSkin(UIContext context) {
            if (getter.test(UIModelIKFormPanel.this.currentJoint())) {
               context.batcher.highlight(this.area, Direction.BOTTOM);
            }

            super.renderSkin(context);
         }
      };
      icon.wh(16, 16);
      icon.tooltip(tooltip);
      return icon;
   }

   private UIToggle jointToggle(IKey label, BiConsumer<JointDoF, Boolean> setter) {
      UIToggle toggle = new UIToggle(IKey.EMPTY, b -> {
         this.editJoint(j -> setter.accept(j, b.getValue()));
         this.updateFields();
      });
      toggle.tooltip(label);
      return toggle;
   }

   private UISliderTrackpad jointDegrees(IKey tooltip, int color, BiConsumer<JointDoF, Float> setter) {
      UISliderTrackpad pad = new UISliderTrackpad(v -> this.editJoint(j -> setter.accept(j, v.floatValue())));
      pad.angle180();
      pad.tooltip(tooltip);
      pad.textbox.setColor(color);
      return pad;
   }

   private UISliderTrackpad jointStiffness(IKey tooltip, int color, BiConsumer<JointDoF, Float> setter) {
      UISliderTrackpad pad = new UISliderTrackpad(v -> this.editJoint(j -> setter.accept(j, v.floatValue())));
      pad.normalized();
      pad.tooltip(tooltip);
      pad.textbox.setColor(color);
      return pad;
   }

   @Override
   protected float getDefaultOptionsWidth() {
      return 0.3F;
   }

   @Override
   public void startEdit(ModelForm form) {
      this.debug.setValue(BBSSettings.ikDebug.enabled.get());
      super.startEdit(form);
   }

   @Override
   protected void setElementsEnabled(boolean enabled) {
      this.bonesSearch.setEnabled(enabled);
      this.bones.setEnabled(enabled);
      this.enabled.setEnabled(enabled);
      this.target.setEnabled(enabled);
      this.chainLength.setEnabled(enabled);
      this.pole.setEnabled(enabled);
      this.poleTarget.setEnabled(enabled);
      this.poleAngle.setEnabled(enabled);
      this.softness.setEnabled(enabled);
      this.weight.setEnabled(enabled);
      this.tipRotation.setEnabled(enabled);
      this.stretch.setEnabled(enabled);
      this.squash.setEnabled(enabled);
      this.classic.setEnabled(enabled);
      this.setJointEnabled(enabled);
   }

   private void setJointEnabled(boolean enabled) {
      this.lockX.setEnabled(enabled);
      this.lockY.setEnabled(enabled);
      this.lockZ.setEnabled(enabled);
      this.limitX.setEnabled(enabled);
      this.limitY.setEnabled(enabled);
      this.limitZ.setEnabled(enabled);
      this.limitMinX.setEnabled(enabled);
      this.limitMaxX.setEnabled(enabled);
      this.limitMinY.setEnabled(enabled);
      this.limitMaxY.setEnabled(enabled);
      this.limitMinZ.setEnabled(enabled);
      this.limitMaxZ.setEnabled(enabled);
      this.stiffnessX.setEnabled(enabled);
      this.stiffnessY.setEnabled(enabled);
      this.stiffnessZ.setEnabled(enabled);
   }

   private void fillBoneMenu(UIBonePickerContextMenu picker, String current, Predicate<String> disabled) {
      if (this.modelInstance != null && this.modelInstance.model != null) {
         picker.bones(this.modelInstance.model, this.modelInstance.getDisabledBones()).none().disabled(disabled).set(current);
      }
   }

   private IKControl currentControl() {
      FormBone bone = this.selectedFormBone();
      return bone == null ? IKControl.DEFAULT : bone.ik.get();
   }

   private JointDoF currentJoint() {
      FormBone bone = this.selectedFormBone();
      return bone == null ? JointDoF.FREE : bone.joint.get();
   }

   @Override
   protected void editBone(Consumer<FormBone> edit) {
      super.editBone(edit);
      this.updateMarkers();
   }

   private void editControl(Consumer<IKControl> edit) {
      this.editBone(bone -> {
         IKControl control = bone.ik.get().copy();
         edit.accept(control);
         bone.ik.set(control);
      });
   }

   private void editJoint(Consumer<JointDoF> edit) {
      this.editBone(bone -> {
         JointDoF joint = bone.joint.get().copy();
         edit.accept(joint);
         bone.joint.set(joint);
      });
   }

   private void updateMarkers() {
      this.boneMarkers.clear();
      IModel model = this.modelInstance == null ? null : this.modelInstance.model;
      if (model != null && this.form != null) {
         Set<String> touched = new HashSet<>();
         Set<String> driven = new HashSet<>();
         Set<String> targets = new HashSet<>();
         Set<String> poles = new HashSet<>();
         Set<String> offControllers = new HashSet<>();

         for (BaseValue value : this.form.bones.getAll()) {
            if (value instanceof FormBone) {
               FormBone bone = (FormBone)value;
               String tip = bone.getId();
               if (bone.hasChain()) {
                  IKControl control = bone.ik.get();
                  touched.add(tip);
                  if (control.enabled) {
                     driven.addAll(ModelIKRuntime.chainBones(model, tip, bone.ikChainLength.get()));
                     targets.add(bone.ikTarget.get());
                     if (control.pole && !bone.ikPoleTarget.get().isEmpty()) {
                        poles.add(bone.ikPoleTarget.get());
                     }
                  } else {
                     offControllers.add(bone.ikTarget.get());
                  }
               }

               if (!bone.joint.get().isFree()) {
                  touched.add(tip);
               }
            }
         }

         touched.addAll(driven);
         touched.addAll(targets);
         touched.addAll(poles);
         touched.addAll(offControllers);

         for (String name : touched) {
            FormBone bonex = this.form.bones.getBone(name);
            boolean hasChain = bonex != null && bonex.hasChain();
            UIBoneTreeList.Marker slotChain = null;
            UIBoneTreeList.Marker slotController = null;
            UIBoneTreeList.Marker slotJoint = null;
            if (hasChain) {
               slotChain = new UIBoneTreeList.Marker(bonex.ik.get().enabled ? -205 : -7829368, false);
            } else if (driven.contains(name)) {
               slotChain = new UIBoneTreeList.Marker(-205, true);
            }

            if (targets.contains(name)) {
               slotController = new UIBoneTreeList.Marker(-13369345, false);
            } else if (poles.contains(name)) {
               slotController = new UIBoneTreeList.Marker(-39169, false);
            } else if (offControllers.contains(name)) {
               slotController = new UIBoneTreeList.Marker(-7829368, true);
            }

            if (bonex != null && !bonex.joint.get().isFree()) {
               slotJoint = new UIBoneTreeList.Marker(-30686, false);
            }

            this.boneMarkers.put(name, new UIBoneTreeList.Marker[]{slotChain, slotController, slotJoint});
         }
      }
   }

   @Override
   protected void updateFields() {
      if (this.target != null && this.enabled != null) {
         this.updateMarkers();
         FormBone formBone = this.selectedFormBone();
         IKControl control = this.currentControl();
         JointDoF joint = this.currentJoint();
         String targetLabel = formBone == null ? "" : formBone.ikTarget.get();
         boolean hasChain = formBone != null && formBone.hasChain();
         boolean active = formBone != null && control.enabled;
         boolean poleOn = formBone != null && control.pole;
         boolean canEdit = !this.selectedBone.isEmpty() && this.bones.isEnabled() && active;
         int chainLength = formBone == null ? 0 : formBone.ikChainLength.get();
         boolean cyclicTarget = this.isCyclic(targetLabel);
         boolean cyclicPole = formBone != null && this.isCyclic(formBone.ikPoleTarget.get());
         String chain = hasChain ? this.chainPreviewText(chainLength) : "";
         this.target.setLabel(IKey.constant(this.formatBone(targetLabel) + (cyclicTarget ? UIKeys.FORMS_EDITORS_MODEL_IK_CYCLE.get() : "")));
         this.chainLength.setValue((double)chainLength);
         this.chainPreview.label = chain.isEmpty() ? UIKeys.FORMS_EDITORS_MODEL_IK_CHAIN_EMPTY : IKey.constant(chain);
         this.pole.setValue(poleOn);
         this.poleTarget
            .setLabel(
               IKey.constant(
                  this.formatBone(formBone == null ? "" : formBone.ikPoleTarget.get()) + (cyclicPole ? UIKeys.FORMS_EDITORS_MODEL_IK_POLE_CYCLE.get() : "")
               )
            );
         this.poleAngle.setValue((double)control.poleAngle);
         this.softness.setValue((double)control.softness);
         this.weight.setValue((double)control.weight);
         this.tipRotation.setValue(formBone != null && formBone.ikTipRotation.get());
         this.stretch.setValue(formBone != null && formBone.ikStretch.get());
         this.squash.setValue(formBone != null && formBone.ikSquash.get());
         this.classic.setValue(formBone != null && formBone.ikClassic.get());
         boolean classicFallsBack = formBone != null && formBone.ikClassic.get() && this.classicFallsBack(formBone);
         this.classic.label = classicFallsBack ? UIKeys.FORMS_EDITORS_MODEL_IK_CLASSIC_FALLBACK : UIKeys.FORMS_EDITORS_MODEL_IK_CLASSIC;
         this.enabled.setEnabled(this.bones.isEnabled() && !this.selectedBone.isEmpty());
         this.enabled.setValue(active);
         this.limitX.setValue(joint.limitX);
         this.limitY.setValue(joint.limitY);
         this.limitZ.setValue(joint.limitZ);
         this.limitMinX.setValue((double)joint.minX);
         this.limitMaxX.setValue((double)joint.maxX);
         this.limitMinY.setValue((double)joint.minY);
         this.limitMaxY.setValue((double)joint.maxY);
         this.limitMinZ.setValue((double)joint.minZ);
         this.limitMaxZ.setValue((double)joint.maxZ);
         this.stiffnessX.setValue((double)joint.stiffnessX);
         this.stiffnessY.setValue((double)joint.stiffnessY);
         this.stiffnessZ.setValue((double)joint.stiffnessZ);
         boolean canEditJoint = !this.selectedBone.isEmpty() && this.bones.isEnabled();
         this.limitRowX.setVisible(joint.limitX);
         this.limitRowY.setVisible(joint.limitY);
         this.limitRowZ.setVisible(joint.limitZ);
         this.setJointEnabled(canEditJoint);
         this.limitMinX.setEnabled(canEditJoint && joint.limitX);
         this.limitMaxX.setEnabled(canEditJoint && joint.limitX);
         this.limitMinY.setEnabled(canEditJoint && joint.limitY);
         this.limitMaxY.setEnabled(canEditJoint && joint.limitY);
         this.limitMinZ.setEnabled(canEditJoint && joint.limitZ);
         this.limitMaxZ.setEnabled(canEditJoint && joint.limitZ);
         this.target.setVisible(active);
         this.poleRow.setVisible(active);
         this.chainLengthRow.setVisible(active);
         this.chainPreview.setVisible(active);
         this.weightRow.setVisible(active);
         this.advancedSection.setVisible(active);
         this.options.resize();
         this.target.setEnabled(canEdit);
         this.chainLength.setEnabled(canEdit);
         this.pole.setEnabled(canEdit);
         this.poleTarget.setEnabled(canEdit && poleOn);
         this.poleAngle.setEnabled(canEdit && poleOn);
         this.softness.setEnabled(canEdit);
         this.weight.setEnabled(canEdit);
         this.tipRotation.setEnabled(canEdit);
         this.stretch.setEnabled(canEdit);
         this.squash.setEnabled(canEdit);
         this.classic.setEnabled(canEdit);
      }
   }

   private String chainPreviewText(int chainLength) {
      IModel model = this.modelInstance == null ? null : this.modelInstance.model;
      return model != null && !this.selectedBone.isEmpty() ? String.join(" → ", ModelIKRuntime.chainBones(model, this.selectedBone, chainLength)) : "";
   }

   private boolean classicFallsBack(FormBone formBone) {
      IModel model = this.modelInstance == null ? null : this.modelInstance.model;
      if (model != null && this.form != null) {
         if (!ModelIKRuntime.isClassicShape(model, this.selectedBone, formBone.ikChainLength.get(), formBone.ikTipRotation.get())) {
            return true;
         } else {
            List<String> mine = ModelIKRuntime.chainBones(model, this.selectedBone, formBone.ikChainLength.get());

            for (BaseValue value : this.form.bones.getAll()) {
               if (value instanceof FormBone) {
                  FormBone other = (FormBone)value;
                  if (!other.getId().equals(this.selectedBone) && other.hasChain() && other.ik.get().enabled) {
                     for (String bone : ModelIKRuntime.chainBones(model, other.getId(), other.ikChainLength.get())) {
                        if (mine.contains(bone)) {
                           return true;
                        }
                     }
                  }
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private String formatBone(String bone) {
      return bone != null && !bone.isEmpty() ? bone : "-";
   }

   private boolean isCyclic(String bone) {
      if (bone != null && !bone.isEmpty() && this.modelInstance != null && this.modelInstance.model != null) {
         int chainLength = this.readBone(b -> b.ikChainLength.get(), Integer.valueOf(0));
         return ModelIKRuntime.isCyclicTarget(this.modelInstance.model, this.selectedBone, chainLength, bone);
      } else {
         return false;
      }
   }

   @Override
   protected MapType toPresetData() {
      return this.form == null ? new MapType() : BoneIKIO.write(this.form.bones);
   }

   @Override
   protected void applyPresetData(MapType map) {
      if (this.form != null) {
         BoneIKIO.read(map, this.form.bones, true);
         this.updateFields();
      }
   }
}

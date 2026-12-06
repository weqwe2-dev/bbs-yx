package mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.film.AnchorRebase;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.utils.Anchor;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.controller.ReplayContextAction;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIconToggles;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.context.UISimpleContextMenu;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.bones.UIBonePickerContextMenu;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.pose.Transform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIAnchorKeyframeFactory extends UIKeyframeFactory<Anchor> {
   private UIButton actor = new UIButton(UIKeys.GENERIC_KEYFRAMES_ANCHOR_PICK_ACTOR, b -> this.displayActors());
   private UIButton attachment = new UIButton(UIKeys.GENERIC_KEYFRAMES_ANCHOR_PICK_ATTACHMENT, b -> {
      this.getPanel().getController().picker.cancelTargetPick();
      displayAttachments(this.getPanel(), this.keyframe.getValue().replay, this.keyframe.getValue().attachment, this::setAttachment);
   });
   private UIToggle keepTransform = new UIToggle(
      UIKeys.GENERIC_KEYFRAMES_ANCHOR_KEEP_TRANSFORM,
      BBSSettings.anchorKeepTransform.get(),
      b -> BBSSettings.anchorKeepTransform.set(Boolean.valueOf(b.getValue()))
   );
   private UIIconToggles inherit;
   public UIPropTransform transform;

   public static void displayActors(UIContext context, Map<String, IEntity> entities, String value, Consumer<String> callback) {
      List<UIFilmPanel> children = context.menu.main.getChildren(UIFilmPanel.class);
      UIFilmPanel panel = children.isEmpty() ? null : children.get(0);
      List<Replay> replays = panel != null ? panel.getData().replays.getList() : List.of();
      UISimpleContextMenu replayMenu = new UISimpleContextMenu();
      replayMenu.actions.scroll.scrollItemSize = 30;
      context.replaceContextMenu(menu -> {
         menu.custom(replayMenu);
         menu.autoKeys();
         menu.action(Icons.CLOSE, UIKeys.GENERAL_NONE, 16728153, () -> callback.accept(""));

         for (Replay replay : replays) {
            String actor = replay.getId();
            IEntity entity = entities.get(actor);
            if (entity != null) {
               int color = actor.equals(value) ? BBSSettings.primaryColor(0) : 0;
               menu.action(new ReplayContextAction(replay, IKey.raw(replay.getName()), () -> callback.accept(actor), color));
            }
         }
      });
   }

   public static void displayAttachments(UIFilmPanel panel, String replayId, String value, Consumer<String> consumer) {
      IEntity entity = panel.getController().getEntities().get(replayId);
      if (entity != null && entity.getForm() != null) {
         Form form = entity.getForm();
         Set<String> attachments = FormUtilsClient.getRenderer(form).collectMatrices(entity, 0.0F).keySet();
         if (!attachments.isEmpty()) {
            UIBonePickerContextMenu picker = new UIBonePickerContextMenu(consumer);
            picker.attachments(form, attachments).set(value);
            panel.getContext().replaceContextMenu(picker);
         }
      }
   }

   public UIAnchorKeyframeFactory(Keyframe<Anchor> keyframe, UIKeyframes editor) {
      super(keyframe, editor);
      this.keepTransform.tooltip(UIKeys.GENERIC_KEYFRAMES_ANCHOR_KEEP_TRANSFORM_TOOLTIP);
      this.inherit = new UIIconToggles(null)
         .add(
            Icons.ALL_DIRECTIONS,
            UIKeys.INHERIT_POSITION,
            () -> this.keyframe.getValue().inheritPosition,
            v -> this.retarget(anchor -> anchor.inheritPosition = v)
         )
         .add(Icons.ORBIT, UIKeys.INHERIT_ROTATION, () -> this.keyframe.getValue().inheritRotation, v -> this.retarget(anchor -> anchor.inheritRotation = v))
         .add(Icons.SCALE, UIKeys.INHERIT_SCALE, () -> this.keyframe.getValue().inheritScale, v -> this.retarget(anchor -> anchor.inheritScale = v));
      this.transform = new UIAnchorKeyframeFactory.UIAnchorTransforms(this);
      this.transform.enableHotkeys();
      this.transform.setTransform(keyframe.getValue().transform);
      UIIcon pickActor = new UIIcon(Icons.EYEDROPPER, b -> this.pickTarget(b, false));
      UIIcon pickAttachment = new UIIcon(Icons.EYEDROPPER, b -> this.pickTarget(b, true));
      pickActor.wh(16, 16);
      pickAttachment.wh(16, 16);
      pickActor.highlight(() -> this.getPanel() != null && this.getPanel().getController().picker.isPickingTarget(pickActor), Direction.BOTTOM);
      pickAttachment.highlight(() -> this.getPanel() != null && this.getPanel().getController().picker.isPickingTarget(pickAttachment), Direction.BOTTOM);
      pickActor.tooltip(UIKeys.GENERIC_KEYFRAMES_ANCHOR_PICK_ACTOR);
      pickAttachment.tooltip(UIKeys.GENERIC_KEYFRAMES_ANCHOR_PICK_ATTACHMENT);
      this.scroll
         .add(
            new IUIElement[]{
               UI.row(this.actor, pickActor),
               UI.row(this.attachment, pickAttachment),
               this.keepTransform,
               this.inherit.labelRow(UIKeys.INHERIT_TITLE),
               this.transform
            }
         );
   }

   private void pickTarget(UIIcon owner, boolean bone) {
      UIFilmPanel panel = this.getPanel();
      Replay replay = panel == null ? null : panel.replayEditor.getReplay();
      if (replay != null) {
         panel.getController().picker.toggleTargetPick(owner, replay.getId(), (actor, pair) -> {
            String attachment = bone ? StringUtils.combinePaths(FormUtils.getPath(pair.a), pair.b) : "";
            this.retarget(anchor -> {
               anchor.replay = actor;
               anchor.attachment = attachment;
            });
         });
      }
   }

   private void displayActors() {
      UIFilmPanel panel = this.getPanel();
      panel.getController().picker.cancelTargetPick();
      displayActors(this.getContext(), panel.getController().getEntities(), this.keyframe.getValue().replay, this::setActor);
   }

   private void setActor(String actor) {
      this.retarget(anchor -> anchor.replay = actor);
   }

   private void setAttachment(String attachment) {
      this.retarget(anchor -> anchor.attachment = attachment);
   }

   private void retarget(Consumer<Anchor> change) {
      Anchor from = this.keyframe.getValue().copy();
      Anchor to = from.copy();
      change.accept(to);
      boolean rebased = BBSSettings.anchorKeepTransform.get() && this.rebase(from, to);
      BaseValue.edit(this.keyframe, keyframe -> {
         Anchor anchor = keyframe.getValue();
         change.accept(anchor);
         if (rebased) {
            anchor.transform.copy(to.transform);
         }
      });
      if (rebased) {
         this.transform.setTransform(this.keyframe.getValue().transform);
      }
   }

   private boolean rebase(Anchor from, Anchor to) {
      UIFilmPanel panel = this.getPanel();
      Replay replay = panel == null ? null : panel.replayEditor.getReplay();
      if (replay == null) {
         return false;
      } else {
         Map<String, IEntity> entities = panel.getController().getEntities();
         return AnchorRebase.keepWorldTransform(entities, entities.get(replay.getId()), replay, 0.0F, from, to);
      }
   }

   private UIFilmPanel getPanel() {
      return this.getParent(UIFilmPanel.class);
   }

   @Environment(EnvType.CLIENT)
   public static class UIAnchorTransforms extends UIKeyframePropTransform {
      private final UIAnchorKeyframeFactory editor;

      public UIAnchorTransforms(UIAnchorKeyframeFactory editor) {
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
         Keyframe<?> target = sheet == null ? null : sheet.ensureKeyframe(tick);
         return target == null ? null : ((Anchor)target.getValue()).transform;
      }

      public static void apply(UIKeyframes editor, Keyframe<?> keyframe, Consumer<Transform> consumer) {
         UIReplaysEditorUtils.forEachSelectedKeyframe(editor, keyframe, selected -> {
            Anchor anchor = (Anchor)selected.getValue();
            selected.preNotify();
            consumer.accept(anchor.transform);
            selected.postNotify();
         });
      }
   }
}

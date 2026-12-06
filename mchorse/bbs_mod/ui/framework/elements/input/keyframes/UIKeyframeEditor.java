package mchorse.bbs_mod.ui.framework.elements.input.keyframes;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import mchorse.bbs_mod.camera.clips.overwrite.KeyframeClip;
import mchorse.bbs_mod.data.DataStorageUtils;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.film.replays.tracks.TrackKind;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIAnchorKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIPoseKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIPoseTransformKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UITransformKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.utils.UITimelinePanel;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIKeyframeEditor extends UITimelinePanel {
   public static final int[] COLORS = new int[]{16728153, 5888320, 4223999, 3407871, 16738047, 16777011, 13421772, 16716947};
   public UIKeyframes view;
   public UIKeyframeFactory editor;

   public UIKeyframeEditor(Function<Consumer<Keyframe>, UIKeyframes> factory) {
      this.view = factory.apply(this::pickKeyframe);
      this.view.changed(() -> {
         if (this.editor != null) {
            this.editor.update();
         }
      });
      this.add(this.view.full(this).w(1.0F, -140));
   }

   @Override
   protected UIElement getPropertiesPanel() {
      return this.editor;
   }

   @Override
   protected UIElement getTimeline() {
      return this.view;
   }

   public UIKeyframeEditor target(UIElement target) {
      this.setTarget(target);
      this.setEmptyState(this::getEmptyLabel);
      this.view.resetFlex().full(this).w(1.0F);
      return this;
   }

   private IKey getEmptyLabel() {
      for (UIKeyframeSheet sheet : this.view.getGraph().getSheets()) {
         if (!sheet.channel.isEmpty()) {
            return UIKeys.KEYFRAMES_EMPTY_PICK;
         }
      }

      return UIKeys.KEYFRAMES_EMPTY_ADD;
   }

   private void pickKeyframe(Keyframe keyframe) {
      UIKeyframeFactory.saveScroll(this.editor);
      if (this.editor != null) {
         this.editor.removeFromParent();
         this.editor = null;
      }

      if (keyframe != null) {
         this.editor = UIKeyframeFactory.createPanel(keyframe, this.view);
         if (this.editor != null) {
            this.attachPropertiesPanel(this.editor, 140);
            this.editor.setVisible(this.propertiesVisible);
            this.resize();
            if (this.target != null) {
               this.target.resize();
               this.editor.resize();
            }
         }
      }

      this.resize();
      if (this.editor != null) {
         this.editor.restoreScroll();
      }
   }

   public void setChannel(KeyframeChannel channel, int color) {
      this.view.removeAllSheets();
      this.view.addSheet(new UIKeyframeSheet(color, channel, null));
      this.pickKeyframe(null);
   }

   public void setClip(KeyframeClip clip) {
      this.view.removeAllSheets();

      for (int i = 0; i < clip.channels.length; i++) {
         KeyframeChannel channel = clip.channels[i];
         this.view.addSheet(new UIKeyframeSheet(COLORS[i], channel, null));
      }

      this.pickKeyframe(null);
   }

   public UIKeyframeSheet getSheet(Keyframe keyframe) {
      if (keyframe == null) {
         return null;
      } else {
         for (UIKeyframeSheet sheet : this.view.getGraph().getSheets()) {
            if (sheet.channel == keyframe.getParent()) {
               return sheet;
            }
         }

         return null;
      }
   }

   public Pair<String, TransformSpace> getBone() {
      UIKeyframeFactory editor = this.editor;
      String bone = null;
      TransformSpace space = TransformSpace.LOCAL;
      if (editor instanceof UIPoseKeyframeFactory pose) {
         UIKeyframeSheet sheet = this.getSheet(editor.getKeyframe());
         String currentFirst = pose.poseEditor.groups.list.getCurrentFirst();
         if (sheet != null) {
            String id = StringUtils.fileName(sheet.id);
            if (id.startsWith("pose")) {
               TrackId path = TrackId.parse(sheet.id, TrackKind.BONE);
               if (path != null) {
                  bone = path.formPath().isEmpty() ? currentFirst : path.formPath() + "/" + currentFirst;
               } else {
                  int i = sheet.id.lastIndexOf(47);
                  bone = i >= 0 ? sheet.id.substring(0, i + 1) + currentFirst : currentFirst;
               }

               space = pose.poseEditor.transform.getSpace();
            }
         }
      } else if (editor instanceof UITransformKeyframeFactory transform) {
         UIKeyframeSheet sheet = this.getSheet(editor.getKeyframe());
         if (sheet != null) {
            String id = StringUtils.fileName(sheet.id);
            TrackId poseBonePath = TrackId.parse(sheet.id, TrackKind.BONE);
            if (poseBonePath != null) {
               bone = poseBonePath.subjectPath();
               space = transform.transform.getSpace();
            } else if (id.startsWith("transform")) {
               int i = sheet.id.lastIndexOf(47);
               bone = i >= 0 ? sheet.id.substring(0, i) : "";
               space = transform.transform.getSpace();
            }
         }
      } else if (editor instanceof UIPoseTransformKeyframeFactory poseTransform) {
         UIKeyframeSheet sheet = this.getSheet(editor.getKeyframe());
         if (sheet != null) {
            TrackId poseBonePath = TrackId.parse(sheet.id, TrackKind.BONE);
            if (poseBonePath != null) {
               bone = poseBonePath.subjectPath();
               space = poseTransform.transform.getSpace();
            }
         }
      }

      return bone != null ? new Pair<>(bone, space) : null;
   }

   public TransformSpace getBoneSpace() {
      UIKeyframeFactory editor = this.editor;
      if (editor instanceof UIPoseKeyframeFactory pose) {
         return pose.poseEditor.transform.getSpace();
      } else if (editor instanceof UITransformKeyframeFactory transform) {
         return transform.transform.getSpace();
      } else if (editor instanceof UIPoseTransformKeyframeFactory poseTransform) {
         return poseTransform.transform.getSpace();
      } else {
         return editor instanceof UIAnchorKeyframeFactory anchor ? anchor.transform.getSpace() : TransformSpace.LOCAL;
      }
   }

   public String getTargetLabel() {
      if (this.editor instanceof UIPoseKeyframeFactory pose) {
         String bone = pose.poseEditor.groups.list.getCurrentFirst();
         if (bone != null && !bone.isEmpty()) {
            return bone;
         }
      }

      UIKeyframeSheet sheet = this.editor == null ? null : this.getSheet(this.editor.getKeyframe());
      return sheet != null && sheet.title != null ? sheet.title.get() : null;
   }

   public boolean isFormAnchorTrack() {
      if (!(this.editor instanceof UIAnchorKeyframeFactory)) {
         return false;
      } else {
         UIKeyframeSheet sheet = this.getSheet(this.editor.getKeyframe());
         return sheet != null && sheet.property != null && "anchor".equals(sheet.id);
      }
   }

   public TransformSpace getAnchorSpace() {
      return this.editor instanceof UIAnchorKeyframeFactory factory ? factory.transform.getSpace() : TransformSpace.LOCAL;
   }

   @Override
   public void applyUndoData(MapType data) {
      super.applyUndoData(data);
      KeyframeState state = new KeyframeState();
      state.extra = data.getMap("extra");

      for (BaseType type : data.getList("selection")) {
         state.selected.add(DataStorageUtils.intListFromData(type));
      }

      this.view.applyState(state);
   }

   @Override
   public void collectUndoData(MapType data) {
      super.collectUndoData(data);
      KeyframeState keyframeState = this.view.cacheState();
      ListType selection = new ListType();

      for (List<Integer> integers : keyframeState.selected) {
         selection.add(DataStorageUtils.intListToData(integers));
      }

      data.put("extra", keyframeState.extra);
      data.put("selection", selection);
   }
}

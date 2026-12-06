package Glaxium.POV.editor;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.editor.UIPovActionPanels;
import Glaxium.POV.actions.timeline.PovActionTimelineFactory;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.editor.section.ActionsEditorSection;
import Glaxium.POV.editor.section.BodyPartEditorSection;
import Glaxium.POV.editor.section.HandEditorSection;
import Glaxium.POV.editor.section.HudEditorSection;
import Glaxium.POV.editor.section.PovEditorSection;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hand.editor.HandBoneUtils;
import Glaxium.POV.hand.editor.PovHandPicking;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.access.bbs.UIReplaysListPanelPovAccess;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.film.replays.tracks.TrackCatalog;
import mchorse.bbs_mod.film.replays.tracks.TrackDescriptor;
import mchorse.bbs_mod.film.replays.tracks.TrackKind;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.base.BaseValueBasic;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.UIClipsPanel;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditor;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.film.replays.UIReplaysListPanel;
import mchorse.bbs_mod.ui.film.replays.overlays.UIKeyframeSheetFilterOverlayPanel;
import mchorse.bbs_mod.ui.film.utils.keyframes.UIFilmKeyframes;
import mchorse.bbs_mod.ui.forms.editors.UIForms;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.items.FoldState;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.IUIKeyframeGraph;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.framework.elements.utils.UIRenderable;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.PoseTransform;

public final class UIPovEditor extends UIElement {
   private final UIFilmPanel filmPanel;
   private final UIElement partHeader;
   private final UIIcon hotbarTab;
   private final UIIcon handTab;
   private final UIIcon bodyPartTab;
   private final UIIcon actionsTab;
   private final PovActionTimelineFactory actionTimelineFactory = new PovActionTimelineFactory();
   public final UIClipsPanel actionTimeline;
   public final UIKeyframeEditor keyframeEditor;
   private final ModelForm handEditorForm = new ModelForm();
   private Film film;
   private Replay replay;
   private UIPovEditor.Section section = UIPovEditor.Section.HOTBAR;
   private UIPovEditor.Section previousSection = UIPovEditor.Section.HOTBAR;
   private String selectedBodyPart = "";
   private int bodyPartSignature = Integer.MIN_VALUE;
   private final FoldState<String> expandedTabs = new FoldState<>();
   private final List<UIKeyframeSheet> pendingSheets = new ArrayList<>();

   public UIPovEditor(UIFilmPanel var1) {
      this.filmPanel = var1;
      UIPovActionPanels.register();
      this.partHeader = new UIElement() {
         @Override
         protected boolean subMouseClicked(UIContext var1) {
            return this.area.isInside(var1);
         }
      };
      this.partHeader.relative(this).x(20).y(0).w(120).h(21);
      this.partHeader.add(new UIRenderable(var1x -> {
         Area var2x = this.partHeader.area;
         var2x.render(var1x.batcher, BBSSettings.baseSurface());
         var1x.batcher.box((float)var2x.x, (float)(var2x.ey() - 1), (float)var2x.ex(), (float)var2x.ey(), BBSSettings.dividerColor());
         var1x.batcher.box((float)(var2x.ex() - 1), (float)var2x.y, (float)var2x.ex(), (float)var2x.ey(), BBSSettings.dividerColor());
         var1x.batcher.box((float)(var2x.x + 1), (float)(var2x.y + 3), (float)(var2x.x + 3), (float)(var2x.ey() - 3), 0xFF000000 | BBSSettings.primaryColor());
      }));
      UILabel var2 = new UILabel(this::getSelectedPartName).color(-1643275, true).labelAnchor(0.0F, 0.5F);
      var2.relative(this.partHeader).x(7).y(0).w(1.0F, -12).h(1.0F);
      var2.tooltip(() -> L10n.lang("bbs.ui.film.replays.selected_body_part").format(this.getSelectedPartName()).get());
      this.partHeader.add(var2);
      this.hotbarTab = new UIIcon(Icons.HOTBAR, var1x -> this.setSection(UIPovEditor.Section.HOTBAR));
      this.hotbarTab.relative(this).xy(0, 0).wh(20, 20);
      this.hotbarTab.tooltip(IKey.constant("Hotbar"), Direction.RIGHT);
      this.handTab = new UIIcon(Icons.LIMB, var1x -> this.setSection(UIPovEditor.Section.HAND));
      this.handTab.relative(this).xy(0, 20).wh(20, 20);
      this.handTab.tooltip(IKey.constant("Hand"), Direction.RIGHT);
      this.bodyPartTab = new UIIcon(Icons.BLOCK, var1x -> {
         if (this.section == UIPovEditor.Section.BODY_PART) {
            this.selectBodyPart("");
            if (this.filmPanel.replayEditor != null) {
               this.filmPanel.replayEditor.selectBodyPart("");
            }
         } else {
            this.setSection(UIPovEditor.Section.BODY_PART);
         }
      }).hoverColor(-11930);
      this.bodyPartTab.relative(this).xy(0, 0).wh(20, 20);
      this.bodyPartTab
         .tooltip(() -> this.section == UIPovEditor.Section.BODY_PART ? "Back from BodyPart: " + this.getSelectedPartName() : "BodyPart", Direction.RIGHT);
      this.bodyPartTab.setVisible(false);
      this.actionsTab = new UIIcon(Icons.ACTION, var1x -> this.setSection(UIPovEditor.Section.ACTIONS));
      this.actionsTab.relative(this).xy(0, 40).wh(20, 20);
      this.actionsTab.tooltip(IKey.constant("POV Actions"), Direction.RIGHT);
      this.actionTimeline = new UIClipsPanel(this.filmPanel, this.actionTimelineFactory);
      this.actionTimeline.target(this.filmPanel.editArea);
      this.actionTimeline.relative(this).x(20).y(0).w(1.0F, -20).h(1.0F);
      this.keyframeEditor = new UIKeyframeEditor(var1x -> new UIFilmKeyframes(this.filmPanel.cameraEditor, var1x).absolute());
      this.keyframeEditor.target(this.filmPanel.editArea);
      this.keyframeEditor.relative(this).x(20).y(0).w(1.0F, -20).h(1.0F);
      this.keyframeEditor.view.duration(this::getDuration);
      this.keyframeEditor.view.getDopeSheet().setExpanded(this.expandedTabs);
      this.keyframeEditor.view.getDopeSheet().setEmptyState(UIKeys.KEYFRAMES_EMPTY_FILTERED, UIKeys.KEYFRAMES_EMPTY_FILTERED_HINT);
      this.keyframeEditor.view.context(var1x -> {
         if (this.keyframeEditor.view.getGraph() instanceof UIKeyframeDopeSheet) {
            var1x.action(Icons.FILTER, UIKeys.FILM_REPLAY_FILTER_SHEETS, this::openTrackFilter);
         }
      });
      this.keyframeEditor.setUndoId("pov_keyframe_editor");
      this.add(new IUIElement[]{this.hotbarTab, this.handTab, this.bodyPartTab, this.actionsTab, this.actionTimeline, this.keyframeEditor, this.partHeader});
      this.setSection(UIPovEditor.Section.HOTBAR);
   }

   public void selectBodyPart(String var1) {
      if (var1 == null) {
         var1 = "";
      }

      if (!this.selectedBodyPart.equals(var1) || !var1.isEmpty() && this.section != UIPovEditor.Section.BODY_PART) {
         this.selectedBodyPart = var1;
         if (this.filmPanel != null && this.filmPanel.replayEditor != null) {
            if (this.filmPanel.replayEditor.getReplay() != null) {
               this.replay = this.filmPanel.replayEditor.getReplay();
            }

            if (this.filmPanel.replayEditor.replaysList != null) {
               this.filmPanel.replayEditor.replaysList.setBodyPartsReplay(this.replay, var1);
               this.filmPanel.replayEditor.replaysList.bodyParts.setCurrentPath(var1);
               this.filmPanel.replayEditor.replaysList.resize();
            }
         }

         if (!var1.isEmpty()) {
            if (this.section != UIPovEditor.Section.BODY_PART) {
               this.previousSection = this.section;
            }

            this.hotbarTab.setVisible(false);
            this.handTab.setVisible(false);
            this.actionsTab.setVisible(false);
            this.bodyPartTab.setVisible(true);
            this.bodyPartTab.relative(this).xy(0, 0).wh(20, 20);
            this.bodyPartTab.resize();
            this.filmPanel.editArea.removeAll();
            if (this.section == UIPovEditor.Section.BODY_PART) {
               this.refreshSheets(false);
            } else {
               this.setSection(UIPovEditor.Section.BODY_PART);
            }
         } else {
            this.bodyPartTab.setVisible(false);
            this.hotbarTab.setVisible(true);
            this.handTab.setVisible(true);
            this.actionsTab.setVisible(true);
            this.hotbarTab.relative(this).xy(0, 0).wh(20, 20);
            this.handTab.relative(this).xy(0, 20).wh(20, 20);
            this.actionsTab.relative(this).xy(0, 40).wh(20, 20);
            this.hotbarTab.resize();
            this.handTab.resize();
            this.actionsTab.resize();
            this.filmPanel.editArea.removeAll();
            UIPovEditor.Section var2 = this.previousSection == UIPovEditor.Section.BODY_PART ? UIPovEditor.Section.HAND : this.previousSection;
            if (this.section == var2) {
               this.refreshSheets(false);
            } else {
               this.setSection(var2);
            }
         }
      }
   }

   public String getSelectedBodyPart() {
      return this.selectedBodyPart;
   }

   public void setFilm(Film var1) {
      this.film = var1;
      Replay var2 = this.replay = var1 == null ? null : this.filmPanel.replayEditor.getReplay();
      if (this.replay == null) {
         this.selectBodyPart("");
      }

      if (this.section == UIPovEditor.Section.ACTIONS) {
         this.actionTimeline.setClips(this.getActions());
      } else {
         this.refreshSheets(true);
      }
   }

   public void reloadActions() {
      if (this.actionTimeline.clips != null) {
         this.actionTimeline.clips.clearSelection();
      }

      this.actionTimeline.pickClip(null);
      if (this.section == UIPovEditor.Section.ACTIONS) {
         this.actionTimeline.setClips(this.getActions());
      }
   }

   public Replay getReplay() {
      return this.replay;
   }

   public UIFilmPanel getFilmPanel() {
      return this.filmPanel;
   }

   public ModelForm getHandEditorForm() {
      return this.handEditorForm;
   }

   public FoldState<String> getExpandedTabs() {
      return this.expandedTabs;
   }

   public UIPovEditor.Section getSection() {
      return this.section;
   }

   public boolean isHandSection() {
      return this.isVisible() && this.section == UIPovEditor.Section.HAND;
   }

   public boolean isBodyPartSection() {
      return this.isVisible() && this.section == UIPovEditor.Section.BODY_PART;
   }

   public boolean isActionsSection() {
      return this.isVisible() && this.section == UIPovEditor.Section.ACTIONS;
   }

   public boolean isPoseGizmoSection() {
      return this.isHandSection() || this.isBodyPartSection();
   }

   public boolean pickViewport(UIContext var1, Area var2) {
      return (PovHandPicking.getPickedBodyPart() >= 0 || this.isBodyPartSection()) && BodyPartEditorSection.INSTANCE.pick(this, var1)
         ? true
         : this.pickHand(var1, var2);
   }

   public boolean pickHand(UIContext var1, Area var2) {
      return HandEditorSection.INSTANCE.pick(this, var1, var2);
   }

   public UIPropTransform getHandGizmoTransform() {
      if (!this.isPoseGizmoSection()) {
         return null;
      } else {
         UIPropTransform var1 = UIReplaysEditorUtils.getEditableTransform(this.keyframeEditor);
         String var2 = this.getGizmoBone();
         return var1 != null && var1.getTransform() != null && var2 != null && !var2.isBlank() ? var1 : null;
      }
   }

   public String getGizmoBone() {
      String var1;
      if ((this.isBodyPartSection() || this.selectedBodyPart != null && !this.selectedBodyPart.isBlank())
         && (var1 = BodyPartEditorSection.INSTANCE.gizmoBone(this)) != null
         && !var1.isBlank()) {
         return var1;
      } else {
         Pair var2 = this.keyframeEditor.getBone();
         if (var2 != null && var2.a != null && !((String)var2.a).isBlank()) {
            return (String)var2.a;
         } else {
            return this.selectedBodyPart != null && !this.selectedBodyPart.isBlank() ? this.selectedBodyPart : null;
         }
      }
   }

   public void expandTrackById(String var1) {
      this.expandedTabs.set(var1, true);
      this.keyframeEditor.view.getDopeSheet().resize();
   }

   public void expandPoseTrack(KeyframeChannel<?> var1) {
      IUIKeyframeGraph var2 = this.keyframeEditor.view.getGraph();

      for (UIKeyframeSheet var4 : var2.getSheets()) {
         if (var4.channel == var1) {
            this.expandedTabs.set(var4.id, true);
            this.keyframeEditor.view.getDopeSheet().resize();
            return;
         }
      }
   }

   public void selectClosestKeyframe(KeyframeChannel<?> var1) {
      if (var1 != null && !var1.isEmpty()) {
         IUIKeyframeGraph var2 = this.keyframeEditor.view.getGraph();
         UIKeyframeSheet var3 = null;

         for (UIKeyframeSheet var5 : var2.getSheets()) {
            if (var5.channel == var1) {
               var3 = var5;
               break;
            }
         }

         if (var3 != null) {
            Keyframe var10 = null;
            float var11 = Float.POSITIVE_INFINITY;
            int var6 = this.filmPanel.getCursor();

            for (Keyframe var8 : var1.getKeyframes()) {
               float var9 = Math.abs(var8.getTick() - (float)var6);
               if (var9 < var11) {
                  var11 = var9;
                  var10 = var8;
               }
            }

            if (var10 != null) {
               var2.clearSelection();
               var3.selection.add(var10);
               var2.pickKeyframe(var10);
               this.filmPanel.setCursor((int)var10.getTick());
            }
         }
      }
   }

   public void setTimelineVisible(boolean var1) {
      this.keyframeEditor.setTimelineVisible(var1);
      this.actionTimeline.setTimelineVisible(var1);
   }

   public void setPropertiesVisible(boolean var1) {
      this.keyframeEditor.setPropertiesVisible(var1);
      this.actionTimeline.setPropertiesVisible(var1);
   }

   private void syncReplaySelection() {
      Replay var1 = null;
      if (this.film != null) {
         boolean var2 = this.filmPanel.getController().getPovMode() == 6;
         if (!var2) {
            var1 = PovCameraClips.resolveReplay(this.film, PovCameraClips.resolve(this.film, (float)this.filmPanel.getCursor()));
         }

         if (var1 == null) {
            var1 = this.filmPanel.replayEditor.getReplay();
         }
      }

      if (var1 != this.replay) {
         this.replay = var1;
         if (this.replay == null) {
            this.selectBodyPart("");
         }

         if (this.section == UIPovEditor.Section.ACTIONS) {
            this.actionTimeline.setClips(this.getActions());
         } else {
            this.refreshSheets(false);
         }
      }
   }

   private void setSection(UIPovEditor.Section var1) {
      if (this.section != var1) {
         this.rememberExpandedTabs();
         this.section = var1;
         this.hotbarTab.active(var1 == UIPovEditor.Section.HOTBAR);
         this.handTab.active(var1 == UIPovEditor.Section.HAND);
         this.bodyPartTab.active(var1 == UIPovEditor.Section.BODY_PART);
         this.actionsTab.active(var1 == UIPovEditor.Section.ACTIONS);
         this.actionTimeline.setVisible(var1 == UIPovEditor.Section.ACTIONS && this.replay != null);
         this.keyframeEditor.setVisible(var1 != UIPovEditor.Section.ACTIONS && this.replay != null);
         this.filmPanel.editArea.removeAll();
         if (this.actionTimeline.clips != null) {
            this.actionTimeline.clips.clearSelection();
         }

         this.actionTimeline.pickClip(null);
         if (var1 == UIPovEditor.Section.ACTIONS) {
            this.actionTimeline.setClips(this.getActions());
         } else {
            this.actionTimeline.setClips(null);
            this.refreshSheets(false);
         }
      }
   }

   public void addPendingSheet(UIKeyframeSheet var1) {
      if (var1 != null) {
         this.pendingSheets.add(var1);
      }
   }

   public void refreshSheets(boolean var1) {
      this.keyframeEditor.view.removeAllSheets();
      this.pendingSheets.clear();
      if (this.replay != null) {
         this.currentSection().fillSheets(this, var1);
         Set var2 = this.getDisabledTracks();
         this.pendingSheets.removeIf(var1x -> isSheetDisabled(var1x, var2));
         UIReplaysEditorUtils.pruneTree(this.pendingSheets);

         for (UIKeyframeSheet var4 : this.pendingSheets) {
            this.keyframeEditor.view.addSheet(var4);
         }

         this.keyframeEditor.view.getDopeSheet().setExpanded(this.expandedTabs);
         if (var1) {
            this.keyframeEditor.view.resetView();
         }

         this.keyframeEditor.view.getDopeSheet().getYAxis().clamp();
      }
   }

   public void openTrackFilter() {
      this.openTrackFilter(this.section);
   }

   public void openTrackFilter(UIPovEditor.Section var1) {
      if (this.replay != null) {
         ReplayKeyframes var3 = this.replay.keyframes;
         if (this.replay.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var4 = (ReplayKeyframesPovAccess)var3;
            RecordedHandData var5 = var4.bbsPov$getHand();
            RecordedHudData var6 = var4.bbsPov$getHud();
            LinkedHashSet var7 = new LinkedHashSet();
            HashMap var8 = new HashMap();
            Set var2;
            if (var1 == UIPovEditor.Section.HOTBAR) {
               if (var6 == null) {
                  return;
               }

               var2 = var6.disabledTracks.get();
               collectHudTrackKeys(var6, var7, var8);
            } else if (var1 == UIPovEditor.Section.HAND) {
               if (var5 == null) {
                  return;
               }

               var2 = var5.disabledTracks.get();
               collectHandTrackKeys(this, var5, var7, var8);
            } else {
               if (var1 != UIPovEditor.Section.BODY_PART) {
                  return;
               }

               if (var5 == null) {
                  return;
               }

               ModelForm var9 = BodyPartEditorSection.INSTANCE.root(var5);
               if (var9 == null) {
                  return;
               }

               var2 = var5.disabledTracks.get();
               collectBodyPartTrackKeys(var9, var5, this.selectedBodyPart, var7, var8);
            }

            UIKeyframeSheetFilterOverlayPanel var10 = new UIKeyframeSheetFilterOverlayPanel(var2, var7, var8);
            UIOverlay.addOverlay(this.getContext(), var10, 240, 0.9F);
            var10.onClose(var5x -> {
               if (var1 == UIPovEditor.Section.HOTBAR && var6 != null) {
                  var6.disabledTracks.set(var2);
               } else if (var5 != null) {
                  var5.disabledTracks.set(var2);
               }

               this.refreshSheets(false);
            });
            return;
         }
      }
   }

   public static boolean isSheetDisabled(UIKeyframeSheet var0, Set<String> var1) {
      if (var0 == null) {
         return false;
      } else {
         String var4 = getSheetFilterKey(var0);
         String var5 = var4.toLowerCase();
         if (var1 != null && !var1.isEmpty()) {
            for (String var9 : var1) {
               String var10 = var9.toLowerCase();
               if (var4.equals(var9) || var5.equals(var10) || var0.id.equals(var9) || var0.id.endsWith("/" + var9)) {
                  return true;
               }
            }

            boolean var7 = var1.contains("Pose") || var1.contains("pose") || var1.contains("pov_hand_pose");
            if (var7
               && (
                  var0.id.startsWith("pose_overlay")
                     || var0.id.contains("pose_overlay")
                     || var0.isBoneTrack
                     || var0.id.startsWith("bone:")
                     || var0.id.contains("/bone:")
                     || var0.descriptor != null && var0.descriptor.kind() == TrackKind.BONE
               )) {
               return true;
            }

            boolean var6 = var1.contains("Transform") || var1.contains("transform") || var1.contains("camera_offset") || var1.contains("Camera Offset");
            if (var6 && (var4.equalsIgnoreCase("camera offset") || var0.id.startsWith("transform_overlay") || var0.id.contains("transform_overlay"))) {
               return true;
            }
         }

         Set var2;
         Form var3;
         if ((var3 = UIReplaysEditor.getSheetForm(var0)) != null && (var2 = var3.disabledTracks.get()) != null && !var2.isEmpty()) {
            if (var2.contains("*") || var2.contains(var4) || var2.contains(var5) || var2.contains(var0.id)) {
               return true;
            }

            if ((var2.contains("pose") || var2.contains("Pose"))
               && (
                  var0.id.startsWith("pose_overlay")
                     || var0.id.contains("pose_overlay")
                     || var0.isBoneTrack
                     || var0.id.startsWith("bone:")
                     || var0.id.contains("/bone:")
                     || var0.descriptor != null && var0.descriptor.kind() == TrackKind.BONE
               )) {
               return true;
            }

            if ((var2.contains("transform") || var2.contains("Transform") || var2.contains("camera_offset"))
               && (var4.equalsIgnoreCase("camera offset") || var0.id.startsWith("transform_overlay") || var0.id.contains("transform_overlay"))) {
               return true;
            }
         }

         for (UIKeyframeSheet var11 = var0.parent; var11 != null; var11 = var11.parent) {
            if (isSheetDisabled(var11, var1)) {
               return true;
            }
         }

         return false;
      }
   }

   public Set<String> getDisabledTracks() {
      if (this.replay != null) {
         ReplayKeyframes var1 = this.replay.keyframes;
         if (this.replay.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var2 = (ReplayKeyframesPovAccess)var1;
            RecordedHandData var3 = var2.bbsPov$getHand();
            RecordedHudData var4 = var2.bbsPov$getHud();
            if (this.section == UIPovEditor.Section.HOTBAR) {
               return var4 != null ? var4.disabledTracks.get() : Collections.emptySet();
            }

            if (this.section == UIPovEditor.Section.HAND) {
               return var3 != null ? var3.disabledTracks.get() : Collections.emptySet();
            }

            if (this.section == UIPovEditor.Section.BODY_PART) {
               return var3 != null ? var3.disabledTracks.get() : Collections.emptySet();
            }

            return Collections.emptySet();
         }
      }

      return Collections.emptySet();
   }

   public static String getSheetFilterKey(UIKeyframeSheet var0) {
      if (var0 == null) {
         return "";
      } else if (var0.descriptor != null) {
         return var0.descriptor.filterKey();
      } else if (var0.isBoneTrack) {
         return var0.title != null ? var0.title.get() : var0.id;
      } else {
         return var0.title != null ? var0.title.get() : var0.getFilterKey();
      }
   }

   public static void addTrackKey(String var0, int var1, Set<String> var2, Map<String, Integer> var3) {
      var2.add(var0);
      var3.put(var0, var1);
   }

   public static void collectHandTrackKeys(UIPovEditor var0, RecordedHandData var1, Set<String> var2, Map<String, Integer> var3) {
      addTrackKey("Visible", UIReplaysEditor.getColor("visible"), var2, var3);
      addTrackKey("Model", UIReplaysEditor.getColor("model"), var2, var3);
      addTrackKey("Texture", UIReplaysEditor.getColor("texture"), var2, var3);
      addTrackKey("Color", UIReplaysEditor.getColor("color"), var2, var3);
      addTrackKey("Color Overlay", UIReplaysEditor.getColor("color_overlay"), var2, var3);
      addTrackKey("Camera Offset", UIReplaysEditor.getColor("transform"), var2, var3);
      addTrackKey("Pose", UIReplaysEditor.getColor("pose"), var2, var3);
      if (BBSSettings.recordingOverlays.get()) {
         addTrackKey("pose_overlay", UIReplaysEditor.getColor("pose_overlay"), var2, var3);
         int var4 = BBSSettings.recordingPoseOverlays.get();

         for (int var5 = 0; var5 < var4; var5++) {
            addTrackKey("pose_overlay" + var5, UIReplaysEditor.getColor("pose_overlay" + var5), var2, var3);
         }
      }

      if (var0 != null) {
         ModelForm var27 = var0.getHandEditorForm();
         ModelInstance var6 = ModelFormRenderer.getModel(var27);
         ModelForm var11;
         if ((var6 == null || var6.getModel() == null) && (var11 = HandEditorSection.INSTANCE.baseModelForm(var0, var1)) != null) {
            var6 = ModelFormRenderer.getModel(var11);
         }

         if ((var6 == null || var6.getModel() == null) && BBSModClient.getModels() != null) {
            var6 = BBSModClient.getModels().getModel(HandEditorSection.INSTANCE.currentModel(var0, var1));
         }

         HandBoneUtils.HandBones var7 = HandBoneUtils.collect(var6);
         int var8 = 0;

         for (String var10 : var7.depths().keySet()) {
            addTrackKey(var10, UIKeyframeEditor.COLORS[var8++ % UIKeyframeEditor.COLORS.length], var2, var3);
         }
      }

      addTrackKey("Item Pose", UIReplaysEditor.getColor("pose"), var2, var3);
      addTrackKey("Right Hand Visible", UIReplaysEditor.getColor("visible"), var2, var3);
      addTrackKey("Left Hand Visible", UIReplaysEditor.getColor("visible"), var2, var3);
      int var12 = 0;
      addTrackKey("Off Hand Item", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Swinging Hand", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Swing Progress", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Main Equip", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Offhand Equip", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Active Use Hand", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Active Use Item", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Show Particles", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Use Time", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Bob Phase", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Bob Strength", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Render Yaw", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Render Pitch", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
      addTrackKey("Left-handed Main Arm", UIKeyframeEditor.COLORS[var12++ % UIKeyframeEditor.COLORS.length], var2, var3);
   }

   public static void collectHudTrackKeys(RecordedHudData var0, Set<String> var1, Map<String, Integer> var2) {
      int var3 = 0;
      addTrackKey("Layout", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Slots", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Hearts", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Food", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("XP Bar", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Visible", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Status Bars", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Crosshair", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Cursor Layout", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Cursor Visible", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Cursor Item", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Selected Slot", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);

      for (int var4 = 1; var4 <= 9; var4++) {
         addTrackKey("Slot " + var4, UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      }

      addTrackKey("Inventory Slots", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Offhand", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Health", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Previous Health", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Health Flash", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Health Container", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Absorption", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Absorption Container", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Heart Type", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Hardcore", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Heart Regeneration", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Armor", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Hunger", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Hunger Effect", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Mount Health", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Mount Health Container", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Air", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Experience", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Experience Level", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
      addTrackKey("Golden Heart Flash", UIKeyframeEditor.COLORS[var3++ % UIKeyframeEditor.COLORS.length], var1, var2);
   }

   public static void collectBodyPartTrackKeys(ModelForm var0, RecordedHandData var1, String var2, Set<String> var3, Map<String, Integer> var4) {
      Object var5;
      if (var2 != null && !var2.isBlank()) {
         var5 = TrackCatalog.forPart(var0, var1.bodyPartTracks, var2);
      } else {
         var5 = new ArrayList();
         BodyPartEditorSection.collectAllPartDescriptors(var0, var0, var1.bodyPartTracks, (List<TrackDescriptor>)var5);
      }

      for (TrackDescriptor var7 : var5) {
         var3.add(var7.filterKey());
         var4.put(var7.filterKey(), var7.color());
      }
   }

   private static int computeHierarchySignature(Form var0) {
      if (var0 == null) {
         return 0;
      } else {
         int var1 = System.identityHashCode(var0) ^ var0.getDisplayName().hashCode();

         for (BodyPart var3 : var0.parts.getAllTyped()) {
            if (var3 != null) {
               var1 = 31 * var1 + var3.getId().hashCode();
               if (var3.getForm() != null) {
                  var1 = 31 * var1 + computeHierarchySignature(var3.getForm());
               }
            }
         }

         return var1;
      }
   }

   private PovEditorSection currentSection() {
      return (PovEditorSection)(switch (this.section) {
         case HAND -> HandEditorSection.INSTANCE;
         case BODY_PART -> BodyPartEditorSection.INSTANCE;
         case ACTIONS -> ActionsEditorSection.INSTANCE;
         default -> HudEditorSection.INSTANCE;
      });
   }

   public RecordedPovActions getActions() {
      if (this.replay != null) {
         ReplayKeyframes var2 = this.replay.keyframes;
         if (this.replay.keyframes instanceof ReplayKeyframesPovAccess) {
            ReplayKeyframesPovAccess var3 = (ReplayKeyframesPovAccess)var2;
            return var3.bbsPov$getActions();
         }
      }

      return null;
   }

   private void rememberExpandedTabs() {
   }

   public void reloadHandModel() {
      HandEditorSection.INSTANCE.reloadModel(this);
   }

   public String getCurrentHandModel(RecordedHandData var1) {
      return HandEditorSection.INSTANCE.currentModel(this, var1);
   }

   public Link getCurrentHandTexture(RecordedHandData var1) {
      return HandEditorSection.INSTANCE.currentTexture(this, var1);
   }

   public ModelForm getPovBaseModelForm(RecordedHandData var1) {
      return HandEditorSection.INSTANCE.baseModelForm(this, var1);
   }

   public UIKeyframeSheet createBoneSheet(String var1, String var2, KeyframeChannel<PoseTransform> var3, int var4) {
      return HandEditorSection.INSTANCE.createBoneSheet(this, var1, var2, var3, var4);
   }

   public int addSheet(String var1, KeyframeChannel<?> var2, Icon var3, int var4) {
      return this.addSheet(var1, var2, var3, var4, null);
   }

   public int addSheet(String var1, KeyframeChannel<?> var2, Icon var3, int var4, BaseValueBasic var5, Supplier<Object> var6) {
      this.createSheet(var1, var2, var3, var4, var5, var6);
      return var4 + 1;
   }

   public int addSheet(String var1, KeyframeChannel<?> var2, Icon var3, int var4, Supplier<Object> var5) {
      this.createSheet(var1, var2, var3, var4, null, var5);
      return var4 + 1;
   }

   public UIKeyframeSheet createSheet(String var1, KeyframeChannel<?> var2, Icon var3, int var4, BaseValueBasic var5, Supplier<Object> var6) {
      int var7 = UIKeyframeEditor.COLORS[var4 % UIKeyframeEditor.COLORS.length];
      UIKeyframeSheet var8 = new UIKeyframeSheet(var2.getId(), IKey.constant(var1), var7, var2, var5);
      var8.icon(var3);
      if (var6 != null) {
         var8.seed(var6);
      }

      this.addPendingSheet(var8);
      return var8;
   }

   public UIKeyframeSheet createSheetWithColor(String var1, KeyframeChannel<?> var2, Icon var3, int var4, BaseValueBasic var5, Supplier<Object> var6) {
      UIKeyframeSheet var7 = new UIKeyframeSheet(var2.getId(), IKey.constant(var1), var4, var2, var5);
      var7.icon(var3);
      if (var6 != null) {
         var7.seed(var6);
      }

      this.addPendingSheet(var7);
      return var7;
   }

   public UIKeyframeSheet addSheetWithColor(String var1, KeyframeChannel<?> var2, Icon var3, int var4, BaseValueBasic var5, Supplier<Object> var6) {
      return this.createSheetWithColor(var1, var2, var3, var4, var5, var6);
   }

   public UIKeyframeSheet addSheetWithColor(String var1, KeyframeChannel<?> var2, Icon var3, int var4, Supplier<Object> var5) {
      return this.createSheetWithColor(var1, var2, var3, var4, null, var5);
   }

   public UIKeyframeSheet addSheetWithColor(String var1, KeyframeChannel<?> var2, Icon var3, int var4) {
      return this.createSheetWithColor(var1, var2, var3, var4, null, null);
   }

   private int getDuration() {
      return this.film == null ? 1 : Math.max(1, this.film.camera.calculateDuration());
   }

   public int getReplayTick() {
      return this.replay == null ? this.filmPanel.getCursor() : this.replay.getTick(this.filmPanel.getCursor());
   }

   @Override
   public void render(UIContext var1) {
      RecordedHandData var5;
      label107: {
         this.syncReplaySelection();
         if (this.replay != null) {
            ReplayKeyframes var6 = this.replay.keyframes;
            if (this.replay.keyframes instanceof ReplayKeyframesPovAccess) {
               ReplayKeyframesPovAccess var7 = (ReplayKeyframesPovAccess)var6;
               var5 = var7.bbsPov$getHand();
               break label107;
            }
         }

         var5 = null;
      }

      ModelForm var8 = BodyPartEditorSection.INSTANCE.root(var5);
      int var9 = computeHierarchySignature(var8);
      if (!this.selectedBodyPart.isEmpty()) {
         boolean var10 = var8 != null && FormUtils.getForm(var8, this.selectedBodyPart) != null && FormUtils.getForm(var8, this.selectedBodyPart) != var8;
         if (!var10) {
            this.selectBodyPart("");
         }
      }

      if (var9 != this.bodyPartSignature) {
         this.bodyPartSignature = var9;
         if (this.filmPanel != null && this.filmPanel.replayEditor != null && this.filmPanel.replayEditor.replaysList != null) {
            this.filmPanel.replayEditor.replaysList.setBodyPartsReplay(this.replay, this.selectedBodyPart);
            this.filmPanel.replayEditor.replaysList.resize();
         }

         if (this.section == UIPovEditor.Section.BODY_PART) {
            this.refreshSheets(false);
         }
      }

      var1.batcher.box((float)this.area.x, (float)this.area.y, (float)(this.area.x + 20), (float)this.area.ey(), BBSSettings.deepSurface());
      var1.batcher.box((float)(this.area.x + 19), (float)this.area.y, (float)(this.area.x + 20), (float)this.area.ey(), BBSSettings.dividerColor());

      UIIcon var4 = switch (this.section) {
         case HAND -> this.handTab;
         case BODY_PART -> this.bodyPartTab;
         case ACTIONS -> this.actionsTab;
         default -> this.hotbarTab;
      };
      if (var4 != null && var4.isVisible()) {
         var1.batcher.box((float)var4.area.x, (float)var4.area.y, (float)(var4.area.ex() - 1), (float)var4.area.ey(), BBSSettings.raisedSurface());
         if (this.section == UIPovEditor.Section.BODY_PART && var4 == this.bodyPartTab) {
            var1.batcher.box((float)var4.area.x, (float)(var4.area.y + 3), (float)(var4.area.x + 2), (float)(var4.area.ey() - 3), -11930);
         }

         var1.batcher.highlight(var4.area, Direction.RIGHT);
      }

      UIPropTransform var3;
      if (this.isPoseGizmoSection() && (var3 = UIReplaysEditorUtils.getEditableTransform(this.keyframeEditor)) != null) {
         var3.hotkeyDrag(
            () -> UIReplaysEditorUtils.buildFilmGizmoDrag(
                  this.filmPanel, this.filmPanel.getCamera(), this.filmPanel.preview.getViewport(), var3, var1.getTransition()
               )
         );
         var3.worldTransform(var1x -> HandEditorSection.INSTANCE.getWorldMatrix(this, var1x));
      }

      this.keyframeEditor.setVisible(this.section != UIPovEditor.Section.ACTIONS && this.replay != null);
      this.actionTimeline.setVisible(this.section == UIPovEditor.Section.ACTIONS && this.replay != null);
      this.partHeader
         .setVisible(
            this.replay != null
               && this.keyframeEditor != null
               && this.keyframeEditor.isVisible()
               && this.keyframeEditor.view.getGraph() == this.keyframeEditor.view.getDopeSheet()
               && !this.keyframeEditor.view.getDopeSheet().getSheets().isEmpty()
         );
      int var2;
      if (this.partHeader.isVisible() && this.partHeader.area.w != (var2 = Math.min(this.keyframeEditor.view.getLabelWidth(), this.keyframeEditor.view.area.w))
         )
       {
         this.partHeader.w(var2);
         this.partHeader.resize();
      }

      super.render(var1);
   }

   public String getSelectedPartName() {
      if (this.replay == null) {
         return "-";
      } else if (this.selectedBodyPart != null && !this.selectedBodyPart.isEmpty()) {
         if (this.filmPanel != null && this.filmPanel.replayEditor != null && this.filmPanel.replayEditor.replaysList != null) {
            UIReplaysListPanel var8 = this.filmPanel.replayEditor.replaysList;
            if (var8.bodyParts != null) {
               for (UIForms.FormEntry var14 : var8.bodyParts.getList()) {
                  if (this.selectedBodyPart.equals(var14.getPath())) {
                     return var14.toString();
                  }
               }
            }

            if (var8 instanceof UIReplaysListPanelPovAccess var11) {
               UIForms var15 = var11.bbsPov$getPovBodyParts();
               if (var15 != null) {
                  for (UIForms.FormEntry var18 : var15.getList()) {
                     if (this.selectedBodyPart.equals(var18.getPath())) {
                        return var18.toString();
                     }
                  }
               }
            }
         }

         RecordedHandData var9 = this.replay.keyframes instanceof ReplayKeyframesPovAccess var12 ? var12.bbsPov$getHand() : null;
         ModelForm var13 = BodyPartEditorSection.INSTANCE.root(var9);
         Form var1;
         if (var13 != null && (var1 = FormUtils.getForm(var13, this.selectedBodyPart)) != null) {
            return var1.getDisplayName();
         } else {
            return this.replay.form.get() != null && (var1 = FormUtils.getForm(this.replay.form.get(), this.selectedBodyPart)) != null
               ? var1.getDisplayName()
               : this.selectedBodyPart;
         }
      } else {
         ReplayKeyframes var4 = this.replay.keyframes;
         RecordedHandData var5 = var4 instanceof ReplayKeyframesPovAccess ? ((ReplayKeyframesPovAccess)var4).bbsPov$getHand() : null;
         String var3;
         if (this.section == UIPovEditor.Section.HAND
            && var5 != null
            && (var3 = HandEditorSection.INSTANCE.currentModel(this, var5)) != null
            && !var3.isBlank()) {
            return var3;
         } else {
            Form var2;
            if (var5 != null && var5.baseForm.get() != null && (var2 = FormUtils.getRoot(var5.baseForm.get())) instanceof ModelForm) {
               ModelForm var6 = (ModelForm)var2;
               if (var6.model.get() != null && !var6.model.get().isBlank()) {
                  return var2.getDisplayName();
               }
            }

            return this.replay.form.get() != null ? this.replay.form.get().getDisplayName() : "-";
         }
      }
   }

   public static enum Section {
      HOTBAR,
      HAND,
      BODY_PART,
      ACTIONS;
   }
}

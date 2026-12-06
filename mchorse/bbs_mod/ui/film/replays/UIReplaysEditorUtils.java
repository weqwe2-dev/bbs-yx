package mchorse.bbs_mod.ui.film.replays;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.cubic.IBoneHierarchy;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.data.animation.Animation;
import mchorse.bbs_mod.cubic.data.animation.AnimationPart;
import mchorse.bbs_mod.cubic.ik.ModelIKRuntime;
import mchorse.bbs_mod.film.FilmMatrices;
import mchorse.bbs_mod.film.FilmTarget;
import mchorse.bbs_mod.film.replays.FormProperties;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.tracks.TrackDescriptor;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.film.replays.tracks.TrackKind;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.IPosedForm;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.math.molang.expressions.MolangExpression;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.settings.values.base.BaseValueBasic;
import mchorse.bbs_mod.settings.values.core.ValuePose;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.ui.film.ICursor;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.UIPropTransform;
import mchorse.bbs_mod.ui.framework.elements.input.drag.TransformSpace;
import mchorse.bbs_mod.ui.framework.elements.input.items.FoldState;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIAnchorKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIPoseKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIPoseTransformKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UITransformKeyframeFactory;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.IUIKeyframeGraph;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.ui.utils.GizmoDrag;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.pose.PoseBones;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import mchorse.bbs_mod.utils.pose.Pose;
import mchorse.bbs_mod.utils.pose.PoseTransform;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class UIReplaysEditorUtils {
   private static final int BONE_TRACK_HUE_COUNT = 12;

   public static void addOverlayTrackAction(ContextMenuManager menu, UIKeyframeSheet sheet, Consumer<TrackId> refresh) {
      if (sheet != null) {
         TrackId track = TrackId.parse(sheet.id);
         Form owner = UIReplaysEditor.getSheetForm(sheet);
         if (track != null && track.kind() == TrackKind.PROPERTY && owner != null) {
            String name = track.subject();
            boolean pose = name.equals("pose") || name.startsWith("pose_overlay");
            boolean transform = name.equals("transform") || name.startsWith("transform_overlay");
            if ((pose || transform) && (!pose || owner instanceof IPosedForm)) {
               ValueInt count = pose ? BBSSettings.recordingPoseOverlays : BBSSettings.recordingTransformOverlays;
               if (count.get() < count.getMax()) {
                  menu.action(Icons.ADD, L10n.lang(pose ? "bbs.ui.keyframes.context.add_pose_track" : "bbs.ui.keyframes.context.add_transform_track"), () -> {
                     if (count.get() < count.getMax()) {
                        count.set(Integer.valueOf(count.get() + 1));
                        owner.syncOverlayTracks();
                        refresh.accept(TrackId.property(track.formPath(), pose ? "pose" : "transform"));
                     }
                  });
               }
            }
         }
      }
   }

   public static void insertPoseKeyframesAtTick(Replay replay, float tick, FoldState<String> expandedPoseIds) {
      if (replay != null) {
         FoldState<String> expanded = expandedPoseIds == null ? new FoldState<>() : expandedPoseIds;
         Form form = replay.form.get();
         BaseValue.edit(replay.properties, props -> {
            for (Entry<TrackId, KeyframeChannel> entry : props.tracks.entrySet()) {
               TrackId track = entry.getKey();
               KeyframeChannel<?> channel = entry.getValue();
               if (track.is(TrackKind.BONE)) {
                  if (expanded.isExpanded(poseTrackIdOf(track))) {
                     insertPoseTransformKeyframe((KeyframeChannel<PoseTransform>)channel, tick, null);
                  }
               } else if (isWholePoseTrack(track, channel) && !expanded.isExpanded(track.toKey())) {
                  insertWholePoseKeyframe(form, (KeyframeChannel<Pose>)channel, tick);
               }
            }
         });
      }
   }

   private static String poseTrackIdOf(TrackId track) {
      return TrackId.property(track.formPath(), "pose").toKey();
   }

   private static boolean isWholePoseTrack(TrackId track, KeyframeChannel<?> channel) {
      return track.is(TrackKind.PROPERTY) && track.subject().equals("pose") && channel.getFactory() == KeyframeFactories.POSE;
   }

   private static void insertWholePoseKeyframe(Form form, KeyframeChannel<Pose> channel, float tick) {
      KeyframeSegment<Pose> segment = channel.find(tick);
      Pose pose;
      if (segment != null) {
         pose = segment.createInterpolated();
      } else {
         BaseValue property = form == null ? null : FormUtils.getProperty(form, channel.getId());
         pose = (property instanceof BaseValueBasic basic ? basic.get() : null) instanceof Pose formPose
            ? channel.getFactory().copy(formPose)
            : channel.getFactory().createEmpty();
      }

      channel.insertInheriting(tick, pose);
   }

   public static void buildSheets(List<TrackDescriptor> catalog, List<UIKeyframeSheet> sheets) {
      Map<TrackId, UIKeyframeSheet> rows = new HashMap<>();

      for (TrackDescriptor track : catalog) {
         UIKeyframeSheet sheet = new UIKeyframeSheet(track);
         rows.put(track.id(), sheet);
         sheets.add(sheet);
      }

      for (TrackDescriptor track : catalog) {
         if (track.parent() != null) {
            rows.get(track.id()).setParent(rows.get(track.parent()));
         }
      }
   }

   public static void pruneTree(List<UIKeyframeSheet> sheets) {
      Set<UIKeyframeSheet> present = new HashSet<>(sheets);

      for (UIKeyframeSheet sheet : sheets) {
         sheet.children.removeIf(child -> !present.contains(child));
         if (sheet.parent != null && !present.contains(sheet.parent)) {
            sheet.parent = null;
         }
      }
   }

   public static <T> void forEachSelectedKeyframe(UIKeyframes editor, Keyframe<?> keyframe, Consumer<Keyframe<T>> consumer) {
      if (editor != null && keyframe != null) {
         Float tick = editor.getAutoKeyframeTick();

         for (UIKeyframeSheet sheet : editor.getGraph().getSheets()) {
            if (sheet.channel.getFactory() == keyframe.getFactory()) {
               if (tick == null) {
                  for (Keyframe selected : sheet.selection.getSelected()) {
                     consumer.accept(selected);
                  }
               } else if (!sheet.selection.getSelected().isEmpty()) {
                  Keyframe<T> target = sheet.ensureKeyframe(tick);
                  if (target != null) {
                     consumer.accept(target);
                  }
               }
            }
         }
      }
   }

   private static void insertPoseTransformKeyframe(KeyframeChannel<PoseTransform> channel, float tick, PoseTransform value) {
      KeyframeSegment<PoseTransform> segment = channel.find(tick);
      PoseTransform poseTransform = value == null ? (segment != null ? segment.createInterpolated() : new PoseTransform()) : (PoseTransform)value.copy();
      channel.insertInheriting(tick, poseTransform);
   }

   public static UIPropTransform getEditableTransform(UIKeyframeEditor editor) {
      if (editor != null && editor.editor != null) {
         if (editor.editor instanceof UITransformKeyframeFactory transformKeyframeFactory) {
            return transformKeyframeFactory.transform;
         } else if (editor.editor instanceof UIAnchorKeyframeFactory keyframeFactory) {
            return keyframeFactory.transform;
         } else if (editor.editor instanceof UIPoseKeyframeFactory keyframeFactory) {
            return keyframeFactory.poseEditor.transform;
         } else {
            return editor.editor instanceof UIPoseTransformKeyframeFactory keyframeFactory ? keyframeFactory.transform : null;
         }
      } else {
         return null;
      }
   }

   public static UIPropTransform getFilmGizmoTransform(UIFilmPanel panel, float transition) {
      if (panel.getController().getEditTarget().is(FilmTarget.Kind.ROOT)) {
         UIReplayPropTransform replayTransform = panel.replayEditor.replayTransform;
         replayTransform.syncFromReplay(panel.replayEditor.getReplay(), panel.getController().getCurrentEntity(), panel.getKeyframeCursor(transition));
         return replayTransform;
      } else {
         return getEditableTransform(panel.replayEditor.keyframeEditor);
      }
   }

   public static boolean startFilmGizmo(UIFilmPanel panel, UIContext context, int stencilIndex, float gizmoTransition) {
      if (panel.isFlying()) {
         return false;
      } else {
         UIPropTransform transform = getFilmGizmoTransform(panel, gizmoTransition);
         GizmoDrag drag = buildFilmGizmoDrag(panel, panel.getCamera(), panel.preview.getViewport(), transform, gizmoTransition);
         boolean started = Gizmo.INSTANCE.start(stencilIndex, context.mouseX, context.mouseY, transform, drag);
         if (started && transform instanceof UIReplayPropTransform) {
            panel.replayEditor.showReplayTracks();
         }

         return started;
      }
   }

   public static void configureFilmHotkeyDrag(UIFilmPanel panel, UIContext context) {
      float transition = panel.replayEditor.getContext() == null ? 0.0F : panel.replayEditor.getContext().getTransition();
      UIReplayPropTransform replayTransform = panel.replayEditor.replayTransform;
      replayTransform.syncFromReplay(panel.replayEditor.getReplay(), panel.getController().getCurrentEntity(), panel.getKeyframeCursor(transition));
      replayTransform.hotkeyDrag(() -> buildFilmGizmoDrag(panel, panel.getCamera(), panel.preview.getViewport(), replayTransform, transition));
      UIPropTransform transform = getEditableTransform(panel.replayEditor.keyframeEditor);
      if (transform != null) {
         transform.hotkeyDrag(
            () -> buildFilmGizmoDrag(
                  panel,
                  panel.getCamera(),
                  panel.preview.getViewport(),
                  transform,
                  panel.replayEditor.getContext() == null ? 0.0F : panel.replayEditor.getContext().getTransition()
               )
         );
         UIKeyframeEditor hotkeyEditor = panel.replayEditor.keyframeEditor;
         boolean pose = hotkeyEditor != null && hotkeyEditor.editor instanceof UIPoseKeyframeFactory;
         transform.worldTransform(pose ? new FilmBoneWorldProvider(panel) : null);
         transform.rotationConstrained(pose ? () -> isFilmBoneRotationConstrained(panel) : null);
      }
   }

   private static boolean isFilmBoneRotationConstrained(UIFilmPanel panel) {
      UIKeyframeEditor keyframeEditor = panel.replayEditor.keyframeEditor;
      if (keyframeEditor != null && keyframeEditor.editor instanceof UIPoseKeyframeFactory) {
         IEntity entity = panel.getController().getCurrentEntity();
         Pair<String, TransformSpace> bone = keyframeEditor.getBone();
         if (entity != null && bone != null && bone.a != null) {
            UIKeyframeSheet sheet = keyframeEditor.getSheet(keyframeEditor.editor.getKeyframe());
            BaseValueBasic property = sheet == null ? null : FormUtils.getProperty(entity.getForm(), sheet.id);
            if (!((property == null ? null : FormUtils.getForm(property)) instanceof ModelForm modelForm)) {
               return false;
            } else {
               ModelInstance instance = ModelFormRenderer.getModel(modelForm);
               return instance != null && ModelIKRuntime.isRotationConstrained(instance.model, modelForm, StringUtils.fileName(bone.a));
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static GizmoDrag buildFilmGizmoDrag(UIFilmPanel panel, Camera camera, Area viewport, UIPropTransform transform, float transition) {
      GizmoDrag drag = GizmoDrag.fromRenderedGizmo(camera, viewport);
      if (drag != null && panel != null) {
         IEntity entity = panel.getController().getCurrentEntity();
         drag.setGlobalAxes(FilmMatrices.getReplayWorldAxes(entity, transition));
         if (transform == null || transform.getTransform() == null) {
            return drag;
         } else if (transform instanceof UIReplayPropTransform && entity != null) {
            buildReplayGizmoDrag(camera, drag, entity, transition);
            return drag;
         } else {
            UIKeyframeEditor keyframeEditor = panel.replayEditor.keyframeEditor;
            if (keyframeEditor == null) {
               return drag;
            } else {
               Pair<String, TransformSpace> bone = keyframeEditor.getBone();
               Replay replay = panel.replayEditor.getReplay();
               if (bone != null && bone.a != null && replay != null && entity != null) {
                  sampleGizmoAxes(
                     panel,
                     drag,
                     transform,
                     replay,
                     entity,
                     transition,
                     () -> FilmMatrices.getGizmoBoneCompositeMatrix(
                           panel.getController().getEntities(),
                           entity,
                           replay,
                           camera.position.x,
                           camera.position.y,
                           camera.position.z,
                           transition,
                           bone.a,
                           true
                        )
                  );
                  drag.setFrameAxes(
                     FilmMatrices.getGizmoBoneCompositeMatrix(
                        panel.getController().getEntities(), entity, replay, camera.position.x, camera.position.y, camera.position.z, transition, bone.a, true
                     ),
                     FilmMatrices.getGizmoBoneCompositeMatrix(
                        panel.getController().getEntities(), entity, replay, camera.position.x, camera.position.y, camera.position.z, transition, bone.a, false
                     )
                  );
                  drag.setAdditiveRotationBase(filmPoseRotationBase(keyframeEditor, entity, transition, bone.a));
                  return drag;
               } else {
                  if (keyframeEditor.isFormAnchorTrack() && replay != null && entity != null) {
                     buildAnchorGizmoDrag(panel, camera, drag, transform, replay, entity, transition);
                  }

                  return drag;
               }
            }
         }
      } else {
         return drag;
      }
   }

   private static void buildReplayGizmoDrag(Camera camera, GizmoDrag drag, IEntity entity, float transition) {
      drag.setRotateAxes(drag.gizmoWorldAxes);
      Matrix4f placement = FilmMatrices.getMatrixForRenderWithRotation(entity, camera.position.x, camera.position.y, camera.position.z, transition);
      drag.setFrameAxes(placement, placement);
   }

   private static Vector3f filmPoseRotationBase(UIKeyframeEditor keyframeEditor, IEntity entity, float transition, String bonePath) {
      if (!(keyframeEditor.editor instanceof UIPoseKeyframeFactory)) {
         return null;
      } else {
         UIKeyframeSheet sheet = keyframeEditor.getSheet(keyframeEditor.editor.getKeyframe());
         if (sheet == null) {
            return null;
         } else if (FormUtils.getProperty(entity.getForm(), sheet.id) instanceof ValuePose valuePose) {
            Vector3f evaluated = FilmMatrices.getGizmoBoneEvaluatedRotation(entity, transition, bonePath);
            return FormUtils.additivePoseRotationBase(valuePose, StringUtils.fileName(bonePath), evaluated);
         } else {
            return null;
         }
      }
   }

   private static void buildAnchorGizmoDrag(
      UIFilmPanel panel, Camera camera, GizmoDrag drag, UIPropTransform transform, Replay replay, IEntity entity, float transition
   ) {
      sampleGizmoAxes(
         panel,
         drag,
         transform,
         replay,
         entity,
         transition,
         () -> FilmMatrices.getGizmoAnchorCompositeMatrix(
               panel.getController().getEntities(), entity, replay, camera.position.x, camera.position.y, camera.position.z, transition
            )
      );
   }

   private static void sampleGizmoAxes(
      UIFilmPanel panel, GizmoDrag drag, UIPropTransform transform, Replay replay, IEntity entity, float transition, Supplier<Matrix4f> composite
   ) {
      Supplier<Matrix4f> matrixSampler = () -> {
         applyFormProperties(panel, replay, entity, transition);
         Matrix4f matrix = composite.get();
         return matrix == null ? new Matrix4f() : matrix;
      };
      drag.setRotateAxes(GizmoDrag.computeRotateAxes(transform.getTransform(), matrixSampler));
      drag.setJacobian(GizmoDrag.computeTranslateJacobian(transform.getTransform(), () -> matrixSampler.get().getTranslation(new Vector3f())));
      applyFormProperties(panel, replay, entity, transition);
   }

   private static void applyFormProperties(UIFilmPanel panel, Replay replay, IEntity entity, float transition) {
      Form form = entity.getForm();
      if (form != null) {
         replay.properties.applyProperties(form, (float)replay.getTick(panel.getCursor()) + panel.getRunner().getTransition(transition));
      }
   }

   public static void pickForm(UIKeyframeEditor keyframeEditor, ICursor cursor, Form form, String bone) {
      pickForm(keyframeEditor, cursor, form, bone, false);
   }

   public static void pickForm(UIKeyframeEditor keyframeEditor, ICursor cursor, Form form, String bone, boolean insert) {
      if (form != null && keyframeEditor != null) {
         if (!(form instanceof IPosedForm)) {
            UIKeyframeSheet sheet = getPreferredPropertySheet(keyframeEditor.view.getGraph(), FormUtils.getPath(form), "transform");
            if (sheet != null) {
               if (insert) {
                  insertIntoPropertySheet(keyframeEditor, "", sheet);
               } else {
                  pickProperty(keyframeEditor, cursor, "", sheet, false);
               }
            }
         } else if (bone != null && !bone.isEmpty()) {
            if (!insert && Window.isCtrlPressed() && keyframeEditor.editor instanceof UIPoseKeyframeFactory poseFactory && poseFactory.poseEditor.hasBone(bone)
               )
             {
               poseFactory.poseEditor.selectBone(bone, true);
            } else {
               String path = FormUtils.getPath(form);
               String boneKey = TrackId.bone(path, bone).toKey();
               if (!insert) {
                  IUIKeyframeGraph graph = keyframeEditor.view.getGraph();
                  Keyframe selected = graph.getSelected();
                  UIKeyframeSheet currentSheet = selected != null ? graph.getSheet(selected) : null;
                  TrackId currentPath = currentSheet == null ? null : TrackId.parse(currentSheet.id, TrackKind.BONE);
                  if (currentPath != null && !path.equals(currentPath.formPath())) {
                     return;
                  }

                  if (isPoseSheet(currentSheet, path)) {
                     float tick = keyframeEditor.view.getTick();
                     Keyframe closest = getClosestKeyframe(currentSheet, tick);
                     if (closest != null) {
                        if (currentSheet.selection.getSelected().size() <= 1) {
                           forceSelectInSheet(graph, currentSheet, closest);
                        }

                        cursor.setCursor(closest.getTick());
                     }

                     updatePoseEditorBoneSelection(keyframeEditor, bone);
                     return;
                  }
               }

               if (insert) {
                  UIKeyframeSheet sheet = resolveBoneSheet(keyframeEditor, boneKey, path);
                  if (sheet != null) {
                     if (isPoseSheet(sheet, path)) {
                        insertIntoPropertySheet(keyframeEditor, bone, sheet);
                     } else {
                        IUIKeyframeGraph graphx = keyframeEditor.view.getGraph();
                        Keyframe selectedx = graphx.getSelected();
                        UIKeyframeSheet currentSheetx = selectedx != null ? graphx.getSheet(selectedx) : null;
                        if (!isPoseSheet(currentSheetx, path)) {
                           pickProperty(keyframeEditor, cursor, bone, sheet, true);
                        }
                     }
                  }
               } else {
                  UIKeyframeSheet sheet = resolveBoneSheet(keyframeEditor, boneKey, path);
                  if (sheet != null) {
                     pickProperty(keyframeEditor, cursor, bone, sheet, false);
                  }
               }
            }
         }
      }
   }

   private static UIKeyframeSheet resolveBoneSheet(UIKeyframeEditor keyframeEditor, String boneKey, String formPath) {
      IUIKeyframeGraph graph = keyframeEditor.view.getGraph();
      UIKeyframeSheet sheet = graph.getSheet(boneKey);
      if (sheet == null) {
         for (UIKeyframeSheet s : graph.getSheets()) {
            if (s.id != null && s.id.equalsIgnoreCase(boneKey)) {
               sheet = s;
               break;
            }
         }
      }

      if (sheet != null) {
         if (sheet.channel.isEmpty()) {
            UIKeyframeSheet poseSheet = getPreferredPropertySheet(graph, formPath, "pose");
            if (poseSheet != null) {
               return poseSheet;
            }
         }

         return sheet;
      } else {
         return getPreferredPropertySheet(graph, formPath, "pose");
      }
   }

   private static UIKeyframeSheet getPropertySheet(IUIKeyframeGraph graph, String formPath, String property) {
      for (UIKeyframeSheet sheet : graph.getSheets()) {
         if (isPropertySheet(sheet, formPath, property)) {
            return sheet;
         }
      }

      return null;
   }

   private static UIKeyframeSheet getPreferredPropertySheet(IUIKeyframeGraph graph, String formPath, String property) {
      Keyframe selected = graph.getSelected();
      UIKeyframeSheet current = selected != null ? graph.getSheet(selected) : null;
      if (isPropertySheet(current, formPath, property)) {
         return current;
      } else {
         UIKeyframeSheet last = graph.getLastSheet();
         return isPropertySheet(last, formPath, property) ? last : getPropertySheet(graph, formPath, property);
      }
   }

   private static void pickProperty(UIKeyframeEditor keyframeEditor, ICursor cursor, String bone, String key, boolean insert) {
      UIKeyframeSheet sheet = keyframeEditor.view.getGraph().getSheet(key);
      if (sheet != null) {
         pickProperty(keyframeEditor, cursor, bone, sheet, insert);
      }
   }

   private static void pickProperty(UIKeyframeEditor keyframeEditor, ICursor filmPanel, String bone, UIKeyframeSheet sheet, boolean insert) {
      IUIKeyframeGraph graph = keyframeEditor.view.getGraph();
      float tick = keyframeEditor.view.getTick();
      if (insert) {
         Keyframe keyframe = graph.addKeyframe(sheet, tick, null);
         graph.selectKeyframe(keyframe);
      } else {
         Keyframe closest = getClosestKeyframe(sheet, tick);
         TrackId path = TrackId.parse(sheet.id, TrackKind.BONE);
         String boneForEditor = path != null ? path.subject() : bone;
         if (closest != null) {
            if (sheet.selection.getSelected().size() <= 1) {
               forceSelectInSheet(graph, sheet, closest);
            }

            updatePoseEditorBoneSelection(keyframeEditor, boneForEditor);
            filmPanel.setCursor(closest.getTick());
         } else {
            updatePoseEditorBoneSelection(keyframeEditor, boneForEditor);
         }
      }
   }

   private static Keyframe getClosestKeyframe(UIKeyframeSheet sheet, float tick) {
      KeyframeSegment segment = sheet.channel.find(tick);
      return segment != null ? segment.getClosest() : null;
   }

   private static Keyframe getKeyframeAt(UIKeyframeSheet sheet, float tick) {
      for (Object o : sheet.channel.getKeyframes()) {
         Keyframe keyframe = (Keyframe)o;
         if (keyframe.getTick() == tick) {
            return keyframe;
         }
      }

      return null;
   }

   private static void insertIntoPropertySheet(UIKeyframeEditor keyframeEditor, String bone, UIKeyframeSheet sheet) {
      IUIKeyframeGraph graph = keyframeEditor.view.getGraph();
      float tick = keyframeEditor.view.getTick();
      Keyframe existing = getKeyframeAt(sheet, tick);
      if (existing != null) {
         if (sheet.selection.getSelected().size() <= 1) {
            forceSelectInSheet(graph, sheet, existing);
         }
      } else {
         Keyframe keyframe = graph.addKeyframe(sheet, tick, null);
         graph.selectKeyframe(keyframe);
      }

      updatePoseEditorBoneSelection(keyframeEditor, bone);
   }

   private static boolean isPoseSheet(UIKeyframeSheet sheet, String formPath) {
      return isPropertySheet(sheet, formPath, "pose");
   }

   private static boolean isPropertySheet(UIKeyframeSheet sheet, String formPath, String property) {
      if (sheet != null && sheet.id != null) {
         String prefix = formPath.isEmpty() ? "" : formPath + "/";
         return sheet.id.equals(prefix + property) || sheet.id.startsWith(prefix + property + "_overlay");
      } else {
         return false;
      }
   }

   private static void forceSelectInSheet(IUIKeyframeGraph graph, UIKeyframeSheet sheet, Keyframe keyframe) {
      graph.clearSelection();
      sheet.selection.add(keyframe);
      graph.pickKeyframe(keyframe);
   }

   private static void updatePoseEditorBoneSelection(UIKeyframeEditor keyframeEditor, String bone) {
      if (keyframeEditor.editor instanceof UIPoseKeyframeFactory poseFactory) {
         poseFactory.poseEditor.selectBone(bone);
      }
   }

   public static void animationToPoseKeyframes(
      UIKeyframeEditor keyframeEditor,
      UIKeyframeSheet sheet,
      ModelForm modelForm,
      IEntity entity,
      float tick,
      String animationKey,
      boolean onlyKeyframes,
      int length,
      int step
   ) {
      ModelInstance model = ModelFormRenderer.getModel(modelForm);
      Animation animation = model.animations.get(animationKey);
      if (animation != null) {
         keyframeEditor.view.getDopeSheet().clearSelection();
         if (onlyKeyframes) {
            for (float i : getTicks(animation)) {
               fillAnimationPose(sheet, i, model, entity, animation, tick);
            }
         } else {
            int i = 0;

            while (i < length) {
               fillAnimationPose(sheet, (float)i, model, entity, animation, tick);
               i += step;
            }
         }

         keyframeEditor.view.getDopeSheet().pickSelected();
      }
   }

   private static List<Float> getTicks(Animation animation) {
      Set<Float> integers = new HashSet<>();

      for (AnimationPart value : animation.parts.values()) {
         for (KeyframeChannel<MolangExpression> channel : value.channels) {
            for (Keyframe<MolangExpression> keyframe : channel.getKeyframes()) {
               integers.add(keyframe.getTick());
            }
         }
      }

      ArrayList<Float> ticks = new ArrayList<>(integers);
      Collections.sort(ticks);
      return ticks;
   }

   private static void fillAnimationPose(UIKeyframeSheet sheet, float i, ModelInstance model, IEntity entity, Animation animation, float current) {
      model.model.resetPose();
      model.model.apply(entity, animation, i, 1.0F, 0.0F, false);
      int insert = sheet.channel.insert(current + i, model.model.createPose());
      sheet.selection.add(insert);
   }

   public static boolean posesToLimbTracks(FormProperties properties, UIKeyframeSheet poseSheet) {
      if (properties != null && poseSheet != null && poseSheet.getPosedForm() != null) {
         TrackId track = TrackId.parse(poseSheet.id);
         if (track == null) {
            return false;
         } else {
            String formPath = track.formPath();
            Form form = UIReplaysEditor.getSheetForm(poseSheet);
            IBoneHierarchy hierarchy = FormUtilsClient.getBoneHierarchy(form);
            if (form instanceof IPosedForm && hierarchy != null) {
               ModelInstance model = form instanceof ModelForm targetModelForm ? ModelFormRenderer.getModel(targetModelForm) : null;
               List<String> bones = new ArrayList<>(hierarchy.getGroupKeysInHierarchyOrder());
               bones.removeIf(bone -> model != null && PoseBones.isHidden(model.getDisabledBones(), bone));
               List<Keyframe<Pose>> selectedKeyframes = poseSheet.selection.getSelected();
               if (!selectedKeyframes.isEmpty() && !bones.isEmpty() && !selectedKeyframes.stream().anyMatch(keyframe -> keyframe.getValue() == null)) {
                  bones.removeIf(bone -> selectedKeyframes.stream().noneMatch(keyframe -> {
                        PoseTransform transform = keyframe.getValue().get(bone);
                        return transform != null && !transform.isDefault();
                     }));
                  if (bones.isEmpty()) {
                     return false;
                  } else {
                     BaseValue.edit(properties, target -> {
                        for (Keyframe<Pose> keyframe : selectedKeyframes) {
                           Pose pose = keyframe.getValue();
                           float tick = keyframe.getTick();

                           for (String bone : bones) {
                              KeyframeChannel<PoseTransform> limbChannel = target.getOrCreate(TrackId.bone(formPath, bone));
                              if (limbChannel != null) {
                                 PoseTransform transform = pose.get(bone);
                                 PoseTransform copy = transform == null ? new PoseTransform() : (PoseTransform)transform.copy();
                                 int index = limbChannel.insert(tick, copy);
                                 Keyframe<PoseTransform> limbKf = limbChannel.get(index);
                                 limbKf.copyOverExtra(keyframe);
                              }
                           }
                        }

                        poseSheet.selection.removeSelected();
                     });
                     return true;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static void clearIKTracks(Replay replay, ModelForm modelForm) {
      if (replay != null && modelForm != null) {
         ModelInstance model = ModelFormRenderer.getModel(modelForm);
         if (model != null) {
            List<String> controllers = ModelIKRuntime.getControllers(model);
            List<String> poleControllers = ModelIKRuntime.getPoleControllers(model);
            String path = FormUtils.getPath(modelForm);
            BaseValue.edit(replay.properties, props -> {
               for (String controller : controllers) {
                  props.remove(TrackId.ikTarget(path, controller));
               }

               for (String controller : poleControllers) {
                  props.remove(TrackId.poleTarget(path, controller));
               }
            });
         }
      }
   }

   public static boolean pickFormWithOffers(UIContext context, Pair<Form, String> pair, UIReplaysEditorUtils.FormPicker picker) {
      boolean select = context.mouseButton == 0 || context.mouseButton == 2 && Window.isCtrlPressed();
      boolean insert = context.mouseButton == 1;
      if (!select && !insert) {
         return false;
      } else {
         if (Window.isShiftPressed()) {
            offerHierarchy(context, pair.a, pair.b, bone -> picker.pick(pair.a, bone, insert));
         } else {
            picker.pick(pair.a, pair.b, insert);
         }

         return true;
      }
   }

   public static void offerAdjacent(UIContext context, Form form, String bone, Consumer<String> consumer) {
      if (form != null) {
         if (!bone.isEmpty()) {
            IBoneHierarchy hierarchy = FormUtilsClient.getBoneHierarchy(form);
            ModelInstance model = form instanceof ModelForm modelForm ? ModelFormRenderer.getModel(modelForm) : null;
            if (hierarchy == null) {
               return;
            }

            context.replaceContextMenu(menu -> {
               for (String modelGroup : hierarchy.getAdjacentGroups(bone)) {
                  if (model == null || !PoseBones.isHidden(model.getDisabledBones(), modelGroup)) {
                     menu.action(Icons.LIMB, IKey.constant(modelGroup), () -> consumer.accept(modelGroup));
                  }
               }

               menu.autoKeys();
            });
         }
      }
   }

   public static void offerHierarchy(UIContext context, Form form, String bone, Consumer<String> consumer) {
      if (form != null) {
         if (!bone.isEmpty()) {
            IBoneHierarchy hierarchy = FormUtilsClient.getBoneHierarchy(form);
            ModelInstance model = form instanceof ModelForm modelForm ? ModelFormRenderer.getModel(modelForm) : null;
            if (hierarchy == null) {
               return;
            }

            context.replaceContextMenu(menu -> {
               for (String modelGroup : hierarchy.getHierarchyGroups(bone)) {
                  if (model == null || !PoseBones.isHidden(model.getDisabledBones(), modelGroup)) {
                     menu.action(Icons.LIMB, IKey.constant(modelGroup), () -> consumer.accept(modelGroup));
                  }
               }

               menu.autoKeys();
            });
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public interface FormPicker {
      void pick(Form var1, String var2, boolean var3);
   }
}

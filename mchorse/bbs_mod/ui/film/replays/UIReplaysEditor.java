package mchorse.bbs_mod.ui.film.replays;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.api.client.editor.TrackCategories;
import mchorse.bbs_mod.api.client.editor.TrackCategory;
import mchorse.bbs_mod.audio.SoundBuffer;
import mchorse.bbs_mod.audio.Waveform;
import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.CameraUtils;
import mchorse.bbs_mod.camera.clips.misc.AudioClip;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.ik.ModelIKRuntime;
import mchorse.bbs_mod.data.DataStorageUtils;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.IKBake;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.film.replays.tracks.TrackCatalog;
import mchorse.bbs_mod.film.replays.tracks.TrackDescriptor;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.film.replays.tracks.TrackStyle;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.IPosedForm;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.renderers.ModelFormRenderer;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.L10n;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.UIClipsPanel;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.replays.overlays.UIAnimationToPoseOverlayPanel;
import mchorse.bbs_mod.ui.film.replays.overlays.UIBakeIKOverlayPanel;
import mchorse.bbs_mod.ui.film.replays.overlays.UIKeyframeSheetFilterOverlayPanel;
import mchorse.bbs_mod.ui.film.utils.keyframes.UIFilmKeyframes;
import mchorse.bbs_mod.ui.forms.editors.UIForms;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.items.FoldState;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.framework.elements.utils.UIRenderable;
import mchorse.bbs_mod.ui.framework.elements.utils.UITimelineCategoryBar;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.BoneSelection;
import mchorse.bbs_mod.ui.utils.IBoneSelectionHost;
import mchorse.bbs_mod.ui.utils.Scale;
import mchorse.bbs_mod.ui.utils.StencilFormFramebuffer;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.renderers.TimelineRulerRenderer;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.PlayerUtils;
import mchorse.bbs_mod.utils.RayTracing;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import org.joml.Vector3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class UIReplaysEditor extends UIElement implements IBoneSelectionHost {
   private final BoneSelection boneSelection = new BoneSelection();
   private static String lastFilm = "";
   private static int lastReplay;
   public UIReplaysListPanel replaysList;
   public UIReplayPropertiesPanel replayProperties;
   private static final int CATEGORY_BAR_WIDTH = 20;
   private final UIElement partHeader = new UIElement() {
      @Override
      protected boolean subMouseClicked(UIContext context) {
         return this.area.isInside(context);
      }
   };
   public UITimelineCategoryBar iconBar;
   public Map<TrackCategory, UIIcon> tabButtons = new HashMap<>();
   private TrackCategory category = TrackCategory.REPLAY;
   public UIKeyframeEditor keyframeEditor;
   public final UIReplayPropTransform replayTransform = new UIReplayPropTransform();
   private UIClipsPanel actionTimeline;
   private UIIcon actionsToggle;
   private boolean actionsMode;
   private UIIcon allToggle;
   private UIIcon sectionsToggle;
   private boolean allMode;
   private UIFilmPanel filmPanel;
   private Film film;
   private Replay replay;
   private boolean settingReplay;
   private Pair<Form, String> pendingPick;
   private boolean timelineVisible = true;
   private boolean propertiesVisible = true;
   private Set<String> keys = new LinkedHashSet<>();
   private int poseOverlayCount;
   private int transformOverlayCount;
   private final Map<String, FoldState<String>> expandedTracksByReplay = new HashMap<>();
   private final Map<String, String> selectedPartsByReplay = new HashMap<>();
   private String selectedPart = "";

   public static Icon getIcon(String key) {
      return TrackStyle.icon(key);
   }

   public static int getColor(String key) {
      return TrackStyle.color(key);
   }

   public static String getSheetFilterKey(UIKeyframeSheet sheet) {
      return sheet.getFilterKey();
   }

   public static Form getSheetForm(UIKeyframeSheet sheet) {
      if (sheet.form != null) {
         return sheet.form;
      } else {
         return sheet.property == null ? null : FormUtils.getForm(sheet.property);
      }
   }

   public static TrackCategory categoryOf(UIKeyframeSheet sheet) {
      return categoryOf(sheet.id, sheet.property != null || sheet.form != null);
   }

   public static TrackCategory categoryOf(TrackId track, boolean owned) {
      return TrackCategories.categoryOf(track, owned);
   }

   private static TrackCategory categoryOf(String id, boolean owned) {
      return TrackCategories.categoryOf(id == null ? null : TrackId.parse(id), owned);
   }

   public static void renderRuler(UIContext context, UIKeyframes keyframes, UIClipsPanel clipsPanel, Clips camera, int clipOffset) {
      Area area = keyframes.graphArea;
      int rulerBottom = TimelineRulerRenderer.getRulerBottom(area);
      if (rulerBottom > area.y) {
         context.batcher.clipBox(area.x, area.y, area.ex(), rulerBottom, context);
         renderRulerAudio(context, keyframes, camera, clipOffset, area, rulerBottom);
         renderRulerClipGradient(context, keyframes, clipsPanel, clipOffset, area, rulerBottom);
         context.batcher.unclip(context);
      }
   }

   private static boolean renderRulerAudio(UIContext context, UIKeyframes keyframes, Clips camera, int clipOffset, Area area, int rulerBottom) {
      if (!BBSSettings.audioWaveformVisibleInKeyframes.get()) {
         return false;
      } else {
         Scale scale = keyframes.getXAxis();
         boolean renderedOnce = false;
         int y = area.y + 1;
         int h = Math.max(1, rulerBottom - y);

         for (Clip clip : camera.get()) {
            if (clip instanceof AudioClip) {
               AudioClip audioClip = (AudioClip)clip;
               Link link = audioClip.audio.get();
               if (link != null) {
                  SoundBuffer buffer = BBSModClient.getSounds().get(link, true);
                  if (buffer != null && buffer.getWaveform() != null) {
                     Waveform wave = buffer.getWaveform();
                     int audioOffset = audioClip.offset.get();
                     float offset = (float)(audioClip.tick.get() - clipOffset);
                     int duration = Math.min((int)(wave.getDuration() * 20.0F), clip.duration.get());
                     int x1 = (int)scale.to((double)offset);
                     int x2 = (int)scale.to((double)(offset + (float)duration));
                     if (x2 > area.x && x1 < area.ex()) {
                        wave.render(
                           context.batcher,
                           -1,
                           x1,
                           y,
                           x2 - x1,
                           h,
                           TimeUtils.toSeconds((float)audioOffset),
                           TimeUtils.toSeconds((float)(audioOffset + duration))
                        );
                        renderedOnce = true;
                     }
                  }
               }
            }
         }

         return renderedOnce;
      }
   }

   private static void renderRulerClipGradient(UIContext context, UIKeyframes keyframes, UIClipsPanel clipsPanel, int clipOffset, Area area, int rulerBottom) {
      Clip clip = clipsPanel.getClip();
      if (clip != null && !(clip instanceof AudioClip) && BBSSettings.editorClipPreview.get()) {
         Scale scale = keyframes.getXAxis();
         int x1 = (int)scale.to((double)(clip.tick.get() - clipOffset));
         int x2 = (int)scale.to((double)(clip.tick.get() + clip.duration.get() - clipOffset));
         if (x2 > area.x && x1 < area.ex()) {
            int color = clipsPanel.clips.getFactory().getData(clip).color;
            int left = Math.max(area.x, x1);
            int right = Math.min(area.ex(), x2);
            int top = area.y + 1;
            int bottom = Math.max(top + 1, rulerBottom);
            context.batcher.gradientVBox((float)left, (float)top, (float)right, (float)bottom, Colors.setA(color, 0.03F), Colors.setA(color, 0.78F));
            context.batcher.box((float)left, (float)Math.max(top, bottom - 2), (float)right, (float)bottom, Colors.setA(color, 0.92F));
         }
      }
   }

   public UIReplaysEditor(UIFilmPanel filmPanel) {
      this.filmPanel = filmPanel;
      this.replayProperties = new UIReplayPropertiesPanel(filmPanel);
      this.replaysList = new UIReplaysListPanel(
         filmPanel,
         l -> this.setReplay(l.isEmpty() ? null : l.get(0), false, UIReplaysEditor.OrbitReaction.SWITCH),
         this.replayProperties.getFormConsumer(),
         this::selectBodyPart
      );
      this.replayProperties.attachReplayList(this.replaysList.replays);
      this.iconBar = new UITimelineCategoryBar(40);
      this.iconBar.relative(this);
      this.allToggle = new UIIcon(Icons.LIST, b -> this.setAllTracks());
      this.allToggle.tooltip(UIKeys.FILM_REPLAY_ALL_TRACKS, Direction.RIGHT);
      this.allToggle.highlight(() -> !this.actionsMode && this.allMode, Direction.LEFT);
      this.iconBar.add(this.allToggle);

      for (TrackCategory category : TrackCategories.values()) {
         UIIcon button = new UIIcon(category.icon, b -> this.setCategory(category));
         button.tooltip(category.tooltip, Direction.RIGHT);
         button.highlight(() -> !this.actionsMode && !this.allMode && this.category == category, Direction.LEFT);
         this.iconBar.add(button);
         this.tabButtons.put(category, button);
      }

      this.sectionsToggle = new UIIcon(Icons.COLLAPSE_ALL, b -> this.toggleAllSections());
      this.sectionsToggle.tooltip(L10n.lang("bbs.ui.film.replays.collapse_all"), Direction.RIGHT);
      this.actionsToggle = new UIIcon(Icons.ACTION, b -> this.toggleActionsMode());
      this.actionsToggle.tooltip(UIKeys.FILM_REPLAY_ACTIONS_TIMELINE, Direction.RIGHT);
      this.actionsToggle.highlight(() -> this.actionsMode, Direction.LEFT);
      this.layoutActionsToggle();
      this.setAllTracks();
      TrackCategories.registerShortcuts(
         this.keys(),
         () -> TrackCategories.values().stream().filter(categoryx -> this.tabButtons.get(categoryx).getParent() != null).toList(),
         this::setCategory
      );
      this.add(new IUIElement[]{this.iconBar, this.sectionsToggle, this.actionsToggle, this.replayTransform});
      this.partHeader.relative(this).x(20).y(0).w(120).h(21);
      this.partHeader.add(new UIRenderable(context -> {
         Area area = this.partHeader.area;
         area.render(context.batcher, BBSSettings.baseSurface());
      }));
      UILabel partName = new UILabel(this::getSelectedPartName).color(-5592406, false).labelAnchor(0.0F, 0.5F);
      partName.relative(this.partHeader).x(5).y(0).w(1.0F, -10).h(1.0F);
      partName.tooltip(() -> L10n.lang("bbs.ui.film.replays.selected_body_part").format(this.getSelectedPartName()).get());
      this.partHeader.add(partName);
      this.add(this.partHeader);
      this.markContainer();
   }

   private void toggleAllSections() {
      if (this.keyframeEditor != null) {
         this.keyframeEditor.view.getDopeSheet().setAllSectionsExpanded(!this.keyframeEditor.view.getDopeSheet().hasExpandedSections());
      }
   }

   private void setCategory(TrackCategory c) {
      this.actionsMode = false;
      this.allMode = false;
      this.category = c;
      this.updateChannelsList();
   }

   public void showReplayTracks() {
      if (this.actionsMode || !this.allMode && this.category != TrackCategory.REPLAY) {
         this.setCategory(TrackCategory.REPLAY);
      }
   }

   private void setAllTracks() {
      this.actionsMode = false;
      this.allMode = true;
      this.updateChannelsList();
   }

   public TrackCategory getCategory() {
      return this.category;
   }

   public void pickReplayCategory() {
      if (this.category != TrackCategory.REPLAY) {
         this.setCategory(TrackCategory.REPLAY);
      }
   }

   public void setFilm(Film film) {
      this.expandedTracksByReplay.clear();
      this.selectedPartsByReplay.clear();
      this.replaysList.setBodyPartsReplay(null, "");
      this.film = film;
      this.filmPanel.getController().orbit.reset();
      if (film != null) {
         List<Replay> replays = film.replays.getList();
         int index = film.getId().equals(lastFilm) ? lastReplay : 0;
         if (!CollectionUtils.inRange(replays, index)) {
            index = 0;
         }

         this.replaysList.replays.refreshReplayList();
         this.setReplay(replays.isEmpty() ? null : replays.get(index), true, UIReplaysEditor.OrbitReaction.SWITCH);
      } else {
         this.setReplay(null, false, UIReplaysEditor.OrbitReaction.KEEP);
      }
   }

   public Replay getReplay() {
      return this.replay;
   }

   public String getSelectedPartName() {
      for (UIForms.FormEntry entry : this.replaysList.bodyParts.getList()) {
         if (entry.getPath().equals(this.selectedPart)) {
            return entry.toString();
         }
      }

      return "-";
   }

   public void selectBodyPart(String path) {
      if (this.replay != null) {
         this.setActionsMode(false);
         if (!this.selectedPart.equals(path)) {
            this.selectedPart = path;
            this.pendingPick = null;
            this.selectedPartsByReplay.put(this.replay.getId(), path);
            this.updateChannelsList();
         }
      }
   }

   public void setReplay(Replay replay) {
      this.setReplay(replay, true, UIReplaysEditor.OrbitReaction.SWITCH);
   }

   public void setReplay(Replay replay, boolean select, UIReplaysEditor.OrbitReaction orbit) {
      if (!this.settingReplay) {
         this.settingReplay = true;

         try {
            this.pendingPick = null;
            this.replay = replay;
            this.selectedPart = replay == null ? "" : this.selectedPartsByReplay.getOrDefault(replay.getId(), "");
            if (orbit == UIReplaysEditor.OrbitReaction.RESET) {
               this.filmPanel.getController().orbit.reset();
            } else if (orbit == UIReplaysEditor.OrbitReaction.SWITCH && replay != null && BBSSettings.editorOrbitTeleportOnSwitch.get()) {
               this.filmPanel.getController().orbit.teleportPivotToReplay();
            }

            this.replayProperties.setReplay(replay);
            this.filmPanel.actionEditor.setClips(replay == null ? null : replay.actions);
            this.updateChannelsList();
            if (select && replay != null) {
               this.replaysList.replays.scrollToReplay(replay);
            }
         } finally {
            this.settingReplay = false;
         }
      }
   }

   public void moveReplay(double x, double y, double z) {
      if (this.replay != null) {
         UIContext context = this.getContext();
         float cursor = this.filmPanel.getKeyframeCursor(context == null ? 0.0F : context.getTransition());
         this.replay.keyframes.x.insert(cursor, x);
         this.replay.keyframes.y.insert(cursor, y);
         this.replay.keyframes.z.insert(cursor, z);
      }
   }

   public void updateChannelsList() {
      this.poseOverlayCount = BBSSettings.recordingPoseOverlays.get();
      this.transformOverlayCount = BBSSettings.recordingTransformOverlays.get();
      this.selectedPart = this.replaysList.setBodyPartsReplay(this.replay, this.selectedPart);
      this.replaysList.resize();
      UIKeyframes lastEditor = this.keyframeEditor != null ? this.keyframeEditor.view : null;
      if (this.keyframeEditor != null) {
         this.keyframeEditor.removeFromParent();
         this.keyframeEditor = null;
      }

      if (this.replay != null) {
         this.selectedPartsByReplay.put(this.replay.getId(), this.selectedPart);
         List<TrackDescriptor> catalog = TrackCatalog.forPart(this.replay.form.get(), this.replay.properties, this.selectedPart);
         List<UIKeyframeSheet> sheets = new ArrayList<>();
         this.collectCuratedSheets(sheets);
         UIReplaysEditorUtils.buildSheets(catalog, sheets);

         for (TrackCategory category : TrackCategories.values()) {
            if (category != TrackCategory.REPLAY && category != TrackCategory.FORM && category != TrackCategory.POSE) {
               this.updateTab(category, sheets);
            }
         }

         for (TrackCategory categoryx : TrackCategories.values()) {
            UIIcon button = this.tabButtons.get(categoryx);
            if (button.getParent() != null) {
               button.removeFromParent();
               this.iconBar.add(button);
            }
         }

         this.keys.clear();

         for (UIKeyframeSheet sheet : sheets) {
            this.keys.add(getSheetFilterKey(sheet));
         }

         Set<String> disabled = BBSSettings.disabledSheets.get();
         sheets.removeIf(v -> !this.allMode && categoryOf(v) != this.category);
         boolean hadTracks = !sheets.isEmpty();
         sheets.removeIf(v -> {
            String filterKey = getSheetFilterKey(v);

            for (String s : disabled) {
               if (filterKey.equals(s) || v.id.equals(s) || v.id.endsWith("/" + s)) {
                  return true;
               }
            }

            Form owner = getSheetForm(v);
            if (owner == null) {
               return false;
            } else {
               Set<String> ownerDisabled = owner.disabledTracks.get();
               return ownerDisabled.contains("*") || ownerDisabled.contains(filterKey);
            }
         });
         boolean filteredOutEverything = hadTracks && sheets.isEmpty();
         UIReplaysEditorUtils.pruneTree(sheets);
         if (!sheets.isEmpty() || filteredOutEverything) {
            this.keyframeEditor = new UIKeyframeEditor(consumer -> new UIFilmKeyframes(this.filmPanel.cameraEditor, consumer).absolute())
               .target(this.filmPanel.editArea);
            this.keyframeEditor.relative(this).x(20).y(0).w(1.0F, -20).h(1.0F);
            this.keyframeEditor.setUndoId("replay_keyframe_editor");
            this.keyframeEditor.view.getDopeSheet().setEmptyState(UIKeys.KEYFRAMES_EMPTY_FILTERED, UIKeys.KEYFRAMES_EMPTY_FILTERED_HINT);
            this.layoutActionsToggle();
            if (lastEditor != null) {
               this.keyframeEditor.view.copyViewport(lastEditor);
            }

            this.keyframeEditor.view.rulerRenderer(context -> renderRuler(context, this.keyframeEditor.view, this.filmPanel.cameraEditor, this.film.camera, 0));
            this.keyframeEditor.view.duration(() -> this.film.camera.calculateDuration());
            this.keyframeEditor
               .view
               .context(
                  menu -> {
                     int mouseY = this.getContext().mouseY;
                     UIKeyframeSheet sheetx = this.keyframeEditor.view.getGraph().getSheet(mouseY);
                     UIReplaysEditorUtils.addOverlayTrackAction(menu, sheetx, parent -> {
                        this.getExpandedTracks().set(parent.toKey(), true);
                        this.updateChannelsList();
                     });
                     ModelForm poseModelForm = sheetx == null ? null : sheetx.getPoseForm();
                     IPosedForm posedForm = sheetx == null ? null : sheetx.getPosedForm();
                     if (poseModelForm != null) {
                        menu.action(
                           Icons.POSE,
                           UIKeys.FILM_REPLAY_CONTEXT_ANIMATION_TO_KEYFRAMES,
                           () -> {
                              ModelInstance model = ModelFormRenderer.getModel(poseModelForm);
                              if (model != null) {
                                 UIOverlay.addOverlay(
                                    this.getContext(),
                                    new UIAnimationToPoseOverlayPanel(
                                       (animationKey, onlyKeyframes, length, step) -> {
                                          float current = this.keyframeEditor.view.getTick();
                                          IEntity entity = this.filmPanel.getController().getCurrentEntity();
                                          UIReplaysEditorUtils.animationToPoseKeyframes(
                                             this.keyframeEditor, sheetx, poseModelForm, entity, current, animationKey, onlyKeyframes, length, step
                                          );
                                       },
                                       poseModelForm,
                                       sheetx
                                    ),
                                    200,
                                    197
                                 );
                              }
                           }
                        );
                     }

                     if (posedForm != null && sheetx.selection.hasAny() && posedForm.hasBoneTracks()) {
                        menu.action(Icons.LIMB, UIKeys.FILM_REPLAY_CONTEXT_POSES_TO_LIMBS, () -> {
                           if (UIReplaysEditorUtils.posesToLimbTracks(this.replay.properties, sheetx)) {
                              this.getExpandedTracks().set(sheetx.id, true);
                              this.updateChannelsList();
                           }
                        });
                     }

                     if (this.replay.form.get() instanceof ModelForm modelForm) {
                        ModelInstance instance = ModelFormRenderer.getModel(modelForm);
                        List<String> controllers = ModelIKRuntime.getControllers(instance);
                        if (!controllers.isEmpty()) {
                           menu.action(Icons.CLOSE, UIKeys.FILM_REPLAY_CONTEXT_CLEAR_IK, () -> {
                              UIReplaysEditorUtils.clearIKTracks(this.replay, modelForm);
                              this.updateChannelsList();
                           });
                        }

                        Map<String, List<String>> chains = instance == null ? Collections.emptyMap() : ModelIKRuntime.getChains(instance.model, modelForm);
                        if (!chains.isEmpty()) {
                           menu.action(Icons.KEY, UIKeys.FILM_REPLAY_CONTEXT_BAKE_IK, () -> {
                              int lastTick = (int)Math.ceil((double)this.replay.getLastKeyframeTick());
                              if (lastTick < 0) {
                                 lastTick = Math.max(0, this.film.calculateDuration() - 1);
                              }

                              UIOverlay.addOverlay(
                                 this.getContext(), new UIBakeIKOverlayPanel(chains.keySet(), lastTick, (tips, start, end, step, disable) -> {
                                    if (IKBake.bake(this.film, this.replay, tips, start, end, step, disable)) {
                                       this.updateChannelsList();
                                    }
                                 }), 240, 240
                              );
                           });
                        }
                     }

                     if (this.keyframeEditor.view.getGraph() instanceof UIKeyframeDopeSheet) {
                        menu.action(Icons.FILTER, UIKeys.FILM_REPLAY_FILTER_SHEETS, () -> {
                           Set<String> disabledSet = BBSSettings.disabledSheets.get();
                           Map<String, Integer> keyToColor = new HashMap<>();

                           for (UIKeyframeSheet listed : this.keyframeEditor.view.getGraph().getSheets()) {
                              keyToColor.put(getSheetFilterKey(listed), listed.color);
                           }

                           UIKeyframeSheetFilterOverlayPanel panel = new UIKeyframeSheetFilterOverlayPanel(disabledSet, this.keys, keyToColor);
                           UIOverlay.addOverlay(this.getContext(), panel, 240, 0.9F);
                           panel.onClose(e -> {
                              BBSSettings.disabledSheets.set(disabledSet);
                              this.updateChannelsList();
                           });
                        });
                     }
                  }
               );

            for (UIKeyframeSheet sheet : sheets) {
               this.keyframeEditor.view.addSheet(sheet);
            }

            this.keyframeEditor.view.getDopeSheet().setExpanded(this.getExpandedTracks());
            this.add(this.keyframeEditor);
            this.bringBarToFront();
            this.updateTimelineModeVisibility();
         }

         this.resize();
         if (this.keyframeEditor != null && lastEditor == null) {
            this.keyframeEditor.view.resetView();
         }
      }
   }

   private void collectCuratedSheets(List<UIKeyframeSheet> sheets) {
      String[] groups = new String[]{"position_rotation", "states", "hotbar", "equipment", "controls", "velocity"};
      Icon[] icons = new Icon[]{Icons.PLAYER, Icons.ACTION, getIcon("item_slot_0"), Icons.ARMOR_CHESTPLATE, getIcon("stick_lx"), Icons.FORWARD};
      int[] colors = new int[]{4243455, 16746530, 16777011, 4223999, 11895039, 5888320};

      for (int i = 0; i < groups.length; i++) {
         String group = groups[i];
         UIKeyframeSheet.Section section = new UIKeyframeSheet.Section(
            "replay_section/" + group, L10n.lang("bbs.ui.film.replay.sections." + group), icons[i], colors[i]
         );

         for (String key : ReplayKeyframes.CURATED_CHANNELS) {
            if (replaySection(key).equals(group)) {
               KeyframeChannel channel = (KeyframeChannel)this.replay.keyframes.get(key);
               UIKeyframeSheet sheet = new UIKeyframeSheet(getColor(key), channel, null).icon(getIcon(key));
               sheet.section = section;
               sheets.add(sheet);
            }
         }
      }
   }

   private static String replaySection(String key) {
      if (key.startsWith("item_slot_") || key.equals("selected_slot") || key.equals("item_off_hand")) {
         return "hotbar";
      } else if (key.startsWith("item_")) {
         return "equipment";
      } else if (!key.startsWith("stick_") && !key.startsWith("trigger_") && !key.startsWith("extra")) {
         return switch (key) {
            case "x", "y", "z", "pitch", "yaw", "headYaw", "bodyYaw" -> "position_rotation";
            case "vX", "vY", "vZ" -> "velocity";
            default -> "states";
         };
      } else {
         return "controls";
      }
   }

   private void updateTab(TrackCategory category, List<UIKeyframeSheet> sheets) {
      UIIcon button = this.tabButtons.get(category);
      if (button != null) {
         boolean has = false;

         for (UIKeyframeSheet sheet : sheets) {
            if (categoryOf(sheet) == category) {
               has = true;
               break;
            }
         }

         boolean present = button.getParent() != null;
         if (has != present) {
            if (has) {
               this.iconBar.add(button);
            } else {
               button.removeFromParent();
            }

            this.resize();
         }

         if (!has && this.category == category) {
            this.category = TrackCategory.FORM;
         }
      }
   }

   public FoldState<String> getExpandedTracks() {
      return this.expandedTracksByReplay.computeIfAbsent(this.replay == null ? "" : this.replay.getId(), k -> {
         FoldState<String> folds = new FoldState<>();
         folds.set("replay_section/position_rotation", true);
         return folds;
      });
   }

   public FoldState<String> getExpandedPoseTabIds() {
      return this.getExpandedTracks();
   }

   public void setTimelineVisible(boolean visible) {
      this.timelineVisible = visible;
      this.updateTimelineModeVisibility();
   }

   public void setPropertiesVisible(boolean visible) {
      this.propertiesVisible = visible;
      this.updateTimelineModeVisibility();
   }

   public void attachActionTimeline(UIClipsPanel actionTimeline) {
      this.actionTimeline = actionTimeline;
      actionTimeline.relative(this).x(20).y(0).w(1.0F, -20).h(1.0F);
      this.add(actionTimeline);
      this.bringBarToFront();
      this.updateTimelineModeVisibility();
   }

   public boolean isActionsMode() {
      return this.actionsMode;
   }

   private void toggleActionsMode() {
      this.setActionsMode(!this.actionsMode);
   }

   public void setActionsMode(boolean actionsMode) {
      if (this.actionsMode != actionsMode) {
         this.actionsMode = actionsMode;
         this.updateTimelineModeVisibility();
      }
   }

   private void updateTimelineModeVisibility() {
      boolean keyframes = !this.actionsMode;
      if (this.keyframeEditor != null) {
         this.keyframeEditor.setTimelineVisible(this.timelineVisible && keyframes);
         this.keyframeEditor.setPropertiesVisible(this.propertiesVisible && keyframes);
      }

      if (this.actionTimeline != null) {
         this.actionTimeline.setVisible((this.timelineVisible || this.propertiesVisible) && this.actionsMode);
         this.actionTimeline.setTimelineVisible(this.timelineVisible && this.actionsMode);
         this.actionTimeline.setPropertiesVisible(this.propertiesVisible && this.actionsMode);
      }
   }

   private void bringBarToFront() {
      if (this.iconBar.getParent() != null) {
         this.iconBar.removeFromParent();
      }

      if (this.actionsToggle.getParent() != null) {
         this.actionsToggle.removeFromParent();
      }

      this.partHeader.removeFromParent();
      this.sectionsToggle.removeFromParent();
      this.add(new IUIElement[]{this.iconBar, this.sectionsToggle, this.actionsToggle, this.partHeader});
   }

   private void layoutActionsToggle() {
      this.sectionsToggle.relative(this).x(0).y(1.0F, -40).wh(20, 20);
      this.actionsToggle.relative(this).x(0).y(1.0F, -20).wh(20, 20);
   }

   public void pickForm(Form form, String bone) {
      this.pickFormBone(form, bone, false);
   }

   public void pickFormWithOffers(UIContext context, Form form, String bone) {
      UIReplaysEditorUtils.pickFormWithOffers(context, new Pair<>(form, bone), this::pickFormBone);
   }

   @Override
   public BoneSelection getBoneSelection() {
      return this.boneSelection;
   }

   private void pickFormBone(Form form, String bone, boolean insert) {
      if (form != null) {
         this.selectBodyPart(FormUtils.getPath(form));
         if (!(form instanceof IPosedForm) || bone != null && !bone.isEmpty()) {
            if (this.allMode) {
               this.setActionsMode(false);
            } else if (this.category != TrackCategory.POSE || this.actionsMode) {
               this.setCategory(TrackCategory.POSE);
            }
         }

         UIReplaysEditorUtils.pickForm(this.keyframeEditor, this.filmPanel, form, bone, insert);
      }
   }

   public boolean clickViewport(UIContext context, Area area) {
      if (this.filmPanel.isFlying() && area.isInside(context) && context.mouseButton == 2) {
         this.filmPanel.dashboard.orbit.start(2, context.mouseX, context.mouseY);
         return true;
      } else if (this.filmPanel.isFlying()) {
         return false;
      } else if (area.isInside(context) && context.mouseButton == 2 && this.filmPanel.getController().orbit.enabled) {
         this.filmPanel.getController().orbit.start(context);
         return true;
      } else {
         StencilFormFramebuffer stencil = this.filmPanel.getController().getStencil();
         if (area.isInside(context) && context.mouseButton == 0 && this.filmPanel.getController().orbit.enabled) {
            this.pendingPick = stencil.hasPicked() ? stencil.getPicked() : null;
            this.filmPanel.getController().orbit.start(context);
            return true;
         } else {
            if (stencil.hasPicked()) {
               Pair<Form, String> pair = stencil.getPicked();
               if (pair != null && (context.mouseButton < 2 || context.mouseButton == 2 && Window.isCtrlPressed())) {
                  if (!this.isVisible()) {
                     this.filmPanel.showPanel(this);
                  }

                  if (UIReplaysEditorUtils.pickFormWithOffers(context, pair, this::pickFormBone)) {
                     return true;
                  }
               }
            } else if (context.mouseButton == 1 && this.isVisible()) {
               class_1937 world = class_310.method_1551().field_1687;
               Camera camera = this.filmPanel.getCamera();
               Vector3f rayOffset = new Vector3f();
               Vector3f rayDirection = CameraUtils.getMouseRay(
                  camera.projection, camera.view, context.mouseX, context.mouseY, area.x, area.y, area.w, area.h, rayOffset
               );
               class_3965 blockHitResult = RayTracing.rayTrace(
                  world,
                  RayTracing.fromVector3d(new Vector3d(camera.position).add((double)rayOffset.x, (double)rayOffset.y, (double)rayOffset.z)),
                  RayTracing.fromVector3f(rayDirection),
                  256.0
               );
               if (blockHitResult.method_17783() != class_240.field_1333) {
                  Vector3d vec = new Vector3d(
                     blockHitResult.method_17784().field_1352, blockHitResult.method_17784().field_1351, blockHitResult.method_17784().field_1350
                  );
                  if (Window.isShiftPressed()) {
                     vec = new Vector3d(Math.floor(vec.x) + 0.5, (double)Math.round(vec.y), Math.floor(vec.z) + 0.5);
                  }

                  Vector3d finalVec = vec;
                  context.replaceContextMenu(menu -> {
                     float pitch = 0.0F;
                     float yaw = MathUtils.toDeg(camera.rotation.y);
                     menu.icon(MenuVerb.ADD, () -> this.replaysList.replays.addReplay(finalVec, pitch, yaw)).label(UIKeys.FILM_REPLAY_CONTEXT_ADD);
                     menu.action(Icons.POINTER, UIKeys.FILM_REPLAY_CONTEXT_MOVE_HERE, () -> this.moveReplay(finalVec.x, finalVec.y, finalVec.z));
                  });
                  return true;
               }
            }

            return false;
         }
      }
   }

   public void releaseViewport(UIContext context, boolean dragged) {
      Pair<Form, String> pending = this.pendingPick;
      this.pendingPick = null;
      if (pending != null && !dragged && context.mouseButton == 0) {
         if (!this.isVisible()) {
            this.filmPanel.showPanel(this);
         }

         UIReplaysEditorUtils.pickFormWithOffers(context, pending, this::pickFormBone);
      }
   }

   public void close() {
      if (this.film != null) {
         lastFilm = this.film.getId();
         Replay r = this.getReplay();
         lastReplay = r == null ? 0 : this.film.replays.getList().indexOf(r);
      }
   }

   public void teleport() {
      if (this.filmPanel.getData() != null) {
         PlayerUtils.teleportToReplay(this.getReplay(), this.filmPanel.getCursor());
      }
   }

   @Override
   public void render(UIContext context) {
      if (this.replay != null
         && (this.poseOverlayCount != BBSSettings.recordingPoseOverlays.get() || this.transformOverlayCount != BBSSettings.recordingTransformOverlays.get())) {
         this.updateChannelsList();
      }

      boolean notEditing = this.keyframeEditor == null || !this.keyframeEditor.view.isEditing();
      this.iconBar.setVisible(this.timelineVisible && notEditing);
      this.actionsToggle.setVisible(this.timelineVisible && notEditing);
      boolean sectionsAvailable = !this.actionsMode
         && this.keyframeEditor != null
         && this.keyframeEditor.view.getGraph() == this.keyframeEditor.view.getDopeSheet()
         && this.keyframeEditor.view.getDopeSheet().hasSections();
      boolean foldingButtonFits = true;

      for (UIIcon button : this.iconBar.getChildren(UIIcon.class)) {
         if (button.isVisible() && button.area.ey() >= this.sectionsToggle.area.y) {
            foldingButtonFits = false;
            break;
         }
      }

      this.sectionsToggle.setVisible(this.timelineVisible && notEditing && foldingButtonFits);
      this.sectionsToggle.setEnabled(sectionsAvailable);
      boolean collapseSections = sectionsAvailable && this.keyframeEditor.view.getDopeSheet().hasExpandedSections();
      this.sectionsToggle.both(collapseSections ? Icons.COLLAPSE_ALL : Icons.EXPAND_ALL);
      this.sectionsToggle.tooltip(L10n.lang(collapseSections ? "bbs.ui.film.replays.collapse_all" : "bbs.ui.film.replays.expand_all"), Direction.RIGHT);
      this.partHeader
         .setVisible(
            this.timelineVisible
               && notEditing
               && !this.actionsMode
               && this.replay != null
               && this.keyframeEditor != null
               && this.keyframeEditor.view.getGraph() == this.keyframeEditor.view.getDopeSheet()
         );
      if (this.partHeader.isVisible()) {
         int width = Math.min(this.keyframeEditor.view.getLabelWidth(), this.keyframeEditor.view.area.w);
         if (this.partHeader.area.w != width) {
            this.partHeader.w(width).resize();
         }
      }

      UIReplaysEditorUtils.configureFilmHotkeyDrag(this.filmPanel, context);
      super.render(context);
   }

   @Override
   protected void afterResizeApplied() {
      super.afterResizeApplied();
      int width = this.iconBar.getWidthForHeight(this.area.h);
      this.iconBar.w(width);
      this.partHeader.x(width);
      if (this.keyframeEditor != null) {
         this.keyframeEditor.x(width).w(1.0F, -width);
      }

      if (this.actionTimeline != null) {
         this.actionTimeline.x(width).w(1.0F, -width);
      }

      this.layoutActionsToggle();
   }

   @Override
   public void applyUndoData(MapType data) {
      super.applyUndoData(data);
      List<Integer> selection = DataStorageUtils.intListFromData(data.getList("selection"));
      List<Integer> currentIndices = this.replaysList.replays.getCurrentIndices();
      Replay replay = CollectionUtils.getSafe(this.film.replays.getList(), data.getInt("replay"));
      if (replay != null) {
         this.selectedPartsByReplay.put(replay.getId(), data.getString("body_part"));
      }

      this.setReplay(replay, true, UIReplaysEditor.OrbitReaction.KEEP);
      currentIndices.clear();
      currentIndices.addAll(selection);
      this.replaysList.replays.update();
   }

   @Override
   public void collectUndoData(MapType data) {
      super.collectUndoData(data);
      int index = this.film.replays.getList().indexOf(this.getReplay());
      data.putInt("replay", index);
      data.putString("body_part", this.selectedPart);
      data.put("selection", DataStorageUtils.intListToData(this.replaysList.replays.getCurrentIndices()));
   }

   @Environment(EnvType.CLIENT)
   public static enum OrbitReaction {
      RESET,
      SWITCH,
      KEEP;
   }
}

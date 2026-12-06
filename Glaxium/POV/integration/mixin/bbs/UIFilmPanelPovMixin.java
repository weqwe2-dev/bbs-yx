package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.CameraShakePovActionClip;
import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.clip.PovActionClip;
import Glaxium.POV.actions.clip.ToastPovActionClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.editor.UIPovEditor;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.integration.access.bbs.RecorderPovAccess;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.access.bbs.UIFilmPanelPovAccess;
import Glaxium.POV.integration.access.bbs.UIReplayPropertiesPovAccess;
import Glaxium.POV.integration.access.bbs.UIReplaysListPanelPovAccess;
import Glaxium.POV.recording.ActiveRecordingRange;
import java.util.List;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.Recorder;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.UIClipsPanel;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {UIFilmPanel.class},
   remap = false
)
public abstract class UIFilmPanelPovMixin implements UIFilmPanelPovAccess {
   @Shadow
   public UIElement main;
   @Shadow
   public UIClipsPanel cameraEditor;
   @Shadow
   private List<UIElement> panels;
   @Shadow
   private UIElement selectedMainEditorPanel;
   @Unique
   private UIPovEditor bbsPov$editor;
   @Unique
   private UIIcon bbsPov$openEditor;
   @Unique
   private UIKeyframeEditor bbsPov$replayKeyframeEditor;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void bbsPov$installEditor(UIDashboard var1, CallbackInfo var2) {
      UIFilmPanel var3 = (UIFilmPanel)this;
      this.bbsPov$editor = new UIPovEditor(var3);
      this.bbsPov$replayKeyframeEditor = var3.replayEditor.keyframeEditor;
      this.bbsPov$editor.full(this.cameraEditor);
      this.bbsPov$editor.setVisible(false);
      this.bbsPov$openEditor = new UIIcon(Icons.LOOKING, var2x -> var3.showPanel(this.bbsPov$editor));
      this.bbsPov$openEditor.tooltip(IKey.constant("Open POV Editor"), Direction.BOTTOM);
      this.bbsPov$openEditor.setEnabled(false);
      this.main.add(this.bbsPov$editor);
      this.panels.add(this.bbsPov$editor);
      var3.actions().editor(this.bbsPov$openEditor, () -> this.bbsPov$editor != null && this.bbsPov$editor.isVisible());
   }

   @Inject(
      method = {"fillData(Lmchorse/bbs_mod/film/Film;)V"},
      at = {@At("TAIL")}
   )
   private void bbsPov$fillEditor(Film var1, CallbackInfo var2) {
      if (this.bbsPov$editor != null) {
         this.bbsPov$openEditor.setEnabled(var1 != null);
         this.bbsPov$editor.setFilm(var1);
         if (var1 != null) {
            PovCameraClips.ensureLegacyClip(var1);
         }
      }
   }

   @Inject(
      method = {"applyRecordedKeyframes"},
      at = {@At("HEAD")}
   )
   private void bbsPov$closeRecordedPovTracks(Recorder var1, Film var2, CallbackInfo var3) {
      boolean var10000;
      label141: {
         if (var1 instanceof RecorderPovAccess var5 && var5.bbsPov$isOutside()) {
            var10000 = true;
            break label141;
         }

         var10000 = false;
      }

      boolean var4 = var10000;
      if (var4) {
         ActiveRecordingRange.set(var1.initialTick, var1.tick);
      } else {
         ActiveRecordingRange.clear();
      }

      if (var1.keyframes instanceof ReplayKeyframesPovAccess var17) {
         RecordedHudData var9 = var17.bbsPov$getHud();
         if (var9 != null && var9.hasRecordedData()) {
            var9.addRecordingEndKeyframes(var1.keyframes, var1.tick);
         }

         RecordedHandData var8;
         if ((var8 = var17.bbsPov$getHand()) != null && var8.hasRecordedData()) {
            var8.addRecordingEndKeyframes(var1.keyframes, var1.tick);
         }

         Replay var7;
         if (var2 != null && var2.replays.getList().size() > var1.exception && (var7 = var2.replays.getList().get(var1.exception)) != null) {
            ReplayKeyframes var18 = var7.keyframes;
            if (var7.keyframes instanceof ReplayKeyframesPovAccess) {
               ReplayKeyframesPovAccess var10 = (ReplayKeyframesPovAccess)var18;
               RecordedHudData var11 = var10.bbsPov$getHud();
               RecordedPovActions var12 = var17.bbsPov$getActions();
               RecordedPovActions var13 = var10.bbsPov$getActions();
               if (var4) {
                  if (var11 != null) {
                     var11.trimCursorForRecordingRange((float)var1.initialTick, (float)var1.tick);
                  }

                  if (var12 != null && var13 != null) {
                     var13.trimForRecordingRange(var1.initialTick, var1.tick);
                     if (PovSettings.isBakeAnyActions()) {
                        for (Clip var25 : var12.get()) {
                           if (var25 instanceof GuiPovActionClip var29) {
                              var29.ensureBakingBounds();
                           } else if (var25 instanceof CameraShakePovActionClip var30) {
                              var30.ensureBakingBounds();
                           }
                        }

                        for (PovActionClip var26 : var12.takeSessionClips()) {
                           if (var26 instanceof ToastPovActionClip var31) {
                              var31.trimToRecording(var1.tick);
                           }

                           var13.addClip(var26.copy());
                        }
                     }

                     var13.sync();
                  }
               } else {
                  if (var11 != null) {
                     var11.cursorLayout.removeAll();
                     var11.cursorVisible.removeAll();
                     var11.cursorItem.removeAll();
                  }

                  if (var13 != null) {
                     var13.clearAll();
                     if (var12 != null && PovSettings.isBakeAnyActions()) {
                        for (Clip var15 : var12.get()) {
                           if (var15 instanceof GuiPovActionClip var16) {
                              var16.ensureBakingBounds();
                           } else if (var15 instanceof CameraShakePovActionClip var27) {
                              var27.ensureBakingBounds();
                           }
                        }

                        for (PovActionClip var23 : var12.takeSessionClips()) {
                           if (var23 instanceof ToastPovActionClip var28) {
                              var28.trimToRecording(var1.tick);
                           }

                           var13.addClip(var23.copy());
                        }
                     }

                     var13.sync();
                  }

                  for (KeyframeChannel var24 : var7.keyframes.getChannels()) {
                     if (!bbsPov$isAuthoredChannel(var24)) {
                        var24.removeAll();
                     }
                  }
               }

               if (this.bbsPov$editor != null) {
                  this.bbsPov$editor.reloadActions();
               }
            }
         }
      }
   }

   @Inject(
      method = {"applyRecordedKeyframes"},
      at = {@At("TAIL")}
   )
   private void bbsPov$clearActiveRecordingRange(Recorder var1, Film var2, CallbackInfo var3) {
      ActiveRecordingRange.clear();
      RecorderPovAccess var8;
      boolean var9 = var1 instanceof RecorderPovAccess && (var8 = (RecorderPovAccess)var1).bbsPov$isOutside();
      Replay var7;
      if (!var9 && var2 != null && var2.replays.getList().size() > var1.exception && (var7 = var2.replays.getList().get(var1.exception)) != null) {
         ReplayKeyframes var6 = var7.keyframes;
         ReplayKeyframesPovAccess var4;
         RecordedHudData var5;
         if (var7.keyframes instanceof ReplayKeyframesPovAccess && (var5 = (var4 = (ReplayKeyframesPovAccess)var6).bbsPov$getHud()) != null) {
            var5.ensureNativeSlotDefaults(var7.keyframes);
         }
      }
   }

   @Unique
   private static boolean bbsPov$isAuthoredChannel(KeyframeChannel<?> var0) {
      String var1 = var0.getId();
      return var1 == null
         ? false
         : var1.equals("hotbar_absorption_flash")
            || var1.equals("hotbar_layout")
            || var1.equals("hotbar_visible")
            || var1.equals("hotbar_status_bars_visible")
            || var1.equals("hotbar_crosshair")
            || var1.equals("pov_hand_visible")
            || var1.equals("pov_hand_model")
            || var1.equals("pov_hand_texture")
            || var1.equals("pov_hand_color")
            || var1.equals("pov_hand_camera_offset")
            || var1.equals("pov_hand_pose")
            || var1.equals("pov_hand_item_pose")
            || var1.equals("pov_hand_right_hand_visible")
            || var1.equals("pov_hand_left_hand_visible")
            || var1.equals("pov_hand_right_pose")
            || var1.equals("pov_hand_left_pose")
            || var1.equals("pov_hand_main_arm");
   }

   @Inject(
      method = {"applyRecordedKeyframes"},
      at = {@At(
         value = "INVOKE",
         target = "Lmchorse/bbs_mod/film/replays/ReplayKeyframes;compressItemChannels()V",
         shift = Shift.AFTER
      )}
   )
   private void bbsPov$closeNativeItemTracksAfterCompression(Recorder var1, Film var2, CallbackInfo var3) {
      ReplayKeyframes var6 = var1.keyframes;
      ReplayKeyframesPovAccess var4;
      RecordedHudData var5;
      if (var6 instanceof ReplayKeyframesPovAccess && (var5 = (var4 = (ReplayKeyframesPovAccess)var6).bbsPov$getHud()) != null) {
         var5.addNativeItemBoundaryKeyframes(var1.keyframes, var1.initialTick, var1.tick);
      }
   }

   @Inject(
      method = {"updateMainEditorVisibility"},
      at = {@At("TAIL")}
   )
   private void bbsPov$updateEditorVisibility(boolean var1, CallbackInfo var2) {
      if (this.bbsPov$editor != null) {
         boolean var3 = var1 && this.selectedMainEditorPanel == this.bbsPov$editor;
         this.bbsPov$editor.setVisible(var3);
         this.bbsPov$editor.setTimelineVisible(var3);
         this.bbsPov$editor.setPropertiesVisible(var3);
         this.bbsPov$openEditor.active(var3);
         this.bbsPov$syncNativeKeyframeEditor(var3);
         this.bbsPov$syncPovMode(var3);
      }
   }

   @Inject(
      method = {"showPanel(Lmchorse/bbs_mod/ui/framework/elements/UIElement;)V"},
      at = {@At("TAIL")}
   )
   private void bbsPov$updateButton(UIElement var1, CallbackInfo var2) {
      boolean var3 = var1 == this.bbsPov$editor;
      if (this.bbsPov$openEditor != null) {
         this.bbsPov$openEditor.active(var3);
      }

      this.bbsPov$syncNativeKeyframeEditor(var3);
      this.bbsPov$syncPovMode(var3);
   }

   @Inject(
      method = {"showPanel(Lmchorse/bbs_mod/ui/framework/elements/UIElement;)V"},
      at = {@At("HEAD")}
   )
   private void bbsPov$stopGizmoBeforeEditorSwitch(UIElement var1, CallbackInfo var2) {
      UIFilmPanel var3 = (UIFilmPanel)this;
      if (this.bbsPov$editor != null && (var1 == this.bbsPov$editor || this.bbsPov$editor.isVisible())) {
         var3.getController().stopGizmoInteraction();
         Gizmo.INSTANCE.stop();
      }
   }

   @Unique
   private void bbsPov$syncNativeKeyframeEditor(boolean var1) {
      if (this.bbsPov$editor != null && this.bbsPov$replayKeyframeEditor != null) {
         UIFilmPanel var2 = (UIFilmPanel)this;
         var2.replayEditor.keyframeEditor = var1 ? this.bbsPov$editor.keyframeEditor : this.bbsPov$replayKeyframeEditor;
      }
   }

   @Override
   public UIPovEditor bbsPov$getEditor() {
      return this.bbsPov$editor;
   }

   @Override
   public boolean bbsPov$isPovActive() {
      return this.bbsPov$editor != null && this.selectedMainEditorPanel == this.bbsPov$editor && this.bbsPov$editor.isVisible();
   }

   @Unique
   private void bbsPov$syncPovMode(boolean var1) {
      UIFilmPanel var2 = (UIFilmPanel)this;
      if (var2.replayEditor != null) {
         if (var2.replayEditor.replaysList instanceof UIReplaysListPanelPovAccess var3) {
            var3.bbsPov$setPovMode(var1);
         }

         if (var2.replayEditor.replayProperties instanceof UIReplayPropertiesPovAccess var5) {
            var5.bbsPov$setPovMode(var1);
         }
      }
   }

   @Inject(
      method = {"togglePlayback"},
      at = {@At("TAIL")}
   )
   private void bbsPov$shiftPovTimelineOnPlay(CallbackInfo var1) {
      UIFilmPanel var2 = (UIFilmPanel)this;
      if (var2.isRunning() && this.bbsPov$editor != null && this.bbsPov$isPovActive()) {
         if (this.bbsPov$editor.actionTimeline != null && this.bbsPov$editor.actionTimeline.clips != null) {
            this.bbsPov$editor.actionTimeline.clips.getXAxis().shiftIntoMiddle((double)var2.getCursor());
         }

         if (this.bbsPov$editor.keyframeEditor != null && this.bbsPov$editor.keyframeEditor.view != null) {
            this.bbsPov$editor.keyframeEditor.view.getXAxis().shiftIntoMiddle((double)var2.getCursor());
         }
      }
   }
}

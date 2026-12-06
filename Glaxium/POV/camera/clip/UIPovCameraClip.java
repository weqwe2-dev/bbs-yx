package Glaxium.POV.camera.clip;

import java.util.List;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.clips.UIClip;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIAnchorKeyframeFactory;

public class UIPovCameraClip extends UIClip<PovCameraClip> {
   public UIButton selector;
   public UIToggle hands;
   public UIToggle hud;
   public UIToggle crosshair;
   public UIToggle actions;
   public UIToggle screenEffects;
   public UIToggle cursor;
   public UIToggle cameraShake;
   public UIToggle headLook;
   public UIToggle hardcoreLook;
   public UIToggle blockOutline;
   public UIButton perspective;
   public UITrackpad fov;

   public UIPovCameraClip(PovCameraClip var1, IUIClipsDelegate var2) {
      super(var1, var2);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.selector = new UIButton(IKey.constant("Replay Source"), var1 -> {
         UIFilmPanel var2 = this.getParent(UIFilmPanel.class);
         if (var2 != null) {
            Film var3 = var2.getData();
            List var4 = var3 != null ? var3.replays.getList() : List.of();
            int var5 = this.clip.selector.get();
            String var6 = var5 >= 0 && var5 < var4.size() ? ((Replay)var4.get(var5)).getId() : "";
            UIAnchorKeyframeFactory.displayActors(this.getContext(), var2.getController().getEntities(), var6, var2x -> {
               int var3x = -1;

               for (int var4x = 0; var4x < var4.size(); var4x++) {
                  if (((Replay)var4.get(var4x)).getId().equals(var2x)) {
                     var3x = var4x;
                     break;
                  }
               }

               int var5x = var3x;
               this.editor.editMultiple(this.clip.selector, var1xx -> var1xx.set(Integer.valueOf(var5x)));
            });
         }
      });
      this.selector.tooltip(IKey.constant("Choose the replay that supplies this POV clip"));
      this.hands = new UIToggle(IKey.constant("Hands"), var1 -> this.editor.editMultiple(this.clip.hands, var1x -> var1x.set(Boolean.valueOf(var1.getValue()))));
      this.hands.tooltip(IKey.constant("Render this replay's POV hands. Click-selection and hand gizmos still require POV Camera Mode."));
      this.hud = new UIToggle(IKey.constant("HUD"), var1 -> this.editor.editMultiple(this.clip.hud, var1x -> var1x.set(Boolean.valueOf(var1.getValue()))));
      this.crosshair = new UIToggle(
         IKey.constant("Crosshair"), var1 -> this.editor.editMultiple(this.clip.crosshair, var1x -> var1x.set(Boolean.valueOf(var1.getValue())))
      );
      this.crosshair.tooltip(IKey.constant("Render the replay's recorded crosshair independently from the HUD"));
      this.actions = new UIToggle(
         IKey.constant("POV Actions"), var1 -> this.editor.editMultiple(this.clip.actions, var1x -> var1x.set(Boolean.valueOf(var1.getValue())))
      );
      this.screenEffects = new UIToggle(
         IKey.constant("Screen Effects"), var1 -> this.editor.editMultiple(this.clip.screenEffects, var1x -> var1x.set(Boolean.valueOf(var1.getValue())))
      );
      this.screenEffects.tooltip(IKey.constant("Render recorded screen effects (vignettes, spyglass, etc.)"));
      this.cursor = new UIToggle(
         IKey.constant("Cursor"), var1 -> this.editor.editMultiple(this.clip.cursor, var1x -> var1x.set(Boolean.valueOf(var1.getValue())))
      );
      this.cursor.tooltip(IKey.constant("Render the recorded GUI cursor and its hover behavior"));
      this.cameraShake = new UIToggle(
         IKey.constant("Camera Shake"), var1 -> this.editor.editMultiple(this.clip.cameraShake, var1x -> var1x.set(Boolean.valueOf(var1.getValue())))
      );
      this.cameraShake.tooltip(IKey.constant("Apply baked Camera Shake action clips while this POV camera clip is active"));
      this.headLook = new UIToggle(IKey.constant("Head Look"), var1 -> {
         this.editor.editMultiple(this.clip.headLook, var1x -> var1x.set(Boolean.valueOf(var1.getValue())));
         if (this.hardcoreLook != null) {
            this.hardcoreLook.setEnabled(var1.getValue());
         }

         if (this.blockOutline != null) {
            this.blockOutline.setEnabled(var1.getValue());
         }

         if (this.fov != null) {
            this.fov.setEnabled(var1.getValue());
         }

         if (this.perspective != null) {
            this.perspective.setEnabled(var1.getValue());
         }
      });
      this.headLook.tooltip(IKey.constant("Use the replay's recorded head position and look direction for the camera"));
      this.hardcoreLook = new UIToggle(
         IKey.constant("Hardcore Look"), var1 -> this.editor.editMultiple(this.clip.hardcoreLook, var1x -> var1x.set(Boolean.valueOf(var1.getValue())))
      );
      this.hardcoreLook.tooltip(IKey.constant("Follow the actual head bone position and rotation from pose, transform, and overlay keyframes"));
      this.blockOutline = new UIToggle(
         IKey.constant("Block Outline"), var1 -> this.editor.editMultiple(this.clip.blockOutline, var1x -> var1x.set(Boolean.valueOf(var1.getValue())))
      );
      this.blockOutline.tooltip(IKey.constant("Show block outline when looking at a block in POV camera mode"));
      this.perspective = new UIButton(IKey.constant(PovCameraClip.getPerspectiveLabel(this.clip.perspective.get())), var1 -> {
         int var2 = PovCameraClip.nextPerspective(this.clip.perspective.get());
         boolean var3 = var2 == 0;
         this.editor.editMultiple(this.clip.perspective, var1x -> var1x.set(Integer.valueOf(var2)));
         this.editor.editMultiple(this.clip.hands, var1x -> var1x.set(Boolean.valueOf(var3)));
         this.editor.editMultiple(this.clip.crosshair, var1x -> var1x.set(Boolean.valueOf(var3)));
         this.updatePerspectiveButton();
         this.hands.setValue(var3);
         this.crosshair.setValue(var3);
      });
      this.perspective.tooltip(IKey.constant("Cycle camera view: First Person, Third Person (Back), Third Person (Front)"));
      this.fov = new UITrackpad(var1 -> this.editor.editMultiple(this.clip.fov, var1x -> var1x.set(Float.valueOf(var1.floatValue()))));
      this.fov.limit(1.0, 180.0);
      this.fov.tooltip(IKey.constant("Camera field of view"));
   }

   private void updatePerspectiveButton() {
      if (this.perspective != null) {
         this.perspective.label = IKey.constant(PovCameraClip.getPerspectiveLabel(this.clip.perspective.get()));
      }
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(IKey.constant("Replay Source"), new UIElement[]{this.selector}));
      this.panels
         .add(
            this.section(
               IKey.constant("POV Output"),
               new UIElement[]{this.hands, this.hud, this.crosshair, this.actions, this.screenEffects, this.cursor, this.cameraShake}
            )
         );
      this.panels.add(this.section(IKey.constant("Camera"), new UIElement[]{this.headLook, this.hardcoreLook, this.blockOutline, this.perspective, this.fov}));
   }

   @Override
   public void fillData() {
      super.fillData();
      this.hands.setValue(this.clip.hands.get());
      this.hud.setValue(this.clip.hud.get());
      this.crosshair.setValue(this.clip.crosshair.get());
      this.actions.setValue(this.clip.actions.get());
      this.screenEffects.setValue(this.clip.screenEffects.get());
      this.cursor.setValue(this.clip.cursor.get());
      this.cameraShake.setValue(this.clip.cameraShake.get());
      this.headLook.setValue(this.clip.headLook.get());
      this.hardcoreLook.setValue(this.clip.hardcoreLook.get());
      this.hardcoreLook.setEnabled(this.clip.headLook.get());
      this.blockOutline.setValue(this.clip.blockOutline.get());
      this.blockOutline.setEnabled(this.clip.headLook.get());
      this.updatePerspectiveButton();
      this.perspective.setEnabled(this.clip.headLook.get());
      this.fov.setValue((double)this.clip.fov.get().floatValue());
      this.fov.setEnabled(this.clip.headLook.get());
   }
}

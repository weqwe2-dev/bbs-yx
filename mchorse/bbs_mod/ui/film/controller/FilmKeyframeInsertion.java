package mchorse.bbs_mod.ui.film.controller;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.api.client.editor.TrackCategory;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.morphing.Morph;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.replays.UIRecordOverlayPanel;
import mchorse.bbs_mod.ui.film.replays.UIReplaysEditorUtils;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.UIUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public class FilmKeyframeInsertion {
   private final UIFilmController controller;

   public FilmKeyframeInsertion(UIFilmController controller) {
      this.controller = controller;
   }

   public void insertFrame() {
      Replay replay = this.controller.getReplay();
      if (replay != null) {
         TrackCategory category = this.controller.panel.replayEditor.getCategory();
         if (category == TrackCategory.POSE) {
            UIReplaysEditorUtils.insertPoseKeyframesAtTick(replay, (float)this.controller.getTick(), this.controller.panel.replayEditor.getExpandedPoseTabIds());
         } else if (category == TrackCategory.REPLAY) {
            if (Window.isCtrlPressed()) {
               ActorMouseControl.togglePointer(false);
               UIRecordOverlayPanel panel = new UIRecordOverlayPanel(
                  UIKeys.FILM_CONTROLLER_INSERT_FRAME_TITLE,
                  UIKeys.FILM_CONTROLLER_INSERT_FRAME_DESCRIPTION,
                  groupsx -> BaseValue.edit(
                        replay.keyframes, keyframes -> keyframes.record(this.controller.getTick(), this.controller.getCurrentEntity(), groupsx)
                     )
               );
               panel.onClose(event -> ActorMouseControl.togglePointer(this.controller.getControlled() != null));
               UIOverlay.addOverlay(this.controller.getContext(), panel);
            } else {
               List<String> chosenGroups = Arrays.asList("position", "rotation");
               int mode = this.controller.mouse.getMode();
               if (mode == 1) {
                  chosenGroups = Collections.singletonList("lstick");
               } else if (mode == 2) {
                  chosenGroups = Collections.singletonList("rstick");
               } else if (mode == 3) {
                  chosenGroups = Collections.singletonList("triggers");
               } else if (mode == 4) {
                  chosenGroups = Collections.singletonList("extra1");
               } else if (mode == 5) {
                  chosenGroups = Collections.singletonList("extra2");
               }

               List<String> groups = chosenGroups;
               BaseValue.edit(replay.keyframes, keyframes -> keyframes.record(this.controller.getTick(), this.controller.getCurrentEntity(), groups));
            }
         }
      }
   }

   public void insertPlayerFrame() {
      Replay replay = this.controller.getReplay();
      if (replay != null && class_310.method_1551().field_1724 != null) {
         Morph morph = Morph.getMorph(class_310.method_1551().field_1724);
         if (morph != null) {
            IEntity player = morph.entity;
            int tick = this.controller.getTick();
            BaseValue.edit(replay.keyframes, keyframes -> {
               keyframes.x.insert((float)tick, player.getX());
               keyframes.y.insert((float)tick, player.getY());
               keyframes.z.insert((float)tick, player.getZ());
               keyframes.yaw.insert((float)tick, (double)player.getYaw());
               keyframes.pitch.insert((float)tick, (double)player.getPitch());
               keyframes.headYaw.insert((float)tick, (double)player.getHeadYaw());
               keyframes.bodyYaw.insert((float)tick, (double)player.getBodyYaw());
            });
            UIUtils.playClick();
         }
      }
   }
}

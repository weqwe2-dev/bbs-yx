package mchorse.bbs_mod.ui.film.controller;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.api.client.editor.TrackCategory;
import mchorse.bbs_mod.film.FilmTarget;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.PreviewHud;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.StringUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FilmControllerHud {
   private static final int FORM_SIZE = 40;
   private final UIFilmController controller;

   public FilmControllerHud(UIFilmController controller) {
      this.controller = controller;
   }

   public void render(UIContext context, PreviewHud hud, Area navBlock) {
      Area area = hud.getFrame();
      int mode = this.controller.mouse.getMode();
      if (this.controller.isRecording()) {
         String tally = this.controller.getRecordingCountdown() <= 0
            ? UIKeys.FILM_CONTROLLER_TICKS.format(this.controller.getTick()).get()
            : String.valueOf((float)this.controller.getRecordingCountdown() / 20.0F);
         int iconW = Icons.SPHERE.w;
         int textY = context.batcher.getFont().getHeight() / 2;
         Area block = hud.push(PreviewHud.Anchor.TOP_LEFT, iconW + 3 + context.batcher.getFont().getWidth(tally), Icons.SPHERE.h);
         hud.include(PreviewHud.Anchor.TOP_LEFT, block, c -> {
            c.batcher.icon(Icons.SPHERE, -49063, (float)block.x, (float)block.y);
            c.batcher.text(tally, (float)(block.x + iconW + 3), (float)(block.my() - textY), -1, true);
         });
      }

      if (BBSSettings.editorLoop.get()) {
         hud.icon(context, PreviewHud.Anchor.TOP_LEFT, Icons.REFRESH, -1);
      }

      if (this.controller.panel.isFlying()) {
         String label = UIKeys.FILM_CONTROLLER_SPEED.format(this.controller.panel.dashboard.orbit.speed.getValue()).get();
         hud.text(context, PreviewHud.Anchor.TOP_LEFT, label, -1);
      }

      Replay replay = this.controller.panel.replayEditor.getReplay();
      if (replay != null && BBSSettings.editorPreviewSelectionHud.get()) {
         Form form = replay.form.get();
         if (form != null) {
            hud.inset(PreviewHud.Anchor.TOP_RIGHT, 43);
         }

         Area block = hud.text(context, PreviewHud.Anchor.TOP_RIGHT, replay.getName(), -1);
         Area last = block;
         String targetLabel = this.editTargetLabel();
         if (targetLabel != null) {
            last = hud.text(context, PreviewHud.Anchor.TOP_RIGHT, targetLabel, -3355444);
         }

         if (form != null) {
            Area thumbnail = new Area();
            thumbnail.setSize(40, 40);
            thumbnail.setPos(area.ex() - 3 - 40, Math.max(area.y, (block.y + last.ey()) / 2 - 20));
            hud.backdrop(thumbnail);
            hud.include(PreviewHud.Anchor.TOP_RIGHT, thumbnail, c -> {
               c.batcher.clip(thumbnail.x, thumbnail.y, thumbnail.w, thumbnail.h, c);
               FormUtilsClient.renderPreview(form, c, thumbnail.x, thumbnail.y, thumbnail.ex(), thumbnail.ey());
               c.batcher.unclip(c);
            });
         }
      }

      if (this.controller.getControlled() != null && mode > 0) {
         String label = UIKeys.FILM_GROUPS_LEFT_STICK.get();
         if (mode == 2) {
            label = UIKeys.FILM_GROUPS_RIGHT_STICK.get();
         } else if (mode == 3) {
            label = UIKeys.FILM_GROUPS_TRIGGERS.get();
         } else if (mode == 4) {
            label = UIKeys.FILM_GROUPS_EXTRA_1.get();
         } else if (mode == 5) {
            label = UIKeys.FILM_GROUPS_EXTRA_2.get();
         }

         hud.label(context, PreviewHud.Anchor.BOTTOM_LEFT, label, -1, BBSSettings.primaryColor(-16777216));
         int ww = (int)((float)Math.min(area.w, area.h) * 0.75F);
         int x = area.x + (area.w - ww) / 2;
         int y = area.y + (area.h - ww) / 2;
         int color = Colors.setA(-1, 0.5F);
         context.batcher.outline((float)x, (float)y, (float)(x + ww), (float)(y + ww), color);
         int bx = area.x + area.w / 2 + (int)(this.controller.mouse.getStick().y * (float)ww / 2.0F);
         int by = area.y + area.h / 2 + (int)(this.controller.mouse.getStick().x * (float)ww / 2.0F);
         context.batcher.box((float)(bx - 4), (float)(by - 4), (float)(bx + 4), (float)(by + 4), color);
      }

      if (BBSSettings.profilerOverlay.get()) {
         this.renderProfiler(context, hud);
      }

      if (this.controller.canShowGizmo()) {
         BBSProfiler.begin(BBSProfiler.Timer.GIZMO);
         this.controller.gizmo().renderGizmo(context);
         BBSProfiler.end(BBSProfiler.Timer.GIZMO);
      }

      BBSProfiler.begin(BBSProfiler.Timer.PICK_PREVIEW);
      this.controller.picker.renderPreview(context, area);
      BBSProfiler.end(BBSProfiler.Timer.PICK_PREVIEW);
      this.controller.orbitGizmo.render(context, navBlock);
      this.controller.orbit.handleOrbiting(context);
   }

   private void renderProfiler(UIContext context, PreviewHud hud) {
      for (BBSProfiler.Timer timer : BBSProfiler.Timer.VALUES) {
         String label = String.format("%s: %.2f ms", timer.name().toLowerCase(), BBSProfiler.getMs(timer));
         hud.text(context, PreviewHud.Anchor.BOTTOM_LEFT, label, -1);
      }

      for (BBSProfiler.Section section : BBSProfiler.Section.VALUES) {
         hud.text(context, PreviewHud.Anchor.BOTTOM_LEFT, section.name().toLowerCase() + ": " + BBSProfiler.get(section), -3355444);
      }
   }

   private String editTargetLabel() {
      if (!this.controller.canShowGizmo()) {
         return null;
      } else {
         FilmTarget target = this.controller.getEditTarget();
         if (target.is(FilmTarget.Kind.ROOT)) {
            return TrackCategory.REPLAY.label.get();
         } else if (target.isNone()) {
            return null;
         } else {
            UIKeyframeEditor editor = this.controller.panel.replayEditor.keyframeEditor;
            String label = editor == null ? null : editor.getTargetLabel();
            return label != null ? label : StringUtils.fileName(target.bone());
         }
      }
   }
}

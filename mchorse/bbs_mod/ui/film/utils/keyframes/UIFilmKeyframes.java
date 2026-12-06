package mchorse.bbs_mod.ui.film.utils.keyframes;

import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.api.client.events.TimelineEvents;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.markers.FilmMarkers;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.markers.UIMarkersController;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.UITimelineCanvas;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIFilmKeyframes extends UIKeyframes {
   public IUIClipsDelegate editor;
   public boolean absolute;
   private final UIMarkersController markers = new UIMarkersController(this::getFilmMarkers);

   public UIFilmKeyframes(IUIClipsDelegate delegate, Consumer<Keyframe> callback) {
      super(callback);
      this.editor = delegate;
   }

   private FilmMarkers getFilmMarkers() {
      Film film = this.editor == null ? null : this.editor.getFilm();
      return film == null ? null : film.markers;
   }

   public UIFilmKeyframes absolute() {
      this.absolute = true;
      return this;
   }

   public long getClipOffset() {
      if (this.absolute) {
         return 0L;
      } else {
         return this.editor != null && this.editor.getClip() != null ? (long)this.editor.getClip().tick.get().intValue() : 0L;
      }
   }

   public float getOffset() {
      if (this.editor == null) {
         return 0.0F;
      } else {
         UIContext context = this.getContext();
         return this.editor.getKeyframeCursor(context == null ? 0.0F : context.getTransition()) - (float)this.getClipOffset();
      }
   }

   @Override
   public float getTick() {
      return this.getOffset();
   }

   @Override
   public float getPlayheadTick(UIContext context) {
      return this.editor == null ? 0.0F : this.editor.getTimelineCursor(context.getTransition()) - (float)this.getClipOffset();
   }

   @Override
   public Float getAutoKeyframeTick() {
      return BBSSettings.autoKeyframe.get() && this.editor != null ? this.getOffset() : null;
   }

   @Override
   protected void selectNextKeyframe(int direction) {
      super.selectNextKeyframe(direction);
      Keyframe keyframe = this.getGraph().getSelected();
      if (keyframe != null) {
         this.editor.setCursor(keyframe.getTick() + (float)this.getClipOffset());
      }
   }

   @Override
   protected boolean hasCursor() {
      return this.editor != null;
   }

   @Override
   protected void moveNoKeyframes(UIContext context) {
      if (this.editor != null) {
         long offset = this.getClipOffset();
         this.editor.stopPlaybackOnScrub();
         this.editor.setCursor(Math.max(0.0F, this.fromGraphCursor(context.mouseX) + (float)offset));
      }
   }

   @Override
   protected void renderOverlay(UIContext context) {
      if (this.editor != null) {
         float cursor = this.getPlayheadTick(context);
         int cx = this.toGraphX((double)cursor);
         String label = TimeUtils.formatCursorTime(cursor) + "/" + TimeUtils.formatTime((double)this.getDuration());
         this.markers.render(context, this.graphArea, this.getXAxis(), (int)this.getClipOffset());
         context.batcher.clip(this.graphArea, context);
         UITimelineCanvas.renderCursor(context, label, this.area, cx - 1);
         context.batcher.unclip(context);
      }

      super.renderOverlay(context);
      if (this.editor != null) {
         ((TimelineEvents.Overlay)TimelineEvents.OVERLAY.invoker())
            .render(this.editor.getFilm(), context, this.graphArea, tick -> this.toGraphX((double)((float)(tick - (double)this.getClipOffset()))));
      }
   }
}

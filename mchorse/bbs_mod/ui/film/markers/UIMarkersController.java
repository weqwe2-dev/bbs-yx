package mchorse.bbs_mod.ui.film.markers;

import java.util.List;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.film.markers.FilmMarker;
import mchorse.bbs_mod.film.markers.FilmMarkers;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Scale;
import mchorse.bbs_mod.ui.utils.renderers.TimelineRulerRenderer;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIMarkersController {
   public static final int HIT_DISTANCE = 4;
   private static final int LINE_WIDTH = 2;
   private static final int PIN_HEIGHT = 7;
   private static final int PIN_WIDTH = 5;
   private final Supplier<FilmMarkers> markers;
   private FilmMarker dragged;
   private int dragTick;

   public UIMarkersController(Supplier<FilmMarkers> markers) {
      this.markers = markers;
   }

   public FilmMarkers getMarkers() {
      return this.markers.get();
   }

   public FilmMarker getDragged() {
      return this.dragged;
   }

   public boolean isDragging() {
      return this.dragged != null;
   }

   public int getDragTick() {
      return this.dragTick;
   }

   public void beginDrag(FilmMarker marker) {
      this.dragged = marker;
      this.dragTick = marker.tick.get();
   }

   public void dragTo(int tick) {
      this.dragTick = Math.max(0, tick);
   }

   public void stopDrag() {
      this.dragged = null;
   }

   public int getDisplayTick(FilmMarker marker) {
      return marker == this.dragged ? this.dragTick : marker.tick.get();
   }

   public boolean isInRuler(Area area, int mouseX, int mouseY) {
      return mouseX >= area.x && mouseX < area.ex() && mouseY >= area.y && mouseY < TimelineRulerRenderer.getRulerBottom(area);
   }

   public FilmMarker getMarkerAt(Area area, Scale scale, int mouseX, int mouseY, int clipOffset) {
      FilmMarkers markers = this.getMarkers();
      if (markers != null && this.isInRuler(area, mouseX, mouseY)) {
         FilmMarker closest = null;
         int closestDistance = 5;

         for (FilmMarker marker : markers.getList()) {
            int x = (int)scale.to((double)(this.getDisplayTick(marker) - clipOffset));
            int distance = Math.abs(mouseX - x);
            if (distance <= 4 && distance < closestDistance) {
               closest = marker;
               closestDistance = distance;
            }
         }

         return closest;
      } else {
         return null;
      }
   }

   public void render(UIContext context, Area area, Scale scale, int clipOffset) {
      FilmMarkers markers = this.getMarkers();
      if (markers != null && !markers.getList().isEmpty()) {
         int rulerBottom = TimelineRulerRenderer.getRulerBottom(area);
         if (rulerBottom > area.y) {
            List<FilmMarker> sorted = markers.getSorted();
            FontRenderer font = context.batcher.getFont();
            FilmMarker hovered = this.getMarkerAt(area, scale, context.mouseX, context.mouseY, clipOffset);
            int lineBottom = BBSSettings.editorTimelineGrid.get() ? area.ey() : rulerBottom;
            context.batcher.clipBox(area.x, area.y, area.ex(), lineBottom, context);
            int i = 0;

            for (int c = sorted.size(); i < c; i++) {
               FilmMarker marker = sorted.get(i);
               int x = (int)scale.to((double)(this.getDisplayTick(marker) - clipOffset));
               if (x >= area.x - 5 && x <= area.ex()) {
                  boolean active = marker == hovered || marker == this.dragged;
                  int color = marker.color.get() & 16777215;
                  context.batcher.box((float)x, (float)area.y, (float)(x + 2), (float)lineBottom, Colors.setA(color, active ? 1.0F : 0.85F));
                  context.batcher.box((float)x, (float)area.y, (float)(x + 5), (float)(area.y + 7), color | 0xFF000000);
                  String title = marker.title.get();
                  if (!title.isEmpty()) {
                     int available = i + 1 < c ? (int)scale.to((double)(this.getDisplayTick(sorted.get(i + 1)) - clipOffset)) - x - 5 : Integer.MAX_VALUE;
                     if (active || font.getWidth(title) + 6 <= available) {
                        context.batcher.textCard(title, (float)(x + 5 + 2), (float)(area.y + 2), -1, Colors.setA(color, 0.78F), 2.0F);
                     }
                  }
               }
            }

            context.batcher.unclip(context);
         }
      }
   }
}

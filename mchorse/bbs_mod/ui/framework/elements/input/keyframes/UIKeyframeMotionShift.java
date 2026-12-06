package mchorse.bbs_mod.ui.framework.elements.input.keyframes;

import java.util.Iterator;
import java.util.Locale;
import mchorse.bbs_mod.graphics.line.LineBuilder;
import mchorse.bbs_mod.graphics.line.SolidColorLineRenderer;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeGraph;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.DoubleClick;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeLoop;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIKeyframeMotionShift {
   private final UIKeyframes view;
   private final DoubleClick<Keyframe<?>> doubleClick = new DoubleClick<>(true);
   private UIKeyframeMotionShift.Hit dragging;
   private float original;
   private int pressX;

   public UIKeyframeMotionShift(UIKeyframes view) {
      this.view = view;
   }

   public boolean isDragging() {
      return this.dragging != null;
   }

   private int handleX(UIKeyframeMotionShift.Hit hit) {
      return this.view.toGraphX((double)(hit.start + hit.duration * (0.5F + hit.key.getMotionShift())));
   }

   private boolean onHandle(UIContext context, UIKeyframeMotionShift.Hit hit) {
      return Math.abs(context.mouseX - this.handleX(hit)) <= 5 && Math.abs(context.mouseY - this.handleY(hit)) <= 5;
   }

   private int handleY(UIKeyframeMotionShift.Hit hit) {
      if (this.view.getGraph() instanceof UIKeyframeGraph graph) {
         float tick = hit.start + hit.duration * (0.5F + hit.key.getMotionShift());
         Object value = hit.sheet.channel.interpolate(tick);
         return graph.toGraphY(hit.sheet.channel.getFactory().getY(value));
      } else {
         return hit.y;
      }
   }

   private UIKeyframeMotionShift.Hit hit(UIContext context) {
      if (!this.view.isInteracting()
         && this.view.graphArea.isInside(context)
         && context.mouseY >= this.view.area.y + 21
         && !Window.isCtrlPressed()
         && !Window.isAltPressed()
         && !Window.isShiftPressed()) {
         UIKeyframeSheet sheet = this.view.getGraph().getSheet(context.mouseY);
         if (sheet == null) {
            return null;
         } else {
            float tick = (float)this.view.fromGraphX(context.mouseX);
            KeyframeSegment<?> segment = sheet.channel.find(tick);
            if (segment != null && !segment.isSame() && segment.timeOffset == 0.0F && segment.a.supportsMotionShift() && sheet.channel.indexOf(segment.a) >= 0) {
               UIKeyframeMotionShift.Hit hit = this.visibleHandle(sheet, segment.a, segment.b);
               if (hit == null) {
                  return null;
               } else {
                  boolean dope = this.view.getGraph() == this.view.getDopeSheet();
                  int rowY = dope ? this.view.getDopeSheet().getDopeSheetY(sheet) : this.view.area.y + 21;
                  int height = dope ? this.view.getDopeSheet().getTrackHeight(sheet) : 16;

                  for (Object entry : sheet.channel.getLoops()) {
                     KeyframeLoop loop = (KeyframeLoop)entry;
                     int loopStart = this.view.toGraphX((double)loop.start());
                     int loopEnd = this.view.toGraphX((double)sheet.channel.getLoopEnd(loop));
                     if (context.mouseY >= rowY
                        && context.mouseY < rowY + height
                        && context.mouseX >= loopStart - 3
                        && context.mouseX <= loopEnd + 5
                        && (context.mouseY < rowY + 4 || context.mouseY >= rowY + height - 3 || Math.abs(context.mouseX - loopEnd) <= 5)) {
                        return null;
                     }
                  }

                  return this.view.getGraph().findKeyframe(context.mouseX, context.mouseY) != null ? null : hit;
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private UIKeyframeMotionShift.Hit visibleHandle(UIKeyframeSheet sheet, Keyframe<?> key, Keyframe<?> next) {
      if (key.supportsMotionShift() && next != null) {
         float start = key.getTick();
         float duration = key.getDuration() > 0.0F ? key.getDuration() : next.getTick() - start;
         int left = this.view.toGraphX((double)start);
         int right = this.view.toGraphX((double)Math.min(start + duration, next.getTick()));
         if (!(duration <= 0.0F) && right - left >= 28 && right >= this.view.graphArea.x && left <= this.view.graphArea.ex()) {
            boolean dope = this.view.getGraph() == this.view.getDopeSheet();
            int y = dope ? this.view.getDopeSheet().getDopeSheetY(sheet) + this.view.getDopeSheet().getTrackHeight(sheet) / 2 : 0;
            if (dope && this.view.getDopeSheet().getSheet(y) != sheet) {
               return null;
            } else {
               UIKeyframeMotionShift.Hit hit = new UIKeyframeMotionShift.Hit(sheet, key, start, duration, y);
               int x = this.handleX(hit);
               if (x > left + 6 && x < right - 6 && x >= this.view.graphArea.x + 5 && x <= this.view.graphArea.ex() - 5) {
                  KeyframeSegment<?> actual = sheet.channel.find(start + duration * (0.5F + key.getMotionShift()));
                  if (actual != null && actual.a == key && actual.timeOffset == 0.0F) {
                     y = this.handleY(hit);
                     return y >= this.view.area.y + 21 + 4 && y < this.view.area.ey() - 4 ? hit : null;
                  } else {
                     return null;
                  }
               } else {
                  return null;
               }
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public boolean mouseClicked(UIContext context) {
      if (context.mouseButton != 0) {
         return false;
      } else {
         UIKeyframeMotionShift.Hit hit = this.hit(context);
         if (hit != null && this.onHandle(context, hit)) {
            this.view.getGraph().clearSelection();
            hit.sheet.selection.add(hit.key);
            this.view.pickKeyframe(hit.key);
            if (this.doubleClick.hit(hit.key)) {
               if (hit.key.getMotionShift() != 0.0F) {
                  hit.sheet.channel.preNotify(1);
                  hit.key.setMotionShift(0.0F, false);
                  hit.sheet.channel.postNotify(1);
                  this.view.triggerChange();
               }

               return true;
            } else {
               this.dragging = hit;
               this.original = hit.key.getMotionShift();
               this.pressX = context.mouseX;
               return true;
            }
         } else {
            this.doubleClick.hit(null);
            return false;
         }
      }
   }

   public void handleMouse(UIContext context) {
      if (this.isDragging()) {
         UIKeyframeMotionShift.Hit hit = this.dragging;
         float delta = (float)(this.view.fromGraphX(context.mouseX) - this.view.fromGraphX(this.pressX));
         float shift = this.original + delta / hit.duration;
         double pixels = (double)Math.abs(
            this.view.toGraphX((double)(hit.start + hit.duration * (0.5F + shift))) - this.view.toGraphX((double)(hit.start + hit.duration * 0.5F))
         );
         if (context.mouseX != this.pressX && pixels <= 3.0) {
            shift = 0.0F;
         }

         if (context.mouseX != this.pressX) {
            this.doubleClick.hit(null);
         }

         hit.key.setMotionShift(shift, false);
         this.view.triggerChange();
      }
   }

   public boolean release(boolean cancel) {
      if (!this.isDragging()) {
         return false;
      } else {
         UIKeyframeMotionShift.Hit hit = this.dragging;
         float value = hit.key.getMotionShift();
         hit.key.setMotionShift(this.original, false);
         if (!cancel && value != this.original) {
            hit.sheet.channel.preNotify(1);
            hit.key.setMotionShift(value, false);
            hit.sheet.channel.postNotify(1);
         }

         this.dragging = null;
         this.view.triggerChange();
         return true;
      }
   }

   public boolean keyPressed(UIContext context) {
      if (!this.isDragging()) {
         return false;
      } else {
         if (context.isPressed(256)) {
            this.release(true);
         }

         return true;
      }
   }

   public void render(UIContext context) {
      UIKeyframeMotionShift.Hit hovered = this.isDragging() ? this.dragging : this.hit(context);
      int top = this.view.area.y + 21;
      context.batcher.clip(new Area(this.view.graphArea.x, top, this.view.graphArea.w, this.view.area.ey() - top), context);
      Iterator var4 = this.view.getGraph().getSheets().iterator();

      while (true) {
         UIKeyframeSheet sheet;
         int y;
         do {
            if (!var4.hasNext()) {
               if (this.isDragging()) {
                  this.renderHandle(context, this.dragging, true);
               }

               context.batcher.unclip(context);
               this.renderStatus(context);
               return;
            }

            sheet = (UIKeyframeSheet)var4.next();
            if (this.view.getGraph() != this.view.getDopeSheet()) {
               break;
            }

            y = this.view.getDopeSheet().getDopeSheetY(sheet) + this.view.getDopeSheet().getTrackHeight(sheet) / 2;
         } while (y < top + 4 || y >= this.view.area.ey() - 4 || this.view.getDopeSheet().getSheet(y) != sheet);

         for (int i = 0; i + 1 < sheet.channel.getKeyframes().size(); i++) {
            Keyframe<?> key = sheet.channel.get(i);
            if (!this.isDragging() || key != this.dragging.key) {
               UIKeyframeMotionShift.Hit hit = this.visibleHandle(sheet, key, sheet.channel.get(i + 1));
               if (hit != null) {
                  this.renderHandle(context, hit, hovered != null && hovered.key == hit.key);
               }
            }
         }
      }
   }

   private void renderHandle(UIContext context, UIKeyframeMotionShift.Hit hit, boolean highlighted) {
      int x = this.handleX(hit);
      int y = this.handleY(hit);
      int left = Math.max(this.view.graphArea.x, this.view.toGraphX((double)hit.start));
      int right = Math.min(
         this.view.graphArea.ex(),
         this.view.toGraphX((double)Math.min(hit.start + hit.duration, hit.sheet.channel.get(hit.sheet.channel.indexOf(hit.key) + 1).getTick()))
      );
      boolean dragging = this.dragging != null && this.dragging.key == hit.key;
      boolean active = dragging || highlighted && this.onHandle(context, hit);
      int color = active ? -1 : Colors.setA(hit.sheet.color, highlighted ? 1.0F : 0.5F);
      if (highlighted && this.view.getGraph() instanceof UIKeyframeGraph graph) {
         LineBuilder line = new LineBuilder(1.0F);
         int steps = Math.max(2, (right - left) / 3);

         for (int i = 0; i <= steps; i++) {
            int px = left + (right - left) * i / steps;
            Object value = hit.sheet.channel.interpolate((float)this.view.fromGraphX(px));
            line.add((float)px, (float)graph.toGraphY(hit.sheet.channel.getFactory().getY(value)));
         }

         line.render(context.batcher, SolidColorLineRenderer.get(Colors.COLOR.set(Colors.setA(hit.sheet.color, 0.65F))));
      } else if (highlighted) {
         context.batcher.box((float)left, (float)y, (float)right, (float)(y + 1), Colors.setA(hit.sheet.color, 0.45F));
      }

      if (dragging) {
         int center = this.view.toGraphX((double)(hit.start + hit.duration * 0.5F));
         context.batcher.box((float)center, (float)(y - 4), (float)(center + 1), (float)(y + 5), Colors.setA(-1, 0.3F));
      }

      if (x >= this.view.graphArea.x && x < this.view.graphArea.ex()) {
         context.batcher.box((float)x, (float)(y - 3), (float)(x + 1), (float)(y + 4), color);
         context.batcher.box((float)(x - 2), (float)(y - 3), (float)(x + 3), (float)(y - 2), color);
         context.batcher.box((float)(x - 2), (float)(y + 3), (float)(x + 3), (float)(y + 4), color);
      }

      if (active) {
         context.requestCursor(221189);
      }
   }

   private void renderStatus(UIContext context) {
      if (this.isDragging()) {
         UIKeyframeMotionShift.Hit hit = this.dragging;
         String label = String.format(Locale.ROOT, "%+.1f%%", hit.key.getMotionShift() * 100.0F);
         if (hit.key.getMotionShift() == 0.0F) {
            label = "0%";
         }

         int width = context.batcher.getFont().getWidth(label);
         int height = context.batcher.getFont().getHeight();
         int tx = Math.max(this.view.area.x + 4, Math.min(context.mouseX + 12, this.view.area.ex() - width - 4));
         int ty = Math.max(this.view.area.y + 4, Math.min(context.mouseY + 12, this.view.area.ey() - height - 4));
         context.batcher.textCard(label, (float)tx, (float)ty, -1, -434628584);
      }
   }

   @Environment(EnvType.CLIENT)
   private static record Hit(UIKeyframeSheet sheet, Keyframe<?> key, float start, float duration, int y) {
   }
}

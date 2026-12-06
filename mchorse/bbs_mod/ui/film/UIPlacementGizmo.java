package mchorse.bbs_mod.ui.film;

import mchorse.bbs_mod.camera.clips.IPlaceableClip;
import mchorse.bbs_mod.camera.clips.misc.OverlayBox;
import mchorse.bbs_mod.camera.data.Placement;
import mchorse.bbs_mod.settings.values.core.ValuePlacement;
import mchorse.bbs_mod.ui.film.clips.widgets.UIPlacement;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.clips.Clip;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIPlacementGizmo {
   private static final int HANDLE_SIZE = 3;
   private static final float MIN_SCALE_DISTANCE = 4.0F;
   private static final int MODE_NONE = 0;
   private static final int MODE_MOVE = 1;
   private static final int MODE_SCALE = 2;
   private static final int MODE_SCALE_X = 3;
   private static final int MODE_SCALE_Y = 4;
   private final UIFilmPanel panel;
   private int mode = 0;
   private float startUnitX;
   private float startUnitY;
   private Placement startPlacement;
   private ValuePlacement editedValue;

   public UIPlacementGizmo(UIFilmPanel panel) {
      this.panel = panel;
   }

   public boolean isDragging() {
      return this.mode != 0;
   }

   private ValuePlacement getPlacement() {
      if (!this.panel.cameraEditor.isVisible()) {
         return null;
      } else {
         Clip clip = this.panel.cameraEditor.getClip();
         if (clip != null && clip.enabled.get()) {
            int cursor = this.panel.getCursor();
            if (cursor >= clip.tick.get() && cursor < clip.tick.get() + clip.duration.get()) {
               return clip instanceof IPlaceableClip placeable ? placeable.getPlacement() : null;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   private OverlayBox getBox() {
      OverlayBox box = this.panel.cameraEditor.getClip() instanceof IPlaceableClip placeable ? placeable.getOverlayBox() : null;
      return box != null && !(box.unitWidth <= 0.0F) ? box : null;
   }

   private float toUnitX(UIContext context, Area viewport, float unitWidth) {
      return (float)(context.mouseX - viewport.x) / (float)viewport.w * unitWidth;
   }

   private float toUnitY(UIContext context, Area viewport) {
      return (float)(context.mouseY - viewport.y) / (float)viewport.h * 1080.0F;
   }

   private float toScreenX(float unitX, Area viewport, float unitWidth) {
      return (float)viewport.x + unitX / unitWidth * (float)viewport.w;
   }

   private float toScreenY(float unitY, Area viewport) {
      return (float)viewport.y + unitY / 1080.0F * (float)viewport.h;
   }

   public boolean mouseClicked(UIContext context, Area viewport) {
      if (context.mouseButton != 0) {
         return false;
      } else {
         ValuePlacement value = this.getPlacement();
         OverlayBox box = value == null ? null : this.getBox();
         if (box == null) {
            return false;
         } else {
            int x1 = (int)this.toScreenX(box.x, viewport, box.unitWidth);
            int y1 = (int)this.toScreenY(box.y, viewport);
            int x2 = (int)this.toScreenX(box.x + box.w, viewport, box.unitWidth);
            int y2 = (int)this.toScreenY(box.y + box.h, viewport);
            int mx = (x1 + x2) / 2;
            int my = (y1 + y2) / 2;
            int handle = 5;
            boolean corner = this.isNear(context, x1, y1, handle)
               || this.isNear(context, x2, y1, handle)
               || this.isNear(context, x1, y2, handle)
               || this.isNear(context, x2, y2, handle);
            boolean sideX = this.isNear(context, x1, my, handle) || this.isNear(context, x2, my, handle);
            boolean sideY = this.isNear(context, mx, y1, handle) || this.isNear(context, mx, y2, handle);
            if (corner || sideX || sideY || context.mouseX >= x1 && context.mouseX < x2 && context.mouseY >= y1 && context.mouseY < y2) {
               this.mode = corner ? 2 : (sideX ? 3 : (sideY ? 4 : 1));
               this.startUnitX = this.toUnitX(context, viewport, box.unitWidth);
               this.startUnitY = this.toUnitY(context, viewport);
               this.startPlacement = value.get().copy();
               this.editedValue = value;
               return true;
            } else {
               return false;
            }
         }
      }
   }

   private boolean isNear(UIContext context, int x, int y, int distance) {
      return Math.abs(context.mouseX - x) <= distance && Math.abs(context.mouseY - y) <= distance;
   }

   public boolean mouseReleased(UIContext context) {
      if (this.mode == 0) {
         return false;
      } else {
         this.mode = 0;
         this.startPlacement = null;
         this.editedValue = null;
         this.panel.cameraEditor.markLastUndoNoMerging();
         return true;
      }
   }

   private void updateDrag(UIContext context, Area viewport, OverlayBox box) {
      ValuePlacement value = this.getPlacement();
      if (value == this.editedValue && value != null) {
         float unitX = this.toUnitX(context, viewport, box.unitWidth);
         float unitY = this.toUnitY(context, viewport);
         Placement edited = this.startPlacement.copy();
         if (this.mode == 1) {
            edited.offsetX = this.startPlacement.offsetX + (unitX - this.startUnitX);
            edited.offsetY = this.startPlacement.offsetY + (unitY - this.startUnitY);
         } else {
            float anchorX = box.unitWidth * this.startPlacement.windowX + this.startPlacement.offsetX;
            float anchorY = 1080.0F * this.startPlacement.windowY + this.startPlacement.offsetY;
            if (this.mode == 2) {
               if (UIPlacement.isChained()) {
                  float startDistance = (float)Math.hypot((double)(this.startUnitX - anchorX), (double)(this.startUnitY - anchorY));
                  float distance = (float)Math.hypot((double)(unitX - anchorX), (double)(unitY - anchorY));
                  if (startDistance < 4.0F) {
                     return;
                  }

                  float ratio = distance / startDistance;
                  edited.scaleX = this.startPlacement.scaleX * ratio;
                  edited.scaleY = this.startPlacement.scaleY * ratio;
               } else {
                  float startX = Math.abs(this.startUnitX - anchorX);
                  float startY = Math.abs(this.startUnitY - anchorY);
                  if (startX >= 4.0F) {
                     edited.scaleX = this.startPlacement.scaleX * (Math.abs(unitX - anchorX) / startX);
                  }

                  if (startY >= 4.0F) {
                     edited.scaleY = this.startPlacement.scaleY * (Math.abs(unitY - anchorY) / startY);
                  }
               }
            } else if (this.mode == 3) {
               float startDistance = Math.abs(this.startUnitX - anchorX);
               if (startDistance < 4.0F) {
                  return;
               }

               float ratio = Math.abs(unitX - anchorX) / startDistance;
               edited.scaleX = this.startPlacement.scaleX * ratio;
               if (UIPlacement.isChained()) {
                  edited.scaleY = this.startPlacement.scaleY * ratio;
               }
            } else {
               float startDistancex = Math.abs(this.startUnitY - anchorY);
               if (startDistancex < 4.0F) {
                  return;
               }

               float ratio = Math.abs(unitY - anchorY) / startDistancex;
               edited.scaleY = this.startPlacement.scaleY * ratio;
               if (UIPlacement.isChained()) {
                  edited.scaleX = this.startPlacement.scaleX * ratio;
               }
            }
         }

         if (!value.get().equals(edited)) {
            this.panel.cameraEditor.editMultiple(value, v -> v.set(edited.copy()));
            this.panel.cameraEditor.fillData();
         }
      } else {
         this.mode = 0;
      }
   }

   public void render(UIContext context, Area viewport) {
      ValuePlacement value = this.getPlacement();
      OverlayBox box = value == null ? null : this.getBox();
      if (box != null) {
         if (this.mode != 0) {
            this.updateDrag(context, viewport, box);
         }

         int x1 = (int)this.toScreenX(box.x, viewport, box.unitWidth);
         int y1 = (int)this.toScreenY(box.y, viewport);
         int x2 = (int)this.toScreenX(box.x + box.w, viewport, box.unitWidth);
         int y2 = (int)this.toScreenY(box.y + box.h, viewport);
         context.batcher.clip(viewport.x, viewport.y, viewport.w, viewport.h, context.menu.width, context.menu.height);
         context.batcher.outline((float)x1, (float)y1, (float)x2, (float)y2, this.mode == 0 ? -1140850689 : -1);
         int mx = (x1 + x2) / 2;
         int my = (y1 + y2) / 2;
         this.renderHandle(context, x1, y1);
         this.renderHandle(context, x2, y1);
         this.renderHandle(context, x1, y2);
         this.renderHandle(context, x2, y2);
         this.renderHandle(context, x1, my);
         this.renderHandle(context, x2, my);
         this.renderHandle(context, mx, y1);
         this.renderHandle(context, mx, y2);
         float anchorX = box.unitWidth * value.get().windowX + value.get().offsetX;
         float anchorY = 1080.0F * value.get().windowY + value.get().offsetY;
         int ax = (int)this.toScreenX(anchorX, viewport, box.unitWidth);
         int ay = (int)this.toScreenY(anchorY, viewport);
         context.batcher.box((float)(ax - 1), (float)(ay - 1), (float)(ax + 1), (float)(ay + 1), -1);
         context.batcher.unclip(context);
      }
   }

   private void renderHandle(UIContext context, int x, int y) {
      int s = 3;
      context.batcher.box((float)(x - s), (float)(y - s), (float)(x + s), (float)(y + s), -1);
      context.batcher.outline((float)(x - s), (float)(y - s), (float)(x + s), (float)(y + s), -16777216);
   }
}

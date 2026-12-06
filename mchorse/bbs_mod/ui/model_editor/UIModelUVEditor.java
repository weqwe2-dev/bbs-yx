package mchorse.bbs_mod.ui.model_editor;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.cubic.ModelInstance;
import mchorse.bbs_mod.cubic.data.model.CubeFace;
import mchorse.bbs_mod.cubic.data.model.Model;
import mchorse.bbs_mod.cubic.data.model.ModelCube;
import mchorse.bbs_mod.cubic.data.model.ModelUV;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.UICanvasEditor;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIModelUVEditor extends UICanvasEditor {
   private static final int HANDLE = 5;
   private static final int MOVE = 4;
   private final UIModelCubeUV host;
   private ModelInstance instance;
   private Model model;
   private ModelCube cube;
   private int sheetWidth = -1;
   private int sheetHeight = -1;
   private int handle = -1;
   private float startX1;
   private float startY1;
   private float startX2;
   private float startY2;

   public UIModelUVEditor(UIModelCubeUV host) {
      this.host = host;
      this.removeAll();
   }

   public void fill(ModelInstance instance, Model model, ModelCube cube) {
      this.instance = instance;
      this.model = model;
      this.cube = cube;
      int width = model == null ? 0 : model.textureWidth;
      int height = model == null ? 0 : model.textureHeight;
      if (width > 0 && height > 0 && (width != this.sheetWidth || height != this.sheetHeight)) {
         this.sheetWidth = width;
         this.sheetHeight = height;
         this.setSize(width, height);
      }
   }

   @Override
   public boolean subMouseScrolled(UIContext context) {
      super.subMouseScrolled(context);
      return this.area.isInside(context.mouseX, context.mouseY);
   }

   @Override
   protected void startDragging(UIContext context) {
      super.startDragging(context);
      this.handle = -1;
      if (this.mouse == 0 && this.cube != null) {
         ModelUV uv = this.cube.getUV(this.host.face());
         int corner = this.handleAt(uv, context.mouseX, context.mouseY);
         if (corner >= 0) {
            this.grab(uv, corner);
         } else {
            CubeFace found = this.faceAt(context.mouseX, context.mouseY);
            if (found != null) {
               this.host.pickFace(found);
               this.grab(this.cube.getUV(found), 4);
            }
         }
      }
   }

   private int handleAt(ModelUV uv, int mouseX, int mouseY) {
      if (uv == null) {
         return -1;
      } else {
         for (int i = 0; i < 4; i++) {
            Area at = this.corner(uv, i);
            if (Math.abs(at.x - mouseX) <= 5 && Math.abs(at.y - mouseY) <= 5) {
               return i;
            }
         }

         return -1;
      }
   }

   private CubeFace faceAt(int mouseX, int mouseY) {
      CubeFace found = null;
      int smallest = Integer.MAX_VALUE;

      for (CubeFace face : ModelFaces.ALL) {
         ModelUV uv = this.cube.getUV(face);
         Area box = uv == null ? null : this.box(uv);
         if (box != null && box.isInside(mouseX, mouseY)) {
            int size = box.w * box.h;
            if (size < smallest) {
               smallest = size;
               found = face;
            }
         }
      }

      return found;
   }

   private void grab(ModelUV uv, int handle) {
      this.handle = handle;
      this.startX1 = uv.sx();
      this.startY1 = uv.sy();
      this.startX2 = uv.ex();
      this.startY2 = uv.ey();
   }

   @Override
   protected void dragging(UIContext context) {
      super.dragging(context);
      if (this.dragging && this.mouse == 0 && this.handle >= 0) {
         float dx = (float)(context.mouseX - this.lastX) / (float)this.scaleX.getZoom();
         float dy = (float)(context.mouseY - this.lastY) / (float)this.scaleY.getZoom();
         if (Window.isShiftPressed()) {
            if (Math.abs(dx) > Math.abs(dy)) {
               dy = 0.0F;
            } else {
               dx = 0.0F;
            }
         }

         float x1 = this.startX1;
         float y1 = this.startY1;
         float x2 = this.startX2;
         float y2 = this.startY2;
         if (this.handle == 4) {
            x1 += dx;
            x2 += dx;
            y1 += dy;
            y2 += dy;
         } else {
            if (this.handle != 0 && this.handle != 3) {
               x2 += dx;
            } else {
               x1 += dx;
            }

            if (this.handle != 0 && this.handle != 1) {
               y2 += dy;
            } else {
               y1 += dy;
            }
         }

         this.host.dragFace((float)Math.round(x1), (float)Math.round(y1), (float)Math.round(x2), (float)Math.round(y2));
      }
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      if (this.handle >= 0) {
         this.handle = -1;
         this.host.endFaceDrag();
      }

      return super.subMouseReleased(context);
   }

   @Override
   protected void renderBackground(UIContext context) {
      this.area.render(context.batcher, BBSSettings.deepSurface());
   }

   @Override
   protected boolean shouldDrawCanvas(UIContext context) {
      return this.model != null && this.sheetWidth > 0;
   }

   @Override
   protected void renderCanvasFrame(UIContext context) {
      Area sheet = this.calculate(-this.w / 2, -this.h / 2, this.w / 2, this.h / 2);
      if (this.instance != null) {
         context.batcher
            .fullTexturedBox(
               context.render.getTextures().getTexture(this.instance.getTexture()), (float)sheet.x, (float)sheet.y, (float)sheet.w, (float)sheet.h
            );
      }

      if (this.cube != null) {
         int accent = BBSSettings.primaryColor.get();
         CubeFace picked = this.host.face();
         ModelUV uv = this.cube.getUV(picked);
         boolean hovering = !this.dragging && this.area.isInside(context);
         int hoveredCorner = hovering ? this.handleAt(uv, context.mouseX, context.mouseY) : -1;
         CubeFace hovered = !hovering ? null : (hoveredCorner >= 0 ? picked : this.faceAt(context.mouseX, context.mouseY));

         for (CubeFace face : ModelFaces.ALL) {
            ModelUV other = this.cube.getUV(face);
            if (other != null && face != picked) {
               Area box = this.box(other);
               boolean lit = face == hovered;
               context.batcher.normalizedBox((float)box.x, (float)box.y, (float)box.ex(), (float)box.ey(), Colors.setA(-1, lit ? 0.3F : 0.15F));
               context.batcher.outline((float)box.x, (float)box.y, (float)box.ex(), (float)box.ey(), Colors.setA(-1, lit ? 0.85F : 0.35F));
            }
         }

         if (uv != null) {
            Area box = this.box(uv);
            context.batcher
               .normalizedBox(
                  (float)box.x, (float)box.y, (float)box.ex(), (float)box.ey(), Colors.setA(accent, hovered == picked && hoveredCorner < 0 ? 0.4F : 0.25F)
               );
            context.batcher.outline((float)box.x, (float)box.y, (float)box.ex(), (float)box.ey(), 0xFF000000 | accent);

            for (int i = 0; i < 4; i++) {
               Area at = this.corner(uv, i);
               int size = i == hoveredCorner ? 4 : 3;
               context.batcher.box((float)(at.x - size), (float)(at.y - size), (float)(at.x + size), (float)(at.y + size), -1);
               context.batcher
                  .box(
                     (float)(at.x - size + 1),
                     (float)(at.y - size + 1),
                     (float)(at.x + size - 1),
                     (float)(at.y + size - 1),
                     i == hoveredCorner ? -1 : 0xFF000000 | accent
                  );
            }
         }
      }
   }

   private Area box(ModelUV uv) {
      return new Area(
         this.calculate(
            Math.round(Math.min(uv.sx(), uv.ex())) - this.w / 2,
            Math.round(Math.min(uv.sy(), uv.ey())) - this.h / 2,
            Math.round(Math.max(uv.sx(), uv.ex())) - this.w / 2,
            Math.round(Math.max(uv.sy(), uv.ey())) - this.h / 2
         )
      );
   }

   private Area corner(ModelUV uv, int index) {
      float x = index != 0 && index != 3 ? uv.ex() : uv.sx();
      float y = index != 0 && index != 1 ? uv.ey() : uv.sy();
      return new Area(this.calculate(Math.round(x) - this.w / 2, Math.round(y) - this.h / 2, Math.round(x) - this.w / 2, Math.round(y) - this.h / 2));
   }
}

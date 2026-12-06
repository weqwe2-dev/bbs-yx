package mchorse.bbs_mod.ui.film.controller;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.Comparator;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_757;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class OrbitViewGizmo {
   public static final int RADIUS = 30;
   private static final float BALL_RADIUS = 7.0F;
   private static final int SEGMENTS = 24;
   private static final int DRAG_THRESHOLD = 3;
   private static final int[][] AXES = new int[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}, {-1, 0, 0}, {0, -1, 0}, {0, 0, -1}};
   private static final String[] LABELS = new String[]{"X", "Y", "Z"};
   private static final int[] COLORS = new int[]{-49063, -10888896, -12553217};
   private final UIFilmController controller;
   private boolean pressed;
   private int pressedAxis = -1;
   private boolean dragged;
   private int lastX;
   private int lastY;
   private int pressX;
   private int pressY;

   public OrbitViewGizmo(UIFilmController controller) {
      this.controller = controller;
   }

   public boolean isActive() {
      return BBSSettings.editorOrbitGizmo.get() && this.controller.getPovMode() == 2 && !this.controller.panel.isFlying() && !this.controller.isControlling();
   }

   public boolean mouseClicked(UIContext context, Area area) {
      if (this.isActive() && context.mouseButton == 0) {
         float dx = (float)context.mouseX - this.centerX(area);
         float dy = (float)context.mouseY - this.centerY(area);
         float r = this.radius() + 2.0F;
         if (dx * dx + dy * dy > r * r) {
            return false;
         } else {
            this.pressed = true;
            this.dragged = false;
            this.pressedAxis = this.getHoveredAxis(this.getBalls(area), context.mouseX, context.mouseY);
            this.lastX = this.pressX = context.mouseX;
            this.lastY = this.pressY = context.mouseY;
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean mouseReleased(UIContext context) {
      if (!this.pressed) {
         return false;
      } else {
         boolean snap = !this.dragged && this.pressedAxis >= 0;
         int axis = this.pressedAxis;
         this.reset();
         if (snap) {
            this.controller.orbit.snapToAxis(AXES[axis][0], AXES[axis][1], AXES[axis][2]);
            UIUtils.playClick();
         }

         return true;
      }
   }

   public void render(UIContext context, Area area) {
      if (!this.isActive()) {
         this.reset();
      } else {
         this.handleDragging(context);
         float cx = this.centerX(area);
         float cy = this.centerY(area);
         float mdx = (float)context.mouseX - cx;
         float mdy = (float)context.mouseY - cy;
         float hoverRadius = this.radius() + 2.0F;
         boolean hover = this.pressed || mdx * mdx + mdy * mdy <= hoverRadius * hoverRadius;
         OrbitViewGizmo.Ball[] balls = this.getBalls(area);
         int hoveredAxis = hover && !this.dragged ? this.getHoveredAxis(balls, context.mouseX, context.mouseY) : -1;
         Batcher2D batcher = context.batcher;
         if (hover) {
            this.fillCircle(batcher, cx, cy, hoverRadius, Colors.setA(-1, 0.2F));
         }

         OrbitViewGizmo.Ball[] sorted = (OrbitViewGizmo.Ball[])balls.clone();
         Arrays.sort(sorted, Comparator.comparingDouble(OrbitViewGizmo.Ball::z));
         FontRenderer font = batcher.getFont();

         for (OrbitViewGizmo.Ball ball : sorted) {
            int axis = ball.index() % 3;
            boolean positive = ball.index() < 3;
            boolean hovered = ball.index() == hoveredAxis;
            float t = (ball.z() + 1.0F) * 0.5F;
            float r = this.ballRadius() * Lerps.lerp(0.85F, 1.05F, t);
            float ring = Math.max(1.5F, r * 0.22F);
            int color = Colors.lerp(-13421773, COLORS[axis], Lerps.lerp(0.45F, 1.0F, t));
            if (positive) {
               this.line(batcher, cx, cy, ball.x(), ball.y(), Math.max(1.5F, r * 0.28F), color);
               this.fillCircle(batcher, ball.x(), ball.y(), r, color);
            } else {
               this.annulus(batcher, ball.x(), ball.y(), r - ring, r, color);
               this.fillCircle(batcher, ball.x(), ball.y(), r - ring, Colors.setA(color, hovered ? 0.6F : 0.25F));
            }

            if (positive || hovered) {
               String label = LABELS[axis];
               int labelColor = hovered ? -65794 : -14869219;
               batcher.text(label, ball.x() - (float)font.getWidth(label) / 2.0F + 0.5F, ball.y() - 3.0F, labelColor, false);
            }
         }
      }
   }

   private void reset() {
      this.pressed = false;
      this.pressedAxis = -1;
      this.dragged = false;
   }

   private void handleDragging(UIContext context) {
      if (this.pressed) {
         int mx = context.mouseX;
         int my = context.mouseY;
         if (!this.dragged && (Math.abs(mx - this.pressX) > 3 || Math.abs(my - this.pressY) > 3)) {
            this.dragged = true;
         }

         if (this.dragged) {
            this.controller.orbit.rotate(mx - this.lastX, my - this.lastY);
         }

         this.lastX = mx;
         this.lastY = my;
      }
   }

   private float scale() {
      return BBSSettings.editorOrbitGizmoScale.get();
   }

   private float radius() {
      return 30.0F * this.scale();
   }

   private float ballRadius() {
      return 7.0F * this.scale();
   }

   public int getSize() {
      return Math.round(this.radius() * 2.0F);
   }

   private float centerX(Area block) {
      return (float)block.mx();
   }

   private float centerY(Area block) {
      return (float)block.my();
   }

   private OrbitViewGizmo.Ball[] getBalls(Area area) {
      Matrix3f view = new Matrix3f(this.controller.panel.lastView);
      float anchorYaw = this.controller.orbit.getAnchorYaw();
      float cx = this.centerX(area);
      float cy = this.centerY(area);
      float arm = this.radius() - this.ballRadius();
      OrbitViewGizmo.Ball[] balls = new OrbitViewGizmo.Ball[AXES.length];
      Vector3f vector = new Vector3f();

      for (int i = 0; i < AXES.length; i++) {
         vector.set((float)AXES[i][0], (float)AXES[i][1], (float)AXES[i][2]).rotateY(anchorYaw);
         view.transform(vector);
         balls[i] = new OrbitViewGizmo.Ball(i, cx + vector.x * arm, cy - vector.y * arm, vector.z);
      }

      return balls;
   }

   private int getHoveredAxis(OrbitViewGizmo.Ball[] balls, int mouseX, int mouseY) {
      int result = -1;
      float bestZ = -Float.MAX_VALUE;
      float r = this.ballRadius() + 1.0F;

      for (OrbitViewGizmo.Ball ball : balls) {
         float dx = (float)mouseX - ball.x();
         float dy = (float)mouseY - ball.y();
         if (dx * dx + dy * dy <= r * r && ball.z() > bestZ) {
            bestZ = ball.z();
            result = ball.index();
         }
      }

      return result;
   }

   private void fillCircle(Batcher2D batcher, float x, float y, float radius, int color) {
      Matrix4f matrix = batcher.getContext().method_51448().method_23760().method_23761();
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27381, class_290.field_1576);
      builder.method_22918(matrix, x, y, 0.0F).method_39415(color);

      for (int i = 0; i <= 24; i++) {
         double a = (double)i / 24.0 * Math.PI * 2.0;
         builder.method_22918(matrix, (float)((double)x - Math.cos(a) * (double)radius), (float)((double)y + Math.sin(a) * (double)radius), 0.0F)
            .method_39415(color);
      }

      this.draw(batcher, builder);
   }

   private void annulus(Batcher2D batcher, float x, float y, float inner, float outer, int color) {
      Matrix4f matrix = batcher.getContext().method_51448().method_23760().method_23761();
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

      for (int i = 0; i < 24; i++) {
         double a1 = (double)i / 24.0 * Math.PI * 2.0;
         double a2 = (double)(i + 1) / 24.0 * Math.PI * 2.0;
         float ix1 = (float)((double)x - Math.cos(a1) * (double)inner);
         float iy1 = (float)((double)y + Math.sin(a1) * (double)inner);
         float ix2 = (float)((double)x - Math.cos(a2) * (double)inner);
         float iy2 = (float)((double)y + Math.sin(a2) * (double)inner);
         float ox1 = (float)((double)x - Math.cos(a1) * (double)outer);
         float oy1 = (float)((double)y + Math.sin(a1) * (double)outer);
         float ox2 = (float)((double)x - Math.cos(a2) * (double)outer);
         float oy2 = (float)((double)y + Math.sin(a2) * (double)outer);
         builder.method_22918(matrix, ix2, iy2, 0.0F).method_39415(color);
         builder.method_22918(matrix, ix1, iy1, 0.0F).method_39415(color);
         builder.method_22918(matrix, ox1, oy1, 0.0F).method_39415(color);
         builder.method_22918(matrix, ix2, iy2, 0.0F).method_39415(color);
         builder.method_22918(matrix, ox1, oy1, 0.0F).method_39415(color);
         builder.method_22918(matrix, ox2, oy2, 0.0F).method_39415(color);
      }

      this.draw(batcher, builder);
   }

   private void line(Batcher2D batcher, float x1, float y1, float x2, float y2, float width, int color) {
      float dx = x2 - x1;
      float dy = y2 - y1;
      float length = (float)Math.sqrt((double)(dx * dx + dy * dy));
      if (!(length <= 1.0E-4F)) {
         float nx = -dy / length * width / 2.0F;
         float ny = dx / length * width / 2.0F;
         Matrix4f matrix = batcher.getContext().method_51448().method_23760().method_23761();
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         builder.method_22918(matrix, x1 - nx, y1 - ny, 0.0F).method_39415(color);
         builder.method_22918(matrix, x1 + nx, y1 + ny, 0.0F).method_39415(color);
         builder.method_22918(matrix, x2 + nx, y2 + ny, 0.0F).method_39415(color);
         builder.method_22918(matrix, x2 - nx, y2 - ny, 0.0F).method_39415(color);
         this.draw(batcher, builder);
      }
   }

   private void draw(Batcher2D batcher, class_287 builder) {
      class_9801 built = builder.method_60794();
      if (built != null) {
         RenderSystem.enableBlend();
         RenderSystem.setShader(class_757::method_34540);
         class_286.method_43433(built);
         batcher.getContext().method_51452();
      }
   }

   @Environment(EnvType.CLIENT)
   private static record Ball(int index, float x, float y, float z) {
   }
}

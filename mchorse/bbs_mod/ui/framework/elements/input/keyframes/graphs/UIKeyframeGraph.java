package mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.camera.utils.TimeUtils;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.graphics.line.LineBuilder;
import mchorse.bbs_mod.graphics.line.SolidColorLineRenderer;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.shapes.IKeyframeShapeRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.Scale;
import mchorse.bbs_mod.ui.utils.ScrollDirection;
import mchorse.bbs_mod.utils.Pair;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.interps.IInterp;
import mchorse.bbs_mod.utils.interps.Interpolations;
import mchorse.bbs_mod.utils.interps.Lerps;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.factories.IKeyframeFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_757;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class UIKeyframeGraph implements IUIKeyframeGraph {
   protected UIKeyframes keyframes;
   protected UIKeyframeSheet sheet;
   protected final Scale yAxis;

   public UIKeyframeGraph(UIKeyframes keyframes, UIKeyframeSheet sheet) {
      this.keyframes = keyframes;
      this.sheet = sheet;
      this.yAxis = new Scale(this.keyframes.area, ScrollDirection.VERTICAL).inverse();
   }

   @Override
   public UIKeyframes getKeyframes() {
      return this.keyframes;
   }

   @Override
   public void updateZoom() {
      this.yAxis.updateZoom();
   }

   @Override
   public void stopZoom() {
      this.yAxis.stopZoom();
   }

   public int toGraphY(double value) {
      return (int)this.yAxis.to(value);
   }

   public double fromGraphY(int mouseY) {
      return this.yAxis.from((double)mouseY);
   }

   protected boolean isNear(double x, double y, int mouseX, int mouseY) {
      return Math.pow((double)mouseX - x, 2.0) + Math.pow((double)mouseY - y, 2.0) < 25.0;
   }

   public void resetViewY(UIKeyframeSheet current) {
      this.yAxis.set(0.0, 2.0);
      KeyframeChannel channel = current.channel;
      List<Keyframe> keyframes = channel.getKeyframes();
      int c = keyframes.size();
      double minY = Double.POSITIVE_INFINITY;
      double maxY = Double.NEGATIVE_INFINITY;
      if (c > 1) {
         for (int i = 0; i < c; i++) {
            Keyframe frame = keyframes.get(i);
            minY = Math.min(minY, frame.getY());
            maxY = Math.max(maxY, frame.getY());
         }
      } else {
         minY = -10.0;
         maxY = 10.0;
         if (c == 1) {
            minY = maxY = channel.get(0).getY();
         }
      }

      if (Math.abs(maxY - minY) < 0.01F) {
         this.yAxis.setShift(minY);
         this.yAxis.anchor(0.5F);
      } else {
         this.yAxis.viewOffset(minY, maxY, (double)this.keyframes.area.h, 30.0);
      }
   }

   @Override
   public void resetView() {
      this.keyframes.resetViewX();
      this.resetViewY(this.sheet);
   }

   @Override
   public UIKeyframeSheet getLastSheet() {
      return this.sheet;
   }

   @Override
   public List<UIKeyframeSheet> getSheets() {
      return Collections.singletonList(this.sheet);
   }

   @Override
   public void selectByX(int mouseX) {
      List keyframes = this.sheet.channel.getKeyframes();

      for (int i = 0; i < keyframes.size(); i++) {
         Keyframe keyframe = (Keyframe)keyframes.get(i);
         int x = this.keyframes.toGraphX((double)keyframe.getTick());
         int y = this.toGraphY(keyframe.getFactory().getY(keyframe.getValue()));
         if (this.isNear((double)x, (double)y, mouseX, 0)) {
            this.sheet.selection.add(i);
         }
      }

      this.pickSelected();
   }

   @Override
   public void selectInArea(Area area) {
      List keyframes = this.sheet.channel.getKeyframes();

      for (int i = 0; i < keyframes.size(); i++) {
         Keyframe keyframe = (Keyframe)keyframes.get(i);
         int x = this.keyframes.toGraphX((double)keyframe.getTick());
         int y = this.toGraphY(keyframe.getFactory().getY(keyframe.getValue()));
         if (area.isInside(x, y)) {
            this.sheet.selection.add(i);
         }
      }

      this.pickSelected();
   }

   @Override
   public UIKeyframeSheet getSheet(int mouseY) {
      return this.sheet;
   }

   @Override
   public boolean addKeyframe(int mouseX, int mouseY) {
      return this.addKeyframeAt(this.keyframes.fromGraphCursor(mouseX), mouseY);
   }

   @Override
   public boolean addKeyframeAt(float tick, int mouseY) {
      UIKeyframeSheet sheet = this.sheet;
      if (sheet != null) {
         this.addKeyframeManually(sheet, tick, sheet.channel.getFactory().yToValue(this.fromGraphY(mouseY)));
      }

      return sheet != null;
   }

   @Override
   public Pair<Keyframe, KeyframeType> findKeyframe(int mouseX, int mouseY) {
      List keyframes = this.sheet.channel.getKeyframes();

      for (int i = 0; i < keyframes.size(); i++) {
         Keyframe keyframe = (Keyframe)keyframes.get(i);
         int x = this.keyframes.toGraphX((double)keyframe.getTick());
         int y = this.toGraphY(keyframe.getFactory().getY(keyframe.getValue()));
         if (this.isNear((double)x, (double)y, mouseX, mouseY)) {
            return new Pair<>(keyframe, KeyframeType.REGULAR);
         }

         int lx = this.keyframes.toGraphX((double)(keyframe.getTick() - keyframe.lx));
         int ly = this.toGraphY(keyframe.getFactory().getY(keyframe.getValue()) + (double)keyframe.ly);
         if (i > 0
            && ((Keyframe)keyframes.get(i - 1)).getInterpolation().getInterp() == Interpolations.BEZIER
            && this.isNear((double)lx, (double)ly, mouseX, mouseY)) {
            return new Pair<>(keyframe, KeyframeType.LEFT_HANDLE);
         }

         int rx = this.keyframes.toGraphX((double)(keyframe.getTick() + keyframe.rx));
         int ry = this.toGraphY(keyframe.getFactory().getY(keyframe.getValue()) + (double)keyframe.ry);
         if (keyframe.getInterpolation().getInterp() == Interpolations.BEZIER && this.isNear((double)rx, (double)ry, mouseX, mouseY)) {
            return new Pair<>(keyframe, KeyframeType.RIGHT_HANDLE);
         }
      }

      return null;
   }

   @Override
   public void selectKeyframe(Keyframe keyframe) {
      this.clearSelection();
      UIKeyframeSheet sheet = this.getSheet(keyframe);
      if (sheet != null) {
         sheet.selection.add(keyframe);
         this.pickKeyframe(keyframe);
         double x = (double)keyframe.getTick();
         int y = this.toGraphY(keyframe.getFactory().getY(keyframe.getValue()));
         this.keyframes.getXAxis().shiftIntoMiddle(x);
         this.yAxis.shiftIntoMiddle((double)y);
      }
   }

   @Override
   public void resize() {
   }

   @Override
   public boolean mouseClicked(UIContext context) {
      return false;
   }

   @Override
   public void mouseReleased(UIContext context) {
   }

   @Override
   public void mouseScrolled(UIContext context) {
      if (context.mouseWheelHorizontal != 0.0) {
         this.keyframes.panTime(context.mouseWheelHorizontal);
      } else if (Window.isAltPressed() && context.mouseWheel != 0.0 && this.getSelected() != null) {
         float delta = (float)(context.mouseWheel * 1.0);
         this.moveSelectedBy(delta, true);
      } else if (context.mouseWheel != 0.0) {
         boolean shift = Window.isShiftPressed();
         boolean ctrl = Window.isCtrlPressed();
         if (!ctrl || shift) {
            this.keyframes.zoomTimeAt(context, context.mouseWheel);
         }

         if (!shift || ctrl) {
            this.yAxis.animateZoom(Scale.getAnchorY(context, this.keyframes.area), context.mouseWheel, this.keyframes.getZoomSpeed());
         }
      }
   }

   @Override
   public void handleMouse(UIContext context, int lastX, int lastY) {
      if (this.keyframes.isNavigating()) {
         this.keyframes.dragTimeBy(context.mouseX - lastX);
         this.yAxis.setShift(this.yAxis.getShift() + (double)(context.mouseY - lastY) / this.yAxis.getZoom());
      }
   }

   @Override
   public void dragKeyframes(UIContext context, Pair<Keyframe, KeyframeType> type, int originalX, int originalY, float originalT, Object originalV) {
      if (type != null) {
         IKeyframeFactory factory = this.sheet.channel.getFactory();
         Keyframe keyframe = type.a;
         if (type.b == KeyframeType.REGULAR) {
            float offsetX = (float)this.keyframes.fromGraphX(originalX) - originalT;
            double offsetY = this.fromGraphY(originalY) - factory.getY(originalV);
            float fx = (float)this.keyframes.fromGraphX(context.mouseX) - offsetX;
            Object fy = factory.yToValue(this.fromGraphY(context.mouseY) - offsetY);
            if (this.keyframes.isSnappingToTicks()) {
               fx = (float)Math.round(this.keyframes.fromGraphX(context.mouseX) - (double)offsetX);
            }

            this.setTick(fx, false);
            this.setValue(fy, false);
         } else if (type.b == KeyframeType.LEFT_HANDLE) {
            keyframe.lx = -((float)(this.keyframes.fromGraphX(context.mouseX) - (double)keyframe.getTick()));
            keyframe.ly = (float)(this.fromGraphY(context.mouseY) - factory.getY(originalV));
            if (!Window.isShiftPressed()) {
               keyframe.rx = keyframe.lx;
               keyframe.ry = -keyframe.ly;
            }
         } else if (type.b == KeyframeType.RIGHT_HANDLE) {
            keyframe.rx = (float)(this.keyframes.fromGraphX(context.mouseX) - (double)keyframe.getTick());
            keyframe.ry = (float)(this.fromGraphY(context.mouseY) - factory.getY(originalV));
            if (!Window.isShiftPressed()) {
               keyframe.lx = keyframe.rx;
               keyframe.ly = -keyframe.ry;
            }
         }

         this.keyframes.triggerChange();
      }
   }

   @Override
   public void render(UIContext context) {
      this.renderGrid(context);
      this.renderGraph(context);
   }

   protected void renderGrid(UIContext context) {
      Area area = this.keyframes.area;
      int mult = this.keyframes.getXAxis().getMult();
      int hx = this.keyframes.getDuration() / mult;
      int ht = (int)this.keyframes.fromGraphX(area.x);
      this.keyframes.renderRuler(context);

      for (int j = Math.max(ht / mult, 0); j <= hx; j++) {
         int x = this.keyframes.toGraphX((double)(j * mult));
         if (x >= area.ex()) {
            break;
         }

         String label = TimeUtils.formatTime((double)(j * mult));
         context.batcher.box((float)x, (float)area.y, (float)(x + 1), (float)area.ey(), Colors.setA(-1, 0.25F));
         context.batcher.text(label, (float)(x + 4), (float)(area.y + 4));
      }

      int ty = (int)this.fromGraphY(area.ey());
      int by = (int)this.fromGraphY(area.y - 12);
      int min = Math.min(ty, by) - 1;
      int max = Math.max(ty, by) + 1;
      mult = this.yAxis.getMult();
      min -= min % mult + mult;
      max -= max % mult - mult;
      int j = 0;

      for (int c = (max - min) / mult; j < c; j++) {
         int y = this.toGraphY((double)(min + j * mult));
         if (y <= area.ey()) {
            context.batcher.box((float)area.x, (float)y, (float)area.ex(), (float)(y + 1), Colors.setA(-1, 0.25F));
            context.batcher.text(String.valueOf(min + j * mult), (float)(area.x + 4), (float)(y + 4));
         }
      }

      if (area.isInside(context)) {
         float currentTick = (float)this.keyframes.fromGraphX(context.mouseX);
         if (this.keyframes.isStacking()) {
            UIKeyframeSheet current = this.sheet;
            List<Keyframe> selected = current.selection.getSelected();
            IKeyframeFactory factory = current.channel.getFactory();
            float mMin = 2.1474836E9F;
            float mMax = -2.1474836E9F;

            for (Keyframe keyframe : selected) {
               mMin = Math.min(keyframe.getTick(), mMin);
               mMax = Math.max(keyframe.getTick(), mMax);
            }

            float length = mMax - mMin + this.keyframes.getStackOffset();
            int times = (int)Math.max(1.0, Math.ceil((double)((currentTick - mMax) / length)));
            float x = 0.0F;

            for (int i = 0; i < times; i++) {
               for (Keyframe keyframe : selected) {
                  int y = (int)this.yAxis.to(factory.getY(keyframe.getValue()));
                  float tick = mMax + this.keyframes.getStackOffset() + (keyframe.getTick() - mMin) + x;
                  this.renderPreviewKeyframe(context, current, (double)tick, y, 16777011);
               }

               x += length;
            }
         } else if (Window.isCtrlPressed() && !this.keyframes.isDuplicatingAtPlayhead()) {
            UIKeyframeSheet sheet = this.getSheet(context.mouseY);
            if (sheet != null) {
               float tick = this.keyframes.getCreationTick(context);
               this.renderPreviewKeyframe(context, sheet, (double)tick, context.mouseY, -1);
            }
         } else if (Window.isAltPressed()) {
            float var31 = this.keyframes.getDuplicationTick(context);
            UIKeyframeSheet current = this.sheet;
            List<Keyframe> selected = current.selection.getSelected();
            IKeyframeFactory factory = current.channel.getFactory();
            float firstTick = selected.isEmpty() ? 0.0F : selected.get(0).getTick();
            if (this.keyframes.isDuplicatingAtPlayhead()) {
               for (Keyframe keyframe : selected) {
                  firstTick = Math.min(firstTick, keyframe.getTick());
               }
            }

            for (int i = 0; i < selected.size(); i++) {
               Keyframe keyframe = selected.get(i);
               int y = (int)this.yAxis.to(factory.getY(keyframe.getValue()));
               this.renderPreviewKeyframe(context, current, (double)(var31 + (keyframe.getTick() - firstTick)), y, 16777011);
            }
         }
      }
   }

   private void renderPreviewKeyframe(UIContext context, UIKeyframeSheet sheet, double tick, int y, int color) {
      int x = this.keyframes.toGraphX(tick);
      float a = (float)Math.sin((double)context.getTickTransition() / 2.0) * 0.1F + 0.5F;
      context.batcher.box((float)(x - 4), (float)(y - 4), (float)(x + 4), (float)(y + 4), Colors.setA(color, a));
   }

   protected void renderGraph(UIContext context) {
      Matrix4f matrix = context.batcher.getContext().method_51448().method_23760().method_23761();
      if (!this.sheet.channel.getLoops().isEmpty()) {
         this.renderLoopGraph(context, matrix);
      } else {
         UIKeyframeSheet sheet = this.sheet;
         List keyframes = sheet.channel.getKeyframes();
         KeyframeSegment segment = new KeyframeSegment();
         LineBuilder lineBuilder = new LineBuilder(0.7F);

         for (int i = 0; i < keyframes.size(); i++) {
            Keyframe frame = (Keyframe)keyframes.get(i);
            Keyframe prev = i > 0 ? (Keyframe)keyframes.get(i - 1) : null;
            int x = this.keyframes.toGraphX((double)frame.getTick());
            int y = this.toGraphY(sheet.channel.getFactory().getY(frame.getValue()));
            if (i == 0 && x > this.keyframes.area.x) {
               lineBuilder.add((float)this.keyframes.area.x, (float)y);
            }

            if (prev != null) {
               IInterp interp = prev.getInterpolation().getInterp();
               int px = this.keyframes.toGraphX((double)prev.getTick());
               int py = this.toGraphY(sheet.channel.getFactory().getY(prev.getValue()));
               if (interp == Interpolations.CONST) {
                  lineBuilder.add((float)x, (float)py);
                  lineBuilder.push();
               } else if (interp != Interpolations.LINEAR || prev.getMotionShift() != 0.0F) {
                  boolean visible = Math.max(px, x) >= this.keyframes.area.x - 20 && Math.min(px, x) <= this.keyframes.area.ex() + 20;
                  if (visible) {
                     float steps = (float)Math.min(50, Math.max(2, Math.abs(x - px)));
                     segment.fill(prev, frame, i - 1);

                     for (int j = 1; (float)j <= steps; j++) {
                        float a = (float)j / steps;
                        segment.setup(prev.getTick() + a * (frame.getTick() - prev.getTick()));
                        float interpolate = (float)this.toGraphY((double)((float)frame.getFactory().getY(segment.createInterpolated())));
                        lineBuilder.add(Lerps.lerp((float)px, (float)x, a), interpolate);
                     }
                  }
               }
            }

            lineBuilder.add((float)x, (float)y);
            if (i == keyframes.size() - 1 && x < this.keyframes.area.ex()) {
               lineBuilder.add((float)this.keyframes.area.ex(), (float)y);
            }

            boolean add = false;
            if (frame.getInterpolation().getInterp() == Interpolations.BEZIER) {
               int rx = this.keyframes.toGraphX((double)(frame.getTick() + frame.rx));
               int ry = this.toGraphY(sheet.channel.getFactory().getY(frame.getValue()) + (double)frame.ry);
               lineBuilder.push();
               lineBuilder.add((float)x, (float)y);
               lineBuilder.add((float)rx, (float)ry);
               add = true;
            }

            if (prev != null && prev.getInterpolation().getInterp() == Interpolations.BEZIER) {
               int lx = this.keyframes.toGraphX((double)(frame.getTick() - frame.lx));
               int ly = this.toGraphY(sheet.channel.getFactory().getY(frame.getValue()) + (double)frame.ly);
               lineBuilder.push();
               lineBuilder.add((float)x, (float)y);
               lineBuilder.add((float)lx, (float)ly);
               add = true;
            }

            if (add) {
               lineBuilder.push();
               lineBuilder.add((float)x, (float)y);
            }
         }

         lineBuilder.render(context.batcher, SolidColorLineRenderer.get(Colors.COLOR.set(Colors.setA(sheet.color, 1.0F))));
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         this.renderGraphPointShapes(context, builder, matrix, keyframes);
         RenderSystem.enableBlend();
         RenderSystem.setShader(class_757::method_34540);
         class_9801 __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }
      }
   }

   private void renderLoopGraph(UIContext context, Matrix4f matrix) {
      LineBuilder line = new LineBuilder(0.7F);
      float previousSource = -Float.MAX_VALUE;

      for (int x = this.keyframes.graphArea.x; x <= this.keyframes.graphArea.ex(); x += 2) {
         float tick = (float)this.keyframes.fromGraphX(x);
         float source = this.sheet.channel.getSourceTick(tick);
         if (source < previousSource) {
            line.push();
         }

         Object value = this.sheet.channel.interpolate(tick);
         if (value != null) {
            line.add((float)x, (float)this.toGraphY(this.sheet.channel.getFactory().getY(value)));
         }

         previousSource = source;
      }

      List<Keyframe> originals = this.sheet.channel.getKeyframes();

      for (int index = 0; index < originals.size(); index++) {
         Keyframe key = originals.get(index);
         int x = this.keyframes.toGraphX((double)key.getTick());
         int y = this.toGraphY(key.getY());
         if (x >= this.keyframes.graphArea.x - 20 && x <= this.keyframes.graphArea.ex() + 20) {
            Keyframe previous = this.sheet.channel.get(index - 1);
            if (key.getInterpolation().getInterp() == Interpolations.BEZIER) {
               line.push();
               line.add((float)x, (float)y);
               line.add((float)this.keyframes.toGraphX((double)(key.getTick() + key.rx)), (float)this.toGraphY(key.getY() + (double)key.ry));
            }

            if (previous != null && previous.getInterpolation().getInterp() == Interpolations.BEZIER) {
               line.push();
               line.add((float)x, (float)y);
               line.add((float)this.keyframes.toGraphX((double)(key.getTick() - key.lx)), (float)this.toGraphY(key.getY() + (double)key.ly));
            }
         }
      }

      line.render(context.batcher, SolidColorLineRenderer.get(Colors.COLOR.set(Colors.setA(this.sheet.color, 1.0F))));
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
      this.renderGraphPointShapes(context, builder, matrix, this.sheet.channel.getKeyframes());
      RenderSystem.enableBlend();
      RenderSystem.setShader(class_757::method_34540);
      class_9801 built = builder.method_60794();
      if (built != null) {
         class_286.method_43433(built);
      }
   }

   protected void renderGraphPointShapes(UIContext context, class_287 builder, Matrix4f matrix, List keyframes) {
      int forcedIndex = 0;

      for (int i = 0; i < keyframes.size(); i++) {
         Keyframe frame = (Keyframe)keyframes.get(i);
         Keyframe prev = i > 0 ? (Keyframe)keyframes.get(i - 1) : null;
         float tick = frame.getTick();
         int x1 = this.keyframes.toGraphX((double)tick);
         int x2 = this.keyframes.toGraphX((double)(tick + frame.getDuration()));
         int y = this.toGraphY(this.sheet.channel.getFactory().getY(frame.getValue()));
         if (x1 != x2) {
            int y1 = y - 8 + (forcedIndex % 2 == 1 ? -4 : 0);
            int color = this.sheet.selection.has(i) ? -1 : Colors.setA(Colors.mulRGB(this.sheet.color, 0.9F), 0.75F);
            context.batcher.fillRect(builder, matrix, (float)x1, (float)(y1 - 2), 1.0F, 5.0F, color, color, color, color);
            context.batcher.fillRect(builder, matrix, (float)x2, (float)(y1 - 2), 1.0F, 5.0F, color, color, color, color);
            context.batcher.fillRect(builder, matrix, (float)(x1 + 1), (float)y1, (float)(x2 - x1), 1.0F, color, color, color, color);
            forcedIndex++;
         }

         boolean isPointHover = this.isNear((double)this.keyframes.toGraphX((double)frame.getTick()), (double)y, context.mouseX, context.mouseY);
         boolean toRemove = this.keyframes.isRemovingKeyframe() && isPointHover;
         if (this.keyframes.isSelecting()) {
            isPointHover = isPointHover || this.keyframes.getGrabbingArea(context).isInside(x1, y);
         }

         int kc = UIKeyframeDopeSheet.keyframeColor(frame, this.sheet);
         int c = (!this.sheet.selection.has(i) && !isPointHover ? kc : -1) | 0xFF000000;
         if (toRemove) {
            c = -49063;
         }

         int offset = toRemove ? 4 : 3;
         UIKeyframeDopeSheet.renderShape(frame, context, builder, matrix, x1, y, offset, c);
         if (frame.getInterpolation().getInterp() == Interpolations.BEZIER) {
            int rx = this.keyframes.toGraphX((double)(frame.getTick() + frame.rx));
            int ry = this.toGraphY(this.sheet.channel.getFactory().getY(frame.getValue()) + (double)frame.ry);
            UIKeyframeDopeSheet.renderShape(frame, context, builder, matrix, rx, ry, 3, c);
         }

         if (prev != null && prev.getInterpolation().getInterp() == Interpolations.BEZIER) {
            int lx = this.keyframes.toGraphX((double)(frame.getTick() - frame.lx));
            int ly = this.toGraphY(this.sheet.channel.getFactory().getY(frame.getValue()) + (double)frame.ly);
            UIKeyframeDopeSheet.renderShape(frame, context, builder, matrix, lx, ly, 3, c);
         }
      }

      for (int j = 0; j < keyframes.size(); j++) {
         Keyframe framex = (Keyframe)keyframes.get(j);
         Keyframe prevx = j > 0 ? (Keyframe)keyframes.get(j - 1) : null;
         int yx = this.toGraphY(this.sheet.channel.getFactory().getY(framex.getValue()));
         int cx = this.sheet.selection.has(j) ? '裿' : 0;
         int mx = this.keyframes.toGraphX((double)framex.getTick());
         int mc = UIKeyframeDopeSheet.keyframeCoreColor(framex, this.sheet, this.sheet.selection.has(j));
         IKeyframeShapeRenderer shapeResult = UIKeyframeDopeSheet.renderShape(framex, context, builder, matrix, mx, yx, 2, mc);
         shapeResult.renderKeyframeBackground(context, builder, matrix, mx, yx, 2, mc);
         if (framex.getInterpolation().getInterp() == Interpolations.BEZIER) {
            int rx = this.keyframes.toGraphX((double)(framex.getTick() + framex.rx));
            int ry = this.toGraphY(this.sheet.channel.getFactory().getY(framex.getValue()) + (double)framex.ry);
            shapeResult = UIKeyframeDopeSheet.renderShape(framex, context, builder, matrix, rx, ry, 2, cx | 0xFF000000);
            shapeResult.renderKeyframeBackground(context, builder, matrix, rx, ry, 2, cx | 0xFF000000);
         }

         if (prevx != null && prevx.getInterpolation().getInterp() == Interpolations.BEZIER) {
            int lx = this.keyframes.toGraphX((double)(framex.getTick() - framex.lx));
            int ly = this.toGraphY(this.sheet.channel.getFactory().getY(framex.getValue()) + (double)framex.ly);
            shapeResult = UIKeyframeDopeSheet.renderShape(framex, context, builder, matrix, lx, ly, 2, cx | 0xFF000000);
            shapeResult.renderKeyframeBackground(context, builder, matrix, lx, ly, 2, cx | 0xFF000000);
         }
      }
   }

   @Override
   public void renderTopmostKeyframes(UIContext context) {
      Area area = this.keyframes.graphArea;
      Matrix4f matrix = context.batcher.getContext().method_51448().method_23760().method_23761();
      List keyframes = this.sheet.channel.getKeyframes();
      context.batcher.clip(area, context);
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
      this.renderGraphPointShapes(context, builder, matrix, keyframes);
      RenderSystem.enableBlend();
      RenderSystem.setShader(class_757::method_34540);
      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }

      context.batcher.unclip(context);
   }

   @Override
   public void postRender(UIContext context) {
   }

   @Override
   public void saveState(MapType extra) {
      extra.putDouble("y_min", this.yAxis.getMinValue());
      extra.putDouble("y_max", this.yAxis.getMaxValue());
   }

   @Override
   public void restoreState(MapType extra) {
      this.yAxis.view(extra.getDouble("y_min"), extra.getDouble("y_max"));
   }
}

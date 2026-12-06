package mchorse.bbs_mod.ui.particles.utils;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.line.LineBuilder;
import mchorse.bbs_mod.graphics.line.SolidColorLineRenderer;
import mchorse.bbs_mod.math.Constant;
import mchorse.bbs_mod.math.molang.MolangParser;
import mchorse.bbs_mod.math.molang.expressions.MolangExpression;
import mchorse.bbs_mod.math.molang.expressions.MolangValue;
import mchorse.bbs_mod.particles.ParticleCurve;
import mchorse.bbs_mod.particles.ParticleCurveType;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.particles.sections.UIParticleSchemeSection;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.interps.Lerps;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;
import org.joml.Vector2d;

@Environment(EnvType.CLIENT)
public class UICurve extends UIElement {
   private UIParticleSchemeSection section;
   private UITrackpad value;
   private Area graph = new Area();
   private ParticleCurve curve;
   private int index;
   private boolean dragging;
   private boolean moving;
   private int lastX;
   private int lastY;
   private Vector2d range = new Vector2d();

   public UICurve(UIParticleSchemeSection section) {
      this.section = section;
      this.value = new UITrackpad(v -> {
         this.curve.nodes.set(this.index, new MolangValue(null, new Constant(v)));
         this.section.dirty();
         this.updateRange();
      });
      this.value.relative(this).y(1.0F, -20).w(1.0F);
      this.add(this.value);
      this.context(menu -> {
         menu.icon(MenuVerb.ADD, this::addPoint).label(UIKeys.SNOWSTORM_CURVES_CONTEXT_ADD);
         menu.icon(MenuVerb.REMOVE, this::removePoint).label(UIKeys.SNOWSTORM_CURVES_CONTEXT_REMOVE).enabled(this.index >= 0);
      });
   }

   private void addPoint() {
      int index = this.index + 1;
      if (index < this.curve.nodes.size()) {
         this.curve.nodes.add(index, MolangParser.ZERO);
         this.setIndex(index);
      } else {
         this.curve.nodes.add(MolangParser.ZERO);
         this.setIndex(this.curve.nodes.size() - 1);
      }

      this.section.dirty();
   }

   private void removePoint() {
      if (this.index >= 0) {
         this.curve.nodes.remove(this.index);
         this.setIndex(this.index - 1);
         this.section.dirty();
      }
   }

   public void fill(ParticleCurve curve) {
      this.curve = curve;
      this.setIndex(-1);
      this.updateRange();
   }

   private void setIndex(int i) {
      this.index = i;
      boolean isValid = i >= 0 && i < this.curve.nodes.size();
      this.value.setVisible(true);
      this.value.setEnabled(isValid);
      if (isValid) {
         this.value.setValue(this.curve.nodes.get(i).get());
      }
   }

   private Vector2d getVector(int index, double min, double max) {
      index = MathUtils.clamp(index, 0, this.curve.nodes.size() - 1);
      MolangExpression expression = this.curve.nodes.get(index);
      double value = expression.get();
      double factor = 1.0 - (value - min) / (max - min);
      int x = this.graph.x + (int)((float)index / (float)(this.curve.nodes.size() - 1) * (float)this.graph.w);
      int y = this.graph.y + (int)((double)this.graph.h * factor);
      return new Vector2d((double)x, (double)y);
   }

   private void updateRange() {
      double min = Double.POSITIVE_INFINITY;
      double max = Double.NEGATIVE_INFINITY;

      for (int i = 0; i < this.curve.nodes.size(); i++) {
         MolangExpression expression = this.curve.nodes.get(i);
         double value = expression.get();
         min = Math.min(min, value);
         max = Math.max(max, value);
      }

      this.range.set(min, max);
   }

   @Override
   public void resize() {
      super.resize();
      this.graph.copy(this.area);
      this.graph.x += 10;
      this.graph.y += 10;
      this.graph.w -= 20;
      this.graph.h -= 40;
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.area.isInside(context) && context.mouseButton == 0) {
         for (int i = 0; i < this.curve.nodes.size(); i++) {
            Vector2d point = this.getVector(i, this.range.x, this.range.y);
            double dx = point.x - (double)context.mouseX;
            double dy = point.y - (double)context.mouseY;
            double d = dx * dx + dy * dy;
            if (d <= 25.0) {
               this.setIndex(i);
               this.dragging = true;
               this.lastX = context.mouseX;
               this.lastY = context.mouseY;
               return true;
            }
         }

         this.setIndex(-1);
         return true;
      } else {
         return super.subMouseClicked(context);
      }
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      if (this.moving) {
         this.updateRange();
      }

      this.dragging = false;
      this.moving = false;
      return super.subMouseReleased(context);
   }

   @Override
   public void render(UIContext context) {
      this.area.render(context.batcher, -2013265920);
      if (this.curve != null) {
         this.handleDragging(context);
         context.batcher.clip(this.area, context);
         this.drawGraph(context);
         context.batcher.unclip(context);
      }

      super.render(context);
   }

   private void handleDragging(UIContext context) {
      if (this.dragging && !this.moving) {
         int dx = context.mouseX - this.lastX;
         int dy = context.mouseY - this.lastY;
         int d = dx * dx + dy * dy;
         if (d > 9) {
            this.moving = true;
         }
      }

      if (this.moving) {
         double factor = (double)(-(context.mouseY - this.graph.ey())) / (double)this.graph.h;
         double value = this.range.x + factor * (this.range.y - this.range.x);
         this.curve.nodes.set(this.index, new MolangValue(null, new Constant(value)));
         this.value.setValue(value);
         this.section.dirty();
      }
   }

   private void drawGraph(UIContext context) {
      Matrix4f matrix = context.batcher.getContext().method_51448().method_23760().method_23761();
      int c = this.curve.nodes.size();
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_29344, class_290.field_1576);
      builder.method_22918(matrix, (float)this.area.x, (float)this.graph.y, 0.0F).method_22915(0.5F, 0.5F, 0.5F, 0.5F);
      builder.method_22918(matrix, (float)this.area.ex(), (float)this.graph.y, 0.0F).method_22915(0.5F, 0.5F, 0.5F, 0.5F);
      builder.method_22918(matrix, (float)this.area.x, (float)this.graph.ey(), 0.0F).method_22915(0.5F, 0.5F, 0.5F, 0.5F);
      builder.method_22918(matrix, (float)this.area.ex(), (float)this.graph.ey(), 0.0F).method_22915(0.5F, 0.5F, 0.5F, 0.5F);
      builder.method_22918(matrix, (float)this.graph.x, (float)this.area.y, 0.0F).method_22915(0.5F, 0.5F, 0.5F, 0.5F);
      builder.method_22918(matrix, (float)this.graph.x, (float)this.area.ey(), 0.0F).method_22915(0.5F, 0.5F, 0.5F, 0.5F);
      builder.method_22918(matrix, (float)this.graph.ex(), (float)this.area.y, 0.0F).method_22915(0.5F, 0.5F, 0.5F, 0.5F);
      builder.method_22918(matrix, (float)this.graph.ex(), (float)this.area.ey(), 0.0F).method_22915(0.5F, 0.5F, 0.5F, 0.5F);
      if (this.curve.type == ParticleCurveType.HERMITE && c >= 4) {
         Vector2d first = this.getVector(1, this.range.x, this.range.y);
         Vector2d last = this.getVector(c - 2, this.range.x, this.range.y);
         builder.method_22918(matrix, (float)first.x, (float)this.graph.y, 0.0F).method_22915(0.25F, 0.25F, 0.25F, 0.5F);
         builder.method_22918(matrix, (float)first.x, (float)this.graph.ey(), 0.0F).method_22915(0.25F, 0.25F, 0.25F, 0.5F);
         builder.method_22918(matrix, (float)last.x, (float)this.graph.y, 0.0F).method_22915(0.25F, 0.25F, 0.25F, 0.5F);
         builder.method_22918(matrix, (float)last.x, (float)this.graph.ey(), 0.0F).method_22915(0.25F, 0.25F, 0.25F, 0.5F);
      }

      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }

      Color color = Colors.COLOR;
      LineBuilder line = new LineBuilder(0.75F);
      color.set(BBSSettings.primaryColor.get(), false);

      for (int i = 0; i < c; i++) {
         Vector2d v1 = this.getVector(i, this.range.x, this.range.y);
         Vector2d v2 = this.getVector(i + 1, this.range.x, this.range.y);
         boolean last = i == c - 1;
         if (this.curve.type == ParticleCurveType.LINEAR) {
            line.add((float)v1.x, (float)v1.y);
            if (last) {
               line.add((float)v2.x, (float)v2.y);
            }
         } else {
            Vector2d v0 = this.getVector(i - 1, this.range.x, this.range.y);
            Vector2d v3 = this.getVector(i + 2, this.range.x, this.range.y);
            double d = 5.0;

            for (int j = 0; (double)j < 5.0; j++) {
               int x1 = (int)Lerps.lerp(v1.x, v2.x, (double)j / 5.0);
               int vy1 = (int)Lerps.cubicHermite(v0.y, v1.y, v2.y, v3.y, (double)j / 5.0);
               line.add((float)x1, (float)vy1);
               if (last) {
                  int x2 = (int)Lerps.lerp(v1.x, v2.x, (double)(j + 1) / 5.0);
                  int vy2 = (int)Lerps.cubicHermite(v0.y, v1.y, v2.y, v3.y, (double)(j + 1) / 5.0);
                  line.add((float)x2, (float)vy2);
               }
            }
         }
      }

      line.render(context.batcher, SolidColorLineRenderer.get(color.r, color.g, color.b, 1.0F));

      for (int ix = 0; ix < c; ix++) {
         Vector2d vector = this.getVector(ix, this.range.x, this.range.y);
         int x = (int)vector.x;
         int y = (int)vector.y;
         context.batcher.box((float)(x - 3), (float)(y - 3), (float)(x + 3), (float)(y + 3), this.index == ix ? Colors.setA(35071, 1.0F) : -1);
         context.batcher.box((float)(x - 2), (float)(y - 2), (float)(x + 2), (float)(y + 2), -16777216);
      }
   }
}

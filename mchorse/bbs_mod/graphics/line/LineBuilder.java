package mchorse.bbs_mod.graphics.line;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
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
public class LineBuilder<T> {
   public float thickness;
   public List<Line<T>> lines = new ArrayList<>();

   public LineBuilder(float thickness) {
      this.thickness = thickness;
   }

   public LineBuilder<T> add(float x, float y) {
      return this.add(x, y, null);
   }

   public LineBuilder<T> add(float x, float y, T user) {
      if (this.lines.isEmpty()) {
         this.push();
      }

      Line line = this.lines.get(this.lines.size() - 1);
      line.add(x, y, user);
      return this;
   }

   public LineBuilder<T> push() {
      return this.push(new Line<>());
   }

   public LineBuilder<T> push(Line<T> line) {
      this.lines.add(line);
      return this;
   }

   public List<List<LinePoint<T>>> build() {
      List<List<LinePoint<T>>> output = new ArrayList<>();

      for (Line line : this.lines) {
         List<LinePoint<T>> compiled = line.build(this.thickness);
         if (!compiled.isEmpty()) {
            output.add(compiled);
         }
      }

      return output;
   }

   public void render(Batcher2D batcher2D, ILineRenderer<T> renderer) {
      Matrix4f matrix = batcher2D.getContext().method_51448().method_23760().method_23761();

      for (List<LinePoint<T>> points : this.build()) {
         RenderSystem.setShader(class_757::method_34540);
         RenderSystem.enableBlend();
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27380, class_290.field_1576);

         for (LinePoint<T> point : points) {
            renderer.render(builder, matrix, point);
         }

         class_9801 __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }
      }
   }
}

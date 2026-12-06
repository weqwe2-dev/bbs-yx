package mchorse.bbs_mod.ui.framework.elements.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.client.BBSShaders;
import mchorse.bbs_mod.client.PixelArt;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_286;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_5944;
import net.minecraft.class_757;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import net.minecraft.class_293.class_5596;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class Batcher2D {
   private static final float HIGHLIGHT_STRENGTH = 0.15F;
   private static FontRenderer fontRenderer = new FontRenderer();
   private class_332 context;
   private FontRenderer font;
   private class_9799 batchAllocator;
   private class_287 batchBuilder;
   private boolean batching;
   private boolean batchStarted;

   public static FontRenderer getDefaultTextRenderer() {
      fontRenderer.setRenderer(class_310.method_1551().field_1772);
      return fontRenderer;
   }

   private static Supplier<class_5944> texturedProgram() {
      return PixelArt.isEnabled() && BBSShaders.getPixelArtProgram() != null ? BBSShaders::getPixelArtProgram : class_757::method_34543;
   }

   private static Supplier<class_5944> texturedProgram(Texture texture) {
      return texture == null || !texture.isLinear() && !texture.isMipmap() ? texturedProgram() : class_757::method_34543;
   }

   public Batcher2D(class_332 context) {
      this.context = context;
      this.font = getDefaultTextRenderer();
   }

   public boolean isBatching() {
      return this.batching;
   }

   public void beginBatch() {
      this.batching = true;
   }

   public void endBatch() {
      this.batching = false;
      this.flushBatch();
   }

   private void flushBatch() {
      if (this.batchStarted) {
         this.batchStarted = false;
         RenderSystem.enableBlend();
         RenderSystem.setShader(class_757::method_34540);
         BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
         class_9801 built = this.batchBuilder.method_60794();
         this.batchBuilder = null;
         if (built != null) {
            class_286.method_43433(built);
         }

         this.context.method_51452();
      }
   }

   public class_332 getContext() {
      return this.context;
   }

   public FontRenderer getFont() {
      return this.font;
   }

   public FontRenderer setFont(FontRenderer font) {
      FontRenderer previous = this.font;
      this.font = font == null ? getDefaultTextRenderer() : font;
      return previous;
   }

   public void clip(Area area, UIContext context) {
      this.clip(area.x, area.y, area.w, area.h, context);
   }

   public void clipBox(int x1, int y1, int x2, int y2, UIContext context) {
      this.clip(x1, y1, x2 - x1, y2 - y1, context);
   }

   public void clip(int x, int y, int w, int h, UIContext context) {
      this.clip(context.globalX(x), context.globalY(y), w, h, context.menu.width, context.menu.height);
   }

   public void clip(int x, int y, int w, int h, int sw, int sh) {
      this.flushBatch();
      this.context.method_44379(x, y, x + w, y + h);
   }

   public void unclip(UIContext context) {
      this.unclip(context.menu.width, context.menu.height);
   }

   public void unclip(int sw, int sh) {
      this.flushBatch();
      this.context.method_44380();
   }

   public void normalizedBox(float x1, float y1, float x2, float y2, int color) {
      float var7 = Math.min(x1, x2);
      x2 = Math.max(x1, x2);
      float var8 = Math.min(y1, y2);
      y2 = Math.max(y1, y2);
      this.box(var7, var8, x2, y2, color);
   }

   public void box(float x1, float y1, float x2, float y2, int color) {
      this.box(x1, y1, x2 - x1, y2 - y1, color, color, color, color);
   }

   public void box(float x, float y, float w, float h, int color1, int color2, int color3, int color4) {
      Matrix4f matrix4f = this.context.method_51448().method_23760().method_23761();
      if (this.batching) {
         if (!this.batchStarted) {
            if (this.batchAllocator == null) {
               this.batchAllocator = new class_9799(262144);
            }

            this.batchBuilder = new class_287(this.batchAllocator, class_5596.field_27382, class_290.field_1576);
            this.batchStarted = true;
         }

         this.fillRect(this.batchBuilder, matrix4f, x, y, w, h, color1, color2, color3, color4);
      } else {
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         this.fillRect(builder, matrix4f, x, y, w, h, color1, color2, color3, color4);
         RenderSystem.enableBlend();
         RenderSystem.setShader(class_757::method_34540);
         BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
         class_9801 __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }

         this.context.method_51452();
      }
   }

   public void splitBox(float x1, float y1, float x2, float y2, int topLeft, int bottomRight) {
      this.flushBatch();
      Matrix4f matrix4f = this.context.method_51448().method_23760().method_23761();
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);
      builder.method_22918(matrix4f, x1, y1, 0.0F).method_39415(topLeft);
      builder.method_22918(matrix4f, x1, y2, 0.0F).method_39415(topLeft);
      builder.method_22918(matrix4f, x2, y1, 0.0F).method_39415(topLeft);
      builder.method_22918(matrix4f, x2, y1, 0.0F).method_39415(bottomRight);
      builder.method_22918(matrix4f, x1, y2, 0.0F).method_39415(bottomRight);
      builder.method_22918(matrix4f, x2, y2, 0.0F).method_39415(bottomRight);
      RenderSystem.enableBlend();
      RenderSystem.setShader(class_757::method_34540);
      BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }

      this.context.method_51452();
   }

   public void fillRect(class_287 builder, Matrix4f matrix4f, float x, float y, float w, float h, int color1, int color2, int color3, int color4) {
      builder.method_22918(matrix4f, x, y, 0.0F).method_39415(color1);
      builder.method_22918(matrix4f, x, y + h, 0.0F).method_39415(color3);
      builder.method_22918(matrix4f, x + w, y + h, 0.0F).method_39415(color4);
      builder.method_22918(matrix4f, x + w, y, 0.0F).method_39415(color2);
   }

   public void surfaceBox(int x1, int y1, int x2, int y2, int fill, boolean shadow, boolean border) {
      if (border) {
         this.box((float)x1, (float)y1, (float)x2, (float)y2, -16777216);
         x1++;
         y1++;
         x2--;
         y2--;
      }

      this.box((float)x1, (float)y1, (float)x2, (float)y2, fill);
      if (BBSSettings.interfaceHighlights.get()) {
         int light = Colors.lerp(fill, -1, 0.15F);
         this.box((float)x1, (float)y1, (float)x2, (float)(y1 + 1), light);
         this.box((float)x1, (float)y1, (float)(x1 + 1), (float)y2, light);
      }

      if (shadow && BBSSettings.interfaceShadows.get()) {
         this.box((float)x1, (float)(y2 - 2), (float)x2, (float)y2, Colors.lerp(fill, -16777216, 0.4F));
      }
   }

   public void dropShadow(int left, int top, int right, int bottom, int offset, int opaque, int shadow) {
      if (BBSSettings.hasInterfaceGlow()) {
         this.flushBatch();
         left -= offset;
         top -= offset;
         right += offset;
         bottom += offset;
         Matrix4f matrix4f = this.context.method_51448().method_23760().method_23761();
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27382, class_290.field_1576);
         builder.method_22918(matrix4f, (float)(left + offset), (float)(top + offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)(left + offset), (float)(bottom - offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)(right - offset), (float)(bottom - offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)(right - offset), (float)(top + offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)left, (float)top, 0.0F).method_39415(shadow);
         builder.method_22918(matrix4f, (float)(left + offset), (float)(top + offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)(right - offset), (float)(top + offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)right, (float)top, 0.0F).method_39415(shadow);
         builder.method_22918(matrix4f, (float)(left + offset), (float)(bottom - offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)left, (float)bottom, 0.0F).method_39415(shadow);
         builder.method_22918(matrix4f, (float)right, (float)bottom, 0.0F).method_39415(shadow);
         builder.method_22918(matrix4f, (float)(right - offset), (float)(bottom - offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)left, (float)top, 0.0F).method_39415(shadow);
         builder.method_22918(matrix4f, (float)left, (float)bottom, 0.0F).method_39415(shadow);
         builder.method_22918(matrix4f, (float)(left + offset), (float)(bottom - offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)(left + offset), (float)(top + offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)(right - offset), (float)(top + offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)(right - offset), (float)(bottom - offset), 0.0F).method_39415(opaque);
         builder.method_22918(matrix4f, (float)right, (float)bottom, 0.0F).method_39415(shadow);
         builder.method_22918(matrix4f, (float)right, (float)top, 0.0F).method_39415(shadow);
         RenderSystem.enableBlend();
         RenderSystem.setShader(class_757::method_34540);
         BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
         class_9801 __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }
      }
   }

   public void highlight(Area area, Direction edge) {
      this.highlight(area, edge, BBSSettings.primaryColor.get());
   }

   public void highlight(Area area, Direction edge, int color) {
      int bar = 0xFF000000 | color;
      int near = -1157627904 | color;
      int t = 2;
      switch (edge) {
         case TOP:
            this.box((float)area.x, (float)area.y, (float)area.ex(), (float)(area.y + t), bar);
            this.gradientVBox((float)area.x, (float)(area.y + t), (float)area.ex(), (float)area.ey(), near, color);
            break;
         case BOTTOM:
            this.box((float)area.x, (float)(area.ey() - t), (float)area.ex(), (float)area.ey(), bar);
            this.gradientVBox((float)area.x, (float)area.y, (float)area.ex(), (float)(area.ey() - t), color, near);
            break;
         case LEFT:
            this.box((float)area.x, (float)area.y, (float)(area.x + t), (float)area.ey(), bar);
            this.gradientHBox((float)(area.x + t), (float)area.y, (float)area.ex(), (float)area.ey(), near, color);
            break;
         case RIGHT:
            this.box((float)(area.ex() - t), (float)area.y, (float)area.ex(), (float)area.ey(), bar);
            this.gradientHBox((float)area.x, (float)area.y, (float)(area.ex() - t), (float)area.ey(), color, near);
      }
   }

   public void gradientHBox(float x1, float y1, float x2, float y2, int leftColor, int rightColor) {
      this.box(x1, y1, x2 - x1, y2 - y1, leftColor, rightColor, leftColor, rightColor);
   }

   public void gradientVBox(float x1, float y1, float x2, float y2, int topColor, int bottomColor) {
      this.box(x1, y1, x2 - x1, y2 - y1, topColor, topColor, bottomColor, bottomColor);
   }

   public void dropCircleShadow(int x, int y, int radius, int segments, int opaque, int shadow) {
      this.flushBatch();
      Matrix4f matrix4f = this.context.method_51448().method_23760().method_23761();
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27381, class_290.field_1576);
      builder.method_22918(matrix4f, (float)x, (float)y, 0.0F).method_39415(opaque);

      for (int i = 0; i <= segments; i++) {
         double a = (double)i / (double)segments * Math.PI * 2.0 - (Math.PI / 2);
         builder.method_22918(matrix4f, (float)((double)x - Math.cos(a) * (double)radius), (float)((double)y + Math.sin(a) * (double)radius), 0.0F)
            .method_39415(shadow);
      }
   }

   public void dropCircleShadow(int x, int y, int radius, int offset, int segments, int opaque, int shadow) {
      if (offset >= radius) {
         this.dropCircleShadow(x, y, radius, segments, opaque, shadow);
      } else {
         this.flushBatch();
         Matrix4f matrix4f = this.context.method_51448().method_23760().method_23761();
         RenderSystem.enableBlend();
         RenderSystem.setShader(class_757::method_34540);
         class_287 builder = class_289.method_1348().method_60827(class_5596.field_27381, class_290.field_1576);
         builder.method_22918(matrix4f, (float)x, (float)y, 0.0F).method_39415(opaque);

         for (int i = 0; i <= segments; i++) {
            double a = (double)i / (double)segments * Math.PI * 2.0 - (Math.PI / 2);
            builder.method_22918(
                  matrix4f, (float)((int)((double)x - Math.cos(a) * (double)offset)), (float)((int)((double)y + Math.sin(a) * (double)offset)), 0.0F
               )
               .method_39415(opaque);
         }

         BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
         class_9801 __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }

         builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1576);

         for (int i = 0; i < segments; i++) {
            double alpha1 = (double)i / (double)segments * Math.PI * 2.0 - (Math.PI / 2);
            double alpha2 = (double)(i + 1) / (double)segments * Math.PI * 2.0 - (Math.PI / 2);
            builder.method_22918(matrix4f, (float)((double)x - Math.cos(alpha2) * (double)offset), (float)((double)y + Math.sin(alpha2) * (double)offset), 0.0F)
               .method_39415(opaque);
            builder.method_22918(matrix4f, (float)((double)x - Math.cos(alpha1) * (double)offset), (float)((double)y + Math.sin(alpha1) * (double)offset), 0.0F)
               .method_39415(opaque);
            builder.method_22918(matrix4f, (float)((double)x - Math.cos(alpha1) * (double)radius), (float)((double)y + Math.sin(alpha1) * (double)radius), 0.0F)
               .method_39415(shadow);
            builder.method_22918(matrix4f, (float)((double)x - Math.cos(alpha2) * (double)offset), (float)((double)y + Math.sin(alpha2) * (double)offset), 0.0F)
               .method_39415(opaque);
            builder.method_22918(matrix4f, (float)((double)x - Math.cos(alpha1) * (double)radius), (float)((double)y + Math.sin(alpha1) * (double)radius), 0.0F)
               .method_39415(shadow);
            builder.method_22918(matrix4f, (float)((double)x - Math.cos(alpha2) * (double)radius), (float)((double)y + Math.sin(alpha2) * (double)radius), 0.0F)
               .method_39415(shadow);
         }

         BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
         __bbsBuilt = builder.method_60794();
         if (__bbsBuilt != null) {
            class_286.method_43433(__bbsBuilt);
         }
      }
   }

   public void outlineCenter(float x, float y, float offset, int color) {
      this.outlineCenter(x, y, offset, color, 1);
   }

   public void outlineCenter(float x, float y, float offset, int color, int border) {
      this.outline(x - offset, y - offset, x + offset, y + offset, color, border);
   }

   public void outline(float x1, float y1, float x2, float y2, int color) {
      this.outline(x1, y1, x2, y2, color, 1);
   }

   public void outline(float x1, float y1, float x2, float y2, int color, int border) {
      this.box(x1, y1, x1 + (float)border, y2, color);
      this.box(x2 - (float)border, y1, x2, y2, color);
      this.box(x1 + (float)border, y1, x2 - (float)border, y1 + (float)border, color);
      this.box(x1 + (float)border, y2 - (float)border, x2 - (float)border, y2, color);
   }

   private static int darkenWhite(int color) {
      return (color & 16777215) == 16777215 ? color & 0xFF000000 : color;
   }

   public void icon(Icon icon, float x, float y) {
      this.icon(icon, -1, x, y);
   }

   public void icon(Icon icon, int color, float x, float y) {
      this.icon(icon, color, x, y, 0.0F, 0.0F);
   }

   public void icon(Icon icon, float x, float y, float ax, float ay) {
      this.icon(icon, -1, x, y, ax, ay);
   }

   public void icon(Icon icon, int color, float x, float y, float ax, float ay) {
      if (icon.texture != null) {
         if (BBSSettings.lightSurfaces()) {
            color = darkenWhite(color);
         }

         x -= (float)icon.w * ax;
         y -= (float)icon.h * ay;
         this.texturedBox(
            BBSModClient.getTextures().getTexture(icon.texture),
            color,
            x,
            y,
            (float)icon.w,
            (float)icon.h,
            (float)icon.x,
            (float)icon.y,
            (float)(icon.x + icon.w),
            (float)(icon.y + icon.h),
            icon.textureW,
            icon.textureH
         );
      }
   }

   public void scaledIcon(Icon icon, int color, float x, float y, float size) {
      if (icon.texture != null) {
         if (BBSSettings.lightSurfaces()) {
            color = darkenWhite(color);
         }

         this.texturedBox(
            BBSModClient.getTextures().getTexture(icon.texture),
            color,
            x,
            y,
            size,
            size,
            (float)icon.x,
            (float)icon.y,
            (float)(icon.x + icon.w),
            (float)(icon.y + icon.h),
            icon.textureW,
            icon.textureH
         );
      }
   }

   public void iconArea(Icon icon, float x, float y, float w, float h) {
      this.iconArea(icon, -1, x, y, w, h);
   }

   public void iconArea(Icon icon, int color, float x, float y, float w, float h) {
      if (BBSSettings.lightSurfaces()) {
         color = darkenWhite(color);
      }

      this.texturedArea(
         BBSModClient.getTextures().getTexture(icon.texture),
         color,
         x,
         y,
         w,
         h,
         (float)icon.x,
         (float)icon.y,
         (float)icon.w,
         (float)icon.h,
         icon.textureW,
         icon.textureH
      );
   }

   public void outlinedIcon(Icon icon, float x, float y, float ax, float ay) {
      this.outlinedIcon(icon, x, y, -1, ax, ay);
   }

   public void outlinedIcon(Icon icon, float x, float y, int color, float ax, float ay) {
      this.icon(icon, -16777216, x - 1.0F, y, ax, ay);
      this.icon(icon, -16777216, x + 1.0F, y, ax, ay);
      this.icon(icon, -16777216, x, y - 1.0F, ax, ay);
      this.icon(icon, -16777216, x, y + 1.0F, ax, ay);
      this.icon(icon, color, x, y, ax, ay);
   }

   public void fullTexturedBox(Texture texture, float x, float y, float w, float h) {
      this.fullTexturedBox(texture, -1, x, y, w, h);
   }

   public void fullTexturedBox(Texture texture, int color, float x, float y, float w, float h) {
      this.texturedBox(texture, color, x, y, w, h, 0.0F, 0.0F, w, h, (int)w, (int)h);
   }

   public void texturedBox(Texture texture, int color, float x, float y, float w, float h, float u1, float v1, float u2, float v2) {
      this.texturedBox(texture, color, x, y, w, h, u1, v1, u2, v2, texture.width, texture.height);
   }

   public void texturedBox(Texture texture, int color, float x, float y, float w, float h, float u, float v) {
      this.texturedBox(texture, color, x, y, w, h, u, v, u + w, v + h, texture.width, texture.height);
   }

   public void texturedBox(Texture texture, int color, float x, float y, float w, float h, float u1, float v1, float u2, float v2, int textureW, int textureH) {
      this.flushBatch();
      RenderSystem.setShaderTexture(0, texture.id);
      Matrix4f matrix = this.context.method_51448().method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.setShader(texturedProgram(texture));
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1575);
      this.fillTexturedBox(builder, matrix, color, x, y, w, h, u1, v1, u2, v2, textureW, textureH);
      BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }
   }

   public void texturedBox(int texture, int color, float x, float y, float w, float h, float u1, float v1, float u2, float v2, int textureW, int textureH) {
      this.texturedBox(texturedProgram(), texture, color, x, y, w, h, u1, v1, u2, v2, textureW, textureH);
   }

   public void texturedBox(
      Supplier<class_5944> shader,
      int texture,
      int color,
      float x,
      float y,
      float w,
      float h,
      float u1,
      float v1,
      float u2,
      float v2,
      int textureW,
      int textureH
   ) {
      this.flushBatch();
      RenderSystem.setShaderTexture(0, texture);
      Matrix4f matrix = this.context.method_51448().method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.setShader(shader);
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1575);
      this.fillTexturedBox(builder, matrix, color, x, y, w, h, u1, v1, u2, v2, textureW, textureH);
      BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }
   }

   private void fillTexturedBox(
      class_287 builder, Matrix4f matrix, int color, float x, float y, float w, float h, float u1, float v1, float u2, float v2, int textureW, int textureH
   ) {
      builder.method_22918(matrix, x, y + h, 0.0F).method_22913(u1 / (float)textureW, v2 / (float)textureH).method_39415(color);
      builder.method_22918(matrix, x + w, y + h, 0.0F).method_22913(u2 / (float)textureW, v2 / (float)textureH).method_39415(color);
      builder.method_22918(matrix, x + w, y, 0.0F).method_22913(u2 / (float)textureW, v1 / (float)textureH).method_39415(color);
      builder.method_22918(matrix, x, y + h, 0.0F).method_22913(u1 / (float)textureW, v2 / (float)textureH).method_39415(color);
      builder.method_22918(matrix, x + w, y, 0.0F).method_22913(u2 / (float)textureW, v1 / (float)textureH).method_39415(color);
      builder.method_22918(matrix, x, y, 0.0F).method_22913(u1 / (float)textureW, v1 / (float)textureH).method_39415(color);
   }

   public void texturedArea(Texture texture, int color, float x, float y, float w, float h, float u, float v, float tileW, float tileH, int tw, int th) {
      this.flushBatch();
      int countX = (int)((w - 1.0F) / tileW + 1.0F);
      int countY = (int)((h - 1.0F) / tileH + 1.0F);
      float fillerX = w - (float)(countX - 1) * tileW;
      float fillerY = h - (float)(countY - 1) * tileH;
      Matrix4f matrix = this.context.method_51448().method_23760().method_23761();
      RenderSystem.enableBlend();
      RenderSystem.setShader(texturedProgram(texture));
      RenderSystem.setShaderTexture(0, texture.id);
      class_287 builder = class_289.method_1348().method_60827(class_5596.field_27379, class_290.field_1575);
      int i = 0;

      for (int c = countX * countY; i < c; i++) {
         float ix = (float)(i % countX);
         float iy = (float)(i / countX);
         float xx = x + ix * tileW;
         float yy = y + iy * tileH;
         float xw = ix == (float)(countX - 1) ? fillerX : tileW;
         float yh = iy == (float)(countY - 1) ? fillerY : tileH;
         this.fillTexturedBox(builder, matrix, color, xx, yy, xw, yh, u, v, u + xw, v + yh, tw, th);
      }

      BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
      class_9801 __bbsBuilt = builder.method_60794();
      if (__bbsBuilt != null) {
         class_286.method_43433(__bbsBuilt);
      }
   }

   public void text(String label, float x, float y, int color) {
      this.text(label, x, y, color, false);
   }

   public void text(String label, float x, float y) {
      this.text(label, x, y, -1, false);
   }

   public void textShadow(String label, float x, float y) {
      this.text(label, x, y, -1, true);
   }

   public void textShadow(String label, float x, float y, int color) {
      this.text(label, x, y, color, true);
   }

   public void text(String label, float x, float y, int color, boolean shadow) {
      if (BBSSettings.lightSurfaces()) {
         shadow = false;
         color = darkenWhite(color);
      }

      this.drawTextDirect(label, x, y, color, shadow);
   }

   private void drawTextDirect(String label, float x, float y, int color, boolean shadow) {
      this.flushBatch();
      if (Colors.getA(color) <= 0.0F) {
         color = Colors.opaque(color);
      }

      BBSProfiler.count(BBSProfiler.Section.UI_DRAW_CALLS);
      this.context.method_51433(this.font.getRenderer(), label, (int)x, (int)y, color, shadow);
      this.context.method_51452();
      RenderSystem.depthFunc(519);
   }

   public int wallText(String text, int x, int y, int color, int width) {
      return this.wallText(text, x, y, color, width, 12);
   }

   public int wallText(String text, int x, int y, int color, int width, int lineHeight) {
      return this.wallText(text, x, y, color, width, lineHeight, 0.0F, 0.0F);
   }

   public int wallText(String text, int x, int y, int color, int width, int lineHeight, float ax, float ay) {
      return this.wallText(text, x, y, color, width, lineHeight, ax, ay, true);
   }

   public int wallText(String text, int x, int y, int color, int width, int lineHeight, float ax, float ay, boolean shadow) {
      List<String> list = this.font.wrap(text, width);
      int h = lineHeight * (list.size() - 1) + this.font.getHeight();
      y = (int)((float)y - (float)h * ay);

      for (String string : list) {
         this.text(string.toString(), (float)((int)((float)x + (float)(width - this.font.getWidth(string)) * ax)), (float)y, color, shadow);
         y += lineHeight;
      }

      return h;
   }

   public void textCard(String text, float x, float y) {
      this.textCard(text, x, y, -1, -2013265920);
   }

   public void textCard(String text, float x, float y, int color, int background) {
      this.textCard(text, x, y, color, background, 3.0F);
   }

   public void textCard(String text, float x, float y, int color, int background, float offset) {
      this.textCard(text, x, y, color, background, offset, true);
   }

   public void textCard(String text, float x, float y, int color, int background, float offset, boolean shadow) {
      int a = background >> 24 & 0xFF;
      if (a != 0) {
         if (BBSSettings.lightSurfaces() && (background & 16777215) == 0) {
            background = background & 0xFF000000 | 16777215;
         }

         this.box(x - offset, y - offset, x + (float)this.font.getWidth(text) + offset - 1.0F, y + (float)this.font.getHeight() + offset, background);
      }

      this.text(text, x, y, color, shadow);
   }

   public void flush() {
      this.flushBatch();
      this.context.method_51452();
   }
}

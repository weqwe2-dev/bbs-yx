package mchorse.bbs_mod.ui.dashboard.panels.landing;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.colors.Oklab;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LandingBackdrop {
   private static final float[][] LIGHTS = new float[][]{
      {0.22F, 0.78F, 0.62F, 0.12F, 0.08F, 29.0F, 0.0F, 0.1F},
      {0.8F, 0.55F, 0.5F, 0.1F, 0.14F, 37.0F, 55.0F, 0.06F},
      {0.55F, 1.05F, 0.42F, 0.18F, 0.06F, 23.0F, -45.0F, 0.03F}
   };
   private static final int SEGMENTS = 48;
   private static final float LIGHT_ALPHA = 0.32F;
   private static final int SPARKS = 48;
   private static final float SPARK_MIN_SPEED = 5.0F;
   private static final float SPARK_MAX_SPEED = 13.0F;
   private static final float SPARK_ALPHA = 0.55F;
   private static final float GROUND_BOTTOM = 0.55F;
   private static final float FOLLOW_RATE = 5.0F;
   private static final float CURSOR_LIGHT_RADIUS = 0.3F;
   private static final float CURSOR_LIGHT_ALPHA = 0.16F;
   private static final float BRUSH_RADIUS = 90.0F;
   private static final float BRUSH_PUSH = 28.0F;
   private final Oklab oklab = new Oklab();
   private float cursorX;
   private float cursorY;
   private float presence;
   private float lastTime;

   public void render(UIContext context, Area area) {
      float time = context.getTickTransition() / 20.0F;
      int base = BBSSettings.baseSurface();
      int accent = BBSSettings.primaryColor.get() & 16777215;
      this.followCursor(context, area, time);
      context.batcher
         .gradientVBox((float)area.x, (float)area.y, (float)area.ex(), (float)area.ey(), 0xFF000000 | base, 0xFF000000 | Colors.mulRGB(base, 0.55F));
      context.batcher.clip(area, context);
      this.renderLights(context, area, time, accent);
      this.renderCursorLight(context, area, accent);
      this.renderSparks(context, area, time, accent);
      context.batcher.unclip(context);
   }

   private void followCursor(UIContext context, Area area, float time) {
      float delta = Math.max(0.0F, Math.min(0.1F, time - this.lastTime));
      float ease = 1.0F - (float)Math.exp((double)(-delta * 5.0F));
      boolean inside = area.isInside(context.mouseX, context.mouseY);
      this.lastTime = time;
      if (inside) {
         this.cursorX = this.cursorX + ((float)context.mouseX - this.cursorX) * ease;
         this.cursorY = this.cursorY + ((float)context.mouseY - this.cursorY) * ease;
      }

      this.presence = this.presence + ((inside ? 1.0F : 0.0F) - this.presence) * ease;
   }

   private void renderLights(UIContext context, Area area, float time, int accent) {
      float lookX = (this.cursorX - (float)area.mx()) / (float)area.w * this.presence;
      float lookY = (this.cursorY - (float)area.my()) / (float)area.h * this.presence;

      for (float[] light : LIGHTS) {
         double phase = (double)(time / light[5]) * Math.PI * 2.0;
         float parallax = light[7];
         int x = area.x + (int)(((double)light[0] + Math.sin(phase) * (double)light[3] - (double)(lookX * parallax)) * (double)area.w);
         int y = area.y + (int)(((double)light[1] + Math.cos(phase * 0.7) * (double)light[4] - (double)(lookY * parallax)) * (double)area.h);
         int radius = (int)(light[2] * (float)area.h);
         int color = this.turnHue(accent, light[6]);
         context.batcher.dropCircleShadow(x, y, radius, 0, 48, Colors.setA(color, 0.32F), Colors.setA(color, 0.0F));
      }
   }

   private void renderCursorLight(UIContext context, Area area, int accent) {
      if (!(this.presence < 0.01F)) {
         int radius = (int)(0.3F * (float)area.h);
         context.batcher
            .dropCircleShadow((int)this.cursorX, (int)this.cursorY, radius, 0, 48, Colors.setA(accent, 0.16F * this.presence), Colors.setA(accent, 0.0F));
      }
   }

   private void renderSparks(UIContext context, Area area, float time, int accent) {
      int cycle = area.h + 20;

      for (int i = 0; i < 48; i++) {
         float lane = hash(i, 1);
         float speed = 5.0F + 8.0F * hash(i, 2);
         float sway = (float)Math.sin((double)(time * (0.3F + 0.4F * hash(i, 3))) + (double)hash(i, 4) * Math.PI * 2.0) * 0.02F;
         float travel = (time * speed + hash(i, 5) * (float)cycle) % (float)cycle;
         float x = (float)area.x + (lane + sway) * (float)area.w;
         float y = (float)(area.ey() + 10) - travel;
         float dx = x - this.cursorX;
         float dy = y - this.cursorY;
         float distance = (float)Math.sqrt((double)(dx * dx + dy * dy));
         if (distance < 90.0F && this.presence > 0.0F) {
            float push = 1.0F - distance / 90.0F;
            float factor = push * push * 28.0F * this.presence / Math.max(distance, 1.0F);
            x += dx * factor;
            y += dy * factor;
         }

         float edge = Math.min(1.0F, Math.min((float)area.ey() - y, y - (float)area.y) / ((float)area.h * 0.2F));
         if (!(edge <= 0.0F)) {
            float twinkle = 0.6F + 0.4F * (float)Math.sin((double)(time * (1.0F + 2.0F * hash(i, 6))) + (double)hash(i, 7) * Math.PI * 2.0);
            int size = hash(i, 8) < 0.3F ? 2 : 1;
            int color = Colors.setA(Colors.lerp(-1, accent, hash(i, 9)), 0.55F * edge * twinkle);
            int px = (int)x;
            int py = (int)y;
            context.batcher.box((float)px, (float)py, (float)(px + size), (float)(py + size), color);
         }
      }
   }

   private int turnHue(int color, float degrees) {
      if (degrees == 0.0F) {
         return color;
      } else {
         this.oklab.set(color);
         double angle = Math.toRadians((double)degrees);
         float a = this.oklab.a;
         float b = this.oklab.b;
         this.oklab.a = (float)((double)a * Math.cos(angle) - (double)b * Math.sin(angle));
         this.oklab.b = (float)((double)a * Math.sin(angle) + (double)b * Math.cos(angle));
         return this.oklab.toRGB() & 16777215;
      }
   }

   private static float hash(int index, int trait) {
      int n = index * 374761393 + trait * 668265263;
      n = (n ^ n >>> 13) * 1274126177;
      n ^= n >>> 16;
      return (float)(n & 16777215) / 1.6777216E7F;
   }
}

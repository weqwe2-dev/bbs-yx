package mchorse.bbs_mod.ui.utils.renderers;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.keys.KeyCodes;
import mchorse.bbs_mod.utils.interps.Interpolations;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_327;

@Environment(EnvType.CLIENT)
public class InputRenderer {
   public static final int MOUSE_WIDTH = 14;
   public static final int MOUSE_HEIGHT = 18;
   private static boolean disabledForFrame = false;
   private List<InputRenderer.PressedKey> pressedKeys = new ArrayList<>();
   private float lastQX = 1.0F;
   private float lastQY = 0.0F;
   private float currentQX = 0.0F;
   private float currentQY = 1.0F;
   private long lastDWheelTime;
   private int lastDWheelScroll;

   public static void disable() {
      disabledForFrame = true;
   }

   public static void renderMouseButtons(Batcher2D batcher, int x, int y, int scroll, boolean left, boolean right, boolean middle, boolean isScrolling) {
      batcher.icon(Icons.MOUSE_BODY, (float)(x - 1), (float)y);
      if (left) {
         batcher.icon(Icons.MOUSE_LMB, (float)x, (float)(y + 1));
      }

      if (right) {
         batcher.icon(Icons.MOUSE_RMB, (float)(x + 6), (float)(y + 1));
      }

      if (middle || isScrolling) {
         int offset = 0;
         y++;
         if (isScrolling) {
            offset = scroll < 0 ? 1 : -1;
         }

         batcher.box((float)(x + 4), (float)y, (float)(x + 8), (float)(y + 6), 536870912);
         batcher.box((float)(x + 5), (float)(y + 1 + offset), (float)(x + 7), (float)(y + 5 + offset), -12303292);
         batcher.box((float)(x + 5), (float)(y + 4 + offset), (float)(x + 7), (float)(y + 5 + offset), -13421773);
      }
   }

   public static void renderMouseWheel(Batcher2D batcher, int x, int y, int scroll, long current) {
      int color = BBSSettings.primaryColor.get();
      batcher.dropShadow(x, y, x + 4, y + 16, 2, -2013265920 | color, color);
      batcher.box((float)x, (float)y, (float)(x + 4), (float)(y + 16), -15658735);
      batcher.box((float)(x + 1), (float)y, (float)(x + 3), (float)(y + 15), -14013910);
      int offset = (int)(current % 1000L / 50L % 4L);
      if (scroll >= 0) {
         offset = 3 - offset;
      }

      for (int i = 0; i < 4; i++) {
         batcher.box((float)x, (float)(y + offset), (float)(x + 4), (float)(y + offset + 1), -2007673515);
         y += 4;
      }
   }

   public void render(UIBaseMenu menu, int mouseX, int mouseY) {
      if (disabledForFrame) {
         disabledForFrame = false;
      } else {
         if (!menu.isPointerHidden()) {
            this.renderMouse(menu.context.batcher, mouseX, mouseY);
         }

         if (BBSSettings.enableKeystrokeRendering.get()) {
            this.renderKeys(menu, mouseX, mouseY);
         }
      }
   }

   private void renderMouse(Batcher2D batcher, int x, int y) {
      if (BBSSettings.enableCursorRendering.get()) {
         batcher.icon(Icons.CURSOR, (float)x, (float)y);
      }

      if (BBSSettings.enableMouseButtonRendering.get()) {
         boolean left = Window.isMouseButtonPressed(0);
         boolean right = Window.isMouseButtonPressed(1);
         boolean middle = Window.isMouseButtonPressed(2);
         int scroll = Window.getVerticalScroll();
         long current = System.currentTimeMillis();
         boolean isScrolling = scroll != 0 || current - this.lastDWheelTime < 500L;
         if (scroll != 0) {
            this.lastDWheelTime = current;
            this.lastDWheelScroll = scroll;
         }

         if (scroll == 0 && isScrolling) {
            scroll = this.lastDWheelScroll;
         }

         x += 16;
         y += 2;
         if (left || right || middle || isScrolling) {
            renderMouseButtons(batcher, x, y, scroll, left, right, middle, isScrolling);
         }

         if (isScrolling) {
            x += 16;
            renderMouseWheel(batcher, x, y, scroll, current);
         }
      }
   }

   private void renderKeys(UIBaseMenu menu, int mouseX, int mouseY) {
      float lqx = (float)Math.round((float)mouseX / (float)menu.width);
      float lqy = (float)Math.round((float)mouseY / (float)menu.height);
      int mode = BBSSettings.keystrokeMode.get();
      if (lqx == this.currentQX && lqy == this.currentQY) {
         this.currentQX = this.lastQX;
         this.currentQY = this.lastQY;
      }

      if (mode == 1) {
         this.currentQX = 0.0F;
         this.currentQY = 1.0F;
      } else if (mode == 2) {
         this.currentQX = 1.0F;
         this.currentQY = 1.0F;
      } else if (mode == 3) {
         this.currentQX = 1.0F;
         this.currentQY = 0.0F;
      } else if (mode == 4) {
         this.currentQX = 0.0F;
         this.currentQY = 0.0F;
      }

      float qx = this.currentQX;
      float qy = this.currentQY;
      int fy = qy > 0.5F ? 1 : -1;
      int offset = BBSSettings.keystrokeOffset.get();
      int mx = offset + (int)(qx * (float)(menu.width - offset * 2));
      int my = offset + (int)(qy * (float)(menu.height - 20 - offset * 2));
      Iterator<InputRenderer.PressedKey> it = this.pressedKeys.iterator();

      while (it.hasNext()) {
         InputRenderer.PressedKey key = it.next();
         if (key.hasExpired()) {
            it.remove();
         } else {
            int x = mx + (qx < 0.5F ? key.x : -(key.x + key.width + 16));
            int y = my + (int)(Interpolations.EXP_INOUT.interpolate(0.0F, 1.0F, key.getFactor()) * 50.0F * (float)fy);
            int fw = 16 + key.width;
            Batcher2D batcher = menu.context.batcher;
            batcher.icon(Icons.KEY_CAP_LEFT, (float)x, (float)y);
            batcher.iconArea(Icons.KEY_CAP_REPEATABLE, (float)(x + 4), (float)y, (float)(fw - 8), 20.0F);
            batcher.icon(Icons.KEY_CAP_RIGHT, (float)(x + fw), (float)y, 1.0F, 0.0F);
            batcher.text(key.getLabel(), (float)(x + 8), (float)(y + 5), -16777216);
         }
      }

      this.lastQX = lqx;
      this.lastQY = lqy;
   }

   public void keyPressed(UIContext context, int key) {
      if (key >= 0 && context != null) {
         InputRenderer.PressedKey last = null;
         int offset = -1000;

         for (InputRenderer.PressedKey pressed : this.pressedKeys) {
            if (pressed.key == key) {
               offset = pressed.increment(Batcher2D.getDefaultTextRenderer());
            } else if (offset != -1000) {
               pressed.x += offset;
            }

            last = pressed;
         }

         if (offset == -1000) {
            offset = BBSSettings.keystrokeOffset.get();
            int x = last == null ? 0 : last.x + last.width + 18;
            InputRenderer.PressedKey newKey = new InputRenderer.PressedKey(key, x);
            newKey.setupName(class_310.method_1551().field_1772);
            if (newKey.x + newKey.width + offset > context.menu.width - offset * 2) {
               newKey.x = 0;
            }

            this.pressedKeys.add(newKey);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static class PressedKey {
      public static int INDEX = 0;
      public int key;
      public long time;
      public int x;
      public String name;
      public int width;
      public int i;
      public int times = 1;

      public PressedKey(int key, int x) {
         this.key = key;
         this.time = System.currentTimeMillis();
         this.x = x;
         this.i = INDEX++;
      }

      public void setupName(class_327 font) {
         this.name = KeyCodes.getName(this.key);
         this.width = font.method_1727(this.name) - 1;
      }

      public float getFactor() {
         return (float)(System.currentTimeMillis() - this.time - 500L) / 1000.0F;
      }

      public boolean hasExpired() {
         if (Window.isKeyPressed(this.key)) {
            this.time = System.currentTimeMillis();
         }

         return System.currentTimeMillis() - this.time > 1500L;
      }

      public String getLabel() {
         return this.times > 1 ? this.name + " (" + this.times + ")" : this.name;
      }

      public int increment(FontRenderer font) {
         int lastWidth = this.width;
         this.times++;
         this.width = font.getWidth(this.getLabel());
         return this.width - lastWidth;
      }
   }
}

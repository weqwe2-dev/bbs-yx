package mchorse.bbs_mod.ui.film;

import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.utils.keys.KeyAction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class FilmEditorUserActivity {
   private static final long AFK_IDLE_MS = 120000L;
   private int lastMouseX = Integer.MIN_VALUE;
   private int lastMouseY = Integer.MIN_VALUE;
   private long lastActivityMs;

   public void reset() {
      this.lastMouseX = Integer.MIN_VALUE;
      this.lastMouseY = Integer.MIN_VALUE;
      this.lastActivityMs = 0L;
   }

   public void onFilmOpened() {
      this.lastMouseX = Integer.MIN_VALUE;
      this.lastMouseY = Integer.MIN_VALUE;
      this.lastActivityMs = System.currentTimeMillis();
   }

   public boolean shouldAccumulateActiveTime(class_310 mc, UIContext context, long nowMs) {
      if (mc.method_1569() && !mc.method_1493()) {
         if (this.detectActivity(mc, context)) {
            this.lastActivityMs = nowMs;
         }

         return nowMs - this.lastActivityMs < 120000L;
      } else {
         return false;
      }
   }

   private boolean detectActivity(class_310 mc, UIContext context) {
      if (context.mouseX != this.lastMouseX || context.mouseY != this.lastMouseY) {
         this.lastMouseX = context.mouseX;
         this.lastMouseY = context.mouseY;
         return true;
      } else if (context.mouseWheel == 0.0 && context.mouseWheelHorizontal == 0.0) {
         long handle = mc.method_22683().method_4490();

         for (int b = 0; b <= 7; b++) {
            if (GLFW.glfwGetMouseButton(handle, b) == 1) {
               return true;
            }
         }

         if (context.getKeyAction() != KeyAction.RELEASED && context.getKeyCode() != -1) {
            return true;
         } else {
            for (int key = 32; key <= 348; key++) {
               if (key != -1) {
                  try {
                     if (class_3675.method_15987(handle, key)) {
                        return true;
                     }
                  } catch (IndexOutOfBoundsException var7) {
                     break;
                  }
               }
            }

            return false;
         }
      } else {
         return true;
      }
   }
}

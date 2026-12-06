package mchorse.bbs_mod.ui.film.controller;

import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_312;
import org.joml.Vector2f;
import org.joml.Vector2i;

@Environment(EnvType.CLIENT)
public class ActorMouseControl {
   private static final float STICK_SENSITIVITY = 100.0F;
   private static final String POINTER = "actor";
   private static final int MODES = 6;
   private int mode;
   private final Vector2f stick = new Vector2f();
   private final Vector2i lastMouse = new Vector2i();

   public int getMode() {
      return this.mode % 6;
   }

   public boolean isLookMode() {
      return this.getMode() == 0;
   }

   public Vector2f getStick() {
      return this.stick;
   }

   public void setMode(int mode, IEntity controlled) {
      this.mode = mode;
      if (controlled != null) {
         int index = this.getMode() - 1;
         if (index >= 0) {
            float[] variables = controlled.getExtraVariables();
            this.stick.set(variables[index * 2 + 1], variables[index * 2]);
         }
      }
   }

   public void applyTo(IEntity controlled) {
      if (!this.isLookMode() && controlled != null) {
         int index = this.getMode() - 1;
         float[] extraVariables = controlled.getExtraVariables();
         extraVariables[index * 2] = this.stick.y;
         extraVariables[index * 2 + 1] = this.stick.x;
      }
   }

   public void trackCursor(boolean driving, boolean onModdedServer) {
      class_312 mouse = class_310.method_1551().field_1729;
      int x = (int)mouse.method_1603();
      int y = (int)mouse.method_1604();
      if (driving) {
         if (this.isLookMode() && onModdedServer) {
            float cursorDeltaX = (float)(x - this.lastMouse.x) / 2.0F;
            float cursorDeltaY = (float)(y - this.lastMouse.y) / 2.0F;
            class_310.method_1551().field_1724.method_5872((double)cursorDeltaX, (double)cursorDeltaY);
         } else {
            float xx = (float)(y - this.lastMouse.y) / 100.0F;
            float yy = (float)(x - this.lastMouse.x) / 100.0F;
            this.stick.add(xx, yy);
            this.stick.x = MathUtils.clamp(this.stick.x, -1.0F, 1.0F);
            this.stick.y = MathUtils.clamp(this.stick.y, -1.0F, 1.0F);
         }
      }

      this.lastMouse.set(x, y);
   }

   public static void togglePointer(boolean disable) {
      Window.setCursorHidden("actor", disable);
   }
}

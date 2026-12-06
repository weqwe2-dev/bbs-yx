package mchorse.bbs_mod.mixin.client;

import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_743;
import net.minecraft.class_3675.class_306;
import net.minecraft.class_3675.class_307;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_743.class})
public class KeyboardInputMixin {
   private static float getMovementMultiplier(boolean positive, boolean negative) {
      return positive == negative ? 0.0F : (positive ? 1.0F : -1.0F);
   }

   private static boolean isBoundKeyDown(class_304 binding) {
      class_306 key = KeyBindingHelper.getBoundKeyOf(binding);
      if (key.method_1444() == -1) {
         return false;
      } else {
         return key.method_1442() == class_307.field_1672
            ? GLFW.glfwGetMouseButton(Window.getWindow(), key.method_1444()) == 1
            : key.method_1442() == class_307.field_1668 && Window.isKeyPressed(key.method_1444());
      }
   }

   @Inject(
      method = {"method_3129"},
      at = {@At("RETURN")}
   )
   public void onTick(boolean slowDown, float slowDownFactor, CallbackInfo info) {
      if (!(UIScreen.getCurrentMenu() instanceof UIDashboard dashboard) || !(dashboard.getPanels().panel instanceof UIFilmPanel filmPanel)) {
         return;
      }

      if (filmPanel.getController().canControl()) {
         class_743 input = (class_743)this;
         class_315 options = class_310.method_1551().field_1690;
         input.field_3910 = isBoundKeyDown(options.field_1894);
         input.field_3909 = isBoundKeyDown(options.field_1881);
         input.field_3908 = isBoundKeyDown(options.field_1913);
         input.field_3906 = isBoundKeyDown(options.field_1849);
         input.field_3905 = getMovementMultiplier(input.field_3910, input.field_3909);
         input.field_3907 = getMovementMultiplier(input.field_3908, input.field_3906);
         input.field_3904 = isBoundKeyDown(options.field_1903);
         input.field_3903 = isBoundKeyDown(options.field_1832);
         options.field_1867.method_23481(isBoundKeyDown(options.field_1867));
         if (slowDown) {
            input.field_3907 *= slowDownFactor;
            input.field_3905 *= slowDownFactor;
         }
      }
   }
}

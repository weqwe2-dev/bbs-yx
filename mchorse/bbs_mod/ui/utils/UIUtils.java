package mchorse.bbs_mod.ui.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.utils.OS;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1109;
import net.minecraft.class_310;
import net.minecraft.class_3417;
import org.lwjgl.opengl.GL30;

@Environment(EnvType.CLIENT)
public class UIUtils {
   public static boolean openWebLink(String address) {
      if (OS.CURRENT == OS.WINDOWS) {
         return runSysCommand("rundll32", "url.dll,FileProtocolHandler", address);
      } else {
         return OS.CURRENT == OS.MACOS
            ? runSysCommand("open", address)
            : runSysCommand("kde-open", address) || runSysCommand("gnome-open", address) || runSysCommand("xdg-open", address);
      }
   }

   public static boolean openFolder(File folder) {
      try {
         String path = folder.getAbsolutePath();
         if (OS.CURRENT == OS.WINDOWS) {
            return runSysCommand("explorer", path);
         } else {
            return OS.CURRENT == OS.MACOS
               ? runSysCommand("open", path)
               : runSysCommand("kde-open", path) || runSysCommand("gnome-open", path) || runSysCommand("xdg-open", path);
         }
      } catch (Exception var2) {
         var2.printStackTrace();
         return false;
      }
   }

   private static boolean runSysCommand(String... command) {
      try {
         Process p = Runtime.getRuntime().exec(command);
         if (p == null) {
            return false;
         } else {
            try {
               return p.exitValue() == 0;
            } catch (IllegalThreadStateException var3) {
               return true;
            }
         }
      } catch (IOException var4) {
         var4.printStackTrace();
         return false;
      }
   }

   public static int[] viewportArea(Area area) {
      class_310 mc = class_310.method_1551();
      float scale = (float)mc.method_22683().method_4495();
      int vx = Math.round((float)area.x * scale);
      int vy = Math.round((float)mc.method_22683().method_4506() - (float)(area.y + area.h) * scale);
      int vw = Math.round((float)area.w * scale);
      int vh = Math.round((float)area.h * scale);
      RenderSystem.viewport(vx, vy, vw, vh);
      return new int[]{vx, vy, vw, vh};
   }

   public static int[] currentViewport() {
      int[] viewport = new int[4];
      GL30.glGetIntegerv(2978, viewport);
      return viewport;
   }

   public static void restoreViewport(int[] viewport) {
      if (viewport != null) {
         RenderSystem.viewport(viewport[0], viewport[1], viewport[2], viewport[3]);
      }
   }

   public static void setEnabledDeep(UIElement container, boolean enabled) {
      for (UIElement element : container.getChildren(UIElement.class, new ArrayList<>(), false)) {
         element.setEnabled(enabled);
      }
   }

   public static void playClick() {
      playClick(1.0F);
   }

   public static void playClick(float pitch) {
      if (BBSSettings.clickSound.get()) {
         class_310.method_1551().method_1483().method_4873(class_1109.method_4758(BBSMod.CLICK, pitch));
      } else {
         class_310.method_1551().method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, pitch));
      }
   }
}

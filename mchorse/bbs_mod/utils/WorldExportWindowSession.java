package mchorse.bbs_mod.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class WorldExportWindowSession {
   private WorldExportWindowSession.WindowSnapshot snapshot;
   private boolean changed;

   public void begin(int width, int height) {
      class_1041 window = class_310.method_1551().method_22683();
      long handle = window.method_4490();
      if (this.snapshot == null) {
         this.snapshot = WorldExportWindowSession.WindowSnapshot.capture(window, handle);
         this.changed = false;
      }

      if (!this.snapshot.fullscreen) {
         if (this.snapshot.maximized) {
            GLFW.glfwRestoreWindow(handle);
         }

         if (window.method_4480() != width || window.method_4507() != height) {
            window.method_36813(width, height);
         }

         this.restoreOriginalPosition(handle);
         this.changed = this.snapshot.maximized || this.snapshot.width != width || this.snapshot.height != height;
      }
   }

   public void restore() {
      if (this.snapshot != null) {
         class_1041 window = class_310.method_1551().method_22683();
         long handle = window.method_4490();
         if (!this.snapshot.fullscreen && this.changed) {
            int width = Math.max(this.snapshot.width, 2);
            int height = Math.max(this.snapshot.height, 2);
            if (window.method_4480() != width || window.method_4507() != height) {
               window.method_36813(width, height);
            }

            this.restoreOriginalPosition(handle);
            if (this.snapshot.maximized) {
               GLFW.glfwMaximizeWindow(handle);
            }
         }

         this.clear();
      }
   }

   public void clear() {
      this.snapshot = null;
      this.changed = false;
   }

   private void restoreOriginalPosition(long handle) {
      WorldExportWindowSession.Position position = WorldExportWindowSession.Position.capture(handle);
      if (position.x != this.snapshot.x || position.y != this.snapshot.y) {
         GLFW.glfwSetWindowPos(handle, this.snapshot.x, this.snapshot.y);
      }
   }

   @Environment(EnvType.CLIENT)
   private static class Position {
      private final int x;
      private final int y;

      private Position(int x, int y) {
         this.x = x;
         this.y = y;
      }

      private static WorldExportWindowSession.Position capture(long handle) {
         int[] x = new int[1];
         int[] y = new int[1];
         GLFW.glfwGetWindowPos(handle, x, y);
         return new WorldExportWindowSession.Position(x[0], y[0]);
      }
   }

   @Environment(EnvType.CLIENT)
   private static class WindowSnapshot {
      private final int width;
      private final int height;
      private final int x;
      private final int y;
      private final boolean maximized;
      private final boolean fullscreen;

      private WindowSnapshot(int width, int height, int x, int y, boolean maximized, boolean fullscreen) {
         this.width = width;
         this.height = height;
         this.x = x;
         this.y = y;
         this.maximized = maximized;
         this.fullscreen = fullscreen;
      }

      private static WorldExportWindowSession.WindowSnapshot capture(class_1041 window, long handle) {
         WorldExportWindowSession.Position position = WorldExportWindowSession.Position.capture(handle);
         boolean maximized = GLFW.glfwGetWindowAttrib(handle, 131080) == 1;
         boolean fullscreen = GLFW.glfwGetWindowMonitor(handle) != 0L;
         return new WorldExportWindowSession.WindowSnapshot(window.method_4480(), window.method_4507(), position.x, position.y, maximized, fullscreen);
      }
   }
}

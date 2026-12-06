package mchorse.bbs_mod.graphics.window;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import mchorse.bbs_mod.data.DataToString;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class Window {
   private static int verticalScroll;
   private static long lastScroll;
   private static final Map<Integer, Long> standardCursors = new HashMap<>();
   private static int currentCursorShape = -1;
   private static final GLFWErrorCallback clipboardErrorPrint = GLFWErrorCallback.createPrint(System.err);
   private static final GLFWErrorCallback clipboardErrorCallback = GLFWErrorCallback.create((error, description) -> {
      if (error != 65545) {
         clipboardErrorPrint.invoke(error, description);
      }
   });
   private static final Set<Object> cursorHolders = new HashSet<>();

   public static long getWindow() {
      return class_310.method_1551().method_22683().method_4490();
   }

   public static void setVerticalScroll(int scroll) {
      verticalScroll = scroll;
      lastScroll = System.currentTimeMillis();
   }

   public static int getVerticalScroll() {
      return lastScroll + 5L < System.currentTimeMillis() ? 0 : verticalScroll;
   }

   public static boolean isMouseButtonPressed(int mouse) {
      return GLFW.glfwGetMouseButton(getWindow(), mouse) == 1;
   }

   public static boolean isCtrlPressed() {
      return class_437.method_25441();
   }

   public static boolean isShiftPressed() {
      return class_437.method_25442();
   }

   public static boolean isAltPressed() {
      return class_437.method_25443();
   }

   public static boolean isKeyPressed(int key) {
      return class_3675.method_15987(getWindow(), key);
   }

   public static String getClipboard() {
      GLFWErrorCallback previous = GLFW.glfwSetErrorCallback(clipboardErrorCallback);

      try {
         String string = GLFW.glfwGetClipboardString(getWindow());
         return string == null ? "" : string;
      } catch (Exception var6) {
      } finally {
         GLFW.glfwSetErrorCallback(previous);
      }

      return "";
   }

   public static MapType getClipboardMap() {
      return DataToString.mapFromString(getClipboard());
   }

   public static MapType getClipboardMap(String verificationKey) {
      MapType data = DataToString.mapFromString(getClipboard());
      return data != null && data.getBool(verificationKey) ? data : null;
   }

   public static ListType getClipboardList() {
      return DataToString.listFromString(getClipboard());
   }

   public static void setClipboard(String string) {
      if (string.length() > 1024) {
         byte[] bytes = string.getBytes(StandardCharsets.UTF_8);
         ByteBuffer buffer = MemoryUtil.memAlloc(bytes.length + 1);
         buffer.put(bytes);
         buffer.put((byte)0);
         buffer.flip();
         GLFW.glfwSetClipboardString(getWindow(), buffer);
         MemoryUtil.memFree(buffer);
      } else {
         GLFW.glfwSetClipboardString(getWindow(), string);
      }
   }

   public static void setClipboard(BaseType data) {
      if (data != null) {
         setClipboard(DataToString.toString(data, true));
      }
   }

   public static void setClipboard(MapType data, String verificationKey) {
      if (data != null) {
         data.putBool(verificationKey, true);
      }

      setClipboard(data);
   }

   public static void moveCursor(int x, int y) {
      GLFW.glfwSetCursorPos(getWindow(), (double)x, (double)y);
   }

   public static void setCursorHidden(Object holder, boolean hidden) {
      if (hidden) {
         cursorHolders.add(holder);
      } else {
         cursorHolders.remove(holder);
      }

      boolean hide = !cursorHolders.isEmpty();
      if (hide || class_310.method_1551().field_1755 != null) {
         long window = getWindow();
         int mode = hide ? 212995 : 212993;
         if (GLFW.glfwGetInputMode(window, 208897) != mode) {
            GLFW.glfwSetInputMode(window, 208897, mode);
         }
      }
   }

   public static void setStandardCursor(int shape) {
      long window = getWindow();
      if (GLFW.glfwGetInputMode(window, 208897) == 212995) {
         currentCursorShape = -1;
      } else if (currentCursorShape != shape) {
         long cursor = standardCursors.computeIfAbsent(shape, GLFW::glfwCreateStandardCursor);
         GLFW.glfwSetCursor(window, cursor);
         currentCursorShape = shape;
      }
   }

   public static void resetCursor() {
      setStandardCursor(221185);
   }
}

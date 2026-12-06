package mchorse.bbs_mod.forms.renderers.utils;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mchorse.bbs_mod.client.BBSRendering;
import mchorse.bbs_mod.forms.forms.BodyPart;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.FramebufferForm;
import mchorse.bbs_mod.forms.renderers.FormRenderingContext;
import mchorse.bbs_mod.graphics.Framebuffer;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.utils.Quad;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_5944;
import net.minecraft.class_8251;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class FramebufferDebug {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final long PERIOD = 1000L;
   private static final Object MISSING = new Object();
   public static boolean ENABLED = false;
   public static boolean logging;
   private static long last;
   private static int frame;
   private static int sequence;
   private static int depth;
   private static final String[] labels = new String[16];
   private static final Map<String, Object> handles = new HashMap<>();

   public static void newFrame() {
      long now = System.currentTimeMillis();
      frame++;
      sequence = 0;
      logging = ENABLED && now - last >= 1000L;
      if (logging) {
         class_310 mc = class_310.method_1551();
         last = now;
         LOGGER.info(
            "[BBS FB] ===== frame {} ===== pack={} fabulous={} mainFbo={} window={}x{}",
            new Object[]{
               frame,
               staticCall("net.irisshaders.iris.Iris", "getCurrentPackName"),
               class_310.method_29611(),
               mc.method_1522().field_1476,
               mc.method_22683().method_4489(),
               mc.method_22683().method_4506()
            }
         );
      }
   }

   public static boolean beginRender(FramebufferForm form, FormRenderingContext context, Framebuffer framebuffer) {
      depth++;
      if (logging && depth < labels.length) {
         sequence++;
         Texture main = framebuffer.getMainTexture();
         String pass = context.isPicking()
            ? "PICK"
            : (BBSRendering.isIrisShadowPass() ? "SHADOW" : (context.ui ? "UI" : (irisHand() ? "HAND" : (BBSRendering.isRenderingWorld() ? "WORLD" : "OTHER"))));
         List<BodyPart> parts = form.parts.getAllTyped();
         StringBuilder inside = new StringBuilder();

         for (BodyPart part : parts) {
            Form nested = part.getForm();
            inside.append(inside.length() == 0 ? "" : ",").append(nested == null ? "null" : nested.getClass().getSimpleName());
         }

         labels[depth] = "f" + frame + " #" + sequence + " " + pass + " depth=" + depth + " form@" + Integer.toHexString(System.identityHashCode(form));
         log(
            "begin",
            main.width
               + "x"
               + main.height
               + " scale="
               + form.scale.get()
               + " parts="
               + parts.size()
               + "["
               + inside
               + "] fboId="
               + framebuffer.id
               + " texId="
               + main.id
               + " light="
               + context.light
               + " overlay="
               + context.overlay
               + " color="
               + Integer.toHexString(context.color)
               + " shaderShadow="
               + form.shaderShadow.get()
         );
         return true;
      } else {
         return false;
      }
   }

   public static void endRender() {
      depth--;
   }

   public static boolean inside() {
      return logging && depth > 0;
   }

   public static String bindings() {
      return framebuffers() + " | " + program() + " | " + iris();
   }

   public static void readViewport(String tag) {
      if (logging) {
         int[] viewport = new int[4];
         GL11.glGetIntegerv(2978, viewport);
         readPixels(tag, GL30.glGetInteger(36010), viewport[2], viewport[3]);
      }
   }

   public static void log(String tag, String line) {
      LOGGER.info("[BBS FB] {} | {}: {}", new Object[]{depth < labels.length && labels[depth] != null ? labels[depth] : "?", tag, line});
   }

   public static void state(String tag, FormRenderingContext context) {
      if (logging) {
         log(tag, iris());
         log(tag, framebuffers());
         log(tag, program());
         log(tag, glState());
         log(tag, samplers());
         log(tag, matrices(context));
         log(tag, lights());
      }
   }

   public static void clearState(String tag) {
      if (logging) {
         float[] clearColor = new float[4];
         GL11.glGetFloatv(3106, clearColor);
         log(
            tag,
            "colorMask="
               + colorMask()
               + " depthMask="
               + GL11.glGetBoolean(2930)
               + " scissor="
               + GL11.glIsEnabled(3089)
               + " clearColor="
               + clearColor[0]
               + ","
               + clearColor[1]
               + ","
               + clearColor[2]
               + ","
               + clearColor[3]
               + " depthColorLocked="
               + staticCall("net.irisshaders.iris.gl.blending.DepthColorStorage", "isDepthColorLocked")
               + " "
               + framebuffers()
         );
      }
   }

   public static boolean irisHand() {
      return Boolean.TRUE.equals(instanceCall(handRenderer(), "isActive"));
   }

   private static Object handRenderer() {
      return staticField("net.irisshaders.iris.pathways.HandRenderer", "INSTANCE");
   }

   public static String iris() {
      Object pipeline = pipeline();
      Object hand = handRenderer();
      return "irisPack="
         + BBSRendering.isIrisShadersEnabled()
         + " shadingThisDraw="
         + BBSRendering.isIrisWorldShadersEnabled()
         + " renderingWorld="
         + BBSRendering.isRenderingWorld()
         + " irisShadowPass="
         + BBSRendering.isIrisShadowPass()
         + " pipeline="
         + (pipeline == null ? "null" : pipeline.getClass().getSimpleName())
         + " isMainBound="
         + instanceField(pipeline, "isMainBound")
         + " isRenderingWorld="
         + instanceField(pipeline, "isRenderingWorld")
         + " shouldOverride="
         + instanceCall(pipeline, "shouldOverrideShaders")
         + " shadowACTIVE="
         + staticField("net.irisshaders.iris.shadows.ShadowRenderer", "ACTIVE")
         + " irisHand="
         + instanceCall(hand, "isActive")
         + " irisHandSolid="
         + instanceCall(hand, "isRenderingSolid")
         + " depthColorLocked="
         + staticCall("net.irisshaders.iris.gl.blending.DepthColorStorage", "isDepthColorLocked")
         + " blendLocked="
         + staticCall("net.irisshaders.iris.gl.blending.BlendModeStorage", "isBlendLocked")
         + " isRenderingLevel="
         + staticField("net.irisshaders.iris.vertices.ImmediateState", "isRenderingLevel")
         + " extendedVertexFormat="
         + staticField("net.irisshaders.iris.vertices.ImmediateState", "renderWithExtendedVertexFormat");
   }

   public static String framebuffers() {
      int draw;
      int read;
      Object cachedDraw;
      Object cachedRead;
      boolean var10000;
      label27: {
         draw = GL30.glGetInteger(36006);
         read = GL30.glGetInteger(36010);
         cachedDraw = staticField(GlStateManager.class, "iris$drawFramebuffer");
         cachedRead = staticField(GlStateManager.class, "iris$readFramebuffer");
         if (cachedDraw instanceof Integer d && d != draw || cachedRead instanceof Integer r && r != read) {
            var10000 = true;
            break label27;
         }

         var10000 = false;
      }

      boolean mismatch = var10000;
      return "fbo real draw=" + draw + " read=" + read + " irisCache draw=" + cachedDraw + " read=" + cachedRead + (mismatch ? " !!FBO-CACHE-MISMATCH" : "");
   }

   public static String program() {
      int current;
      Object cached;
      class_5944 shader;
      boolean var10000;
      label22: {
         current = GL11.glGetInteger(35725);
         cached = staticField(GlStateManager.class, "iris$program");
         shader = RenderSystem.getShader();
         if (cached instanceof Integer c && c != current) {
            var10000 = true;
            break label22;
         }

         var10000 = false;
      }

      boolean mismatch = var10000;
      return "program real="
         + current
         + " irisCache="
         + cached
         + (mismatch ? " !!PROGRAM-CACHE-MISMATCH" : "")
         + " renderSystemShader="
         + (shader == null ? "null" : shader.method_35787() + "#" + shader.method_1270());
   }

   public static String glState() {
      int[] viewport = new int[4];
      int[] scissor = new int[4];
      GL11.glGetIntegerv(2978, viewport);
      GL11.glGetIntegerv(3088, scissor);
      return "colorMask="
         + colorMask()
         + " depthMask="
         + GL11.glGetBoolean(2930)
         + " depth="
         + GL11.glIsEnabled(2929)
         + "/"
         + name(GL11.glGetInteger(2932))
         + " blend="
         + GL11.glIsEnabled(3042)
         + "/"
         + name(GL11.glGetInteger(32969))
         + ","
         + name(GL11.glGetInteger(32968))
         + "/"
         + name(GL11.glGetInteger(32971))
         + ","
         + name(GL11.glGetInteger(32970))
         + " cull="
         + GL11.glIsEnabled(2884)
         + "/"
         + name(GL11.glGetInteger(2885))
         + " frontFace="
         + name(GL11.glGetInteger(2886))
         + " scissor="
         + GL11.glIsEnabled(3089)
         + "["
         + scissor[0]
         + ","
         + scissor[1]
         + ","
         + scissor[2]
         + ","
         + scissor[3]
         + "] viewport=["
         + viewport[0]
         + ","
         + viewport[1]
         + ","
         + viewport[2]
         + ","
         + viewport[3]
         + "]";
   }

   public static String samplers() {
      int active = GL11.glGetInteger(34016);
      StringBuilder builder = new StringBuilder("activeUnit=" + (active - 33984));

      for (int i = 0; i < 4; i++) {
         GL13.glActiveTexture(33984 + i);
         int real = GL11.glGetInteger(32873);
         int expected = RenderSystem.getShaderTexture(i);
         builder.append(" u").append(i).append("=").append(real).append("/rs").append(expected);
         if (i < 3 && real != expected) {
            builder.append("!!");
         }
      }

      GL13.glActiveTexture(active);
      return builder.toString();
   }

   public static String matrices(FormRenderingContext context) {
      Matrix4f stack = context.stack.method_23760().method_23761();
      Matrix4f applied = RenderSystem.getModelViewMatrix();
      Matrix4f top = RenderSystem.getModelViewStack();
      Matrix4f projection = RenderSystem.getProjectionMatrix();
      class_8251 sorter = RenderSystem.getVertexSorting();
      boolean identity = applied.equals(new Matrix4f(), 1.0E-5F);
      boolean stale = !applied.equals(top, 1.0E-5F);
      return "stack t="
         + translation(stack)
         + " s="
         + scale(stack)
         + " modelView t="
         + translation(applied)
         + " s="
         + scale(applied)
         + " identity="
         + identity
         + (stale ? " !!APPLIED!=STACK-TOP" : "")
         + " projection="
         + (Math.abs(projection.m23() + 1.0F) < 1.0E-4F ? "PERSPECTIVE" : "ORTHO")
         + " m00="
         + projection.m00()
         + " m11="
         + projection.m11()
         + " m22="
         + projection.m22()
         + " m32="
         + projection.m32()
         + " sorter="
         + (sorter == class_8251.field_43361 ? "BY_Z" : (sorter == class_8251.field_43360 ? "BY_DISTANCE" : "custom"));
   }

   public static String lights() {
      Vector3f l0 = RenderSystem.shaderLightDirections[0];
      Vector3f l1 = RenderSystem.shaderLightDirections[1];
      float[] modulator = RenderSystem.getShaderColor();
      return "light0="
         + vec(l0)
         + " light1="
         + vec(l1)
         + " colorModulator=["
         + modulator[0]
         + ", "
         + modulator[1]
         + ", "
         + modulator[2]
         + ", "
         + modulator[3]
         + "]";
   }

   public static void quad(String tag, class_4587 matrices, Quad quad) {
      if (logging) {
         Matrix4f mvp = new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix()).mul(matrices.method_23760().method_23761());
         int[] viewport = new int[4];
         GL11.glGetIntegerv(2978, viewport);
         Vector3f[] corners = new Vector3f[]{quad.p1, quad.p2, quad.p3, quad.p4};
         StringBuilder builder = new StringBuilder("viewport=[" + viewport[0] + "," + viewport[1] + "," + viewport[2] + "," + viewport[3] + "]");

         for (int i = 0; i < corners.length; i++) {
            Vector4f p = mvp.transform(new Vector4f(corners[i].x, corners[i].y, corners[i].z, 1.0F));
            builder.append(" p").append(i + 1).append("=");
            if (Math.abs(p.w) < 1.0E-6F) {
               builder.append("w~0!!");
            } else {
               float ndcX = p.x / p.w;
               float ndcY = p.y / p.w;
               float ndcZ = p.z / p.w;
               float px = (float)viewport[0] + (ndcX * 0.5F + 0.5F) * (float)viewport[2];
               float py = (float)viewport[1] + (ndcY * 0.5F + 0.5F) * (float)viewport[3];
               builder.append("ndc(")
                  .append(fmt(ndcX))
                  .append(", ")
                  .append(fmt(ndcY))
                  .append(", ")
                  .append(fmt(ndcZ))
                  .append(")")
                  .append(" px(")
                  .append(Math.round(px))
                  .append(", ")
                  .append(Math.round(py))
                  .append(")")
                  .append(p.w < 0.0F ? " !!BEHIND-CAMERA" : "")
                  .append(!(Math.abs(ndcX) > 1.0F) && !(Math.abs(ndcY) > 1.0F) ? "" : " !!OFF-SCREEN");
            }
         }

         log(tag, builder.toString());
      }
   }

   public static void readBuffer(String tag, Framebuffer framebuffer) {
      if (logging) {
         Texture texture = framebuffer.getMainTexture();
         readPixels(tag, framebuffer.id, texture.width, texture.height);
      }
   }

   private static void readPixels(String tag, int expected, int width, int height) {
      int read = GL30.glGetInteger(36010);
      int x = 0;
      int y = 0;
      if ((long)width * (long)height > 4194304L) {
         x = width / 2 - 1024;
         y = height / 2 - 1024;
         width = 2048;
         height = 2048;
      }

      ByteBuffer pixels = MemoryUtil.memAlloc(width * height * 4);

      try {
         GL11.glPixelStorei(3333, 1);
         GL11.glPixelStorei(3330, 0);
         GL11.glReadPixels(x, y, width, height, 6408, 5121, pixels);
         int covered = 0;
         int minX = width;
         int minY = height;
         int maxX = -1;
         int maxY = -1;
         int br = 0;
         int bg = 0;
         int bb = 0;
         int ba = 0;
         int best = -1;

         for (int py = 0; py < height; py++) {
            for (int px = 0; px < width; px++) {
               int i = (py * width + px) * 4;
               int a = pixels.get(i + 3) & 255;
               if (a != 0) {
                  covered++;
                  minX = Math.min(minX, px);
                  minY = Math.min(minY, py);
                  maxX = Math.max(maxX, px);
                  maxY = Math.max(maxY, py);
                  int r = pixels.get(i) & 255;
                  int g = pixels.get(i + 1) & 255;
                  int b = pixels.get(i + 2) & 255;
                  int sum = r + g + b;
                  if (sum > best) {
                     best = sum;
                     br = r;
                     bg = g;
                     bb = b;
                     ba = a;
                  }
               }
            }
         }

         float coverage = (float)covered * 100.0F / (float)(width * height);
         log(
            tag,
            "readFbo="
               + read
               + " (expected "
               + expected
               + ") size="
               + width
               + "x"
               + height
               + " coverage="
               + String.format("%.2f", coverage)
               + "%"
               + (covered == 0 ? " !!BUFFER-EMPTY" : " bbox=[" + (x + minX) + ".." + (x + maxX) + " x " + (y + minY) + ".." + (y + maxY) + "]")
               + (best < 0 ? "" : " brightest=rgba(" + br + ", " + bg + ", " + bb + ", " + ba + ")")
         );
      } finally {
         MemoryUtil.memFree(pixels);
      }
   }

   public static String shader(class_5944 program) {
      return program == null ? "null" : program.method_35787();
   }

   private static String colorMask() {
      MemoryStack stack = MemoryStack.stackPush();

      String var6;
      try {
         ByteBuffer mask = stack.malloc(4);
         GL11.glGetBooleanv(3107, mask);
         boolean r = mask.get(0) != 0;
         boolean g = mask.get(1) != 0;
         boolean b = mask.get(2) != 0;
         boolean a = mask.get(3) != 0;
         var6 = r + "," + g + "," + b + "," + a + (r && g && b && a ? "" : "!!");
      } catch (Throwable var8) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (stack != null) {
         stack.close();
      }

      return var6;
   }

   private static Object pipeline() {
      Object manager = staticCall("net.irisshaders.iris.Iris", "getPipelineManager");
      return manager != null && !"n/a".equals(manager) ? instanceCall(manager, "getPipelineNullable") : null;
   }

   private static Object staticField(String className, String field) {
      try {
         return staticField(Class.forName(className), field);
      } catch (Throwable var3) {
         return "n/a";
      }
   }

   private static Object staticField(Class<?> type, String field) {
      String key = type.getName() + "." + field;
      Object handle = handles.get(key);
      if (handle == null) {
         try {
            Field f = type.getDeclaredField(field);
            f.setAccessible(true);
            handle = f;
         } catch (Throwable var6) {
            handle = MISSING;
         }

         handles.put(key, handle);
      }

      try {
         return handle == MISSING ? "n/a" : ((Field)handle).get(null);
      } catch (Throwable var5) {
         return "n/a";
      }
   }

   private static Object instanceField(Object target, String field) {
      if (target == null) {
         return "n/a";
      } else {
         Class<?> type = target.getClass();

         while (type != null) {
            try {
               Field f = type.getDeclaredField(field);
               f.setAccessible(true);
               return f.get(target);
            } catch (NoSuchFieldException var4) {
               type = type.getSuperclass();
            } catch (Throwable var5) {
               return "n/a";
            }
         }

         return "n/a";
      }
   }

   private static Object staticCall(String className, String method) {
      try {
         String key = className + "#" + method;
         Object handle = handles.get(key);
         if (handle == null) {
            try {
               handle = Class.forName(className).getMethod(method);
            } catch (Throwable var5) {
               handle = MISSING;
            }

            handles.put(key, handle);
         }

         return handle == MISSING ? "n/a" : ((Method)handle).invoke(null);
      } catch (Throwable var6) {
         return "n/a";
      }
   }

   private static Object instanceCall(Object target, String method) {
      if (target == null) {
         return "n/a";
      } else {
         try {
            return target.getClass().getMethod(method).invoke(target);
         } catch (Throwable var3) {
            return "n/a";
         }
      }
   }

   private static String translation(Matrix4f m) {
      return "(" + fmt(m.m30()) + ", " + fmt(m.m31()) + ", " + fmt(m.m32()) + ")";
   }

   private static String scale(Matrix4f m) {
      float sx = (float)Math.sqrt((double)(m.m00() * m.m00() + m.m01() * m.m01() + m.m02() * m.m02()));
      float sy = (float)Math.sqrt((double)(m.m10() * m.m10() + m.m11() * m.m11() + m.m12() * m.m12()));
      float sz = (float)Math.sqrt((double)(m.m20() * m.m20() + m.m21() * m.m21() + m.m22() * m.m22()));
      return "(" + fmt(sx) + ", " + fmt(sy) + ", " + fmt(sz) + ")";
   }

   private static String fmt(float v) {
      return String.format("%.3f", v);
   }

   private static String vec(Vector3f v) {
      return "(" + fmt(v.x) + ", " + fmt(v.y) + ", " + fmt(v.z) + ")";
   }

   private static String name(int constant) {
      switch (constant) {
         case 0:
            return "ZERO";
         case 1:
            return "ONE";
         case 512:
            return "NEVER";
         case 513:
            return "LESS";
         case 514:
            return "EQUAL";
         case 515:
            return "LEQUAL";
         case 518:
            return "GEQUAL";
         case 519:
            return "ALWAYS";
         case 768:
            return "SRC_COLOR";
         case 769:
            return "1-SRC_COLOR";
         case 770:
            return "SRC_ALPHA";
         case 771:
            return "1-SRC_ALPHA";
         case 772:
            return "DST_ALPHA";
         case 773:
            return "1-DST_ALPHA";
         case 1028:
            return "FRONT";
         case 1029:
            return "BACK";
         case 1032:
            return "FRONT_AND_BACK";
         case 2304:
            return "CW";
         case 2305:
            return "CCW";
         case 9728:
            return "NEAREST";
         case 9729:
            return "LINEAR";
         default:
            return String.valueOf(constant);
      }
   }
}

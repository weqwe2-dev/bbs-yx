package mchorse.bbs_mod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.api.events.ModelBlockEntityUpdateCallback;
import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import mchorse.bbs_mod.camera.clips.CameraClipContext;
import mchorse.bbs_mod.camera.clips.misc.CurveClip;
import mchorse.bbs_mod.camera.controller.CameraWorkCameraController;
import mchorse.bbs_mod.camera.controller.PlayCameraController;
import mchorse.bbs_mod.cubic.model.ModelSetupQueue;
import mchorse.bbs_mod.film.BaseFilmController;
import mchorse.bbs_mod.film.WorldFilmController;
import mchorse.bbs_mod.forms.FormRenderLast;
import mchorse.bbs_mod.forms.renderers.utils.RecolorVertexConsumer;
import mchorse.bbs_mod.forms.renderers.utils.RenderFrame;
import mchorse.bbs_mod.forms.structure.StructureWand;
import mchorse.bbs_mod.graphics.Framebuffer;
import mchorse.bbs_mod.graphics.InverseView;
import mchorse.bbs_mod.graphics.texture.Texture;
import mchorse.bbs_mod.graphics.texture.TextureFormat;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.FrameOverlays;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIBaseMenu;
import mchorse.bbs_mod.ui.framework.UIScreen;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.utils.Gizmo;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Color;
import mchorse.bbs_mod.utils.iris.IrisUtils;
import mchorse.bbs_mod.utils.iris.ShaderCurves;
import mchorse.bbs_mod.utils.profiler.BBSProfiler;
import mchorse.bbs_mod.utils.sodium.SodiumUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.impl.client.rendering.WorldRenderContextImpl;
import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.uniforms.custom.cached.CachedUniform;
import net.minecraft.class_1041;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_6364;
import net.minecraft.class_757;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class BBSRendering {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Set<ModelBlockEntity> capturedModelBlocks = new HashSet<>();
   public static boolean canRender;
   public static boolean renderingWorld;
   public static int lastAction;
   public static final Matrix4f camera = new Matrix4f();
   private static boolean customSize;
   private static boolean iris;
   private static boolean sodium;
   private static boolean optifine;
   private static int width;
   private static int height;
   private static float orthoDistance = -1.0F;
   private static boolean toggleFramebuffer;
   private static class_276 framebuffer;
   private static class_276 clientFramebuffer;
   private static Texture texture;
   private static Framebuffer exportFramebuffer;
   private static Runnable pendingExportResolutionAction;
   private static boolean entityPassRenderLast;

   public static int getMotionBlur() {
      return getMotionBlur((double)BBSSettings.videoFrameRate.get().intValue(), getMotionBlurFactor());
   }

   public static int getMotionBlur(double fps, int target) {
      int i;
      for (i = 0; fps < (double)target; i++) {
         fps *= 2.0;
      }

      return i;
   }

   public static int getMotionBlurFactor() {
      return getMotionBlurFactor(BBSSettings.videoMotionBlur.get());
   }

   public static int getMotionBlurFactor(int integer) {
      return integer == 0 ? 0 : (int)Math.pow(2.0, (double)(6 + integer));
   }

   public static int getVideoWidth() {
      return width == 0 ? BBSSettings.videoWidth.get() : width;
   }

   public static int getVideoHeight() {
      return height == 0 ? BBSSettings.videoHeight.get() : height;
   }

   public static int getVideoFrameRate() {
      int frameRate = BBSSettings.videoFrameRate.get();
      return frameRate * (1 << getMotionBlur((double)frameRate, getMotionBlurFactor()));
   }

   public static File getVideoFolder() {
      File movies = new File(BBSMod.getSettingsFolder().getParentFile(), "movies");
      File exportPath = new File(BBSSettings.videoExportPath.get());
      if (exportPath.isDirectory()) {
         movies = exportPath;
      }

      movies.mkdirs();
      return movies;
   }

   public static boolean canReplaceFramebuffer() {
      return customSize && (renderingWorld || toggleFramebuffer && UIScreen.getCurrentMenu() == null);
   }

   public static boolean isCustomSize() {
      return customSize;
   }

   public static void setCustomSize(boolean customSize) {
      setCustomSize(customSize, 0, 0);
   }

   public static void setCustomSize(boolean customSize, int w, int h) {
      int newWidth = !customSize ? 0 : w;
      int newHeight = !customSize ? 0 : h;
      if (BBSRendering.customSize != customSize || width != newWidth || height != newHeight) {
         LOGGER.info(
            "[BBS film] setCustomSize customSize={} w={} h={} (stored width/height will be {})",
            new Object[]{customSize, w, h, customSize ? w + "/" + h : "0/0"}
         );
         BBSRendering.customSize = customSize;
         width = newWidth;
         height = newHeight;
         if (!customSize) {
            resizeExtraFramebuffers();
         }
      }
   }

   public static Texture getTexture() {
      if (texture == null) {
         texture = new Texture();
         texture.setFormat(TextureFormat.RGB_U8);
         texture.setFilter(9728);
      }

      return texture;
   }

   public static void startTick() {
      capturedModelBlocks.clear();
   }

   public static void setup() {
      iris = FabricLoader.getInstance().isModLoaded("iris");
      sodium = FabricLoader.getInstance().isModLoaded("sodium");
      optifine = FabricLoader.getInstance().isModLoaded("optifabric");
      ModelBlockEntityUpdateCallback.EVENT.register((ModelBlockEntityUpdateCallback)entity -> {
         if (entity.method_10997().method_8608()) {
            capturedModelBlocks.add(entity);
         }
      });
      if (iris) {
         IrisUtils.setup();
      }
   }

   public static class_276 getFramebuffer() {
      return framebuffer;
   }

   public static void setupFramebuffer() {
      class_1041 window = class_310.method_1551().method_22683();
      framebuffer = new class_6364(window.method_4489(), window.method_4506());
   }

   public static void resizeExtraFramebuffers() {
      Set<class_276> buffers = new HashSet<>();
      class_310 mc = class_310.method_1551();
      buffers.add(mc.field_1769.method_22990());
      buffers.add(mc.field_1769.method_29360());
      buffers.add(mc.field_1769.method_29361());
      buffers.add(mc.field_1769.method_29362());
      buffers.add(mc.field_1769.method_29363());
      buffers.add(mc.field_1769.method_29364());

      for (class_276 buffer : buffers) {
         resizeFramebuffer(buffer);
      }
   }

   public static void resizeFramebuffer(class_276 framebuffer) {
      if (framebuffer != null) {
         class_310 mc = class_310.method_1551();
         int w = mc.method_22683().method_4489();
         int h = mc.method_22683().method_4506();
         if (framebuffer.field_1482 != w || framebuffer.field_1481 != h) {
            framebuffer.method_1234(w, h, class_310.field_1703);
         }
      }
   }

   public static void toggleFramebuffer(boolean toggleFramebuffer) {
      if (toggleFramebuffer != BBSRendering.toggleFramebuffer) {
         class_310 mc = class_310.method_1551();
         class_1041 window = mc.method_22683();
         BBSRendering.toggleFramebuffer = toggleFramebuffer;
         if (toggleFramebuffer) {
            int w = mc.method_22683().method_4489();
            int h = mc.method_22683().method_4506();
            resizeExtraFramebuffers();
            if (framebuffer.field_1482 != w || framebuffer.field_1481 != h) {
               framebuffer.method_1234(w, h, class_310.field_1703);
            }

            clientFramebuffer = mc.method_1522();
            reassignFramebuffer(framebuffer);
            framebuffer.method_1235(true);
         } else {
            int drawW = window.method_4489();
            int drawH = window.method_4506();
            reassignFramebuffer(clientFramebuffer);
            mc.method_1522().method_1235(true);
            if (width != 0) {
               boolean var10000;
               label24: {
                  if (UIScreen.getCurrentMenu() instanceof UIDashboard dashboard && dashboard.getPanels().panel instanceof UIFilmPanel) {
                     var10000 = true;
                     break label24;
                  }

                  var10000 = false;
               }

               boolean filmPanelShowing = var10000;
               if (!filmPanelShowing) {
                  framebuffer.method_1237(drawW, drawH);
               }
            }
         }
      }
   }

   private static void reassignFramebuffer(class_276 framebuffer) {
      class_310.method_1551().field_1689 = framebuffer;
   }

   public static void onWorldRenderBegin() {
      if (orthoDistance > 0.0F) {
         class_310.method_1551().field_1730 = true;
         if (sodium) {
            SodiumUtils.restorePointCameraCulling();
         }
      }

      orthoDistance = -1.0F;
      class_310 mc = class_310.method_1551();
      BBSProfiler.enabled = BBSSettings.profilerOverlay != null && BBSSettings.profilerOverlay.get();
      BBSProfiler.frame();
      RenderFrame.nextFrame();
      Gizmo.INSTANCE.forgetPlacement();
      ModelSetupQueue.drain();
      BBSModClient.getVideos().startFrame();
      BBSModClient.getFilms().startRenderFrame(mc.method_60646().method_60637(false));
      UIBaseMenu menu = UIScreen.getCurrentMenu();
      if (menu != null) {
         menu.startRenderFrame(mc.method_60646().method_60637(false));
      }

      renderingWorld = true;
      if (customSize) {
         toggleFramebuffer(true);
      }
   }

   public static void onWorldRenderEnd() {
      class_310 mc = class_310.method_1551();
      if (BBSModClient.getCameraController().getCurrent() instanceof PlayCameraController controller) {
         class_332 drawContext = new class_332(mc, mc.method_22940().method_23000());
         Batcher2D batcher = new Batcher2D(drawContext);
         FrameOverlays.render(batcher.getContext().method_51448(), batcher, controller.getContext());
      }

      if (!customSize) {
         renderingWorld = false;
      } else {
         UIBaseMenu currentMenu = UIScreen.getCurrentMenu();
         if (currentMenu instanceof UIDashboard dashboard && dashboard.getPanels().panel instanceof UIFilmPanel panel) {
            FrameOverlays.render(currentMenu.context.batcher.getContext().method_51448(), currentMenu.context.batcher, panel.getRunner().getContext());
         }

         renderingWorld = false;
      }
   }

   public static void onRenderBeforeScreen() {
      Texture texture = getTexture();
      int targetWidth = getVideoWidth();
      int targetHeight = getVideoHeight();
      if (texture.width != targetWidth || texture.height != targetHeight) {
         texture.bind();
         texture.setSize(targetWidth, targetHeight);
         texture.unbind();
      }

      if (exportFramebuffer == null) {
         exportFramebuffer = new Framebuffer();
         exportFramebuffer.attach(texture, 36064);
         exportFramebuffer.unbind();
      }

      int prevRead = GL30.glGetInteger(36010);
      int prevDraw = GL30.glGetInteger(36006);
      GL30.glBindFramebuffer(36008, framebuffer.field_1476);
      GL30.glBindFramebuffer(36009, exportFramebuffer.id);
      GL30.glBlitFramebuffer(0, 0, framebuffer.field_1482, framebuffer.field_1481, 0, 0, targetWidth, targetHeight, 16384, 9729);
      GL30.glBindFramebuffer(36008, prevRead);
      GL30.glBindFramebuffer(36009, prevDraw);
      renderRecordingOverlay();
      toggleFramebuffer(false);
      if (pendingExportResolutionAction != null) {
         Runnable action = pendingExportResolutionAction;
         pendingExportResolutionAction = null;
         class_310.method_1551().execute(action);
      }
   }

   public static void scheduleAfterNextExportFrame(Runnable action) {
      pendingExportResolutionAction = action;
   }

   public static void onRenderChunkLayer(Matrix4f positionMatrix) {
      WorldRenderContextImpl worldRenderContext = new WorldRenderContextImpl();
      class_310 mc = class_310.method_1551();
      worldRenderContext.prepare(
         mc.field_1769,
         mc.method_60646(),
         false,
         mc.field_1773.method_19418(),
         mc.field_1773,
         mc.field_1773.method_22974(),
         RenderSystem.getProjectionMatrix(),
         positionMatrix,
         mc.method_22940().method_23000(),
         mc.method_16011(),
         false,
         mc.field_1687
      );
      if (isIrisShadersEnabled()) {
         renderCoolStuff(worldRenderContext);
      }
   }

   public static void renderHud(class_332 drawContext, float tickDelta) {
      Batcher2D batcher2D = new Batcher2D(drawContext);
      BBSModClient.getFilms().renderHud(batcher2D, tickDelta);
      StructureWand.renderHud(batcher2D);
   }

   private static void renderRecordingOverlay() {
      if (BBSSettings.recordingOverlays.get() && UIScreen.getCurrentMenu() == null) {
         String label;
         if (BBSModClient.isVideoExportDelayPending()) {
            int countdown = Math.max(0, (int)Math.ceil((double)BBSModClient.getVideoExportDelayRemainingMs() / 50.0));
            label = String.valueOf((float)countdown / 20.0F);
         } else {
            if (!BBSModClient.getVideoRecorder().isRecording()) {
               return;
            }

            int count = BBSModClient.getVideoRecorder().getCounter();
            label = UIKeys.FILM_VIDEO_RECORDING.format(count, BBSModClient.getKeyRecordVideo().method_16007().getString()).get();
         }

         class_310 mc = class_310.method_1551();
         class_332 drawContext = new class_332(mc, mc.method_22940().method_23000());
         renderRecordingTimerOverlay(new Batcher2D(drawContext), label);
         drawContext.method_51452();
      }
   }

   public static void renderRecordingTimerOverlay(Batcher2D batcher2D, String label) {
      renderRecordingTimerOverlay(batcher2D, label, 5, 5);
   }

   public static void renderRecordingTimerOverlay(Batcher2D batcher2D, String label, int x, int y) {
      int iconX = x + 16;
      batcher2D.icon(Icons.SPHERE, -49063, (float)iconX, (float)y, 1.0F, 0.0F);
      batcher2D.textCard(label, (float)(iconX + 3), (float)(y + 4), -1, -2013265920);
   }

   public static void beginEntityPass() {
      entityPassRenderLast = FormRenderLast.open();
   }

   public static void endEntityPass() {
      FormRenderLast.close(entityPassRenderLast);
      entityPassRenderLast = false;
   }

   public static void renderCoolStuff(WorldRenderContext worldRenderContext) {
      if (worldRenderContext.matrixStack() == null && worldRenderContext instanceof WorldRenderContextImpl impl) {
         class_4587 matrices = new class_4587();
         matrices.method_34425(worldRenderContext.positionMatrix());
         impl.setMatrixStack(matrices);
      }

      InverseView.set(new Matrix3f().rotation(worldRenderContext.camera().method_23767()));
      boolean renderLast = FormRenderLast.open();

      try {
         if (class_310.method_1551().field_1755 instanceof UIScreen screen) {
            screen.renderInWorld(worldRenderContext);
         }

         BBSModClient.getFilms().render(worldRenderContext);
      } finally {
         FormRenderLast.close(renderLast);
      }
   }

   public static boolean isOptifinePresent() {
      return optifine;
   }

   public static boolean isRenderingWorld() {
      return renderingWorld;
   }

   public static void setOrthoDistance(float distance) {
      orthoDistance = distance;
      if (distance > 0.0F) {
         class_310.method_1551().field_1730 = false;
         if (sodium) {
            SodiumUtils.disablePointCameraCulling();
         }
      }
   }

   public static boolean isOrthoActive() {
      return orthoDistance > 0.0F;
   }

   public static Matrix4f getOrthoProjection(class_757 renderer, Matrix4f perspective, float minHalfHeight) {
      if (orthoDistance <= 0.0F) {
         return perspective;
      } else {
         float tanHalfFov = 1.0F / perspective.m11();
         float aspect = perspective.m11() / perspective.m00();
         float halfHeight = Math.max(minHalfHeight, orthoDistance * tanHalfFov);
         float halfWidth = halfHeight * aspect;
         float near = -minHalfHeight;
         float far = renderer.method_32796();
         return new Matrix4f().setOrtho(-halfWidth, halfWidth, -halfHeight, halfHeight, near, far);
      }
   }

   public static boolean isIrisShadersEnabled() {
      return !iris ? false : IrisUtils.isShaderPackEnabled();
   }

   public static boolean isIrisWorldShadersEnabled() {
      return iris && renderingWorld && IrisUtils.shouldOverrideShaders();
   }

   public static void renderOffscreen(Runnable render) {
      if (iris) {
         IrisUtils.renderOffscreen(render);
      } else {
         render.run();
      }
   }

   public static boolean isIrisShadowPass() {
      return !iris ? false : IrisUtils.isShadowPass();
   }

   public static boolean beginIrisBufferUpload(class_287 builder) {
      return !iris ? false : IrisUtils.beginBufferUpload(builder);
   }

   public static void endIrisBufferUpload(boolean extended) {
      if (iris) {
         IrisUtils.endBufferUpload(extended);
      }
   }

   public static void setIrisMainBound(boolean bound) {
      if (iris) {
         IrisUtils.setMainBound(bound);
      }
   }

   public static void trackTexture(Texture texture) {
      if (iris) {
         IrisUtils.trackTexture(texture);
      }
   }

   public static float[] calculateTangents(float[] t, float[] v, float[] n, float[] u) {
      return !iris ? t : IrisUtils.calculateTangents(t, v, n, u);
   }

   public static float[] calculateTangents(float[] v, float[] n, float[] u) {
      return !iris ? v : IrisUtils.calculateTangents(v, n, u);
   }

   public static void addUniforms(List<CachedUniform> list, Map<String, ShaderCurves.ShaderVariable> variableMap) {
      if (iris) {
         IrisUtils.addUniforms(list, variableMap);
      }
   }

   public static List<String> getShadersSliderOptions() {
      return !iris ? Collections.emptyList() : IrisUtils.getSliderProperties();
   }

   public static Map<String, String> getShadersLanguageMap(String language) {
      return !iris ? Collections.emptyMap() : IrisUtils.getShadersLanguageMap(language);
   }

   public static Long getTimeOfDay() {
      Double value = getCurveValue("sun_rotation", CurveClip::getValues);
      return value == null ? null : (long)(value * 1000.0);
   }

   public static Double getBrightness() {
      return getCurveValue("brightness", CurveClip::getValues);
   }

   public static Double getWeather() {
      return getCurveValue("weather", CurveClip::getValues);
   }

   public static float getSunHorizontalRotation() {
      Double value = getCurveValue("sun_horizontal_rotation", CurveClip::getValues);
      return value == null ? 0.0F : value.floatValue();
   }

   public static Integer getChromaSkyColorArgb() {
      return getCurveValue("chroma_sky_color", CurveClip::getColorValues);
   }

   private static <T> T getCurveValue(String key, Function<CameraClipContext, Map<String, T>> values) {
      if (!class_310.method_1551().method_18854()) {
         return null;
      } else {
         if (BBSModClient.getCameraController().getCurrent() instanceof CameraWorkCameraController controller) {
            T value = values.apply(controller.getContext()).get(key);
            if (value != null) {
               return value;
            }
         }

         if (BBSModClient.getFilms() != null) {
            for (BaseFilmController controllerx : BBSModClient.getFilms().getControllers()) {
               if (controllerx instanceof WorldFilmController worldFilm) {
                  T value = values.apply(worldFilm.getContext()).get(key);
                  if (value != null) {
                     return value;
                  }
               }
            }
         }

         return null;
      }
   }

   public static Function<class_4588, class_4588> getColorConsumer(Color color) {
      return sodium ? b -> SodiumUtils.createVertexBuffer(b, color) : b -> new RecolorVertexConsumer(b, color);
   }
}

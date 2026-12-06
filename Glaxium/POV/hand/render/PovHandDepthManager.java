package Glaxium.POV.hand.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.IntBuffer;
import mchorse.bbs_mod.client.BBSRendering;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_6367;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public final class PovHandDepthManager {
   private static class_276 worldDepthFbo;
   private static class_276 replayDepthFbo;
   private static class_276 replayOnlyDepthFbo;
   private static class_276 savedSceneDepthFbo;
   private static class_276 tempHandDepthFbo;
   private static boolean hasCapturedWorldDepth = false;
   private static boolean hasCapturedReplayDepth = false;
   private static boolean hasSavedSceneDepth = false;
   private static int replayOnlyProgram = 0;
   private static int uReplayWorldDepthLoc = 0;
   private static int uReplayFullDepthLoc = 0;
   private static int compressProgram = 0;
   private static int uCompressSavedDepthLoc = 0;
   private static int uCompressWorldDepthLoc = 0;
   private static int uCompressModeLoc = 0;
   private static int mergeProgram = 0;
   private static int uMergeSavedSceneDepthLoc = 0;
   private static int uMergeHandDepthLoc = 0;
   private static int uMergeWorldDepthLoc = 0;
   private static int uMergeModeLoc = 0;
   private static int currentInteractionIrisMode = 0;
   private static int quadVao = 0;
   private static int quadVbo = 0;
   private static final IntBuffer viewportBuf = BufferUtils.createIntBuffer(16);

   private PovHandDepthManager() {
   }

   public static void onRenderWorldStart() {
      hasCapturedWorldDepth = false;
      hasCapturedReplayDepth = false;
      hasSavedSceneDepth = false;
   }

   public static void onBeforeReplayRender() {
      if (!hasCapturedWorldDepth) {
         captureWorldDepth();
         hasCapturedWorldDepth = true;
      }
   }

   public static void onRenderWorldEnd() {
      if (!hasCapturedWorldDepth) {
         captureWorldDepth();
         hasCapturedWorldDepth = true;
      }
   }

   private static int getRenderWidth() {
      class_310 var0 = class_310.method_1551();
      return var0.method_1522() != null && var0.method_1522().field_1482 > 0 ? var0.method_1522().field_1482 : var0.method_22683().method_4489();
   }

   private static int getRenderHeight() {
      class_310 var0 = class_310.method_1551();
      return var0.method_1522() != null && var0.method_1522().field_1481 > 0 ? var0.method_1522().field_1481 : var0.method_22683().method_4506();
   }

   private static class_276 ensureFbo(class_276 var0, int var1, int var2) {
      if (var0 == null) {
         var0 = new class_6367(var1, var2, true, class_310.field_1703);
         var0.method_58226(9728);
      } else if (((class_276)var0).field_1482 != var1 || ((class_276)var0).field_1481 != var2) {
         var0.method_1234(var1, var2, class_310.field_1703);
         var0.method_58226(9728);
      }

      return (class_276)var0;
   }

   public static void captureWorldDepth() {
      int var0 = getRenderWidth();
      int var1 = getRenderHeight();
      if (var0 > 0 && var1 > 0) {
         worldDepthFbo = ensureFbo(worldDepthFbo, var0, var1);
         blitDepthFromCurrent(worldDepthFbo);
         hasCapturedWorldDepth = true;
      }
   }

   public static void captureReplayDepth() {
      int var0 = getRenderWidth();
      int var1 = getRenderHeight();
      if (var0 > 0 && var1 > 0) {
         replayDepthFbo = ensureFbo(replayDepthFbo, var0, var1);
         blitDepthFromCurrent(replayDepthFbo);
         hasCapturedReplayDepth = true;
      }
   }

   public static boolean hasSavedSceneDepth() {
      return hasSavedSceneDepth;
   }

   public static void prepareIrisHandDepth(boolean var0, boolean var1) {
      int var2 = getRenderWidth();
      int var3 = getRenderHeight();
      if (var2 > 0 && var3 > 0) {
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.depthFunc(515);
         savedSceneDepthFbo = ensureFbo(savedSceneDepthFbo, var2, var3);
         blitDepthFromCurrent(savedSceneDepthFbo);
         hasSavedSceneDepth = true;
         int var4 = 0;
         var4 = var0 && var1 ? 0 : (var0 && !var1 ? 1 : (!var0 && var1 ? 2 : 3));
         compressDepthToCurrent(var2, var3, var4);
      }
   }

   public static void endIrisHandDepth(boolean var0, boolean var1) {
      if (hasSavedSceneDepth && savedSceneDepthFbo != null) {
         hasSavedSceneDepth = false;
         int var2 = getRenderWidth();
         int var3 = getRenderHeight();
         if (var2 > 0 && var3 > 0) {
            int var4 = 0;
            var4 = var0 && var1 ? 0 : (var0 && !var1 ? 1 : (!var0 && var1 ? 2 : 3));
            mergeDepthWithSaved(var2, var3, var4);
         }
      }
   }

   public static void prepareDepthForHand(boolean var0, boolean var1) {
      beginHandDepth(var0, var1);
   }

   public static void beginHandDepth(boolean var0, boolean var1) {
      if (!hasCapturedWorldDepth) {
         captureWorldDepth();
         hasCapturedWorldDepth = true;
      }

      int var2 = getRenderWidth();
      int var3 = getRenderHeight();
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.depthFunc(515);
      if (BBSRendering.isIrisShadersEnabled()) {
         savedSceneDepthFbo = ensureFbo(savedSceneDepthFbo, var2, var3);
         blitDepthFromCurrent(savedSceneDepthFbo);
         hasSavedSceneDepth = true;
         int var4 = var0 && var1 ? 0 : (var0 && !var1 ? 1 : (!var0 && var1 ? 2 : 3));
         currentInteractionIrisMode = var4;
         compressDepthToCurrent(var2, var3, var4);
      } else {
         if (!var0 && !var1) {
            savedSceneDepthFbo = ensureFbo(savedSceneDepthFbo, var2, var3);
            blitDepthFromCurrent(savedSceneDepthFbo);
            hasSavedSceneDepth = true;
            RenderSystem.clear(256, class_310.field_1703);
         } else if (var0 && var1) {
            savedSceneDepthFbo = ensureFbo(savedSceneDepthFbo, var2, var3);
            blitDepthFromCurrent(savedSceneDepthFbo);
            hasSavedSceneDepth = true;
            if (hasCapturedReplayDepth && replayDepthFbo != null) {
               blitDepthToCurrent(replayDepthFbo);
            } else if (hasCapturedWorldDepth && worldDepthFbo != null) {
               blitDepthToCurrent(worldDepthFbo);
            }
         } else if (var0 && !var1) {
            savedSceneDepthFbo = ensureFbo(savedSceneDepthFbo, var2, var3);
            blitDepthFromCurrent(savedSceneDepthFbo);
            hasSavedSceneDepth = true;
            if (hasCapturedWorldDepth && worldDepthFbo != null) {
               blitDepthToCurrent(worldDepthFbo);
            } else {
               RenderSystem.clear(256, class_310.field_1703);
            }
         } else if (!var0 && var1) {
            savedSceneDepthFbo = ensureFbo(savedSceneDepthFbo, var2, var3);
            blitDepthFromCurrent(savedSceneDepthFbo);
            hasSavedSceneDepth = true;
            if (hasCapturedWorldDepth && worldDepthFbo != null && hasCapturedReplayDepth && replayDepthFbo != null) {
               updateReplayOnlyDepth(var2, var3);
               blitDepthToCurrent(replayOnlyDepthFbo);
            } else if (hasCapturedReplayDepth && replayDepthFbo != null) {
               blitDepthToCurrent(replayDepthFbo);
            } else {
               RenderSystem.clear(256, class_310.field_1703);
            }
         }
      }
   }

   public static void endHandDepth(boolean var0, boolean var1) {
      if (hasSavedSceneDepth && savedSceneDepthFbo != null) {
         hasSavedSceneDepth = false;
         int var2 = getRenderWidth();
         int var3 = getRenderHeight();
         if (var2 > 0 && var3 > 0) {
            if (BBSRendering.isIrisShadersEnabled()) {
               mergeDepthWithSaved(var2, var3, currentInteractionIrisMode);
            } else {
               mergeDepthWithSaved(var2, var3, -1);
            }
         }
      }
   }

   private static void blitDepthFromCurrent(class_276 var0) {
      int var2 = GL30.glGetInteger(36010);
      int var3 = GL30.glGetInteger(36006);
      int var4 = var3 != 0 ? var3 : (var2 != 0 ? var2 : 0);
      class_276 var1;
      if (var4 == 0 && (var1 = class_310.method_1551().method_1522()) != null) {
         var4 = var1.field_1476;
      }

      if (var4 != 0 && var4 != var0.field_1476) {
         GL30.glBindFramebuffer(36008, var4);
         GL30.glBindFramebuffer(36009, var0.field_1476);
         GL30.glBlitFramebuffer(0, 0, var0.field_1482, var0.field_1481, 0, 0, var0.field_1482, var0.field_1481, 256, 9728);
         GL30.glBindFramebuffer(36008, var2);
         GL30.glBindFramebuffer(36009, var3);
      }
   }

   private static void blitDepthToCurrent(class_276 var0) {
      if (var0 != null) {
         int var2 = GL30.glGetInteger(36010);
         int var3 = GL30.glGetInteger(36006);
         int var4 = var3 != 0 ? var3 : (var2 != 0 ? var2 : 0);
         class_276 var1;
         if (var4 == 0 && (var1 = class_310.method_1551().method_1522()) != null) {
            var4 = var1.field_1476;
         }

         if (var4 != 0 && var4 != var0.field_1476) {
            GL30.glBindFramebuffer(36008, var0.field_1476);
            GL30.glBindFramebuffer(36009, var4);
            GL30.glBlitFramebuffer(0, 0, var0.field_1482, var0.field_1481, 0, 0, var0.field_1482, var0.field_1481, 256, 9728);
            GL30.glBindFramebuffer(36008, var2);
            GL30.glBindFramebuffer(36009, var3);
         }
      }
   }

   private static void compressDepthToCurrent(int var0, int var1, int var2) {
      initCompressShader();
      if (compressProgram != 0) {
         int var4 = GL30.glGetInteger(36010);
         int var5 = GL30.glGetInteger(36006);
         int var6 = var5 != 0 ? var5 : (var4 != 0 ? var4 : 0);
         class_276 var3;
         if (var6 == 0 && (var3 = class_310.method_1551().method_1522()) != null) {
            var6 = var3.field_1476;
         }

         if (var6 != 0) {
            viewportBuf.clear();
            GL11.glGetIntegerv(2978, viewportBuf);
            GL30.glBindFramebuffer(36160, var6);
            GL11.glViewport(0, 0, var0, var1);
            GL20.glUseProgram(compressProgram);
            GL13.glActiveTexture(33984);
            int var7 = GL11.glGetInteger(32873);
            GL11.glBindTexture(3553, savedSceneDepthFbo.method_30278());
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL20.glUniform1i(uCompressSavedDepthLoc, 0);
            GL13.glActiveTexture(33985);
            int var8 = GL11.glGetInteger(32873);
            int var9 = worldDepthFbo != null ? worldDepthFbo.method_30278() : savedSceneDepthFbo.method_30278();
            GL11.glBindTexture(3553, var9);
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL20.glUniform1i(uCompressWorldDepthLoc, 1);
            GL20.glUniform1i(uCompressModeLoc, var2);
            RenderSystem.colorMask(false, false, false, false);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.depthFunc(519);
            renderFullscreenQuad();
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.depthFunc(515);
            GL20.glUseProgram(0);
            GL13.glActiveTexture(33985);
            GL11.glBindTexture(3553, var8);
            GL13.glActiveTexture(33984);
            GL11.glBindTexture(3553, var7);
            RenderSystem.activeTexture(33984);
            GL11.glViewport(viewportBuf.get(0), viewportBuf.get(1), viewportBuf.get(2), viewportBuf.get(3));
            GL30.glBindFramebuffer(36008, var4);
            GL30.glBindFramebuffer(36009, var5);
         }
      }
   }

   private static void mergeDepthWithSaved(int var0, int var1, int var2) {
      tempHandDepthFbo = ensureFbo(tempHandDepthFbo, var0, var1);
      blitDepthFromCurrent(tempHandDepthFbo);
      initMergeShader();
      if (mergeProgram != 0) {
         int var4 = GL30.glGetInteger(36010);
         int var5 = GL30.glGetInteger(36006);
         int var6 = var5 != 0 ? var5 : (var4 != 0 ? var4 : 0);
         class_276 var3;
         if (var6 == 0 && (var3 = class_310.method_1551().method_1522()) != null) {
            var6 = var3.field_1476;
         }

         if (var6 != 0) {
            viewportBuf.clear();
            GL11.glGetIntegerv(2978, viewportBuf);
            GL30.glBindFramebuffer(36160, var6);
            GL11.glViewport(0, 0, var0, var1);
            GL20.glUseProgram(mergeProgram);
            GL13.glActiveTexture(33984);
            int var7 = GL11.glGetInteger(32873);
            GL11.glBindTexture(3553, savedSceneDepthFbo.method_30278());
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL20.glUniform1i(uMergeSavedSceneDepthLoc, 0);
            GL13.glActiveTexture(33985);
            int var8 = GL11.glGetInteger(32873);
            GL11.glBindTexture(3553, tempHandDepthFbo.method_30278());
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL20.glUniform1i(uMergeHandDepthLoc, 1);
            GL13.glActiveTexture(33986);
            int var9 = GL11.glGetInteger(32873);
            int var10 = worldDepthFbo != null ? worldDepthFbo.method_30278() : savedSceneDepthFbo.method_30278();
            GL11.glBindTexture(3553, var10);
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL20.glUniform1i(uMergeWorldDepthLoc, 2);
            GL20.glUniform1i(uMergeModeLoc, var2);
            RenderSystem.colorMask(false, false, false, false);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.depthFunc(519);
            renderFullscreenQuad();
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.depthFunc(515);
            GL20.glUseProgram(0);
            GL13.glActiveTexture(33986);
            GL11.glBindTexture(3553, var9);
            GL13.glActiveTexture(33985);
            GL11.glBindTexture(3553, var8);
            GL13.glActiveTexture(33984);
            GL11.glBindTexture(3553, var7);
            RenderSystem.activeTexture(33984);
            GL11.glViewport(viewportBuf.get(0), viewportBuf.get(1), viewportBuf.get(2), viewportBuf.get(3));
            GL30.glBindFramebuffer(36008, var4);
            GL30.glBindFramebuffer(36009, var5);
         }
      }
   }

   private static void initCompressShader() {
      if (compressProgram == 0) {
         String var0 = "#version 150\nin vec2 Position;\nout vec2 texCoord;\nvoid main() {\n    texCoord = Position * 0.5 + 0.5;\n    gl_Position = vec4(Position, 0.0, 1.0);\n}\n";
         String var1 = "#version 150\nuniform sampler2D SavedSceneDepth;\nuniform sampler2D WorldDepth;\nuniform int Mode;\nin vec2 texCoord;\nvoid main() {\n    float dSaved = texture(SavedSceneDepth, texCoord).r;\n    float dPrepared = 1.0;\n    if (Mode == 0) {\n        dPrepared = (dSaved < 0.99999) ? (dSaved * 0.125 + 0.4375) : 1.0;\n    } else if (Mode == 1) {\n        float dWorld = texture(WorldDepth, texCoord).r;\n        dPrepared = (dWorld < 0.99999) ? (dWorld * 0.125 + 0.4375) : 1.0;\n    } else if (Mode == 2) {\n        float dWorld = texture(WorldDepth, texCoord).r;\n        float dReplay = (dSaved < dWorld - 0.00001) ? dSaved : 1.0;\n        dPrepared = (dReplay < 0.99999) ? (dReplay * 0.125 + 0.4375) : 1.0;\n    } else {\n        dPrepared = 1.0;\n    }\n    gl_FragDepth = dPrepared;\n}\n";
         int var2 = GL20.glCreateShader(35633);
         GL20.glShaderSource(var2, var0);
         GL20.glCompileShader(var2);
         int var3 = GL20.glCreateShader(35632);
         GL20.glShaderSource(var3, var1);
         GL20.glCompileShader(var3);
         int var4 = GL20.glCreateProgram();
         GL20.glAttachShader(var4, var2);
         GL20.glAttachShader(var4, var3);
         GL20.glBindAttribLocation(var4, 0, "Position");
         GL20.glLinkProgram(var4);
         GL20.glDeleteShader(var2);
         GL20.glDeleteShader(var3);
         compressProgram = var4;
         uCompressSavedDepthLoc = GL20.glGetUniformLocation(var4, "SavedSceneDepth");
         uCompressWorldDepthLoc = GL20.glGetUniformLocation(var4, "WorldDepth");
         uCompressModeLoc = GL20.glGetUniformLocation(var4, "Mode");
      }
   }

   private static void initMergeShader() {
      if (mergeProgram == 0) {
         String var0 = "#version 150\nin vec2 Position;\nout vec2 texCoord;\nvoid main() {\n    texCoord = Position * 0.5 + 0.5;\n    gl_Position = vec4(Position, 0.0, 1.0);\n}\n";
         String var1 = "#version 150\nuniform sampler2D SavedSceneDepth;\nuniform sampler2D HandDepth;\nuniform sampler2D WorldDepth;\nuniform int Mode;\nin vec2 texCoord;\nvoid main() {\n    float dSaved = texture(SavedSceneDepth, texCoord).r;\n    float dHand = texture(HandDepth, texCoord).r;\n\n    if (Mode < 0) {\n        gl_FragDepth = min(dSaved, dHand);\n        return;\n    }\n\n    float dPrepared = 1.0;\n    if (Mode == 0) {\n        dPrepared = (dSaved < 0.99999) ? (dSaved * 0.125 + 0.4375) : 1.0;\n    } else if (Mode == 1) {\n        float dWorld = texture(WorldDepth, texCoord).r;\n        dPrepared = (dWorld < 0.99999) ? (dWorld * 0.125 + 0.4375) : 1.0;\n    } else if (Mode == 2) {\n        float dWorld = texture(WorldDepth, texCoord).r;\n        float dReplay = (dSaved < dWorld - 0.00001) ? dSaved : 1.0;\n        dPrepared = (dReplay < 0.99999) ? (dReplay * 0.125 + 0.4375) : 1.0;\n    } else {\n        dPrepared = 1.0;\n    }\n\n    bool handDrawn = (dHand < dPrepared - 0.00001) && (dHand < 0.5625);\n    gl_FragDepth = handDrawn ? dHand : dSaved;\n}\n";
         int var2 = GL20.glCreateShader(35633);
         GL20.glShaderSource(var2, var0);
         GL20.glCompileShader(var2);
         int var3 = GL20.glCreateShader(35632);
         GL20.glShaderSource(var3, var1);
         GL20.glCompileShader(var3);
         int var4 = GL20.glCreateProgram();
         GL20.glAttachShader(var4, var2);
         GL20.glAttachShader(var4, var3);
         GL20.glBindAttribLocation(var4, 0, "Position");
         GL20.glLinkProgram(var4);
         GL20.glDeleteShader(var2);
         GL20.glDeleteShader(var3);
         mergeProgram = var4;
         uMergeSavedSceneDepthLoc = GL20.glGetUniformLocation(var4, "SavedSceneDepth");
         uMergeHandDepthLoc = GL20.glGetUniformLocation(var4, "HandDepth");
         uMergeWorldDepthLoc = GL20.glGetUniformLocation(var4, "WorldDepth");
         uMergeModeLoc = GL20.glGetUniformLocation(var4, "Mode");
      }
   }

   private static void updateReplayOnlyDepth(int var0, int var1) {
      replayOnlyDepthFbo = ensureFbo(replayOnlyDepthFbo, var0, var1);
      initReplayOnlyShader();
      if (replayOnlyProgram != 0) {
         int var2 = GL30.glGetInteger(36010);
         int var3 = GL30.glGetInteger(36006);
         viewportBuf.clear();
         GL11.glGetIntegerv(2978, viewportBuf);
         GL30.glBindFramebuffer(36160, replayOnlyDepthFbo.field_1476);
         GL11.glViewport(0, 0, var0, var1);
         GL20.glUseProgram(replayOnlyProgram);
         GL13.glActiveTexture(33984);
         int var4 = GL11.glGetInteger(32873);
         GL11.glBindTexture(3553, worldDepthFbo.method_30278());
         GL11.glTexParameteri(3553, 10241, 9728);
         GL11.glTexParameteri(3553, 10240, 9728);
         GL20.glUniform1i(uReplayWorldDepthLoc, 0);
         GL13.glActiveTexture(33985);
         int var5 = GL11.glGetInteger(32873);
         GL11.glBindTexture(3553, replayDepthFbo.method_30278());
         GL11.glTexParameteri(3553, 10241, 9728);
         GL11.glTexParameteri(3553, 10240, 9728);
         GL20.glUniform1i(uReplayFullDepthLoc, 1);
         RenderSystem.colorMask(false, false, false, false);
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.depthFunc(519);
         renderFullscreenQuad();
         RenderSystem.colorMask(true, true, true, true);
         RenderSystem.depthFunc(515);
         GL20.glUseProgram(0);
         GL13.glActiveTexture(33985);
         GL11.glBindTexture(3553, var5);
         GL13.glActiveTexture(33984);
         GL11.glBindTexture(3553, var4);
         RenderSystem.activeTexture(33984);
         GL11.glViewport(viewportBuf.get(0), viewportBuf.get(1), viewportBuf.get(2), viewportBuf.get(3));
         GL30.glBindFramebuffer(36008, var2);
         GL30.glBindFramebuffer(36009, var3);
      }
   }

   private static void initReplayOnlyShader() {
      if (replayOnlyProgram == 0) {
         String var0 = "#version 150\nin vec2 Position;\nout vec2 texCoord;\nvoid main() {\n    texCoord = Position * 0.5 + 0.5;\n    gl_Position = vec4(Position, 0.0, 1.0);\n}\n";
         String var1 = "#version 150\nuniform sampler2D WorldDepth;\nuniform sampler2D FullDepth;\nin vec2 texCoord;\nvoid main() {\n    float dWorld = texture(WorldDepth, texCoord).r;\n    float dFull = texture(FullDepth, texCoord).r;\n    gl_FragDepth = (dFull < dWorld - 0.00001) ? dFull : 1.0;\n}\n";
         int var2 = GL20.glCreateShader(35633);
         GL20.glShaderSource(var2, var0);
         GL20.glCompileShader(var2);
         int var3 = GL20.glCreateShader(35632);
         GL20.glShaderSource(var3, var1);
         GL20.glCompileShader(var3);
         int var4 = GL20.glCreateProgram();
         GL20.glAttachShader(var4, var2);
         GL20.glAttachShader(var4, var3);
         GL20.glBindAttribLocation(var4, 0, "Position");
         GL20.glLinkProgram(var4);
         GL20.glDeleteShader(var2);
         GL20.glDeleteShader(var3);
         replayOnlyProgram = var4;
         uReplayWorldDepthLoc = GL20.glGetUniformLocation(var4, "WorldDepth");
         uReplayFullDepthLoc = GL20.glGetUniformLocation(var4, "FullDepth");
      }
   }

   private static void renderFullscreenQuad() {
      if (quadVao == 0) {
         quadVao = GL30.glGenVertexArrays();
         quadVbo = GL15.glGenBuffers();
         float[] var0 = new float[]{-1.0F, -1.0F, 1.0F, -1.0F, 1.0F, 1.0F, -1.0F, -1.0F, 1.0F, 1.0F, -1.0F, 1.0F};
         GL30.glBindVertexArray(quadVao);
         GL15.glBindBuffer(34962, quadVbo);
         GL15.glBufferData(34962, var0, 35044);
         GL20.glEnableVertexAttribArray(0);
         GL20.glVertexAttribPointer(0, 2, 5126, false, 0, 0L);
         GL30.glBindVertexArray(0);
      }

      GL30.glBindVertexArray(quadVao);
      GL11.glDrawArrays(4, 0, 6);
      GL30.glBindVertexArray(0);
   }
}

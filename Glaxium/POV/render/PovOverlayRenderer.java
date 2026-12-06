package Glaxium.POV.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.bossbar.render.BossBarActionRenderer;
import Glaxium.POV.actions.chat.render.ChatActionRenderer;
import Glaxium.POV.actions.gui.render.GuiActionRenderer;
import Glaxium.POV.actions.menu.render.MenuActionRenderer;
import Glaxium.POV.actions.screeneffect.render.ScreenEffectActionRenderer;
import Glaxium.POV.actions.statuseffect.render.StatusEffectActionRenderer;
import Glaxium.POV.actions.toast.render.ToastActionRenderer;
import Glaxium.POV.camera.clip.PovCameraClip;
import Glaxium.POV.camera.clip.PovCameraClips;
import Glaxium.POV.editor.UIPovHandEditor;
import Glaxium.POV.hand.RecordedHandData;
import Glaxium.POV.hud.HudState;
import Glaxium.POV.hud.RecordedHudData;
import Glaxium.POV.hud.playback.HudSampler;
import Glaxium.POV.hud.render.AttackIndicatorRenderer;
import Glaxium.POV.hud.render.HeldItemTooltipRenderer;
import Glaxium.POV.hud.render.HudRenderer;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.playback.PovPlaybackContext;
import com.mojang.blaze3d.platform.GlStateManager.class_4534;
import com.mojang.blaze3d.platform.GlStateManager.class_4535;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_5636;
import net.minecraft.class_758;
import net.minecraft.class_8251;
import org.joml.Matrix4f;

public final class PovOverlayRenderer {
   private static boolean vignetteDrawnThisFrame;

   private PovOverlayRenderer() {
   }

   public static void beginFrame() {
      vignetteDrawnThisFrame = false;
   }

   public static boolean shouldSkipHudVignette() {
      return false;
   }

   public static void render(class_4587 var0, Batcher2D var1) {
      UIFilmPanel var5 = PovViewportMetrics.resolveFilmPanel();
      if (var5 != null) {
         class_310 var6 = class_310.method_1551();
         float var7 = var6.method_60646() != null ? var6.method_60646().method_60637(false) : 0.0F;
         float var8 = var5.getRunner() != null && var5.getRunner().isRunning() ? (float)var5.getRunner().ticks + var7 : (float)var5.getCursor();
         int var9 = var5.getController().getPovMode();
         if (var9 != 1 && var9 != 2 && !UIPovHandEditor.isActive()) {
            boolean var10 = var9 == 6;
            Film var11 = var5.getData();
            PovCameraClip var4 = var10 ? null : PovCameraClips.resolve(var11, var8);
            if (var10 || var4 != null) {
               Replay var3 = var10 ? var5.replayEditor.getReplay() : PovCameraClips.resolveReplay(var11, var4);
               if (var3 != null) {
                  ReplayKeyframes var2 = var3.keyframes;
                  if (var3.keyframes instanceof ReplayKeyframesPovAccess) {
                     ReplayKeyframesPovAccess var14 = (ReplayKeyframesPovAccess)var2;
                     boolean var15 = var10 || var4 != null && var4.hud.get();
                     boolean var16 = var10 || var4 != null && var4.crosshair.get();
                     boolean var17 = var10 || var4 != null && var4.actions.get();
                     boolean var18 = var10 || var4 != null && var4.actions.get() && var4.screenEffects.get();
                     boolean var19 = var10 || var4 != null && var4.cursor.get();
                     RecordedHudData var20 = var14.bbsPov$getHud();
                     RecordedHandData var21 = var14.bbsPov$getHand();
                     RecordedPovActions var22 = var14.bbsPov$getActions();
                     int var23 = var3.looping.get();
                     float var24 = var23 > 0 ? var8 % (float)var23 : var8;
                     HudState var25 = var20 == null ? null : HudSampler.sample(var20, var3.keyframes, var24);
                     int var26 = PovViewportMetrics.getFilmScaledWidth();
                     int var27 = PovViewportMetrics.getFilmScaledHeight();
                     Matrix4f var28 = new Matrix4f(RenderSystem.getProjectionMatrix());
                     Matrix4f var29 = new Matrix4f().ortho(0.0F, (float)var26, (float)var27, 0.0F, -1000.0F, 3000.0F);
                     RenderSystem.setProjectionMatrix(var29, class_8251.field_43361);
                     RenderSystem.enableBlend();
                     RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ZERO, class_4534.ONE);
                     if (var6.field_1773 == null
                        || var6.field_1773.method_19418() == null
                        || var6.field_1773.method_19418().method_19334() != class_5636.field_27885) {
                        class_758.method_23792();
                     }

                     try {
                        if (var18 && var22 != null) {
                           ScreenEffectActionRenderer.render(var0, var1, var22, var24, var26, var27);
                        }

                        if (var15 && var25 != null && var25.visible) {
                           HudRenderer.renderHotbars(var0, var1, List.of(var25), 0, 0, var26, var27);
                           var1.flush();
                           if (!var17 || var22 == null || var22.getActiveGui(var24) == null) {
                              HeldItemTooltipRenderer.renderPlayback(var1, var3.keyframes, var25, var24, var26, var27);
                           }
                        }

                        boolean var31 = class_310.method_1551().field_1690.method_31044().method_31034()
                           && var16
                           && var25 != null
                           && var25.visible
                           && var25.crosshair
                           && (!var17 || var22 == null || var22.getActiveGui(var24) == null && !MenuActionRenderer.blocksCrosshair(var22, var24));
                        if (var31) {
                           PovCrosshairRenderer.render(var1, var26, var27, AttackIndicatorRenderer.progress(var3.keyframes, var20, var21, var24));
                        }

                        if (var17 && var22 != null) {
                           BossBarActionRenderer.render(var1, var22, var24, var26, var27);
                           StatusEffectActionRenderer.renderHUD(var1, var22, var24, var26, var27);
                           ChatActionRenderer.renderHUD(var1, var11, var22, var24, var8, var26, var27, var25);
                           ToastActionRenderer.renderHUD(var1, var22, var24, var26, var27);
                           GuiActionRenderer.render(var0, var1, var3.keyframes, var22, var21, var24, var26, var27, var19);
                           MenuActionRenderer.render(var0, var1, var22, var24, var26, var27);
                        }

                        if (var19 && !MenuActionRenderer.hidesCursor(var22, var24)) {
                           PovCursorRenderer.render(var1, var25, var26, var27);
                        }
                     } finally {
                        if (var1.getContext() != null) {
                           var1.getContext().method_51452();
                        }

                        var1.flush();
                        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                        RenderSystem.defaultBlendFunc();
                        RenderSystem.enableBlend();
                        RenderSystem.enableDepthTest();
                        RenderSystem.depthMask(true);
                        RenderSystem.setProjectionMatrix(var28, class_8251.field_43361);
                     }

                     return;
                  }
               }
            }
         }
      }
   }

   public static void renderPlayback(Batcher2D var0, float var1) {
      PovPlaybackContext.Frame var3 = PovPlaybackContext.getActive(var1);
      ReplayKeyframes var2;
      if (var3 != null && (var2 = var3.replay().keyframes) instanceof ReplayKeyframesPovAccess) {
         ReplayKeyframesPovAccess var4 = (ReplayKeyframesPovAccess)var2;
         PovCameraClip var5 = var3.clip();
         boolean var6 = var5.hud.get();
         boolean var7 = var5.crosshair.get();
         boolean var8 = var5.actions.get();
         boolean var9 = var5.cursor.get();
         RecordedHudData var10 = var4.bbsPov$getHud();
         RecordedHandData var11 = var4.bbsPov$getHand();
         RecordedPovActions var12 = var4.bbsPov$getActions();
         HudState var13 = var10 == null ? null : HudSampler.sample(var10, var3.replay().keyframes, var3.replayTick());
         int var14 = PovViewportMetrics.getMinecraftScaledWidth();
         int var15 = PovViewportMetrics.getMinecraftScaledHeight();
         class_4587 var16 = var0.getContext().method_51448();
         Matrix4f var17 = new Matrix4f(RenderSystem.getProjectionMatrix());
         Matrix4f var18 = new Matrix4f().ortho(0.0F, (float)var14, (float)var15, 0.0F, -1000.0F, 3000.0F);
         RenderSystem.setProjectionMatrix(var18, class_8251.field_43361);
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(class_4535.SRC_ALPHA, class_4534.ONE_MINUS_SRC_ALPHA, class_4535.ZERO, class_4534.ONE);

         try {
            if (var8 && var12 != null) {
               ScreenEffectActionRenderer.render(var16, var0, var12, var3.replayTick(), var14, var15);
            }

            if (var6 && var13 != null && var13.visible) {
               HudRenderer.renderHotbars(var16, var0, List.of(var13), 0, 0, var14, var15);
               var0.flush();
               if (!var8 || var12 == null || var12.getActiveGui(var3.replayTick()) == null) {
                  HeldItemTooltipRenderer.renderPlayback(var0, var3.replay().keyframes, var13, var3.replayTick(), var14, var15);
               }
            }

            boolean var20 = var13 == null || var13.crosshair;
            boolean var19 = var7
               && var20
               && (!var8 || var12 == null || var12.getActiveGui(var3.replayTick()) == null && !MenuActionRenderer.blocksCrosshair(var12, var3.replayTick()));
            if (var19) {
               PovCrosshairRenderer.render(var0, var14, var15, AttackIndicatorRenderer.progress(var3.replay().keyframes, var10, var11, var3.replayTick()));
            }

            if (var8 && var12 != null) {
               BossBarActionRenderer.render(var0, var12, var3.replayTick(), var14, var15);
               StatusEffectActionRenderer.renderHUD(var0, var12, var3.replayTick(), var14, var15);
               ChatActionRenderer.renderHUD(var0, var3.film(), var12, var3.replayTick(), (float)var3.filmTick(), var14, var15, var13);
               ToastActionRenderer.renderHUD(var0, var12, var3.replayTick(), var14, var15);
               GuiActionRenderer.render(var16, var0, var3.replay().keyframes, var12, var11, var3.replayTick(), var14, var15, var9);
               MenuActionRenderer.render(var16, var0, var12, var3.replayTick(), var14, var15);
            }

            if (var9 && !MenuActionRenderer.hidesCursor(var12, var3.replayTick())) {
               PovCursorRenderer.render(var0, var13, var14, var15);
            }
         } finally {
            if (var0.getContext() != null) {
               var0.getContext().method_51452();
            }

            var0.flush();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.setProjectionMatrix(var17, class_8251.field_43361);
         }
      }
   }
}

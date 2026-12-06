package Glaxium.POV.actions.menu.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.MenuPovActionClip;
import Glaxium.POV.actions.menu.schema.MenuTypeResolver;
import Glaxium.POV.integration.access.minecraft.DeathScreenPovAccess;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_124;
import net.minecraft.class_1921;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_418;
import net.minecraft.class_4185;
import net.minecraft.class_423;
import net.minecraft.class_437;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_7843;
import net.minecraft.class_7845;
import net.minecraft.class_7845.class_7939;

public final class MenuActionRenderer {
   private static final int DEATH_TOP = 1615855616;
   private static final int DEATH_BOTTOM = -1602211792;
   private static final int PAUSE_TOP = -1072689136;
   private static final int PAUSE_BOTTOM = -804253680;
   private static final MenuPovActionClip LIVE_CLIP = new MenuPovActionClip();
   private static final Transform LIVE_CURSOR = new Transform();
   private static class_7845 pauseGrid;
   private static int pauseWidth;
   private static int pauseHeight;

   private MenuActionRenderer() {
   }

   public static void render(class_4587 var0, Batcher2D var1, RecordedPovActions var2, float var3, int var4, int var5) {
      if (var2 != null) {
         MenuPovActionClip var6 = var2.getActiveMenu(var3);
         if (var6 != null) {
            renderClip(var1, var6, var6.getLocalTick(var3), var4, var5);
         }
      }
   }

   public static boolean renderLive(Batcher2D var0, int var1, int var2) {
      class_310 var3 = class_310.method_1551();
      String var4 = MenuTypeResolver.resolveLive(var3.field_1755, var3.field_1724);
      if (var4 == null) {
         return false;
      } else {
         fillLiveClip(var4, var3.field_1755, var3.field_1724, var1, var2);
         renderClip(var0, LIVE_CLIP, 0.0F, var1, var2);
         return true;
      }
   }

   public static void renderClip(Batcher2D var0, MenuPovActionClip var1, float var2, int var3, int var4) {
      String var6 = var1.state.isEmpty() ? "game_menu" : var1.state.interpolate(var2, "game_menu");
      if (var6 == null || var6.isBlank()) {
         var6 = "game_menu";
      }

      float var8 = (float)var3 / 2.0F;
      float var9 = (float)var4 / 2.0F;
      boolean var5 = var1.cursorVisible.isEmpty() || Boolean.TRUE.equals(var1.cursorVisible.interpolate(var2, true));
      if (var5 && !var1.cursorLayout.isEmpty()) {
         Transform var11 = var1.cursorLayout.interpolate(var2, new Transform());
         var8 = (float)var3 / 2.0F + var11.translate.x * 2.0F;
         var9 = (float)var4 / 2.0F - var11.translate.y * 2.0F;
      }

      class_332 var14 = var0.getContext();
      var0.flush();
      RenderSystem.depthMask(true);
      RenderSystem.clear(256, class_310.field_1703);
      overlayState();
      switch (var6) {
         case "death":
            renderDeath(var14, var0, var1, var2, var3, var4, var8, var9);
            break;
         case "sleep":
            renderSleep(var14, var0, var1, var2, var3, var4, var8, var9);
            break;
         default:
            renderGameMenu(var14, var0, var3, var4, var8, var9);
      }

      overlayState();
      var0.flush();
   }

   private static void fillLiveClip(String var0, class_437 var1, class_746 var2, int var3, int var4) {
      LIVE_CLIP.tick.set(Integer.valueOf(0));
      LIVE_CLIP.duration.set(Integer.valueOf(100));
      setChannel(LIVE_CLIP.state, var0);
      class_310 var5 = class_310.method_1551();
      double var6 = var5.field_1729.method_1603() * (double)var5.method_22683().method_4486() / (double)var5.method_22683().method_4480();
      double var8 = var5.field_1729.method_1604() * (double)var5.method_22683().method_4502() / (double)var5.method_22683().method_4507();
      LIVE_CURSOR.translate.set((float)((var6 - (double)var3 / 2.0) / 2.0), (float)(((double)var4 / 2.0 - var8) / 2.0), 0.0F);
      setChannel(LIVE_CLIP.cursorLayout, LIVE_CURSOR);
      boolean var10 = var1 instanceof class_423;
      setChannel(LIVE_CLIP.leaveBed, var10);
      setChannel(LIVE_CLIP.cursorVisible, !"sleep".equals(var0) || var10);
      if ("death".equals(var0) && var1 instanceof class_418) {
         String var17 = "";
         String var12 = "Score: 0";
         boolean var13 = false;
         if (var1 instanceof DeathScreenPovAccess var14) {
            class_2561 var15 = var14.bbsPov$getDeathMessage();
            class_2561 var16 = var14.bbsPov$getScoreText();
            if (var15 != null) {
               var17 = var15.getString();
            }

            if (var16 != null) {
               var12 = var16.getString();
            }

            var13 = var14.bbsPov$getTicksSinceDeath() >= 20;
         }

         setChannel(LIVE_CLIP.deathMessage, var17);
         setChannel(LIVE_CLIP.score, var12);
         setChannel(LIVE_CLIP.bgOpacity, 1.0F);
         setChannel(LIVE_CLIP.buttonsActive, var13);
      } else if ("sleep".equals(var0)) {
         int var11 = var2 == null ? 0 : var2.method_7297();
         setChannel(LIVE_CLIP.opacity, MenuSleepOverlay.progress(var11));
      }
   }

   private static <T> void setChannel(KeyframeChannel<T> var0, T var1) {
      if (var0 != null) {
         if (var0.isEmpty()) {
            var0.insert(0.0F, var1);
         } else {
            ((Keyframe)var0.getKeyframes().get(0)).setValue(var1);
         }
      }
   }

   private static void renderGameMenu(class_332 var0, Batcher2D var1, int var2, int var3, float var4, float var5) {
      var0.method_25296(0, 0, var2, var3, -1072689136, -804253680);
      overlayState();
      class_327 var6 = class_310.method_1551().field_1772;
      var0.method_27534(var6, class_2561.method_43471("menu.game"), var2 / 2, 40, 16777215);
      class_7845 var7 = pauseButtons(var2, var3);
      var7.method_48206(var3x -> {
         overlayState();
         var3x.method_25394(var0, (int)var4, (int)var5, 0.0F);
      });
      overlayState();
      var1.flush();
   }

   private static class_7845 pauseButtons(int var0, int var1) {
      if (pauseGrid != null && pauseWidth == var0 && pauseHeight == var1) {
         return pauseGrid;
      } else {
         class_7845 var2 = new class_7845();
         var2.method_46458().method_46466(4, 4, 4, 0);
         class_7939 var3 = var2.method_47610(2);
         var3.method_47614(class_4185.method_46430(class_2561.method_43471("menu.returnToGame"), var0x -> {
         }).method_46432(204).method_46431(), 2, var2.method_46457().method_46471(50));
         var3.method_47612(narrowButton("gui.advancements"));
         var3.method_47612(narrowButton("gui.stats"));
         var3.method_47612(narrowButton("menu.sendFeedback"));
         var3.method_47612(narrowButton("menu.reportBugs"));
         var3.method_47612(narrowButton("menu.options"));
         var3.method_47612(narrowButton("menu.shareToLan"));
         var3.method_47613(class_4185.method_46430(class_2561.method_43471("menu.returnToMenu"), var0x -> {
         }).method_46432(204).method_46431(), 2);
         var2.method_48222();
         class_7843.method_46443(var2, 0, 0, var0, var1, 0.5F, 0.25F);
         pauseGrid = var2;
         pauseWidth = var0;
         pauseHeight = var1;
         return var2;
      }
   }

   private static class_4185 narrowButton(String var0) {
      return class_4185.method_46430(class_2561.method_43471(var0), var0x -> {
      }).method_46432(98).method_46431();
   }

   private static void renderDeath(class_332 var0, Batcher2D var1, MenuPovActionClip var2, float var3, int var4, int var5, float var6, float var7) {
      float var10 = var2.bgOpacity.isEmpty() ? 1.0F : var2.bgOpacity.interpolate(var3, 1.0F);
      var10 = Math.max(0.0F, Math.min(1.0F, var10));
      var0.method_25296(0, 0, var4, var5, scaleAlpha(1615855616, var10), scaleAlpha(-1602211792, var10));
      overlayState();
      boolean var11 = var2.buttonsActive.isEmpty() ? var3 >= 20.0F : Boolean.TRUE.equals(var2.buttonsActive.interpolate(var3, false));
      int var12 = var4 / 2 - 100;
      drawButton(var0, var6, var7, var12, var5 / 4 + 72, 200, 20, class_2561.method_43471("deathScreen.respawn"), var11);
      drawButton(var0, var6, var7, var12, var5 / 4 + 96, 200, 20, class_2561.method_43471("deathScreen.titleScreen"), var11);
      class_327 var13 = class_310.method_1551().field_1772;
      class_4587 var14 = var0.method_51448();
      var14.method_22903();
      var14.method_22905(2.0F, 2.0F, 2.0F);
      var0.method_27534(var13, class_2561.method_43471("deathScreen.title"), var4 / 2 / 2, 30, 16777215);
      var14.method_22909();
      String var9 = var2.deathMessage.isEmpty() ? "" : var2.deathMessage.interpolate(var3, "");
      if (var9 != null && !var9.isBlank()) {
         var0.method_27534(var13, class_2561.method_43470(var9), var4 / 2, 85, 16777215);
      }

      String var8 = var2.score.isEmpty() ? "Score: 0" : var2.score.interpolate(var3, "Score: 0");
      if (var8.regionMatches(true, 0, "Score:", 0, 6)) {
         String var17 = var8.substring(6).trim();
         int var18 = var13.method_1727("Score: ");
         int var19 = var13.method_1727(var17);
         int var20 = var4 / 2 - (var18 + var19) / 2;
         var0.method_27535(var13, class_2561.method_43470("Score: "), var20, 100, 16777215);
         var0.method_27535(var13, class_2561.method_43470(var17).method_27692(class_124.field_1054), var20 + var18, 100, 16777045);
      } else {
         var0.method_27534(var13, class_2561.method_43470(var8), var4 / 2, 100, 16777215);
      }

      overlayState();
      var1.flush();
   }

   private static void renderSleep(class_332 var0, Batcher2D var1, MenuPovActionClip var2, float var3, int var4, int var5, float var6, float var7) {
      float var9 = var2.opacity.isEmpty() ? 1.0F : var2.opacity.interpolate(var3, 1.0F);
      int var10 = MenuSleepOverlay.color(var9);
      if (var10 >>> 24 > 0) {
         var0.method_51739(class_1921.method_51785(), 0, 0, var4, var5, var10);
      }

      boolean var8 = var2.leaveBed.isEmpty() || Boolean.TRUE.equals(var2.leaveBed.interpolate(var3, true));
      if (var8) {
         drawButton(var0, var6, var7, var4 / 2 - 100, var5 - 40, 200, 20, class_2561.method_43471("multiplayer.stopSleeping"), true);
      }

      overlayState();
      var1.flush();
   }

   private static void drawButton(class_332 var0, float var1, float var2, int var3, int var4, int var5, int var6, class_2561 var7, boolean var8) {
      class_4185 var9 = class_4185.method_46430(var7, var0x -> {
      }).method_46434(var3, var4, var5, var6).method_46431();
      var9.field_22763 = var8;
      overlayState();
      var9.method_25394(var0, (int)var1, (int)var2, 0.0F);
      overlayState();
   }

   private static int scaleAlpha(int var0, float var1) {
      int var2 = Math.round((float)(var0 >>> 24 & 0xFF) * var1);
      return var2 << 24 | var0 & 16777215;
   }

   private static void overlayState() {
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
   }

   public static boolean hidesCursor(RecordedPovActions var0, float var1) {
      if (var0 == null) {
         return false;
      } else {
         MenuPovActionClip var3 = var0.getActiveMenu(var1);
         if (var3 == null) {
            return false;
         } else {
            float var4 = var3.getLocalTick(var1);
            String var2 = var3.state.isEmpty() ? "game_menu" : var3.state.interpolate(var4, "game_menu");
            if ("sleep".equals(var2)) {
               boolean var6 = var3.leaveBed.isEmpty() || Boolean.TRUE.equals(var3.leaveBed.interpolate(var4, true));
               if (!var6) {
                  return true;
               }
            }

            return !var3.cursorVisible.isEmpty() && !Boolean.TRUE.equals(var3.cursorVisible.interpolate(var4, true));
         }
      }
   }

   public static boolean blocksCrosshair(RecordedPovActions var0, float var1) {
      if (var0 == null) {
         return false;
      } else {
         MenuPovActionClip var3 = var0.getActiveMenu(var1);
         if (var3 == null) {
            return false;
         } else {
            float var4 = var3.getLocalTick(var1);
            String var2 = var3.state.isEmpty() ? "game_menu" : var3.state.interpolate(var4, "game_menu");
            return !"sleep".equals(var2) || !hidesCursor(var0, var1);
         }
      }
   }
}

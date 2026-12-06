package Glaxium.POV.actions.chat.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.ChatPovActionClip;
import Glaxium.POV.hud.HudState;
import Glaxium.POV.integration.mixin.minecraft.ChatScreenPovAccessor;
import Glaxium.POV.integration.mixin.minecraft.TextFieldWidgetPovAccessor;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_408;

public final class ChatActionRenderer {
   private ChatActionRenderer() {
   }

   public static void renderHUD(Batcher2D var0, RecordedPovActions var1, float var2, int var3, int var4, HudState var5) {
      renderHUD(var0, null, var1, var2, var2, var3, var4, var5);
   }

   public static void renderHUD(Batcher2D var0, Film var1, RecordedPovActions var2, float var3, float var4, int var5, int var6, HudState var7) {
      if (var2 != null || var1 != null) {
         class_332 var8 = var0.getContext();
         if (var8 != null) {
            ChatPovActionClip var9 = var2 != null ? var2.getActiveChat(var3) : null;
            boolean var10 = var9 != null && var9.barVisible.interpolate(var3 - (float)var9.tick.get().intValue(), false);
            int var11 = 0;
            if (var9 != null) {
               var11 = var9.chatScroll.interpolate(var3 - (float)var9.tick.get().intValue(), 0);
            }

            ChatHistoryRenderer.renderPlaybackHistory(var0, var1, var2, var3, var4, var5, var6, var10, var11);
            if (var9 != null) {
               float var12 = -1000.0F;
               float var13 = -1000.0F;
               boolean var14 = false;
               if (var7 != null && var7.cursorVisible && var7.cursorLayout != null) {
                  var14 = true;
                  var12 = (float)var5 / 2.0F + var7.cursorLayout.translate.x * 2.0F;
                  var13 = (float)var6 / 2.0F - var7.cursorLayout.translate.y * 2.0F;
               }

               renderChatClip(var0, var9, var3, var5, var6, var12, var13, var14);
            }
         }
      }
   }

   public static void renderChatClip(Batcher2D var0, ChatPovActionClip var1, float var2, int var3, int var4, float var5, float var6, boolean var7) {
      float var8 = var2 - (float)var1.tick.get().intValue();
      if (!(var8 < 0.0F) && !(var8 > (float)var1.duration.get().intValue())) {
         boolean var9 = var1.barVisible.interpolate(var8, true);
         if (var9) {
            String var10 = var1.text.interpolate(var8, "");
            int var11 = var1.cursorPos.interpolate(var8, var10.length());
            int var12 = var1.selStart.interpolate(var8, -1);
            int var13 = var1.selEnd.interpolate(var8, -1);
            boolean var14 = var1.showRecommendations.get();
            class_310 var15 = class_310.method_1551();
            class_327 var16 = var15.field_1772;
            if (var16 != null) {
               ChatInputBarRenderer.renderInputBar(var0, var16, var10, var11, var12, var13, var14, var3, var4, var5, var6, var7);
            }
         }
      }
   }

   public static void renderLiveChat(Batcher2D var0, class_408 var1, int var2, int var3) {
      class_310 var4 = class_310.method_1551();
      if (var4 != null) {
         class_332 var5 = var0.getContext();
         if (var5 != null) {
            class_327 var6 = var4.field_1772;
            if (var6 != null) {
               double var7 = var4.field_1729.method_1603() * (double)var4.method_22683().method_4486() / (double)var4.method_22683().method_4480();
               double var9 = var4.field_1729.method_1604() * (double)var4.method_22683().method_4502() / (double)var4.method_22683().method_4507();
               float var11 = (float)var7;
               float var12 = (float)var9;
               ChatHistoryRenderer.renderLiveHistory(var5, var2, var3);
               class_342 var13 = ((ChatScreenPovAccessor)var1).bbsPov$getChatField();
               if (var13 != null) {
                  String var14 = var13.method_1882();
                  int var15 = var13.method_1881();
                  int var16 = ((TextFieldWidgetPovAccessor)var13).bbsPov$getSelectionStart();
                  int var17 = ((TextFieldWidgetPovAccessor)var13).bbsPov$getSelectionEnd();
                  ChatInputBarRenderer.renderInputBar(var0, var6, var14, var15, var16, var17, true, var2, var3, var11, var12, true);
               }
            }
         }
      }
   }

   public static void renderExecutionTexts(Batcher2D var0, RecordedPovActions var1, float var2, int var3, int var4, boolean var5) {
      ChatHistoryRenderer.renderPlaybackHistory(var0, null, var1, var2, var2, var3, var4, var5, 0);
   }

   public static void renderExecutionTexts(Batcher2D var0, RecordedPovActions var1, float var2, int var3, int var4, boolean var5, int var6) {
      ChatHistoryRenderer.renderPlaybackHistory(var0, null, var1, var2, var2, var3, var4, var5, var6);
   }

   public static void renderExecutionTexts(
      Batcher2D var0, Film var1, RecordedPovActions var2, float var3, float var4, int var5, int var6, boolean var7, int var8
   ) {
      ChatHistoryRenderer.renderPlaybackHistory(var0, var1, var2, var3, var4, var5, var6, var7, var8);
   }
}

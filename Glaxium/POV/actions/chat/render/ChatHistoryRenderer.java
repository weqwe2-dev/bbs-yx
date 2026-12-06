package Glaxium.POV.actions.chat.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.chat.editor.UIExecutedTextKeyframeFactory;
import Glaxium.POV.actions.clip.ChatPovActionClip;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.mixin.minecraft.ChatHudPovAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_303.class_7590;

public final class ChatHistoryRenderer {
   private ChatHistoryRenderer() {
   }

   public static int getChatBgColor(float var0) {
      class_310 var1 = class_310.method_1551();
      double var2 = var1 != null && var1.field_1690 != null && var1.field_1690.method_42550() != null
         ? (Double)var1.field_1690.method_42550().method_41753()
         : 0.5;
      int var4 = (int)(255.0 * var2 * (double)var0);
      var4 = Math.max(0, Math.min(255, var4));
      return var4 << 24;
   }

   public static void renderPlaybackHistory(
      Batcher2D var0, Film var1, RecordedPovActions var2, float var3, float var4, int var5, int var6, boolean var7, int var8
   ) {
      if (var0 != null) {
         class_332 var9 = var0.getContext();
         class_310 var10 = class_310.method_1551();
         class_327 var11 = var10.field_1772;
         if (var11 != null) {
            ArrayList var12 = new ArrayList();
            if (var1 != null && var1.replays != null && !var1.replays.getList().isEmpty()) {
               for (Replay var14 : var1.replays.getList()) {
                  if (var14 != null) {
                     ReplayKeyframes var17 = var14.keyframes;
                     ReplayKeyframesPovAccess var15;
                     RecordedPovActions var16;
                     if (var14.keyframes instanceof ReplayKeyframesPovAccess && (var16 = (var15 = (ReplayKeyframesPovAccess)var17).bbsPov$getActions()) != null
                        )
                      {
                        int var18 = var14.looping.get();
                        float var19 = var18 > 0 ? var4 % (float)var18 : var4;
                        collectExecutionTexts(var16, 0.0F, var19, var12, var7);
                     }
                  }
               }
            } else if (var2 != null) {
               collectExecutionTexts(var2, 0.0F, var3, var12, var7);
            }

            if (!var12.isEmpty()) {
               var12.sort((var0x, var1x) -> Float.compare(var0x.globalTick, var1x.globalTick));
               int var30 = var6 - 40;
               byte var31 = 2;
               int var32 = var10.field_1705 != null && var10.field_1705.method_1743() != null
                  ? var10.field_1705.method_1743().method_1811()
                  : (
                     var10.field_1690 != null && var10.field_1690.method_42556() != null
                        ? (int)Math.ceil((Double)var10.field_1690.method_42556().method_41753() * 280.0 + 40.0)
                        : 320
                  );
               int var33 = Math.min(var31 + var32 + 4, var5 - 2);
               int var34 = var31 + 4;
               if (var7) {
                  int var38 = 20;
                  if (var10.field_1690 != null && var10.field_1690.method_41803() != null) {
                     var38 = Math.max(1, (int)Math.floor(((Double)var10.field_1690.method_41803().method_41753() * 160.0 + 20.0) / 9.0));
                  }

                  var38 = Math.min(var38, Math.max(1, (var30 - 20) / 9));
                  int var20 = var12.size();
                  int var21 = Math.max(0, var20 - var38);
                  int var22 = Math.max(0, Math.min(var8, var21));

                  int var35;
                  for (int var23 = 0; var23 < var38 && (var35 = var20 - 1 - var22 - var23) >= 0 && var35 < var20; var23++) {
                     ChatHistoryRenderer.ActiveExecutionText var24 = (ChatHistoryRenderer.ActiveExecutionText)var12.get(var35);
                     int var25 = var30 - var23 * 9;
                     if (var25 < 10) {
                        break;
                     }

                     String var26 = var24.text.replace("\r", "").replace("\n", "");
                     var0.box((float)var31, (float)(var25 - 1), (float)var33, (float)(var25 + 8), getChatBgColor(1.0F));
                     var0.flush();
                     String var27 = var26.replaceAll("§[0-9a-fk-orA-FK-OR]", "").trim();
                     if (!var27.startsWith("<")) {
                        var0.box((float)var31, (float)(var25 - 1), (float)(var31 + 2), (float)(var25 + 8), -3092272);
                        var0.flush();
                     }

                     if (var9 != null) {
                        var9.method_51433(var11, var26, var34, var25, -1, true);
                     }
                  }

                  if (var20 > var38) {
                     int var44 = var38 * 9;
                     int var46 = var20 * 9;
                     int var48 = Math.max(4, var44 * var44 / var46);
                     int var50 = var22 * var44 / var20;
                     int var52 = var30 + 8 - var50;
                     int var28 = var52 - var48;
                     int var29 = var33 - 4;
                     var0.box((float)var29, (float)var28, (float)(var29 + 1), (float)var52, -11907731);
                     var0.box((float)(var29 + 1), (float)var28, (float)(var29 + 2), (float)var52, -7499080);
                     var0.flush();
                  }
               } else {
                  int var36 = 10;
                  if (var10.field_1690 != null && var10.field_1690.method_41801() != null) {
                     var36 = Math.max(1, (int)Math.floor(((Double)var10.field_1690.method_41801().method_41753() * 160.0 + 20.0) / 9.0));
                  }

                  var36 = Math.min(var36, Math.max(1, (var30 - 20) / 9));
                  int var40 = 0;

                  for (int var41 = var12.size() - 1; var41 >= 0 && var40 < var36; var41--) {
                     ChatHistoryRenderer.ActiveExecutionText var43 = (ChatHistoryRenderer.ActiveExecutionText)var12.get(var41);
                     int var45 = var30 - var40 * 9;
                     if (var45 < 0) {
                        break;
                     }

                     float var47 = var43.duration - var43.age;
                     float var49 = 1.0F;
                     if (var47 < 20.0F) {
                        var49 = Math.max(0.0F, var47 / 20.0F);
                     }

                     int var42;
                     if ((var42 = (int)(255.0F * var49)) >= 4) {
                        int var51 = var42 << 24 | 16777215;
                        String var53 = var43.text.replace("\r", "").replace("\n", "");
                        var0.box((float)var31, (float)(var45 - 1), (float)var33, (float)(var45 + 8), getChatBgColor(var49));
                        var0.flush();
                        String var54 = var53.replaceAll("§[0-9a-fk-orA-FK-OR]", "").trim();
                        if (!var54.startsWith("<")) {
                           int var55 = var42 << 24 | 13684944;
                           var0.box((float)var31, (float)(var45 - 1), (float)(var31 + 2), (float)(var45 + 8), var55);
                           var0.flush();
                        }

                        if (var9 != null) {
                           var9.method_51433(var11, var53, var34, var45, var51, true);
                        }

                        var40++;
                     }
                  }
               }
            }
         }
      }
   }

   public static void renderLiveHistory(class_332 var0, int var1, int var2) {
      if (var0 != null) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         class_310 var4 = class_310.method_1551();
         if (var4 != null && var4.field_1705 != null && var4.field_1705.method_1743() != null) {
            class_327 var5 = var4.field_1772;
            if (var5 != null) {
               List var6 = ((ChatHudPovAccessor)var4.field_1705.method_1743()).bbsPov$getVisibleMessages();
               int var7 = ((ChatHudPovAccessor)var4.field_1705.method_1743()).bbsPov$getScrolledLines();
               if (var6 != null && !var6.isEmpty()) {
                  int var8 = var2 - 40;
                  byte var9 = 2;
                  int var10 = 320;
                  if (var4.field_1690 != null && var4.field_1690.method_42556() != null) {
                     var10 = (int)Math.ceil((Double)var4.field_1690.method_42556().method_41753() * 280.0 + 40.0);
                  }

                  int var11 = Math.min(var9 + var10 + 4, var1 - 2);
                  int var12 = var9 + 4;
                  int var13 = 20;
                  if (var4.field_1690 != null && var4.field_1690.method_41803() != null) {
                     var13 = Math.max(1, (int)Math.floor(((Double)var4.field_1690.method_41803().method_41753() * 160.0 + 20.0) / 9.0));
                  }

                  var13 = Math.min(var13, Math.max(1, (var8 - 20) / 9));
                  int var14 = var6.size();
                  int var15 = Math.max(0, var14 - var13);
                  int var16 = Math.max(0, Math.min(var7, var15));

                  int var3;
                  for (int var17 = 0; var17 < var13 && (var3 = var16 + var17) >= 0 && var3 < var14; var17++) {
                     class_7590 var18 = (class_7590)var6.get(var3);
                     if (var18 != null) {
                        int var19 = var8 - var17 * 9;
                        if (var19 < 10) {
                           break;
                        }

                        var0.method_25294(var9, var19 - 1, var11, var19 + 8, Integer.MIN_VALUE);
                        if (var18.comp_897() != null) {
                           int var20 = 0xFF000000 | var18.comp_897().comp_899() & 16777215;
                           var0.method_25294(var9, var19 - 1, var9 + 2, var19 + 8, var20);
                        }

                        var0.method_51430(var5, var18.comp_896(), var12, var19, -1, true);
                     }
                  }

                  if (var14 > var13) {
                     int var25 = var13 * 9;
                     int var26 = var14 * 9;
                     int var27 = Math.max(4, var25 * var25 / var26);
                     int var28 = var16 * var25 / var14;
                     int var21 = var8 + 8 - var28;
                     int var22 = var21 - var27;
                     int var23 = var11 - 4;
                     var0.method_25294(var23, var22, var23 + 1, var21, -11907731);
                     var0.method_25294(var23 + 1, var22, var23 + 2, var21, -7499080);
                  }
               }
            }
         }
      }
   }

   private static void collectExecutionTexts(RecordedPovActions var0, float var1, float var2, List<ChatHistoryRenderer.ActiveExecutionText> var3, boolean var4) {
      for (ChatPovActionClip var6 : var0.getClips(ChatPovActionClip.class)) {
         if (var6 != null && var6.executedText != null && !var6.executedText.isEmpty()) {
            float var7 = var1 + (float)var6.tick.get().intValue();

            for (Keyframe var9 : var6.executedText.getList()) {
               String var11;
               if (var9 != null
                  && var9.getValue() != null
                  && !((String)var9.getValue()).trim().isEmpty()
                  && (!UIExecutedTextKeyframeFactory.isHiddenFromHud(var11 = (String)var9.getValue()) || var4)) {
                  float var12 = var9.getTick();
                  float var13 = var7 + var12;
                  float var14 = var2 - var13;
                  float var10 = var9.getDuration() > 0.0F ? var9.getDuration() : 200.0F;
                  if (!(var14 < 0.0F) && (var4 || !(var14 >= var10))) {
                     String var16 = UIExecutedTextKeyframeFactory.getRawText(var11).replace("\r", "");
                     String[] var17 = var16.split("\n");

                     for (int var18 = 0; var18 < var17.length; var18++) {
                        String var19 = var17[var18];
                        if (var19 != null && !var19.trim().isEmpty()) {
                           var3.add(new ChatHistoryRenderer.ActiveExecutionText(var13 + (float)var18 * 1.0E-4F, var14, var10, var19));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static class ActiveExecutionText {
      final float globalTick;
      final float age;
      final float duration;
      final String text;

      ActiveExecutionText(float var1, float var2, float var3, String var4) {
         this.globalTick = var1;
         this.age = var2;
         this.duration = var3;
         this.text = var4;
      }
   }
}

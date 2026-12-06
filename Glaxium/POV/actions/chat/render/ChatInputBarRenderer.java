package Glaxium.POV.actions.chat.render;

import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

public final class ChatInputBarRenderer {
   private ChatInputBarRenderer() {
   }

   public static void renderInputBar(
      Batcher2D var0, class_327 var1, String var2, int var3, int var4, int var5, boolean var6, int var7, int var8, float var9, float var10, boolean var11
   ) {
      if (var0 != null && var1 != null) {
         class_332 var14 = var0.getContext();
         if (var2 == null) {
            var2 = "";
         }

         var3 = Math.max(0, Math.min(var3, var2.length()));
         int var15 = var8 - 14;
         int var16 = var8 - 2;
         byte var17 = 2;
         int var18 = var7 - 2;
         class_310 var19 = class_310.method_1551();
         int var20 = var19 != null && var19.field_1690 != null ? var19.field_1690.method_19344(Integer.MIN_VALUE) : ChatHistoryRenderer.getChatBgColor(1.0F);
         var0.box((float)var17, (float)var15, (float)var18, (float)var16, var20);
         var0.flush();
         byte var21 = 4;
         int var22 = var8 - 12;
         ChatCommandSuggestor.ParseResultInfo var23 = null;
         String var24 = null;
         if (var6 && var2.startsWith("/")) {
            var23 = ChatCommandSuggestor.getParsedInfo(var2, var3);
            var24 = ChatCommandSuggestor.renderCommandSuggestions(var14, var1, var2, var23, var21, var15, var7, var9, var10, var11);
         }

         boolean var25 = var4 >= 0 && var5 >= 0 && var4 != var5;
         int var26 = var25 ? Math.max(0, Math.min(var4, var5)) : -1;
         int var13 = var25 ? Math.min(var2.length(), Math.max(var4, var5)) : -1;
         if (!var25) {
            ChatCommandSuggestor.renderColoredCommandText(var14, var1, var2, var21, var22, var24, var23);
         } else {
            String var28 = var2.substring(0, var26);
            String var29 = var2.substring(var26, var13);
            String var30 = var2.substring(var13);
            ChatCommandSuggestor.renderColoredCommandText(var14, var1, var28, var21, var22, null, var23);
            int var32 = var1.method_1727(var29);
            int var31;
            var14.method_25294(var31 = var21 + var1.method_1727(var28), var22 - 1, var31 + var32, var22 + 9, -2147483393);
            var14.method_25303(var1, var29, var31, var22, -1);
            int var36;
            ChatCommandSuggestor.renderColoredCommandText(var14, var1, var30, var36 = var31 + var32, var22, var24, var23);
         }

         boolean var12 = System.currentTimeMillis() / 300L % 2L == 0L;
         if (var12 && !var25) {
            String var34 = var2.substring(0, var3);
            int var35 = var21 + var1.method_1727(var34);
            if (var3 < var2.length()) {
               var14.method_25294(var35, var22 - 1, var35 + 1, var22 + 9, -3092272);
            } else {
               var14.method_25303(var1, "_", var35, var22, -1);
            }
         }
      }
   }
}

package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.data.MerchantSnapshot;
import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_3532;
import net.minecraft.class_5250;

public final class MerchantGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final MerchantGuiRenderer INSTANCE = new MerchantGuiRenderer();
   private static final class_2960 EXP_BAR_BG = class_2960.method_60654("container/villager/experience_bar_background");
   private static final class_2960 EXP_BAR_CURRENT = class_2960.method_60654("container/villager/experience_bar_current");
   private static final class_2960 TRADE_ARROW = class_2960.method_60654("container/villager/trade_arrow");
   private static final class_2960 TRADE_ARROW_OUT_OF_STOCK = class_2960.method_60654("container/villager/trade_arrow_out_of_stock");
   private static final class_2960 DISCOUNT_STRIKETHROUGH = class_2960.method_60654("container/villager/discount_strikethrough");
   private static final class_2960 SCROLLER = class_2960.method_60654("container/villager/scroller");
   private static final class_2960 SCROLLER_DISABLED = class_2960.method_60654("container/villager/scroller_disabled");
   private static final class_2960 BUTTON = class_2960.method_60654("widget/button");
   private static final class_2960 BUTTON_HIGHLIGHTED = class_2960.method_60654("widget/button_highlighted");

   private MerchantGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      float var2 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var3 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      drawOffers(var1.batcher, var1.clip, var1.guiId, var1.localTick, var2, var3, var1.hover);
   }

   private static void drawOffers(Batcher2D var0, GuiPovActionClip var1, String var2, float var3, float var4, float var5, GuiPointerHover var6) {
      class_310 var12 = class_310.method_1551();
      class_327 var13 = var12.field_1772;
      class_5250 var14 = class_2561.method_43471("merchant.trades");
      int var15 = var13.method_27525(var14);
      var0.text(var14.getString(), (float)(49 - var15 / 2), 6.0F, 4210752, false);
      KeyframeChannel var16 = var1.getMerchantTitle(var2);
      String var17 = var16 != null && !var16.isEmpty() ? var16.interpolate(var3, "") : "";
      KeyframeChannel var18 = var1.getMerchantProfession(var2);
      int var19 = var18 != null && !var18.isEmpty() ? var18.interpolate(var3, 1) : 1;
      KeyframeChannel var20 = var1.getMerchantLevel(var2);
      int var21 = var20 != null && !var20.isEmpty() ? var20.interpolate(var3, 1) : 1;
      KeyframeChannel var22 = var1.getMerchantCanLevel(var2);
      boolean var23 = var22 == null || var22.isEmpty() || var22.interpolate(var3, true);
      String var24 = MerchantSnapshot.formatTitle(var17, var19, var21, var23 || var21 >= 1);
      int var25 = var13.method_1727(var24);
      int var26 = 136 + (102 - var25) / 2;
      var0.text(var24, (float)var26, 6.0F, 4210752, false);
      if (var23 && var21 < 5) {
         var0.flush();
         var0.getContext().method_52706(EXP_BAR_BG, 136, 16, 102, 5);
         KeyframeChannel var27 = var1.getMerchantExperience(var2);
         int var28 = var27 != null && !var27.isEmpty() ? var27.interpolate(var3, 0) : 0;
         short var29 = 0;
         short var30 = 10;
         if (var21 == 2) {
            var29 = 10;
            var30 = 70;
         } else if (var21 == 3) {
            var29 = 70;
            var30 = 150;
         } else if (var21 == 4) {
            var29 = 150;
            var30 = 250;
         }

         float var31 = class_3532.method_15363((float)(var28 - var29) / (float)(var30 - var29), 0.0F, 1.0F);
         int var32 = Math.round(102.0F * var31);
         if (var32 > 0) {
            var0.getContext().method_52708(EXP_BAR_CURRENT, 102, 5, 0, 0, 136, 16, var32, 5);
         }
      }

      KeyframeChannel var9;
      List var11;
      if ((var11 = MerchantSnapshot.parse((var9 = var1.getMerchantOffers(var2)) != null && !var9.isEmpty() ? var9.interpolate(var3, "") : "")).isEmpty()) {
         var11 = getDefaultOffers(var19);
      }

      KeyframeChannel var8;
      int var48 = (var8 = var1.getMerchantScrollOffset(var2)) != null && !var8.isEmpty() ? var8.interpolate(var3, 0) : 0;
      int var50 = Math.max(0, var11.size() - 7);
      var48 = class_3532.method_15340(var48, 0, var50);
      KeyframeChannel var51 = var1.getMerchantSelectedOffer(var2);
      int var52 = var51 != null && !var51.isEmpty() ? var51.interpolate(var3, 0) : 0;

      int var7;
      for (int var53 = 0; var53 < 7 && (var7 = var48 + var53) < var11.size(); var53++) {
         MerchantSnapshot.ParsedOffer var35 = (MerchantSnapshot.ParsedOffer)var11.get(var7);
         byte var36 = 5;
         int var37 = 16 + var53 * 20;
         boolean var38 = var4 >= (float)var36 && var4 <= (float)(var36 + 88) && var5 >= (float)var37 && var5 <= (float)(var37 + 20);
         boolean var39 = var7 == var52;
         var0.getContext().method_52706(var38 ? BUTTON_HIGHLIGHTED : BUTTON, var36, var37, 88, 20);
         if (var39) {
            var0.box((float)var36, (float)var37, (float)(var36 + 88), (float)(var37 + 1), -1);
            var0.box((float)var36, (float)(var37 + 19), (float)(var36 + 88), (float)(var37 + 20), -1);
            var0.box((float)var36, (float)var37, (float)(var36 + 1), (float)(var37 + 20), -1);
            var0.box((float)(var36 + 87), (float)var37, (float)(var36 + 88), (float)(var37 + 20), -1);
         }

         if (var35.disabled()) {
            var0.getContext().method_52706(TRADE_ARROW_OUT_OF_STOCK, var36 + 50, var37 + 3, 10, 9);
         } else {
            var0.getContext().method_52706(TRADE_ARROW, var36 + 50, var37 + 3, 10, 9);
         }

         class_1799 var40 = var35.buy1();
         if (var40 != null && !var40.method_7960()) {
            GuiSlotRenderer.drawSlotItem(var0, var40, var36 + 5, var37 + 1);
            boolean var41 = var4 >= (float)(var36 + 5) && var4 <= (float)(var36 + 21) && var5 >= (float)(var37 + 1) && var5 <= (float)(var37 + 17);
            if (var41) {
               var6.item = var40;
               var6.itemGroup = false;
            }

            if (var35.specialPrice() < 0) {
               int var43 = var40.method_7947();
               String var44 = String.valueOf(var43);
               int var45 = var13.method_1727(var44);
               int var46 = var36 + 5 + 16 - var45;
               int var47 = var37 + 1 + 9;
               var0.getContext().method_52706(DISCOUNT_STRIKETHROUGH, var46 - 1, var47 + 4, var45 + 2, 2);
            }
         }

         class_1799 var34;
         if ((var34 = var35.buy2()) != null && !var34.method_7960()) {
            GuiSlotRenderer.drawSlotItem(var0, var34, var36 + 35, var37 + 1);
            boolean var56 = var4 >= (float)(var36 + 35) && var4 <= (float)(var36 + 51) && var5 >= (float)(var37 + 1) && var5 <= (float)(var37 + 17);
            if (var56) {
               var6.item = var34;
               var6.itemGroup = false;
            }
         }

         class_1799 var33;
         if ((var33 = var35.sell()) != null && !var33.method_7960()) {
            GuiSlotRenderer.drawSlotItem(var0, var33, var36 + 68, var37 + 1);
            boolean var55 = var4 >= (float)(var36 + 68) && var4 <= (float)(var36 + 84) && var5 >= (float)(var37 + 1) && var5 <= (float)(var37 + 17);
            if (var55) {
               var6.item = var33;
               var6.itemGroup = false;
            }
         }
      }

      if (var11.size() <= 7) {
         var0.getContext().method_52706(SCROLLER_DISABLED, 94, 18, 6, 27);
      } else {
         int var54 = 18 + Math.round(112.0F * ((float)var48 / (float)var50));
         var0.getContext().method_52706(SCROLLER, 94, var54, 6, 27);
      }
   }

   private static List<MerchantSnapshot.ParsedOffer> getDefaultOffers(int var0) {
      ArrayList var1 = new ArrayList();
      switch (var0) {
         case 1:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8713, 15), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 5), class_1799.field_8037, new class_1799(class_1802.field_8743, 1), 0, 12, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 4), class_1799.field_8037, new class_1799(class_1802.field_8660, 1), 0, 12, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 7), class_1799.field_8037, new class_1799(class_1802.field_8396, 1), 0, 12, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 9), class_1799.field_8037, new class_1799(class_1802.field_8523, 1), 0, 12, 0, false
               )
            );
            break;
         case 2:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8726, 14), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8544, 5), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8389, 15), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8261, 5), 0, 16, 0, false
               )
            );
            break;
         case 3:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8407, 24), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 7), new class_1799(class_1802.field_8251, 1), new class_1799(class_1802.field_8895, 1), 0, 12, 0, false
               )
            );
            break;
         case 4:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8511, 32), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8725, 2), 0, 12, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8759, 1), 0, 12, 0, false
               )
            );
            break;
         case 5:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8861, 20), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8567, 26), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8179, 22), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8229, 6), 0, 16, 0, false
               )
            );
            break;
         case 6:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8429, 20), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), new class_1799(class_1802.field_8429, 1), new class_1799(class_1802.field_8373, 1), 0, 16, 0, false
               )
            );
            break;
         case 7:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8600, 32), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8107, 16), 0, 12, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1),
                  new class_1799(class_1802.field_8110, 10),
                  new class_1799(class_1802.field_8145, 10),
                  0,
                  12,
                  0,
                  false
               )
            );
            break;
         case 8:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8745, 6), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 7), class_1799.field_8037, new class_1799(class_1802.field_8570, 1), 0, 12, 0, false
               )
            );
            break;
         case 9:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8407, 24), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 9), new class_1799(class_1802.field_8529, 1), new class_1799(class_1802.field_8598, 1), 0, 12, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 9), class_1799.field_8037, new class_1799(class_1802.field_8536, 1), 0, 12, 0, false
               )
            );
            break;
         case 10:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8696, 10), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8621, 10), 0, 16, 0, false
               )
            );
            break;
         case 11:
         default:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8713, 15), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 4), class_1799.field_8037, new class_1799(class_1802.field_8660, 1), 0, 12, 0, false
               )
            );
            break;
         case 12:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_19044, 18), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 2), class_1799.field_8037, new class_1799(class_1802.field_8868, 1), 0, 12, 0, false
               )
            );
            break;
         case 13:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8713, 15), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8062, 1), 0, 12, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8387, 1), 0, 12, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 1), class_1799.field_8037, new class_1799(class_1802.field_8776, 1), 0, 12, 0, false
               )
            );
            break;
         case 14:
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8713, 15), class_1799.field_8037, new class_1799(class_1802.field_8687, 1), 0, 16, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 3), class_1799.field_8037, new class_1799(class_1802.field_8475, 1), 0, 12, 0, false
               )
            );
            var1.add(
               new MerchantSnapshot.ParsedOffer(
                  new class_1799(class_1802.field_8687, 2), class_1799.field_8037, new class_1799(class_1802.field_8371, 1), 0, 12, 0, false
               )
            );
      }

      return var1;
   }
}

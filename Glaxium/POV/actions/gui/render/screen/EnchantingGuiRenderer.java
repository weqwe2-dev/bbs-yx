package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.data.EnchantmentSnapshot;
import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.actions.gui.render.common.GuiTextRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_124;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_487;
import net.minecraft.class_5244;
import net.minecraft.class_5348;
import net.minecraft.class_557;
import net.minecraft.class_5602;
import net.minecraft.class_7833;
import net.minecraft.class_7924;
import net.minecraft.class_6880.class_6883;

public final class EnchantingGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final EnchantingGuiRenderer INSTANCE = new EnchantingGuiRenderer();
   private static final class_2960 ENCHANTING_BOOK_TEXTURE = class_2960.method_60654("textures/entity/enchanting_table_book.png");
   private static final class_2960 ENCHANTMENT_SLOT = class_2960.method_60654("container/enchanting_table/enchantment_slot");
   private static final class_2960 ENCHANTMENT_SLOT_HIGHLIGHTED = class_2960.method_60654("container/enchanting_table/enchantment_slot_highlighted");
   private static final class_2960 ENCHANTMENT_SLOT_DISABLED = class_2960.method_60654("container/enchanting_table/enchantment_slot_disabled");
   private static final class_2960[] ENCHANTMENT_LEVELS = new class_2960[]{
      class_2960.method_60654("container/enchanting_table/level_1"),
      class_2960.method_60654("container/enchanting_table/level_2"),
      class_2960.method_60654("container/enchanting_table/level_3")
   };
   private static final class_2960[] ENCHANTMENT_LEVELS_DISABLED = new class_2960[]{
      class_2960.method_60654("container/enchanting_table/level_1_disabled"),
      class_2960.method_60654("container/enchanting_table/level_2_disabled"),
      class_2960.method_60654("container/enchanting_table/level_3_disabled")
   };
   private static class_557 enchantingBook;

   private EnchantingGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      float var2 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var3 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      drawBook(var1.batcher, var1.clip, var1.localTick, var1.opacity);
      drawOffers(var1.batcher, var1.clip, var1.localTick, var2, var3, var1.hover);
   }

   private static void drawBook(Batcher2D var0, GuiPovActionClip var1, float var2, float var3) {
      if (enchantingBook == null) {
         enchantingBook = new class_557(class_310.method_1551().method_31974().method_32072(class_5602.field_27685));
      }

      float var4 = enchantingBookOpen(var1, var2);
      var0.getContext().method_51452();
      RenderSystem.enableDepthTest();
      RenderSystem.depthMask(true);
      RenderSystem.clear(256, class_310.field_1703);
      class_308.method_34742();
      class_4587 var5 = var0.getContext().method_51448();
      var5.method_22903();
      var5.method_46416(33.0F, 31.0F, 100.0F);
      var5.method_22905(-40.0F, 40.0F, 40.0F);
      var5.method_22907(class_7833.field_40714.rotationDegrees(25.0F));
      float var6 = 1.0F - var4;
      var5.method_46416(var6 * 0.2F, var6 * 0.1F, var6 * 0.25F);
      var5.method_22907(class_7833.field_40716.rotationDegrees(-var6 * 90.0F - 90.0F));
      var5.method_22907(class_7833.field_40714.rotationDegrees(180.0F));
      float var7 = var4 > 0.0F ? var2 * 0.02F : 0.0F;
      float var8 = class_3532.method_15363(class_3532.method_22450(var7 + 0.25F) * 1.6F - 0.3F, 0.0F, 1.0F);
      float var9 = class_3532.method_15363(class_3532.method_22450(var7 + 0.75F) * 1.6F - 0.3F, 0.0F, 1.0F);
      enchantingBook.method_17073(0.0F, var8, var9, var4);
      class_4588 var10 = var0.getContext().method_51450().getBuffer(enchantingBook.method_23500(ENCHANTING_BOOK_TEXTURE));
      enchantingBook.method_2828(var5, var10, 15728880, class_4608.field_21444, (int)(var3 * 255.0F) << 24 | 16777215);
      var0.getContext().method_51452();
      var5.method_22909();
      RenderSystem.clear(256, class_310.field_1703);
      class_308.method_24211();
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
   }

   private static float enchantingBookOpen(GuiPovActionClip var0, float var1) {
      if (var0.enchantBookOpen != null && !var0.enchantBookOpen.isEmpty()) {
         return class_3532.method_15363(var0.enchantBookOpen.interpolate(var1, 0.0F), 0.0F, 1.0F);
      } else {
         for (int[] var6 : EnchantmentSnapshot.parse(GuiTextRenderer.sampleString(var0.enchantOffers, var1, ""))) {
            if (var6[0] > 0) {
               return 1.0F;
            }
         }

         if (!var0.enchantOffers.isEmpty()) {
            return 0.0F;
         } else {
            class_1799 var7 = GuiSlotRenderer.sampleSlot(var0, "enchanting_table", "item", var1);
            return !var7.method_7960() && var7.method_7923() ? 1.0F : 0.0F;
         }
      }
   }

   private static void drawOffers(Batcher2D var0, GuiPovActionClip var1, float var2, float var3, float var4, GuiPointerHover var5) {
      int[][] var6 = EnchantmentSnapshot.parse(GuiTextRenderer.sampleString(var1.enchantOffers, var2, ""));
      int var7 = GuiTextRenderer.sampleInt(var1.enchantSeed, var2, 0);
      int var8 = GuiTextRenderer.sampleInt(var1.enchantPlayerLevel, var2, 0);
      boolean var9 = GuiTextRenderer.sampleBool(var1.enchantCreative, var2, false);
      int var10 = GuiSlotRenderer.sampleSlot(var1, "enchanting_table", "lapis", var2).method_7947();
      class_327 var11 = class_310.method_1551().field_1772;
      class_487.method_2481().method_2480((long)var7);

      for (int var12 = 0; var12 < 3; var12++) {
         int var16 = var6[var12][0];
         byte var17 = 60;
         int var18 = 14 + 19 * var12;
         if (var16 <= 0) {
            var0.getContext().method_52706(ENCHANTMENT_SLOT_DISABLED, var17, var18, 108, 19);
         } else {
            String var19 = Integer.toString(var16);
            int var20 = 86 - var11.method_1727(var19);
            class_5348 var21 = class_487.method_2481().method_2479(var11, var20);
            int var22 = 6839882;
            boolean var23 = var9 || var10 >= var12 + 1 && var8 >= var16;
            boolean var15 = var3 >= (float)var17 && var4 >= (float)var18 && var3 < (float)(var17 + 108) && var4 < (float)(var18 + 19);
            if (!var23) {
               var0.getContext().method_52706(ENCHANTMENT_SLOT_DISABLED, var17, var18, 108, 19);
               var0.getContext().method_52706(ENCHANTMENT_LEVELS_DISABLED[var12], var17 + 1, var18 + 1, 16, 16);
               var0.getContext().method_51440(var11, var21, var17 + 20, var18 + 2, var20, (var22 & 16711422) >> 1);
               var22 = 4226832;
            } else {
               var0.getContext().method_52706(var15 ? ENCHANTMENT_SLOT_HIGHLIGHTED : ENCHANTMENT_SLOT, var17, var18, 108, 19);
               if (var15) {
                  var22 = 16777088;
               }

               var0.getContext().method_52706(ENCHANTMENT_LEVELS[var12], var17 + 1, var18 + 1, 16, 16);
               var0.getContext().method_51440(var11, var21, var17 + 20, var18 + 2, var20, var22);
               var22 = var15 ? 16777088 : 8453920;
            }

            var0.getContext().method_25303(var11, var19, var17 + 20 + 86 - var11.method_1727(var19), var18 + 2, var22);
            boolean var14 = var3 >= (float)var17 && var4 >= (float)var18 && var3 < (float)(var17 + 108) && var4 < (float)(var18 + 17);
            List var13;
            if (var14 && !(var13 = enchantmentClueTooltip(var6[var12][1], var6[var12][2], var16, var12 + 1, var10, var8, var9)).isEmpty()) {
               var5.lines = var13;
            }
         }
      }
   }

   private static List<class_2561> enchantmentClueTooltip(int var0, int var1, int var2, int var3, int var4, int var5, boolean var6) {
      class_6883 var7 = (class_6883)class_310.method_1551().field_1687.method_30349().method_30530(class_7924.field_41265).method_40265(var0).orElse(null);
      if (var7 != null && var1 >= 0 && var2 > 0) {
         ArrayList var8 = new ArrayList();
         var8.add(class_2561.method_43469("container.enchant.clue", new Object[]{class_1887.method_8179(var7, var1)}).method_27692(class_124.field_1068));
         if (var6) {
            return var8;
         } else {
            var8.add(class_5244.field_39003);
            if (var5 < var2) {
               var8.add(class_2561.method_43469("container.enchant.level.requirement", new Object[]{var2}).method_27692(class_124.field_1061));
               return var8;
            } else {
               var8.add(
                  (var3 == 1
                        ? class_2561.method_43471("container.enchant.lapis.one")
                        : class_2561.method_43469("container.enchant.lapis.many", new Object[]{var3}))
                     .method_27692(var4 >= var3 ? class_124.field_1080 : class_124.field_1061)
               );
               var8.add(
                  (var3 == 1
                        ? class_2561.method_43471("container.enchant.level.one")
                        : class_2561.method_43469("container.enchant.level.many", new Object[]{var3}))
                     .method_27692(class_124.field_1080)
               );
               return var8;
            }
         }
      } else {
         return List.of();
      }
   }
}

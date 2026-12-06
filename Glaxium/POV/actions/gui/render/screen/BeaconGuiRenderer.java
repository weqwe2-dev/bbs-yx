package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.render.GuiPointerHover;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.actions.gui.render.common.GuiTextRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1058;
import net.minecraft.class_1291;
import net.minecraft.class_1294;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_6880;

public final class BeaconGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final BeaconGuiRenderer INSTANCE = new BeaconGuiRenderer();

   private BeaconGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      float var2 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var3 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      drawChrome(var1.batcher, var1.clip, var1.guiId, var1.localTick, var2, var3, var1.hover);
   }

   @Override
   public void drawLateItems(GuiRenderContext var1) {
      drawPaymentIcons(var1.batcher);
   }

   private static void drawChrome(Batcher2D var0, GuiPovActionClip var1, String var2, float var3, float var4, float var5, GuiPointerHover var6) {
      var0.flush();
      class_332 var7 = var0.getContext();
      class_2960 var8 = class_2960.method_60655("minecraft", "textures/gui/container/beacon.png");
      class_327 var9 = class_310.method_1551().field_1772;
      String var10 = "Primary Power";
      String var11 = "Secondary Power";
      int var12 = var9.method_1727(var10);
      int var13 = var9.method_1727(var11);
      var7.method_25303(var9, var10, 62 - var12 / 2, 10, 14737632);
      var7.method_25303(var9, var11, 169 - var13 / 2, 10, 14737632);
      var7.method_51448().method_22903();
      var7.method_51448().method_46416(0.0F, 0.0F, 10.0F);
      int var14 = var1.beaconPrimary.isEmpty() ? 0 : var1.beaconPrimary.interpolate(var3, 0);
      int var15 = var1.beaconSecondary.isEmpty() ? 0 : var1.beaconSecondary.interpolate(var3, 0);
      int var16 = var1.beaconLevel.isEmpty() ? 0 : var1.beaconLevel.interpolate(var3, 0);
      KeyframeChannel var17 = var1.getGuiSlot(var2, "payment");
      class_1799 var18 = var17 != null && !var17.isEmpty() ? var17.interpolate(var3, class_1799.field_8037) : class_1799.field_8037;
      boolean var19 = var18 != null && !var18.method_7960();
      drawBeaconButton(var7, 58, 27, class_1294.field_5904, var16 >= 1, var14 == 1, var4, var5, var6);
      drawBeaconButton(var7, 80, 27, class_1294.field_5917, var16 >= 1, var14 == 2, var4, var5, var6);
      drawBeaconButton(var7, 58, 51, class_1294.field_5907, var16 >= 2, var14 == 3, var4, var5, var6);
      drawBeaconButton(var7, 80, 51, class_1294.field_5913, var16 >= 2, var14 == 4, var4, var5, var6);
      drawBeaconButton(var7, 69, 75, class_1294.field_5910, var16 >= 3, var14 == 5, var4, var5, var6);
      drawBeaconButton(var7, 144, 47, class_1294.field_5924, var16 >= 4, var15 == 1, var4, var5, var6);
      class_6880 var20 = beaconPrimaryEffect(var14);
      if (var16 >= 4 && var20 != null) {
         drawBeaconButton(var7, 168, 47, var20, true, var15 == 2, var4, var5, var6);
      }

      boolean var21 = GuiTextRenderer.inBounds(var4, var5, 164, 107, 22, 22);
      boolean var22 = GuiTextRenderer.inBounds(var4, var5, 190, 107, 22, 22);
      String var23 = var19 && var14 != 0 ? (var21 ? "container/beacon/button_highlighted" : "container/beacon/button") : "container/beacon/button_disabled";
      var7.method_52706(class_2960.method_60654(var23), 164, 107, 22, 22);
      var7.method_52706(class_2960.method_60654(var22 ? "container/beacon/button_highlighted" : "container/beacon/button"), 190, 107, 22, 22);
      var7.method_51422(var19 && var14 != 0 ? 1.0F : 0.45F, var19 && var14 != 0 ? 1.0F : 0.45F, var19 && var14 != 0 ? 1.0F : 0.45F, 1.0F);
      var7.method_52706(class_2960.method_60654("container/beacon/confirm"), 166, 109, 18, 18);
      var7.method_51422(1.0F, 1.0F, 1.0F, 1.0F);
      var7.method_52706(class_2960.method_60654("container/beacon/cancel"), 192, 109, 18, 18);
      var7.method_51448().method_22909();
      var7.method_51452();
      var0.flush();
   }

   private static void drawBeaconButton(
      class_332 var0, int var1, int var2, class_6880<class_1291> var3, boolean var4, boolean var5, float var6, float var7, GuiPointerHover var8
   ) {
      boolean var9 = GuiTextRenderer.inBounds(var6, var7, var1, var2, 22, 22);
      String var10 = var5
         ? "container/beacon/button_selected"
         : (!var4 ? "container/beacon/button_disabled" : (var9 ? "container/beacon/button_highlighted" : "container/beacon/button"));
      var0.method_52706(class_2960.method_60654(var10), var1, var2, 22, 22);
      if (var3 != null) {
         class_1058 var11 = class_310.method_1551().method_18505().method_18663(var3);
         if (var11 != null) {
            var0.method_25298(var1 + 2, var2 + 2, 0, 18, 18, var11);
         }

         if (var9) {
            var8.widget = ((class_1291)var3.comp_349()).method_5560();
         }
      }
   }

   private static class_6880<class_1291> beaconPrimaryEffect(int var0) {
      return switch (var0) {
         case 1 -> class_1294.field_5904;
         case 2 -> class_1294.field_5917;
         case 3 -> class_1294.field_5907;
         case 4 -> class_1294.field_5913;
         case 5 -> class_1294.field_5910;
         default -> null;
      };
   }

   private static void drawPaymentIcons(Batcher2D var0) {
      class_332 var1 = var0.getContext();
      class_308.method_24211();
      var1.method_51448().method_22903();
      var1.method_51448().method_46416(0.0F, 0.0F, 100.0F);
      var1.method_51427(new class_1799(class_1802.field_22020), 20, 109);
      var1.method_51427(new class_1799(class_1802.field_8687), 41, 109);
      var1.method_51427(new class_1799(class_1802.field_8477), 63, 109);
      var1.method_51427(new class_1799(class_1802.field_8695), 86, 109);
      var1.method_51427(new class_1799(class_1802.field_8620), 108, 109);
      var1.method_51448().method_22909();
   }
}

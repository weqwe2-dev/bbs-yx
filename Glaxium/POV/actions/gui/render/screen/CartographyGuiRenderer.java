package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2389;
import net.minecraft.class_2960;

public final class CartographyGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final CartographyGuiRenderer INSTANCE = new CartographyGuiRenderer();
   private static final class_2960 SCALED_MAP_TEXTURE = class_2960.method_60654("container/cartography_table/scaled_map");
   private static final class_2960 DUPLICATED_MAP_TEXTURE = class_2960.method_60654("container/cartography_table/duplicated_map");
   private static final class_2960 MAP_TEXTURE = class_2960.method_60654("container/cartography_table/map");
   private static final class_2960 LOCKED_TEXTURE = class_2960.method_60654("container/cartography_table/locked");

   private CartographyGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      drawChrome(var1.batcher, var1.clip, var1.guiId, var1.localTick);
   }

   private static void drawChrome(Batcher2D var0, GuiPovActionClip var1, String var2, float var3) {
      KeyframeChannel var7 = var1.getGuiSlot(var2, "addition");
      class_1799 var8 = var7 != null && !var7.isEmpty() ? var7.interpolate(var3, class_1799.field_8037) : class_1799.field_8037;
      KeyframeChannel var9 = var1.getGuiSlot(var2, "map");
      if (var9 != null && !var9.isEmpty()) {
         class_1799 var10000 = var9.interpolate(var3, class_1799.field_8037);
      }

      boolean var11 = var8 != null
         && !var8.method_7960()
         && (var8.method_31574(class_1802.field_8895) || var8.method_31574(class_1802.field_8204) || var8.method_31574(class_1802.field_8407));
      class_1747 var4;
      class_1792 var5;
      boolean var6 = var8 != null
         && !var8.method_7960()
         && (
            var8.method_31574(class_1802.field_8141)
               || (var5 = var8.method_7909()) instanceof class_1747 && (var4 = (class_1747)var5).method_7711() instanceof class_2389
         );
      if (var11) {
         var0.getContext().method_52706(DUPLICATED_MAP_TEXTURE, 83, 13, 50, 66);
         var0.getContext().method_52706(DUPLICATED_MAP_TEXTURE, 67, 29, 50, 66);
      } else if (var6) {
         var0.getContext().method_52706(MAP_TEXTURE, 67, 13, 66, 66);
         var0.getContext().method_52706(LOCKED_TEXTURE, 66, 12, 66, 66);
      } else {
         var0.getContext().method_52706(MAP_TEXTURE, 67, 13, 66, 66);
      }
   }

   @Override
   public void drawLateItems(GuiRenderContext var1) {
   }
}

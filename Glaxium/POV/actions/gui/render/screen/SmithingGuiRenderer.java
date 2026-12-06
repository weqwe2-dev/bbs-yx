package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_1304;
import net.minecraft.class_1531;
import net.minecraft.class_1738;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_490;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SmithingGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final SmithingGuiRenderer INSTANCE = new SmithingGuiRenderer();
   private static final Quaternionf SMITHING_ARMOR_STAND_ROTATION = new Quaternionf().rotationXYZ(0.43633232F, 0.0F, (float) Math.PI);

   private SmithingGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      class_1799 var3 = GuiSlotRenderer.sampleSlot(var1.clip, "smithing_table", "template", var1.localTick);
      class_1799 var4 = GuiSlotRenderer.sampleSlot(var1.clip, "smithing_table", "base", var1.localTick);
      class_1799 var5 = GuiSlotRenderer.sampleSlot(var1.clip, "smithing_table", "addition", var1.localTick);
      class_1799 var6 = GuiSlotRenderer.sampleSlot(var1.clip, "smithing_table", "result", var1.localTick);
      boolean var7 = !var3.method_7960() || !var4.method_7960() || !var5.method_7960();
      boolean var2 = var7 && var6.method_7960();
      if (var2) {
         var1.batcher.getContext().method_25290(var1.entry.texture, 65, 46, 176.0F, 0.0F, 28, 21, 256, 256);
      }
   }

   @Override
   public void drawPreview(GuiRenderContext var1) {
      if (!var1.skipEntityPreview) {
         drawArmorStand(var1);
      }
   }

   private static void drawArmorStand(GuiRenderContext var0) {
      class_310 var1 = class_310.method_1551();
      if (var1.field_1687 != null) {
         class_1531 var2 = new class_1531(var1.field_1687, 0.0, 0.0, 0.0);
         var2.method_6907(true);
         var2.method_6913(true);
         var2.field_6283 = 210.0F;
         var2.method_36457(25.0F);
         var2.field_6241 = var2.method_36454();
         var2.field_6259 = var2.method_36454();

         for (class_1304 var6 : class_1304.values()) {
            var2.method_5673(var6, class_1799.field_8037);
         }

         class_1799 var12 = GuiSlotRenderer.sampleSlot(var0.clip, "smithing_table", "result", var0.localTick);
         if (var12 != null && !var12.method_7960()) {
            class_1799 var13 = var12.method_7972();
            if (var13.method_7909() instanceof class_1738 var15) {
               var2.method_5673(var15.method_7685(), var13);
            } else {
               var2.method_5673(class_1304.field_6171, var13);
            }
         }

         try {
            var0.batcher.flush();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.clear(256, class_310.field_1703);
            class_490.method_48472(var0.batcher.getContext(), 141.0F, 75.0F, 25.0F, new Vector3f(), SMITHING_ARMOR_STAND_ROTATION, null, var2);
            var0.batcher.getContext().method_51452();
            var0.batcher.flush();
         } catch (Exception var10) {
         } finally {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
         }
      }
   }
}

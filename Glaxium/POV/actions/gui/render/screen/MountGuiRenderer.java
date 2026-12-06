package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiEntityPreviewRenderer;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.integration.access.minecraft.AbstractHorseEntityPovAccess;
import Glaxium.POV.integration.access.minecraft.HorseEntityPovAccess;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_1277;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1495;
import net.minecraft.class_1496;
import net.minecraft.class_1498;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_310;

public final class MountGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final MountGuiRenderer INSTANCE = new MountGuiRenderer();
   private static final int HORSE_SADDLED_FLAG = 4;
   private static class_1498 previewHorse;
   private static class_1495 previewDonkey;

   private MountGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawPreview(GuiRenderContext var1) {
      if (!var1.skipEntityPreview) {
         drawMount(var1);
      }
   }

   private static void drawMount(GuiRenderContext var0) {
      class_310 var2 = class_310.method_1551();
      if (var2.field_1687 != null) {
         Object var1 = "donkey".equals(var0.guiId) ? donkeyPreview(var2.field_1687) : horsePreview(var2.field_1687);
         if (var1 != null) {
            applyMountPreviewState((class_1496)var1, var0.clip, var0.guiId, var0.localTick);
            float var4 = 52.0F;
            float var5 = 44.0F;
            byte var6 = 17;
            float var7 = var0.cursorVisible ? var0.cursorGuiX : var4;
            float var8 = var0.cursorVisible ? var0.cursorGuiY : var5;

            try {
               var0.batcher.flush();
               RenderSystem.enableDepthTest();
               RenderSystem.depthMask(true);
               RenderSystem.clear(256, class_310.field_1703);
               GuiEntityPreviewRenderer.draw(var0.batcher.getContext(), var4, var5, var6, 0.25F, var7, var8, (class_1309)var1);
               var0.batcher.flush();
            } catch (Exception var13) {
            } finally {
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
            }
         }
      }
   }

   private static class_1498 horsePreview(class_1937 var0) {
      if ((previewHorse == null || previewHorse.method_37908() != var0) && (previewHorse = (class_1498)class_1299.field_6139.method_5883(var0)) != null) {
         previewHorse.method_5803(true);
      }

      return previewHorse;
   }

   private static class_1495 donkeyPreview(class_1937 var0) {
      if ((previewDonkey == null || previewDonkey.method_37908() != var0) && (previewDonkey = (class_1495)class_1299.field_6067.method_5883(var0)) != null) {
         previewDonkey.method_5803(true);
      }

      return previewDonkey;
   }

   private static void applyMountPreviewState(class_1496 var0, GuiPovActionClip var1, String var2, float var3) {
      if (var0 instanceof class_1498 var5) {
         ((HorseEntityPovAccess)var5).bbsPov$setHorseVariant(GuiPovActionClip.packHorseVariant(var1.sampleHorseVariant(var2, var3)));
      }

      if (var0 instanceof class_1495 var10) {
         var10.method_6704(var1.isMountChestOpen(var2, var3));
      }

      class_1799 var4;
      boolean var11 = (var4 = GuiSlotRenderer.sampleSlot(var1, var2, "saddle", var3)) != null && !var4.method_7960();
      AbstractHorseEntityPovAccess var6 = (AbstractHorseEntityPovAccess)var0;
      var6.bbsPov$setHorseFlag(4, var11);
      class_1277 var7 = var6.bbsPov$getItems();
      if (var7 != null) {
         var7.method_5447(0, var11 ? var4.method_7972() : class_1799.field_8037);
      }

      if (var0 instanceof class_1498) {
         class_1799 var8 = GuiSlotRenderer.sampleSlot(var1, var2, "armor", var3);
         class_1799 var9 = var8 != null && !var8.method_7960() ? var8.method_7972() : class_1799.field_8037;
         var0.method_5673(class_1304.field_48824, var9);
      }
   }
}

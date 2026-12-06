package Glaxium.POV.actions.gui.render;

import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.render.common.GuiEntityPreviewRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.actions.statuseffect.render.StatusEffectActionRenderer;
import Glaxium.POV.hand.RecordedHandData;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_4587;

public final class GuiActionRenderer {
   static final GuiScreenChrome FALLBACK_CHROME = new GuiScreenChrome() {
      @Override
      public void drawPreview(GuiRenderContext var1) {
         if ("inventory".equals(var1.guiId)) {
            GuiEntityPreviewRenderer.drawInventoryPreview(var1, false);
         }
      }
   };

   private GuiActionRenderer() {
   }

   public static void render(
      class_4587 var0, Batcher2D var1, ReplayKeyframes var2, RecordedPovActions var3, RecordedHandData var4, float var5, int var6, int var7, boolean var8
   ) {
      if (var3 != null) {
         GuiPovActionClip var9 = var3.getActiveGui(var5);
         if (var9 != null) {
            renderGuiClip(var0, var1, var2, var9, var4, var5, var6, var7, var8);
            GuiRenderContext var10 = GuiRenderContext.create(var0, var1, var2, var9, var4, var5, var6, var7, var8);
            if (var10 != null && var1.getContext() != null && ("inventory".equals(var10.guiId) || "creative_inventory".equals(var10.guiId))) {
               StatusEffectActionRenderer.renderInventorySidebar(
                  var1.getContext(),
                  var3,
                  var5,
                  Math.round(var10.originX),
                  Math.round(var10.originY),
                  var10.entry != null ? var10.entry.regionWidth : 176,
                  var10.entry != null ? var10.entry.regionHeight : 166
               );
            }
         }
      }
   }

   public static void renderGuiClip(
      class_4587 var0, Batcher2D var1, ReplayKeyframes var2, GuiPovActionClip var3, RecordedHandData var4, float var5, int var6, int var7
   ) {
      renderGuiClip(var0, var1, var2, var3, var4, var5, var6, var7, true);
   }

   public static void renderGuiClip(
      class_4587 var0, Batcher2D var1, ReplayKeyframes var2, GuiPovActionClip var3, RecordedHandData var4, float var5, int var6, int var7, boolean var8
   ) {
      renderGuiClip(var0, var1, var2, var3, var4, var5, var6, var7, var8, false);
   }

   public static void renderGuiClip(
      class_4587 var0,
      Batcher2D var1,
      ReplayKeyframes var2,
      GuiPovActionClip var3,
      RecordedHandData var4,
      float var5,
      int var6,
      int var7,
      boolean var8,
      boolean var9
   ) {
      GuiRenderContext var10 = GuiRenderContext.create(var0, var1, var2, var3, var4, var5, var6, var7, var8);
      if (var10 != null) {
         var10.skipEntityPreview = var9;
         GuiRendererRegistry.get(var10.guiId).render(var10);
      }
   }

   static void renderFallback(GuiRenderContext var0) {
      GuiStandardLayoutRenderer.render(var0, FALLBACK_CHROME);
   }
}

package Glaxium.POV.render;

import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.hud.HudState;
import com.mojang.blaze3d.systems.RenderSystem;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.minecraft.class_1799;
import net.minecraft.class_308;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import net.minecraft.class_8251;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public final class PovCursorRenderer {
   private PovCursorRenderer() {
   }

   public static void render(Batcher2D var0, HudState var1, int var2, int var3) {
      if (var1 != null && var1.cursorVisible) {
         float var4 = (float)var2 / 2.0F;
         float var5 = (float)var3 / 2.0F;
         float var6 = var4 + var1.cursorLayout.translate.x * 2.0F;
         float var7 = var5 - var1.cursorLayout.translate.y * 2.0F;
         float var8 = Math.max(0.001F, var1.cursorLayout.scale.x);
         float var9 = Math.max(0.001F, var1.cursorLayout.scale.y);
         class_1799 var10 = var1.cursorItem;
         if (var10 != null && !var10.method_7960()) {
            class_4587 var11 = var0.getContext().method_51448();
            Matrix4fStack var12 = RenderSystem.getModelViewStack();
            Matrix4f var13 = new Matrix4f(RenderSystem.getProjectionMatrix());
            var11.method_22903();
            var12.pushMatrix();

            try {
               RenderSystem.enableDepthTest();
               RenderSystem.depthFunc(515);
               RenderSystem.depthMask(true);
               RenderSystem.clearDepth(1.0);
               RenderSystem.clear(256, class_310.field_1703);
               class_308.method_24211();
               GuiSlotRenderer.drawSlotItem(var0, var10, (int)(var6 - 8.0F), (int)(var7 - 8.0F));
               var0.flush();
            } finally {
               class_308.method_24210();
               var12.popMatrix();
               RenderSystem.applyModelViewMatrix();
               var11.method_22909();
               RenderSystem.setProjectionMatrix(var13, class_8251.field_43361);
               RenderSystem.colorMask(true, true, true, true);
               RenderSystem.depthFunc(515);
               RenderSystem.clearDepth(1.0);
               RenderSystem.enableCull();
               RenderSystem.disableDepthTest();
               RenderSystem.depthMask(false);
            }
         }

         var0.flush();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         class_4587 var17 = var0.getContext().method_51448();
         var17.method_22903();
         var17.method_46416(var6, var7, 0.0F);
         if (var1.cursorLayout.rotate.z != 0.0F) {
            var17.method_22907(class_7833.field_40718.rotation(var1.cursorLayout.rotate.z));
         }

         float var18 = PovSettings.getCursorDefaultScale();
         var17.method_22905(var8 * var18, var9 * var18, 1.0F);
         PovSettings.renderCursor(var0);
         var0.flush();
         var17.method_22909();
      }
   }
}

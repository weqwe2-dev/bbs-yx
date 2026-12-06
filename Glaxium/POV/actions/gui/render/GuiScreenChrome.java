package Glaxium.POV.actions.gui.render;

import Glaxium.POV.actions.gui.render.common.GuiBackgroundRenderer;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import net.minecraft.class_1799;

public interface GuiScreenChrome {
   GuiScreenChrome EMPTY = new GuiScreenChrome() {
   };

   default void drawEarlyChrome(GuiRenderContext var1) {
   }

   default void drawBackground(GuiRenderContext var1) {
      GuiBackgroundRenderer.drawDefault(var1);
   }

   default class_1799 renderItems(GuiRenderContext var1) {
      return GuiSlotRenderer.renderDefault(var1);
   }

   default void drawLateItems(GuiRenderContext var1) {
   }

   default void drawPreview(GuiRenderContext var1) {
   }
}

package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiEntityPreviewRenderer;
import Glaxium.POV.actions.gui.render.common.GuiRecipeBookRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;

public final class ContainerGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final ContainerGuiRenderer INSTANCE = new ContainerGuiRenderer();

   private ContainerGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      float var3 = var1.cursorVisible ? var1.cursorGuiX : -1000.0F;
      float var2 = var1.cursorVisible ? var1.cursorGuiY : -1000.0F;
      if ("inventory".equals(var1.guiId)) {
         GuiRecipeBookRenderer.drawRecipeButton(var1.batcher, var1.clip, var1.guiId, var1.localTick, 104, 61, var3, var2);
      } else if ("crafting_table".equals(var1.guiId)) {
         GuiRecipeBookRenderer.drawRecipeButton(var1.batcher, var1.clip, var1.guiId, var1.localTick, 5, 34, var3, var2);
      }
   }

   @Override
   public void drawPreview(GuiRenderContext var1) {
      if ("inventory".equals(var1.guiId)) {
         GuiEntityPreviewRenderer.drawInventoryPreview(var1, false);
      }
   }
}

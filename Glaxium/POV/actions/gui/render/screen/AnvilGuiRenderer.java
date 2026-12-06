package Glaxium.POV.actions.gui.render.screen;

import Glaxium.POV.actions.gui.render.GuiRenderContext;
import Glaxium.POV.actions.gui.render.GuiRenderer;
import Glaxium.POV.actions.gui.render.GuiScreenChrome;
import Glaxium.POV.actions.gui.render.common.GuiSlotRenderer;
import Glaxium.POV.actions.gui.render.common.GuiStandardLayoutRenderer;
import Glaxium.POV.actions.gui.render.common.GuiTextRenderer;
import net.minecraft.class_2960;

public final class AnvilGuiRenderer implements GuiRenderer, GuiScreenChrome {
   public static final AnvilGuiRenderer INSTANCE = new AnvilGuiRenderer();
   private static final class_2960 TEXT_FIELD = class_2960.method_60654("container/anvil/text_field");
   private static final class_2960 TEXT_FIELD_DISABLED = class_2960.method_60654("container/anvil/text_field_disabled");
   private static final class_2960 ERROR = class_2960.method_60654("container/anvil/error");

   private AnvilGuiRenderer() {
   }

   @Override
   public void render(GuiRenderContext var1) {
      GuiStandardLayoutRenderer.render(var1, this);
   }

   @Override
   public void drawEarlyChrome(GuiRenderContext var1) {
      boolean var2 = !GuiSlotRenderer.isSlotEmpty(var1.clip, var1.guiId, "input_0", var1.localTick);
      var1.batcher.getContext().method_52706(var2 ? TEXT_FIELD : TEXT_FIELD_DISABLED, 59, 20, 110, 16);
      String var3 = GuiTextRenderer.sampleString(var1.clip.anvilName, var1.localTick, "");
      boolean var4 = !var2 || GuiTextRenderer.sampleBool(var1.clip.anvilNameFocus, var1.localTick, false);
      GuiTextRenderer.drawSearchField(
         var1.batcher,
         var3,
         62,
         24,
         103,
         12,
         var4,
         false,
         var1.opacity,
         GuiTextRenderer.sampleInt(var1.clip.anvilNameSelStart, var1.localTick, var3.length()),
         GuiTextRenderer.sampleInt(var1.clip.anvilNameSelEnd, var1.localTick, var3.length())
      );
      if (GuiTextRenderer.sampleBool(var1.clip.anvilError, var1.localTick, false)) {
         var1.batcher.getContext().method_52706(ERROR, 99, 45, 28, 21);
      }
   }
}

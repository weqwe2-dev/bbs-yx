package mchorse.bbs_mod.ui.utils.cells;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DragGhost {
   public static final int OFFSET = 10;
   public static final int STEP = 4;

   public static void render(UIContext context, int mouseX, int mouseY, int w, int h, int count, boolean landing, DragGhost.Painter painter) {
      Batcher2D batcher = context.batcher;
      int primary = BBSSettings.primaryColor.get();
      int x = mouseX + 10;
      int y = mouseY + 10;
      int stack = Math.min(3, count);

      for (int i = stack - 1; i >= 0; i--) {
         int ox = x + i * 4;
         int oy = y + i * 4;
         batcher.box((float)ox, (float)oy, (float)(ox + w), (float)(oy + h), BBSSettings.color(BBSSettings.raisedSurface(), landing ? -16777216 : -2013265920));
         batcher.outline((float)ox, (float)oy, (float)(ox + w), (float)(oy + h), landing ? 0xFF000000 | primary : BBSSettings.dividerColor(), 1);
         if (i == 0) {
            painter.paint(context, ox, oy, w, h);
         }
      }

      if (count > 1) {
         batcher.textCard(String.valueOf(count), (float)(x + w - 4), (float)(y - 4), -1, 0xFF000000 | primary, 3.0F);
      }
   }

   public static void label(UIContext context, String label, int mouseX, int mouseY, int h, boolean landing) {
      int x = mouseX + 10;
      int y = mouseY + 10 + h + 8;
      context.batcher.textCard(label, (float)x, (float)y, -1, landing ? 0xFF000000 | BBSSettings.primaryColor.get() : -1157627904, 3.0F);
   }

   @Environment(EnvType.CLIENT)
   public interface Painter {
      void paint(UIContext var1, int var2, int var3, int var4, int var5);
   }
}

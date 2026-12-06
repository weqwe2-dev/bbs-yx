package mchorse.bbs_mod.ui.model_editor;

import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.cubic.model.config.WeldValue;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIWeldList extends UIEntryList<WeldValue> {
   public static final int ROW_HEIGHT = 22;
   private static final int ICON_SIZE = 16;
   private static final int ICON_GAP = 2;
   private static final String ARROW = " → ";

   public UIWeldList(Consumer<List<WeldValue>> callback) {
      super(callback, UIWeldList::weldName);
      this.scroll.scrollItemSize = 22;
   }

   private static String weldName(WeldValue weld) {
      return weldEnd(weld.sourceBone.get(), weld.sourceFace.get()) + " → " + weldEnd(weld.targetBone.get(), weld.targetFace.get());
   }

   private static String weldEnd(String bone, String face) {
      String name = bone.isEmpty() ? "?" : bone;
      return face.isEmpty() ? name : name + "/" + face;
   }

   protected void renderElementPart(UIContext context, WeldValue element, int i, int x, int y, boolean hover, boolean selected) {
      FontRenderer font = context.batcher.getFont();
      int color = this.rowColor(element, hover || selected);
      int textY = y + (this.scroll.scrollItemSize - font.getHeight()) / 2;
      int iconY = y + this.scroll.scrollItemSize / 2;
      int arrow = font.getWidth(" → ");
      int x0 = x + this.rowContentX(element);
      int name = Math.max(0, this.rowContentEnd(x) - x0 - arrow - 36) / 2;
      int cursor = this.renderEnd(context, element.sourceBone.get(), element.sourceFace.get(), x0, textY, iconY, name, color);
      context.batcher.textShadow(" → ", (float)cursor, (float)textY, -7829368);
      this.renderEnd(context, element.targetBone.get(), element.targetFace.get(), cursor + arrow, textY, iconY, name, color);
   }

   private int renderEnd(UIContext context, String bone, String face, int x, int textY, int iconY, int width, int color) {
      FontRenderer font = context.batcher.getFont();
      String label = font.limitToWidth(bone.isEmpty() ? "?" : bone, width);
      Icon icon = ModelFaces.icon(face);
      context.batcher.textShadow(label, (float)x, (float)textY, color);
      x += font.getWidth(label);
      if (icon != null) {
         context.batcher.icon(icon, 0xFF000000 | color, (float)(x + 2), (float)iconY, 0.0F, 0.5F);
         x += 18;
      }

      return x;
   }
}

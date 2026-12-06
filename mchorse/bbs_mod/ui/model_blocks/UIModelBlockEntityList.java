package mchorse.bbs_mod.ui.model_blocks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.blocks.entities.ModelBlockEntity;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4184;

@Environment(EnvType.CLIENT)
public class UIModelBlockEntityList extends UIList<ModelBlockEntity> {
   public static final int ROW = 20;
   private static final int ICON_X = 2;
   private static final int TEXT_X = 22;
   private static final int GAP = 6;
   private static final int RIGHT_PADDING = 6;
   private static final int PREVIEW = 40;
   private final Map<ModelBlockEntity, Double> distances = new HashMap<>();

   public UIModelBlockEntityList(Consumer<List<ModelBlockEntity>> callback) {
      super(callback);
      this.scroll.scrollItemSize = 20;
   }

   public void setBlocks(Collection<ModelBlockEntity> blocks) {
      this.clear();
      this.add(new ArrayList<>(blocks));
      this.sort();
   }

   private static class_243 eye() {
      class_310 mc = class_310.method_1551();
      class_4184 camera = mc.field_1773.method_19418();
      if (camera != null) {
         return camera.method_19326();
      } else {
         return mc.field_1724 == null ? class_243.field_1353 : mc.field_1724.method_19538();
      }
   }

   private double distance(ModelBlockEntity element) {
      Double distance = this.distances.get(element);
      return distance == null ? Double.MAX_VALUE : distance;
   }

   @Override
   protected boolean sortElements() {
      class_243 eye = eye();
      this.distances.clear();

      for (ModelBlockEntity element : this.list) {
         this.distances.put(element, element.method_11016().method_46558().method_1022(eye));
      }

      this.list.sort(Comparator.comparingDouble(this::distance));
      return true;
   }

   protected String elementToString(UIContext context, int i, ModelBlockEntity element) {
      return element.getName();
   }

   protected void renderElementPart(UIContext context, ModelBlockEntity element, int i, int x, int y, boolean hover, boolean selected) {
      FontRenderer font = context.batcher.getFont();
      Form form = element.getProperties().getForm();
      class_2338 pos = element.method_11016();
      String coords = pos.method_10263() + ", " + pos.method_10264() + ", " + pos.method_10260();
      String name = form == null ? coords : form.getDisplayName();
      String second = form == null ? "" : coords;
      Double distance = this.distances.get(element);
      String far = distance == null ? "" : UIKeys.MODEL_BLOCKS_DISTANCE.format(Math.round(distance)).get();
      boolean preview = form != null && BBSSettings.listModelPreview.get();
      Icon icon = form == null ? Icons.BLOCK : form.getIcon();
      int muted = Colors.setA(-1, 0.5F);
      int h = this.rowHeight();
      int textY = y + (h - font.getHeight()) / 2 + 1;
      int right = x + this.area.w - 6 - (this.scroll.hasScrollbar() ? this.scroll.getScrollbarWidth() : 0) - (preview ? 40 : 0);
      int farW = font.getWidth(far);
      int textX = x + 22;
      int nameColor = element.getProperties().isEnabled() ? RowStyle.textColor(hover || selected) : RowStyle.textColor(hover || selected, -7829368);
      context.batcher.icon(icon, RowStyle.iconColor(hover || selected), (float)(x + 2), (float)(y + h / 2), 0.0F, 0.5F);
      context.batcher.text(far, (float)(right - farW), (float)textY, muted, false);
      String limited = font.limitToWidth(name, right - farW - 6 - textX);
      context.batcher.text(limited, (float)textX, (float)textY, nameColor, false);
      if (!second.isEmpty()) {
         int secondX = textX + font.getWidth(limited) + 6;
         int secondW = right - farW - 6 - secondX;
         if (secondW > font.getWidth("...")) {
            context.batcher.text(font.limitToWidth(second, secondW), (float)secondX, (float)textY, muted, false);
         }
      }

      if (preview) {
         int previewX = x + this.area.w - 40 - (this.scroll.hasScrollbar() ? this.scroll.getScrollbarWidth() : 0);
         int previewY = y + h / 2 - 20;
         context.batcher.clip(previewX, y, 40, h, context);
         FormUtilsClient.renderUI(form, context, previewX, previewY, previewX + 40, previewY + 40);
         context.batcher.unclip(context);
      }
   }
}

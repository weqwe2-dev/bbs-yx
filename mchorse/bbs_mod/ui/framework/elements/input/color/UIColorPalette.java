package mchorse.bbs_mod.ui.framework.elements.input.color;

import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.settings.values.ui.ValueColors;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.items.UIItemGrid;
import mchorse.bbs_mod.ui.utils.GridLayout;
import mchorse.bbs_mod.ui.utils.cells.CellState;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIColorPalette extends UIItemGrid<Color> {
   public static final int CELL_SIZE = 10;
   private final ValueColors values;
   public Consumer<Color> callback;
   public Runnable onChanged;
   private boolean editable;

   public UIColorPalette(ValueColors values, Consumer<Color> callback) {
      super(null, null, new GridLayout(0, 0, 0, 0, 0, 1.0F));
      this.values = values;
      this.callback = callback;
      this.setCellSize(10);
      this.scroll.scrollbar = false;
   }

   public UIColorPalette editable() {
      this.editable = true;
      this.multi();
      return this;
   }

   public UIColorPalette sortable() {
      this.sorting();
      return this;
   }

   public UIColorPalette onChanged(Runnable callback) {
      this.onChanged = callback;
      return this;
   }

   @Override
   protected List<Color> visible() {
      return this.values.getCurrentColors();
   }

   public boolean isEmpty() {
      return this.visible().isEmpty();
   }

   public boolean hasColor(int index) {
      return index >= 0 && index < this.visible().size();
   }

   public Color getColor(int index) {
      return this.hasColor(index) ? this.visible().get(index) : null;
   }

   @Override
   protected boolean hasOwnScroll() {
      return false;
   }

   @Override
   protected int originY() {
      return this.area.y;
   }

   public int getIndex(UIContext context) {
      return this.indexAt(this.contentX(context), this.contentY(context));
   }

   public int getHeight(int width) {
      return Math.max(10, this.layout.set(width, this.getCellSize(), this.visible().size()).getContentHeight(true));
   }

   private void changed() {
      if (this.onChanged != null) {
         this.onChanged.run();
      }
   }

   protected void applySelectionOnClick(Color item, int index) {
      super.applySelectionOnClick(item, index);
      if (!Window.isCtrlPressed() && !Window.isShiftPressed() && this.callback != null) {
         this.callback.accept(item);
      }
   }

   @Override
   protected boolean onDelete(List<Color> items) {
      if (!this.editable) {
         return false;
      } else {
         this.values.removeAll(items);
         this.selection.clear();
         this.changed();
         return true;
      }
   }

   @Override
   protected void reorder(List<Color> items, int insertion) {
      this.values.reorder(items, insertion);
   }

   protected void renderCell(UIContext context, Color item, int x, int y, int w, int h, CellState state) {
      context.batcher.iconArea(Icons.CHECKBOARD, (float)x, (float)y, (float)w, (float)h);
      UIColorPicker.renderAlphaPreviewQuad(context.batcher, x, y, x + w, y + h, item);
      if (state.dragged) {
         context.batcher.box((float)x, (float)y, (float)(x + w), (float)(y + h), -2013265920);
      }

      if (state.picked) {
         context.batcher.outline((float)x, (float)y, (float)(x + w), (float)(y + h), 0xFF000000 | BBSSettings.primaryColor.get());
      } else if (state.hover) {
         context.batcher.outline((float)x, (float)y, (float)(x + w), (float)(y + h), -1);
      }
   }
}

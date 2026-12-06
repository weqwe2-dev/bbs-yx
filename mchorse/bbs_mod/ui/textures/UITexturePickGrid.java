package mchorse.bbs_mod.ui.textures;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.items.UIItemGrid;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.GridLayout;
import mchorse.bbs_mod.ui.utils.cells.CellState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UITexturePickGrid extends UIItemGrid<TextureEntry> {
   public static final int CELL = 56;
   private final List<TextureEntry> entries = new ArrayList<>();
   private Supplier<Link> current;
   private final Consumer<TextureEntry> opened;

   public UITexturePickGrid(Consumer<TextureEntry> callback, Consumer<TextureEntry> opened) {
      super(list -> callback.accept(list.isEmpty() ? null : list.get(0)), (a, b) -> a.link().equals(b.link()), new GridLayout(0, 6, 3, 6, 6, 1.0F));
      this.opened = opened;
      this.setCellSize(56);
   }

   public UITexturePickGrid current(Supplier<Link> current) {
      this.current = current;
      return this;
   }

   public void setEntries(List<TextureEntry> entries) {
      this.entries.clear();
      this.entries.addAll(entries);
      this.selection.clear();
      this.cursor = -1;
      this.scroll.scrollTo(0.0);
      this.relayout();
   }

   @Override
   protected List<TextureEntry> visible() {
      return this.entries;
   }

   protected String caption(TextureEntry item) {
      return item.caption();
   }

   protected boolean showsCaption(UIContext context, TextureEntry item, int cellWidth) {
      return TextureCellRenderer.showsWholeName(context, item, cellWidth);
   }

   protected boolean onOpen(TextureEntry item) {
      this.opened.accept(item);
      return true;
   }

   protected void renderCell(UIContext context, TextureEntry item, int x, int y, int w, int h, CellState state) {
      Link link = this.current == null ? null : this.current.get();
      state.selected = link != null && link.equals(item.link());
      TextureCellRenderer.render(context, item, x, y, w, h, state);
   }

   @Override
   protected void renderContent(UIContext context) {
      super.renderContent(context);
      if (this.entries.isEmpty()) {
         FontRenderer font = context.batcher.getFont();
         String label = UIKeys.TEXTURE_NO_DATA.get();
         context.batcher.text(label, (float)this.area.mx(font.getWidth(label)), (float)(this.area.my() - 4), -7829368);
      }
   }
}

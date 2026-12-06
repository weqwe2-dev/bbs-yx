package Glaxium.POV.actions.gui.data;

public final class CreativeSnapshot {
   public final int tab;
   public final float scroll;
   public final String search;
   public final int page;
   public final boolean inventoryTab;
   public final int row;
   public final boolean searchFocused;
   public final int searchSelStart;
   public final int searchSelEnd;

   public CreativeSnapshot(int var1, float var2, String var3, int var4, boolean var5, int var6, boolean var7, int var8, int var9) {
      this.tab = Math.max(0, var1);
      this.scroll = Math.max(0.0F, Math.min(1.0F, var2));
      this.search = var3 == null ? "" : var3;
      this.page = Math.max(0, var4);
      this.inventoryTab = var5;
      this.row = Math.max(0, var6);
      this.searchFocused = var7;
      this.searchSelStart = Math.max(0, var8);
      this.searchSelEnd = Math.max(0, var9);
   }
}

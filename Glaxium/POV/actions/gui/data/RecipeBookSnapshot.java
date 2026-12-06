package Glaxium.POV.actions.gui.data;

public final class RecipeBookSnapshot {
   public final boolean open;
   public final String search;
   public final boolean showing;
   public final int category;
   public final String selected;
   public final int page;
   public final boolean buttonSelected;
   public final boolean searchFocused;
   public final int searchSelStart;
   public final int searchSelEnd;

   public RecipeBookSnapshot(boolean var1, String var2, boolean var3, int var4, String var5, int var6, boolean var7, boolean var8, int var9, int var10) {
      this.open = var1;
      this.search = var2 == null ? "" : var2;
      this.showing = var3;
      this.category = Math.max(0, var4);
      this.selected = var5 == null ? "" : var5;
      this.page = Math.max(0, var6);
      this.buttonSelected = var7;
      this.searchFocused = var8;
      this.searchSelStart = Math.max(0, var9);
      this.searchSelEnd = Math.max(0, var10);
   }
}

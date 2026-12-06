package Glaxium.POV.actions.gui.data;

public final class AnvilSnapshot {
   public final String name;
   public final boolean focused;
   public final int selStart;
   public final int selEnd;
   public final boolean error;

   public AnvilSnapshot(String var1, boolean var2, int var3, int var4, boolean var5) {
      this.name = var1 == null ? "" : var1;
      this.focused = var2;
      this.selStart = Math.max(0, var3);
      this.selEnd = Math.max(0, var4);
      this.error = var5;
   }
}

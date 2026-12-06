package Glaxium.POV.actions.gui.data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1799;

public final class GuiSnapshot {
   public final String guiType;
   public final float cursorTx;
   public final float cursorTy;
   public final boolean cursorVisible;
   public final class_1799 cursorItem;
   public final boolean dragging;
   public final String dragEncoded;
   public final Map<String, class_1799> slots;
   public final List<String> dragKeys;

   public GuiSnapshot(
      String var1, float var2, float var3, boolean var4, class_1799 var5, boolean var6, String var7, Map<String, class_1799> var8, List<String> var9
   ) {
      this.guiType = var1;
      this.cursorTx = var2;
      this.cursorTy = var3;
      this.cursorVisible = var4;
      this.cursorItem = var5 == null ? class_1799.field_8037 : var5;
      this.dragging = var6;
      this.dragEncoded = var7 == null ? "" : var7;
      this.slots = Collections.unmodifiableMap(new LinkedHashMap<>(var8));
      this.dragKeys = var9 == null ? List.of() : List.copyOf(var9);
   }
}

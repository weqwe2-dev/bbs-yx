package Glaxium.POV.actions.bossbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1799;
import net.minecraft.class_1802;

public final class BossBarTypeEntry {
   private static final Map<String, BossBarTypeEntry> REGISTRY = new LinkedHashMap<>();
   private static final List<BossBarTypeEntry> ALL = new ArrayList<>();
   public final String id;
   public final String name;
   public final String defaultTitle;
   public final String defaultColor;
   public final String defaultStyle;
   public static final BossBarTypeEntry DRAGON = register("dragon", "Ender Dragon", "Ender Dragon", "pink", "progress");
   public static final BossBarTypeEntry WITHER = register("wither", "Wither", "Wither", "purple", "progress");
   public static final BossBarTypeEntry RAID = register("raid", "Raid", "Raid", "red", "notched_10");

   private BossBarTypeEntry(String var1, String var2, String var3, String var4, String var5) {
      this.id = var1;
      this.name = var2;
      this.defaultTitle = var3;
      this.defaultColor = var4;
      this.defaultStyle = var5;
   }

   private static BossBarTypeEntry register(String var0, String var1, String var2, String var3, String var4) {
      BossBarTypeEntry var5 = new BossBarTypeEntry(var0, var1, var2, var3, var4);
      REGISTRY.put(var0, var5);
      ALL.add(var5);
      return var5;
   }

   public static List<BossBarTypeEntry> getAll() {
      return Collections.unmodifiableList(ALL);
   }

   public static BossBarTypeEntry findById(String var0) {
      return var0 == null ? null : REGISTRY.get(var0);
   }

   public static BossBarTypeEntry next(String var0) {
      BossBarTypeEntry var1 = findById(var0);
      int var2 = var1 == null ? -1 : ALL.indexOf(var1);
      return ALL.get((var2 + 1) % ALL.size());
   }

   public class_1799 getIcon() {
      String var1 = this.id;

      return switch (var1) {
         case "wither" -> new class_1799(class_1802.field_8791);
         case "raid" -> new class_1799(class_1802.field_8288);
         default -> new class_1799(class_1802.field_8712);
      };
   }
}

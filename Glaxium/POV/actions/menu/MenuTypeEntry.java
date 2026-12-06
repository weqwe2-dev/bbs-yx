package Glaxium.POV.actions.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1799;
import net.minecraft.class_1802;

public final class MenuTypeEntry {
   private static final Map<String, MenuTypeEntry> REGISTRY = new LinkedHashMap<>();
   private static final List<MenuTypeEntry> ALL = new ArrayList<>();
   public final String id;
   public final String name;
   public static final MenuTypeEntry GAME_MENU = register("game_menu", "Game Menu");
   public static final MenuTypeEntry DEATH = register("death", "Death");
   public static final MenuTypeEntry SLEEP = register("sleep", "Sleep");

   private MenuTypeEntry(String var1, String var2) {
      this.id = var1;
      this.name = var2;
   }

   private static MenuTypeEntry register(String var0, String var1) {
      MenuTypeEntry var2 = new MenuTypeEntry(var0, var1);
      REGISTRY.put(var0, var2);
      ALL.add(var2);
      return var2;
   }

   public static List<MenuTypeEntry> getAll() {
      return Collections.unmodifiableList(ALL);
   }

   public static MenuTypeEntry findById(String var0) {
      return var0 == null ? null : REGISTRY.get(var0);
   }

   public static MenuTypeEntry next(String var0) {
      List var1 = ALL;
      if (var1.isEmpty()) {
         return GAME_MENU;
      } else {
         MenuTypeEntry var2 = findById(var0);
         int var3 = var2 == null ? -1 : var1.indexOf(var2);
         return (MenuTypeEntry)var1.get((var3 + 1) % var1.size());
      }
   }

   public class_1799 getIcon() {
      String var1 = this.id;

      return switch (var1) {
         case "death" -> new class_1799(class_1802.field_8398);
         case "sleep" -> new class_1799(class_1802.field_8789);
         default -> new class_1799(class_1802.field_8892);
      };
   }
}

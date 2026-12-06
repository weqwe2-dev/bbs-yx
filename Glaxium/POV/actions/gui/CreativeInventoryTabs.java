package Glaxium.POV.actions.gui;

import java.lang.reflect.Method;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1761;
import net.minecraft.class_1802;
import net.minecraft.class_2588;
import net.minecraft.class_3532;
import net.minecraft.class_7417;
import net.minecraft.class_7706;
import net.minecraft.class_1761.class_7915;
import net.minecraft.class_1761.class_7916;

public final class CreativeInventoryTabs {
   private static Boolean isForgeCache = null;

   private CreativeInventoryTabs() {
   }

   public static boolean isForge() {
      if (isForgeCache != null) {
         return isForgeCache;
      } else if (Boolean.getBoolean("bbs_pov.force_forge")) {
         isForgeCache = true;
         return true;
      } else {
         try {
            if (FabricLoader.getInstance().isModLoaded("connector")
               || FabricLoader.getInstance().isModLoaded("connectormod")
               || FabricLoader.getInstance().isModLoaded("forge")
               || FabricLoader.getInstance().isModLoaded("neoforge")) {
               isForgeCache = true;
               return true;
            }
         } catch (Throwable var4) {
         }

         try {
            Class.forName("net.neoforged.fml.loading.FMLLoader");
            isForgeCache = true;
            return true;
         } catch (Throwable var3) {
            try {
               Class.forName("net.minecraftforge.fml.loading.FMLLoader");
               isForgeCache = true;
               return true;
            } catch (Throwable var2) {
               isForgeCache = false;
               return false;
            }
         }
      }
   }

   public static boolean isCommonGroup(class_1761 var0) {
      if (var0 == null) {
         return false;
      } else {
         class_7916 var1 = var0.method_47312();
         return var1 == class_7916.field_41055 || var1 == class_7916.field_41053 || var1 == class_7916.field_41054;
      }
   }

   public static boolean isVanillaGroup(class_1761 var0) {
      if (var0 == null) {
         return false;
      } else {
         class_2588 var1;
         String var2;
         class_7417 var3;
         return isCommonGroup(var0)
            ? true
            : var0.method_7737() != null
               && (var3 = var0.method_7737().method_10851()) instanceof class_2588
               && (var2 = (var1 = (class_2588)var3).method_11022()) != null
               && var2.startsWith("itemGroup.")
               && !var2.contains(":")
               && !var2.startsWith("itemGroup.bbs");
      }
   }

   public static List<class_1761> groups() {
      return class_7706.method_47335().stream().filter(var0 -> !var0.method_7747().method_31574(class_1802.field_8866)).toList();
   }

   private static int getFabricPage(class_1761 var0) {
      if (var0 == null) {
         return 0;
      } else {
         try {
            Method var1 = var0.getClass().getMethod("fabric_getPage");
            if (var1.invoke(var0) instanceof Integer var3) {
               return var3;
            }
         } catch (Throwable var4) {
         }

         return 0;
      }
   }

   public static int page(class_1761 var0, int var1) {
      if (isForge()) {
         if (isCommonGroup(var0)) {
            return var1;
         } else if (isVanillaGroup(var0)) {
            return 0;
         } else {
            List var2 = groups()
               .stream()
               .filter(var0x -> !isVanillaGroup(var0x) && var0x.method_47312() != class_7916.field_41055 && var0x.method_47312() != class_7916.field_41053)
               .toList();
            int var3 = var2.indexOf(var0);
            return var3 >= 0 ? 1 + var3 / 10 : 0;
         }
      } else {
         return isCommonGroup(var0) ? var1 : getFabricPage(var0);
      }
   }

   public static boolean visibleOnPage(class_1761 var0, int var1) {
      if (isForge()) {
         if (isCommonGroup(var0)) {
            return true;
         } else {
            return var1 == 0 ? isVanillaGroup(var0) : page(var0, var1) == var1;
         }
      } else {
         return isCommonGroup(var0) || page(var0, var1) == var1;
      }
   }

   public static int maxPage() {
      if (isForge()) {
         List var4 = groups()
            .stream()
            .filter(var0x -> !isVanillaGroup(var0x) && var0x.method_47312() != class_7916.field_41055 && var0x.method_47312() != class_7916.field_41053)
            .toList();
         return var4.isEmpty() ? 0 : 1 + (var4.size() - 1) / 10;
      } else {
         int var0 = 0;
         int var1 = 0;

         for (class_1761 var3 : groups()) {
            if (!isCommonGroup(var3)) {
               var0 = Math.max(var0, page(var3, 0));
            }
         }

         for (class_1761 var7 : class_7706.method_47335()) {
            if (!isCommonGroup(var7)) {
               var1++;
            }
         }

         int var6 = Math.max(0, (var1 + 9) / 10 - 1);
         return Math.max(var0, var6);
      }
   }

   public static boolean isSpecial(class_1761 var0, int var1) {
      return isForge() ? isCommonGroup(var0) : var0 != null && var0.method_7752();
   }

   public static boolean isTop(class_1761 var0, int var1) {
      if (isForge()) {
         if (isCommonGroup(var0)) {
            return var0.method_47312() == class_7916.field_41055;
         }

         if (var1 == 0) {
            List var2 = groups().stream().filter(CreativeInventoryTabs::isVanillaGroup).filter(var0x -> !isCommonGroup(var0x)).toList();
            int var3 = var2.indexOf(var0);
            if (var3 >= 0) {
               return var3 < 5;
            }
         } else {
            List var5 = groups().stream().filter(var0x -> !isVanillaGroup(var0x) && !isCommonGroup(var0x)).toList();
            int var6 = (var1 - 1) * 10;
            int var4 = var5.indexOf(var0) - var6;
            if (var4 >= 0 && var4 < 10) {
               return var4 < 5;
            }
         }
      }

      return var0 != null && var0.method_47309() == class_7915.field_41049;
   }

   public static int getColumn(class_1761 var0, int var1) {
      if (isForge()) {
         if (isCommonGroup(var0)) {
            return 6;
         }

         if (var1 == 0) {
            List var2 = groups().stream().filter(CreativeInventoryTabs::isVanillaGroup).filter(var0x -> !isCommonGroup(var0x)).toList();
            int var3 = var2.indexOf(var0);
            if (var3 >= 0) {
               return var3 % 5;
            }
         } else {
            List var5 = groups().stream().filter(var0x -> !isVanillaGroup(var0x) && !isCommonGroup(var0x)).toList();
            int var6 = (var1 - 1) * 10;
            int var4 = var5.indexOf(var0) - var6;
            if (var4 >= 0 && var4 < 10) {
               return var4 % 5;
            }
         }
      }

      return var0 == null ? 0 : class_3532.method_15340(var0.method_7743(), 0, 6);
   }
}

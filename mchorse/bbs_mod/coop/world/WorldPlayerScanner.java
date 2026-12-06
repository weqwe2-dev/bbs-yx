package mchorse.bbs_mod.coop.world;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.coop.CoOpSession;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_640;
import net.minecraft.class_642;

public class WorldPlayerScanner {
   public static boolean isConnectedToWorld() {
      try {
         class_310 var0 = class_310.method_1551();
         return var0 != null && var0.field_1687 != null && var0.method_1562() != null;
      } catch (Throwable var1) {
         return false;
      }
   }

   public static String getCurrentWorldOrServerName() {
      try {
         class_310 var0 = class_310.method_1551();
         if (var0 == null) {
            return "Offline";
         } else {
            class_642 var1 = var0.method_1558();
            if (var1 != null && var1.field_3761 != null) {
               return var1.field_3761;
            } else {
               return var0.method_1542() ? "Local World / LAN" : "Active World";
            }
         }
      } catch (Throwable var2) {
         return "World";
      }
   }

   public static List<String> getPlayersInSameWorld() {
      ArrayList var0 = new ArrayList();

      try {
         class_310 var1 = class_310.method_1551();
         if (var1 == null || var1.method_1562() == null) {
            return Collections.emptyList();
         }

         class_634 var2 = var1.method_1562();
         Collection var3 = var2.method_2880();
         if (var3 == null) {
            return Collections.emptyList();
         }

         String var4 = CoOpSession.getInstance().getLocalUsername();

         for (class_640 var6 : var3) {
            if (var6 != null) {
               GameProfile var7 = var6.method_2966();
               if (var7 != null && var7.getName() != null && !var7.getName().isEmpty()) {
                  String var8 = var7.getName();
                  if (!var8.equalsIgnoreCase(var4) && !var0.contains(var8)) {
                     var0.add(var8);
                  }
               }
            }
         }
      } catch (Throwable var9) {
      }

      return Collections.unmodifiableList(var0);
   }
}

package Glaxium.POV.actions.chat.render;

import Glaxium.POV.actions.chat.ChatMorphHelper;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

public final class ChatCommandSuggestor {
   private static final int[] ARG_COLORS = new int[]{-11141121, -171, -11141291, -43521, -22016};
   private static final Set<String> ROOT_COMMANDS = new HashSet<>(
      Arrays.asList(
         "advancement",
         "attribute",
         "ban",
         "ban-ip",
         "banlist",
         "bossbar",
         "clear",
         "clone",
         "damage",
         "data",
         "datapack",
         "debug",
         "defaultgamemode",
         "deop",
         "difficulty",
         "effect",
         "enchant",
         "execute",
         "experience",
         "fill",
         "fillbiome",
         "forceload",
         "function",
         "gamemode",
         "gamerule",
         "give",
         "help",
         "item",
         "jfr",
         "kick",
         "kill",
         "list",
         "locate",
         "loot",
         "me",
         "msg",
         "op",
         "pardon",
         "pardon-ip",
         "particle",
         "place",
         "playsound",
         "publish",
         "recipe",
         "reload",
         "return",
         "ride",
         "save-all",
         "save-off",
         "save-on",
         "say",
         "schedule",
         "scoreboard",
         "seed",
         "setblock",
         "setidletimeout",
         "setworldspawn",
         "spawnpoint",
         "spectate",
         "spreadplayers",
         "stop",
         "stopsound",
         "summon",
         "tag",
         "team",
         "teammsg",
         "teleport",
         "tell",
         "tellraw",
         "tick",
         "time",
         "title",
         "tm",
         "tp",
         "trigger",
         "weather",
         "whitelist",
         "worldborder",
         "xp"
      )
   );
   private static ChatCommandSuggestor.ParseResultInfo cachedResult = null;
   private static String lastParsedText = "";
   private static int lastParsedCursor = -1;
   private static long lastParsedTime = 0L;

   private ChatCommandSuggestor() {
   }

   public static ChatCommandSuggestor.ParseResultInfo getParsedInfo(String var0, int var1) {
      if (var0.equals(lastParsedText) && var1 == lastParsedCursor && System.currentTimeMillis() - lastParsedTime < 500L && cachedResult != null) {
         return cachedResult;
      } else {
         lastParsedText = var0;
         lastParsedCursor = var1;
         lastParsedTime = System.currentTimeMillis();
         ChatCommandSuggestor.ParseResultInfo var3 = new ChatCommandSuggestor.ParseResultInfo();
         class_310 var4 = class_310.method_1551();
         if (var4.method_1562() != null && var4.method_1562().method_2886() != null && var0.startsWith("/")) {
            try {
               CommandDispatcher var5 = var4.method_1562().method_2886();
               String var6 = var0.substring(1);
               int var7 = Math.max(0, Math.min(var1 - 1, var6.length()));
               StringReader var8 = new StringReader(var6);
               ParseResults var9 = var5.parse(var8, var4.method_1562().method_2875());
               if (var9.getExceptions() != null && !var9.getExceptions().isEmpty()) {
                  Iterator var10 = var9.getExceptions().values().iterator();
                  if (var10.hasNext()) {
                     CommandSyntaxException var11 = (CommandSyntaxException)var10.next();
                     var3.errorMessage = var11.getMessage();
                     var3.errorIndex = 1 + var11.getCursor();
                  }
               } else if (var9.getReader().canRead()) {
                  var3.errorIndex = 1 + var9.getReader().getCursor();
                  var3.errorMessage = CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(var9.getReader()).getMessage();
               }

               CompletableFuture var38 = var5.getCompletionSuggestions(var9, var7);
               Suggestions var47 = (Suggestions)var38.getNow(null);
               if (var47 != null && !var47.isEmpty()) {
                  var3.startOffset = 1 + var47.getRange().getStart();
                  String var2 = var4.field_1724 != null && var4.field_1724.method_7334() != null ? var4.field_1724.method_7334().getName() : null;
                  String var12 = var4.field_1724 != null ? ChatMorphHelper.getPlayerMorphName(var4.field_1724) : null;
                  String var13 = ChatMorphHelper.getActiveReplayName();
                  boolean var14 = false;

                  for (Suggestion var16 : var47.getList()) {
                     String var17 = var16.getTooltip() != null ? var16.getTooltip().getString() : null;
                     String var18 = var16.getText();
                     if (var2 != null && var18.equalsIgnoreCase(var2)) {
                        if (var13 != null && !var13.isEmpty()) {
                           var18 = var13;
                           var14 = true;
                        } else if (var12 != null && !var12.isEmpty()) {
                           var18 = var12;
                           var14 = true;
                        }
                     } else if (var13 != null && !var13.isEmpty() && var12 != null && var18.equalsIgnoreCase(var12)) {
                        var18 = var13;
                        var14 = true;
                     } else if (var18.startsWith("@")) {
                        var14 = true;
                     }

                     boolean var19 = true;
                     if (var2 != null && var18.equalsIgnoreCase(var2) && (var12 != null || var13 != null)) {
                        var19 = false;
                     }

                     if (var13 != null && !var13.isEmpty() && var12 != null && var18.equalsIgnoreCase(var12) && !var12.equalsIgnoreCase(var13)) {
                        var19 = false;
                     }

                     if (var19) {
                        boolean var20 = false;

                        for (ChatCommandSuggestor.SuggestionEntry var22 : var3.suggestions) {
                           if (var22.text.equalsIgnoreCase(var18)) {
                              var20 = true;
                              break;
                           }
                        }

                        if (!var20) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var18, var17));
                        }
                     }
                  }

                  if (var14 && var13 != null && !var13.isEmpty()) {
                     boolean var125 = false;

                     for (ChatCommandSuggestor.SuggestionEntry var131 : var3.suggestions) {
                        if (var131.text.equalsIgnoreCase(var13)) {
                           var125 = true;
                           break;
                        }
                     }

                     if (!var125) {
                        var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var13, null));
                     }
                  }
               }
            } catch (Exception var23) {
            }
         }

         if (var0.startsWith("/")) {
            String var24 = var0.substring(1);
            int var25 = var24.lastIndexOf(32);
            if (var25 == -1) {
               var3.startOffset = 1;
               boolean var26 = ROOT_COMMANDS.contains(var24.toLowerCase());
               if (var26) {
                  var3.isExactMatch = true;
               } else {
                  var3.errorIndex = 1;
               }

               if (var3.suggestions.isEmpty()) {
                  for (String var30 : ROOT_COMMANDS) {
                     if (var30.toLowerCase().startsWith(var24.toLowerCase())) {
                        var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var30, null));
                     }
                  }
               }
            } else {
               String var27 = var24.substring(0, var25).trim();
               var3.startOffset = 1 + var25 + 1;
               String var29 = var24.substring(var25 + 1);
               if (var27.equals("gamemode") || var27.startsWith("gamemode ")) {
                  var3.usageHint = "<gamemode> [<target>]";
                  String[] var37 = var27.split(" ");
                  if (var37.length == 1) {
                     String[] var45 = new String[]{"adventure", "creative", "spectator", "survival"};
                     boolean var66 = false;

                     for (String var126 : var45) {
                        if (var126.equalsIgnoreCase(var29)) {
                           var66 = true;
                           break;
                        }
                     }

                     if (!var66 && !var29.isEmpty()) {
                        var3.errorIndex = var3.startOffset;
                        boolean var88 = false;

                        for (String var130 : var45) {
                           if (var130.toLowerCase().startsWith(var29.toLowerCase())) {
                              var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var130, null));
                              var88 = true;
                           }
                        }

                        if (!var88) {
                           var3.errorMessage = "Incorrect argument for command at position " + var0.length() + ": ... " + var29 + "<--[HERE]";
                        }
                     } else {
                        var3.isExactMatch = var66;
                        if (var3.suggestions.isEmpty()) {
                           for (String var127 : var45) {
                              var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var127, null));
                           }
                        }
                     }
                  } else if (var37.length == 2) {
                     var3.usageHint = "<gamemode> [<target>]";
                     if (var3.suggestions.isEmpty()) {
                        List var46 = getTargetSuggestions();
                        boolean var67 = false;

                        for (String var107 : var46) {
                           if (var107.equalsIgnoreCase(var29)) {
                              var67 = true;
                              break;
                           }
                        }

                        if (!var67 && !var29.isEmpty()) {
                           var3.errorIndex = var3.startOffset;

                           for (String var109 : var46) {
                              if (var109.toLowerCase().startsWith(var29.toLowerCase())) {
                                 var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var109, null));
                              }
                           }
                        } else {
                           var3.isExactMatch = var67;

                           for (String var108 : var46) {
                              var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var108, null));
                           }
                        }
                     }
                  } else if (var37.length > 2) {
                     var3.errorIndex = var3.startOffset;
                     var3.errorMessage = "Incorrect argument for command at position " + var0.length() + ": ... " + var29 + "<--[HERE]";
                  }
               } else if (var27.equals("difficulty")) {
                  var3.usageHint = "<difficulty>";
                  String[] var31 = new String[]{"peaceful", "easy", "normal", "hard"};
                  boolean var39 = false;

                  for (String var110 : var31) {
                     if (var110.equalsIgnoreCase(var29)) {
                        var39 = true;
                        break;
                     }
                  }

                  if (!var39 && !var29.isEmpty()) {
                     var3.errorIndex = var3.startOffset;

                     for (String var112 : var31) {
                        if (var112.toLowerCase().startsWith(var29.toLowerCase())) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var112, null));
                        }
                     }
                  } else {
                     var3.isExactMatch = var39;
                     if (var3.suggestions.isEmpty()) {
                        for (String var111 : var31) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var111, null));
                        }
                     }
                  }
               } else if (var27.equals("weather")) {
                  var3.usageHint = "<weather> [duration]";
                  String[] var32 = new String[]{"clear", "rain", "thunder"};
                  boolean var40 = false;

                  for (String var113 : var32) {
                     if (var113.equalsIgnoreCase(var29)) {
                        var40 = true;
                        break;
                     }
                  }

                  if (!var40 && !var29.isEmpty()) {
                     var3.errorIndex = var3.startOffset;

                     for (String var115 : var32) {
                        if (var115.toLowerCase().startsWith(var29.toLowerCase())) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var115, null));
                        }
                     }
                  } else {
                     var3.isExactMatch = var40;
                     if (var3.suggestions.isEmpty()) {
                        for (String var114 : var32) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var114, null));
                        }
                     }
                  }
               } else if (var27.equals("time")) {
                  var3.usageHint = "<time>";
                  String[] var33 = new String[]{"add", "query", "set"};
                  boolean var41 = false;

                  for (String var116 : var33) {
                     if (var116.equalsIgnoreCase(var29)) {
                        var41 = true;
                        break;
                     }
                  }

                  if (!var41 && !var29.isEmpty()) {
                     var3.errorIndex = var3.startOffset;

                     for (String var118 : var33) {
                        if (var118.toLowerCase().startsWith(var29.toLowerCase())) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var118, null));
                        }
                     }
                  } else {
                     var3.isExactMatch = var41;
                     if (var3.suggestions.isEmpty()) {
                        for (String var117 : var33) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var117, null));
                        }
                     }
                  }
               } else if (var27.equals("time set")) {
                  var3.usageHint = "<time>";
                  String[] var34 = new String[]{"day", "midnight", "night", "noon"};
                  boolean var42 = false;

                  for (String var119 : var34) {
                     if (var119.equalsIgnoreCase(var29)) {
                        var42 = true;
                        break;
                     }
                  }

                  if (!var42 && !var29.isEmpty()) {
                     var3.errorIndex = var3.startOffset;

                     for (String var121 : var34) {
                        if (var121.toLowerCase().startsWith(var29.toLowerCase())) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var121, null));
                        }
                     }
                  } else {
                     var3.isExactMatch = var42;
                     if (var3.suggestions.isEmpty()) {
                        for (String var120 : var34) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var120, null));
                        }
                     }
                  }
               } else if (var27.equals("tp") || var27.equals("teleport")) {
                  var3.usageHint = "<destination>";
                  if (var3.suggestions.isEmpty()) {
                     List var36 = getTargetSuggestions();
                     boolean var44 = false;

                     for (String var83 : var36) {
                        if (var83.equalsIgnoreCase(var29)) {
                           var44 = true;
                           break;
                        }
                     }

                     if (var44 || var29.isEmpty()) {
                        var3.isExactMatch = var44;

                        for (String var85 : var36) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var85, null));
                        }
                     } else {
                        var3.errorIndex = var3.startOffset;

                        for (String var84 : var36) {
                           if (var84.toLowerCase().startsWith(var29.toLowerCase())) {
                              var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var84, null));
                           }
                        }
                     }
                  }
               } else if (var27.equals("give")) {
                  var3.usageHint = "<targets> <item> [count]";
               } else if (var27.equals("kill")) {
                  var3.usageHint = "[<targets>]";
                  if (var3.suggestions.isEmpty()) {
                     List var35 = getTargetSuggestions();
                     boolean var43 = false;

                     for (String var80 : var35) {
                        if (var80.equalsIgnoreCase(var29)) {
                           var43 = true;
                           break;
                        }
                     }

                     if (var43 || var29.isEmpty()) {
                        var3.isExactMatch = var43;

                        for (String var82 : var35) {
                           var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var82, null));
                        }
                     } else {
                        var3.errorIndex = var3.startOffset;

                        for (String var81 : var35) {
                           if (var81.toLowerCase().startsWith(var29.toLowerCase())) {
                              var3.suggestions.add(new ChatCommandSuggestor.SuggestionEntry(var81, null));
                           }
                        }
                     }
                  }
               } else if (var27.equals("clear")) {
                  var3.usageHint = "[<targets>] [<item>] [<maxCount>]";
               } else if (!ROOT_COMMANDS.contains(var27.toLowerCase())) {
                  var3.errorIndex = 1;
               }
            }
         }

         cachedResult = var3;
         return var3;
      }
   }

   public static List<String> getTargetSuggestions() {
      ArrayList var0 = new ArrayList();
      var0.add("@a");
      var0.add("@e");
      var0.add("@p");
      var0.add("@r");
      var0.add("@s");
      class_310 var1 = class_310.method_1551();
      String var2 = var1.field_1724 != null ? ChatMorphHelper.getPlayerMorphName(var1.field_1724) : null;
      String var3 = var1.field_1724 != null && var1.field_1724.method_7334() != null ? var1.field_1724.method_7334().getName() : null;
      String var4 = ChatMorphHelper.getActiveReplayName();
      if (var4 != null && !var4.isEmpty()) {
         if (!var0.contains(var4)) {
            var0.add(var4);
         }
      } else if (var2 != null && !var2.isEmpty()) {
         if (!var0.contains(var2)) {
            var0.add(var2);
         }
      } else if (var3 != null && !var0.contains(var3)) {
         var0.add(var3);
      }

      return var0;
   }

   public static String renderCommandSuggestions(
      class_332 var0,
      class_327 var1,
      String var2,
      ChatCommandSuggestor.ParseResultInfo var3,
      int var4,
      int var5,
      int var6,
      float var7,
      float var8,
      boolean var9
   ) {
      if (var3 == null) {
         return null;
      } else if (var3.suggestions.isEmpty() && var3.errorMessage != null && !var3.errorMessage.isEmpty()) {
         int var32 = var1.method_1727(var3.errorMessage);
         int var33 = var5 - 14;
         byte var35 = 2;
         var0.method_25294(var35, var33, var35 + var32 + 8, var33 + 12, -805306368);
         var0.method_25303(var1, var3.errorMessage, var35 + 4, var33 + 2, -1);
         return null;
      } else {
         String var12 = var2.substring(0, Math.min(var3.startOffset, var2.length()));
         int var13 = var4 + var1.method_1727(var12);
         if (var3.suggestions.isEmpty()) {
            if (var3.usageHint != null && !var3.usageHint.isEmpty()) {
               int var34 = var1.method_1727(var3.usageHint) + 2;
               int var36 = Math.min(var13 - 1, var6 - var34 - 2);
               var36 = Math.max(1, var36);
               int var38 = var5 - 12;
               var0.method_25294(var36, var38, var36 + var34, var38 + 12, -805306368);
               var0.method_25303(var1, var3.usageHint, var36 + 1, var38 + 2, -1);
            }

            return null;
         } else {
            String var14 = var2.substring(Math.min(var3.startOffset, var2.length()));
            int var15 = Math.min(10, var3.suggestions.size());
            byte var16 = 12;
            int var17 = var15 * var16;
            int var18 = var5 - var17;
            int var19 = 0;

            for (int var20 = 0; var20 < var15; var20++) {
               var19 = Math.max(var19, var1.method_1727(var3.suggestions.get(var20).text));
            }

            int var39 = var19 + 2;
            int var21 = Math.min(var13 - 1, var6 - var39 - 2);
            var21 = Math.max(1, var21);
            int var22 = -1;
            boolean var11 = var9 && var7 >= (float)var21 && var7 <= (float)(var21 + var39) && var8 >= (float)var18 && var8 < (float)(var18 + var17);
            if (var11 && ((var22 = (int)((var8 - (float)var18) / (float)var16)) < 0 || var22 >= var15)) {
               var22 = -1;
            }

            if (var3.isExactMatch && !var11) {
               if (var3.usageHint != null && !var3.usageHint.isEmpty()) {
                  int var41 = var1.method_1727(var3.usageHint) + 2;
                  int var43 = Math.min(var13 - 1, var6 - var41 - 2);
                  var43 = Math.max(1, var43);
                  int var26 = var5 - 12;
                  var0.method_25294(var43, var26, var43 + var41, var26 + 12, -805306368);
                  var0.method_25303(var1, var3.usageHint, var43 + 1, var26 + 2, -1);
               }

               return null;
            } else {
               int var24 = var22;
               if (var22 == -1) {
                  if (!var14.isEmpty()) {
                     for (int var25 = 0; var25 < var15; var25++) {
                        if (var3.suggestions.get(var25).text.equalsIgnoreCase(var14)
                           || var3.suggestions.get(var25).text.toLowerCase().startsWith(var14.toLowerCase())) {
                           var24 = var25;
                           break;
                        }
                     }
                  }

                  if (var24 == -1) {
                     var24 = 0;
                  }
               }

               ChatCommandSuggestor.SuggestionEntry var42 = var24 >= 0 && var24 < var3.suggestions.size() ? var3.suggestions.get(var24) : null;
               String var10 = var42 != null ? var42.tooltip : null;
               if (var10 != null && !var10.isEmpty()) {
                  int var27 = var1.method_1727(var10) + 2;
                  int var28 = var18 - 12;
                  var0.method_25294(var21, var28, var21 + var27, var28 + 12, -805306368);
                  var0.method_25303(var1, var10, var21 + 1, var28 + 2, -5592406);
               }

               var0.method_25294(var21, var18, var21 + var39, var18 + var17, -805306368);

               for (int var45 = 0; var45 < var15; var45++) {
                  ChatCommandSuggestor.SuggestionEntry var46 = var3.suggestions.get(var45);
                  int var29 = var18 + var45 * var16;
                  boolean var30 = var45 == var24;
                  int var31 = var30 ? -171 : -5592406;
                  var0.method_25303(var1, var46.text, var21 + 1, var29 + 2, var31);
               }

               if (var42 != null) {
                  if (var14.isEmpty()) {
                     return var42.text;
                  }

                  if (var42.text.toLowerCase().startsWith(var14.toLowerCase())) {
                     return var42.text.substring(var14.length());
                  }
               }

               return null;
            }
         }
      }
   }

   public static void renderColoredCommandText(
      class_332 var0, class_327 var1, String var2, int var3, int var4, String var5, ChatCommandSuggestor.ParseResultInfo var6
   ) {
      if (var2.isEmpty()) {
         if (var5 != null && !var5.isEmpty()) {
            var0.method_25303(var1, var5, var3, var4, -8355712);
         }
      } else if (!var2.startsWith("/")) {
         var0.method_25303(var1, var2, var3, var4, -1);
      } else {
         int var8 = var6 != null ? var6.errorIndex : -1;
         var0.method_25303(var1, "/", var3, var4, -2039584);
         int var7 = var3 + var1.method_1727("/");
         String var9 = var2.substring(1);
         String[] var10 = var9.split(" ", -1);
         int var11 = 1;

         for (int var12 = 0; var12 < var10.length; var12++) {
            String var13 = var10[var12];
            int var14 = var13.length();
            int var15 = var8 >= 0 && var11 >= var8 ? -43691 : (var12 == 0 ? -2039584 : ARG_COLORS[(var12 - 1) % ARG_COLORS.length]);
            if (!var13.isEmpty()) {
               var0.method_25303(var1, var13, var7, var4, var15);
               var7 += var1.method_1727(var13);
            }

            var11 += var14;
            if (var12 < var10.length - 1) {
               var0.method_25303(var1, " ", var7, var4, -1);
               var7 += var1.method_1727(" ");
               var11++;
            }
         }

         if (var5 != null && !var5.isEmpty()) {
            var0.method_25303(var1, var5, var7, var4, -8355712);
         }
      }
   }

   public static class ParseResultInfo {
      public int startOffset = 0;
      public final List<ChatCommandSuggestor.SuggestionEntry> suggestions = new ArrayList<>();
      public String errorMessage = null;
      public int errorIndex = -1;
      public boolean isExactMatch = false;
      public String usageHint = null;
   }

   public static class SuggestionEntry {
      public final String text;
      public final String tooltip;

      public SuggestionEntry(String var1, String var2) {
         this.text = var1;
         this.tooltip = var2;
      }
   }
}

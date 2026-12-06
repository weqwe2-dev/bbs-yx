package mchorse.bbs_mod.emotecraft.ui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.emotecraft.EmoteLibrary;
import mchorse.bbs_mod.emotecraft.parser.EmotecraftParser;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.list.UISearchList;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIStringList;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.pose.UIActionsConfigEditor;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.colors.Colors;
import net.minecraft.class_156;
import net.minecraft.class_310;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

public class UIEmoteBrowser extends UIElement {
   public final UIActionsConfigEditor editor;
   public final UISearchList<String> emoteList;
   public final UIButton uploadButton;
   public final UIIcon openFolderButton;
   public final UIIcon reloadButton;
   private final Consumer<String> onSelect;
   private String statusNote;
   private boolean statusError;
   private long statusExpiresAt;

   public UIEmoteBrowser(UIActionsConfigEditor var1, Consumer<String> var2) {
      this.editor = var1;
      this.onSelect = var2;
      this.uploadButton = new UIButton(IKey.constant("Import"), var1x -> this.uploadEmote());
      this.uploadButton.h(20).tooltip(IKey.constant("Upload .emotecraft"), Direction.TOP);
      this.openFolderButton = new UIIcon(Icons.FOLDER, var1x -> this.openEmotesFolder());
      this.openFolderButton.wh(20, 20).tooltip(IKey.constant("Open Emotes Folder"), Direction.TOP);
      this.reloadButton = new UIIcon(Icons.REFRESH, var1x -> this.reloadEmotes());
      this.reloadButton.wh(20, 20).tooltip(IKey.constant("Reload Emotes"), Direction.TOP);
      this.emoteList = new UISearchList<>(new UIEmoteBrowser.UIEmoteStringList(var1x -> {
         this.statusNote = null;
         if (!var1x.isEmpty() && this.onSelect != null) {
            this.onSelect.accept(var1x.get(0));
         }
      }));
      this.emoteList.label(IKey.constant("Search emotes..."));
      this.emoteList.list.background();
      this.emoteList.list.emptyState(IKey.constant("No .emotecraft files loaded"));
      this.emoteList.list.cancelScrollEdge();
      this.emoteList.h(120);
      UIElement var3 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            Batcher2D var3 = var1.batcher;
            FontRenderer var4 = var3.getFont();
            int var5 = 0xFF000000 | BBSSettings.primaryColor();
            var3.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.deepSurface());
            var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
            var3.box((float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.x + 3), (float)(var2.ey() - 1), var5);
            String var6 = UIEmoteBrowser.this.emoteList.list.getCurrentFirst();
            int var7 = var2.x + 8;
            int var8 = Math.max(40, var2.w - 14);
            boolean var9 = UIEmoteBrowser.this.statusNote != null && System.currentTimeMillis() < UIEmoteBrowser.this.statusExpiresAt;
            if (var9 && UIEmoteBrowser.this.statusError) {
               var3.box((float)(var2.x + 1), (float)(var2.y + 1), (float)(var2.x + 3), (float)(var2.ey() - 1), -42406);
               var3.textShadow(var4.limitToWidth("Import Error", var8), (float)var7, (float)(var2.y + 5), -30070);
               var3.text(var4.limitToWidth(UIEmoteBrowser.this.statusNote, var8), (float)var7, (float)(var2.y + 8 + var4.getHeight()), -2050888, false);
            } else if (var6 != null && !var6.isEmpty()) {
               EmotecraftParser.EmoteResult var16 = EmoteLibrary.METADATA.get(var6);
               String var17 = UIEmoteBrowser.buildSummaryStats(var16);
               int var12 = var17.isEmpty() ? 0 : var4.getWidth(var17) + 8;
               int var13 = Math.max(32, var8 - var12);
               String var14 = UIEmoteBrowser.buildHeaderLine(var6, var16);
               var3.textShadow(var4.limitToWidth(var14, var13), (float)var7, (float)(var2.y + 5), -1);
               if (!var17.isEmpty()) {
                  var3.text(var17, (float)(var2.ex() - 6 - var4.getWidth(var17)), (float)(var2.y + 5), var5, false);
               }

               String var15 = var9 ? UIEmoteBrowser.this.statusNote : UIEmoteBrowser.buildSubtitleLine(var16);
               var3.text(var4.limitToWidth(var15, var8), (float)var7, (float)(var2.y + 8 + var4.getHeight()), var9 ? -8658011 : -7036748, false);
            } else {
               String var10 = "Emotecraft Library (" + EmoteLibrary.EMOTES.size() + ")";
               var3.textShadow(var4.limitToWidth(var10, var8), (float)var7, (float)(var2.y + 5), -1);
               String var11 = var9 ? UIEmoteBrowser.this.statusNote : "Select an emote or click Import";
               var3.text(var4.limitToWidth(var11, var8), (float)var7, (float)(var2.y + 8 + var4.getHeight()), var9 ? -8658011 : -7036748, false);
            }

            super.render(var1);
         }
      };
      var3.h(34);
      this.column(4).vertical().stretch();
      this.add(new IUIElement[]{UI.row(2, this.uploadButton, this.openFolderButton, this.reloadButton), this.emoteList, var3});
      this.refreshEmotes();
   }

   private static String buildHeaderLine(String var0, EmotecraftParser.EmoteResult var1) {
      if (var1 == null) {
         return var0;
      } else {
         String var2 = var1.name;
         if (var2 != null && var2.trim().startsWith("{")) {
            String var3 = extractJsonTitle(var2);
            if (!var3.isEmpty()) {
               var2 = var3;
            } else {
               var2 = var0;
            }
         }

         if (var2 == null || var2.isEmpty()) {
            var2 = var0;
         }

         return var1.author != null && !var1.author.isEmpty() ? var2 + "  ·  " + var1.author : var2;
      }
   }

   private static String extractJsonTitle(String var0) {
      try {
         JsonElement var1 = JsonParser.parseString(var0);
         if (var1.isJsonObject()) {
            JsonObject var2 = var1.getAsJsonObject();
            if (var2.has("fallback") && !var2.get("fallback").isJsonNull()) {
               String var3 = var2.get("fallback").getAsString().replaceAll("§.", "").trim();
               if (!var3.isEmpty()) {
                  return var3;
               }
            }

            if (var2.has("text") && !var2.get("text").isJsonNull()) {
               String var5 = var2.get("text").getAsString().replaceAll("§.", "").trim();
               if (!var5.isEmpty()) {
                  return var5;
               }
            }
         }
      } catch (Throwable var4) {
      }

      return "";
   }

   private static String buildSubtitleLine(EmotecraftParser.EmoteResult var0) {
      if (var0 == null) {
         return "Emotecraft preset";
      } else if (var0.description != null && !var0.description.trim().isEmpty()) {
         return var0.description.trim();
      } else {
         int var1 = var0.parts.size();
         int var2 = getDurationTicks(var0);
         return var1 + (var1 == 1 ? " part" : " parts") + "  ·  " + var2 + " ticks";
      }
   }

   private static String buildSummaryStats(EmotecraftParser.EmoteResult var0) {
      if (var0 == null) {
         return "";
      } else {
         StringBuilder var1 = new StringBuilder();
         String var2 = formatDuration(var0);
         if (!var2.isEmpty()) {
            var1.append(var2);
         }

         if (var0.isLooped) {
            if (var1.length() > 0) {
               var1.append(" · ");
            }

            var1.append("Loop");
         }

         if (hasBendParts(var0)) {
            if (var1.length() > 0) {
               var1.append(" · ");
            }

            var1.append("Bend");
         }

         if (hasItemParts(var0)) {
            if (var1.length() > 0) {
               var1.append(" · ");
            }

            var1.append("Item");
         }

         return var1.toString();
      }
   }

   private static int getDurationTicks(EmotecraftParser.EmoteResult var0) {
      if (var0 == null) {
         return 0;
      } else {
         return var0.stopTick > 0 ? var0.stopTick : var0.endTick;
      }
   }

   private static String formatDuration(EmotecraftParser.EmoteResult var0) {
      int var1 = getDurationTicks(var0);
      return var1 <= 0 ? "" : String.format(Locale.ROOT, "%.1fs", (float)var1 / 20.0F);
   }

   private static boolean hasBendParts(EmotecraftParser.EmoteResult var0) {
      if (var0 != null && !var0.parts.isEmpty()) {
         for (EmotecraftParser.PartData var2 : var0.parts.values()) {
            if (var2 != null) {
               EmotecraftParser.ChannelData var3 = var2.channels.get("bend");
               if (var3 != null && !var3.keyframes.isEmpty()) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean hasItemParts(EmotecraftParser.EmoteResult var0) {
      if (var0 != null && !var0.parts.isEmpty()) {
         for (String var2 : var0.parts.keySet()) {
            if ("rightItem".equals(var2) || "leftItem".equals(var2)) {
               EmotecraftParser.PartData var3 = var0.parts.get(var2);
               if (var3 != null) {
                  for (EmotecraftParser.ChannelData var5 : var3.channels.values()) {
                     if (var5 != null && var5.enabled && !var5.keyframes.isEmpty()) {
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static int drawMiniTag(Batcher2D var0, FontRenderer var1, String var2, int var3, int var4, int var5, int var6) {
      byte var7 = 3;
      int var8 = var1.getWidth(var2) + var7 * 2;
      int var9 = var1.getHeight() + 2;
      int var10 = var3 - var8;
      int var11 = var4 - var9 / 2;
      var0.box((float)var10, (float)var11, (float)(var10 + var8), (float)(var11 + var9), var5);
      var0.outline((float)var10, (float)var11, (float)(var10 + var8), (float)(var11 + var9), Colors.setA(var6, 0.45F));
      var0.text(var2, (float)(var10 + var7), (float)(var11 + 1), var6, false);
      return var10 - 3;
   }

   public void refreshEmotes() {
      ArrayList var1 = new ArrayList<>(EmoteLibrary.EMOTES.keySet());
      Collections.sort(var1);
      this.emoteList.list.clear();
      this.emoteList.list.add(var1);
      this.emoteList.list.update();
   }

   public void setCurrentEmote(String var1) {
      if (var1 != null && !var1.isEmpty() && this.emoteList.list.getList().contains(var1)) {
         this.emoteList.list.setCurrentScroll(var1);
      } else {
         this.emoteList.list.deselect();
      }
   }

   private void setStatus(String var1, boolean var2) {
      this.statusNote = var1;
      this.statusError = var2;
      this.statusExpiresAt = System.currentTimeMillis() + 5000L;
   }

   private static File resolveUniqueTarget(File var0, String var1) {
      File var2 = new File(var0, var1);
      if (!var2.exists()) {
         return var2;
      } else {
         int var3 = var1.lastIndexOf(46);
         String var4 = var3 > 0 ? var1.substring(0, var3) : var1;
         String var5 = var3 > 0 ? var1.substring(var3) : "";

         for (int var6 = 2; var2.exists(); var6++) {
            var2 = new File(var0, var4 + "_" + var6 + var5);
         }

         return var2;
      }
   }

   private void reloadEmotes() {
      EmoteLibrary.reload();
      this.refreshEmotes();
      this.setStatus("Reloaded " + EmoteLibrary.EMOTES.size() + " emotes", false);
      if (this.editor instanceof IEmoteBrowserHost var1) {
         var1.bbsMsEnsureBrowserMounted();
      }
   }

   private void openEmotesFolder() {
      File var1 = EmoteLibrary.getPrimaryEmotesDir();
      if (!var1.exists()) {
         var1.mkdirs();
      }

      try {
         class_156.method_668().method_672(var1);
      } catch (Throwable var3) {
         System.err.println("[BBS MS] Failed to open emotes folder: " + var3.getMessage());
         this.setStatus("Failed to open emotes folder", true);
      }
   }

   private void uploadEmote() {
      this.setStatus("Opening file picker...", false);
      Thread var1 = new Thread(() -> {
         String var1x = null;

         try {
            MemoryStack var2 = MemoryStack.stackPush();

            try {
               PointerBuffer var3 = var2.mallocPointer(1);
               var3.put(var2.UTF8("*.emotecraft"));
               var3.flip();
               File var4 = EmoteLibrary.getPrimaryEmotesDir();
               String var5 = var4.exists() ? var4.getAbsolutePath() + File.separator : "";
               var1x = TinyFileDialogs.tinyfd_openFileDialog("Select Emotecraft Animation (.emotecraft)", var5, var3, "Emotecraft Files (*.emotecraft)", false);
            } catch (Throwable var7) {
               if (var2 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (var2 != null) {
               var2.close();
            }
         } catch (Throwable var8) {
            System.err.println("[BBS MS] File picker error: " + var8.getMessage());
            class_310.method_1551().execute(() -> this.setStatus("File picker failed", true));
            return;
         }

         if (var1x != null && !var1x.trim().isEmpty()) {
            File var10 = new File(var1x.trim());
            class_310.method_1551().execute(() -> this.processImportedFile(var10));
         }
      }, "BBS-MS-Emote-Import-Thread");
      var1.setDaemon(true);
      var1.start();
   }

   private void processImportedFile(File var1) {
      if (var1 != null && var1.exists() && var1.isFile()) {
         File var2 = EmoteLibrary.getPrimaryEmotesDir();
         if (!var2.exists()) {
            var2.mkdirs();
         }

         File var3 = new File(var2, var1.getName());

         try {
            boolean var4 = var3.exists() && var1.getCanonicalPath().equals(var3.getCanonicalPath());
            if (!var4) {
               var3 = resolveUniqueTarget(var2, var1.getName());
               Files.copy(var1.toPath(), var3.toPath());
            }
         } catch (Throwable var7) {
            System.err.println("[BBS MS] Emote copy failed: " + var7.getMessage());
            this.setStatus("Copy failed: " + var1.getName(), true);
            return;
         }

         String var8 = EmoteLibrary.loadFile(var3);
         if (var8 != null && !var8.isEmpty()) {
            EmoteLibrary.injectAllGlobal();
            this.refreshEmotes();
            this.setStatus("Imported " + var3.getName(), false);
            if (this.onSelect != null) {
               this.emoteList.list.setCurrentScroll(var8);

               try {
                  this.onSelect.accept(var8);
               } catch (Throwable var6) {
                  System.err.println("[BBS MS] Failed to apply emote: " + var6.getMessage());
               }
            }
         } else {
            this.setStatus("Failed to parse " + var3.getName(), true);
         }
      } else {
         this.setStatus("Selected file does not exist", true);
      }
   }

   private static class UIEmoteStringList extends UIStringList {
      public UIEmoteStringList(Consumer<List<String>> var1) {
         super(var1);
         this.scroll.scrollItemSize = 18;
      }

      protected void renderElementPart(UIContext var1, String var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         Batcher2D var8 = var1.batcher;
         FontRenderer var9 = var8.getFont();
         int var10 = this.scroll.scrollItemSize;
         int var11 = var5 + var10 / 2;
         if (var7) {
            var8.box((float)(var4 + 1), (float)(var5 + 3), (float)(var4 + 3), (float)(var5 + var10 - 3), 0xFF000000 | BBSSettings.primaryColor());
         }

         int var12 = var4 + this.area.w - (this.scroll.hasScrollbar() ? 5 + this.scroll.getScrollbarWidth() : 5);
         EmotecraftParser.EmoteResult var13 = EmoteLibrary.METADATA.get(var2);
         if (var13 != null) {
            String var14 = UIEmoteBrowser.formatDuration(var13);
            if (!var14.isEmpty()) {
               int var15 = var9.getWidth(var14);
               var12 -= var15;
               var8.text(var14, (float)var12, (float)var5 + (float)(var10 - var9.getHeight()) / 2.0F, -7563349, false);
               var12 -= 4;
            }

            if (UIEmoteBrowser.hasItemParts(var13)) {
               var12 = UIEmoteBrowser.drawMiniTag(var8, var9, "ITEM", var12, var11, -13819119, -18611);
            }

            if (UIEmoteBrowser.hasBendParts(var13)) {
               var12 = UIEmoteBrowser.drawMiniTag(var8, var9, "BEND", var12, var11, -15457226, -10042625);
            }

            if (var13.isLooped) {
               var12 = UIEmoteBrowser.drawMiniTag(var8, var9, "LOOP", var12, var11, -15520474, -11082849);
            }
         }

         int var18 = var4 + this.rowContentX(var2) + 2;
         int var19 = Math.max(20, var12 - var18 - 2);
         String var16 = var9.limitToWidth(this.elementToString(var1, var3, var2), var19);
         var8.textShadow(var16, (float)var18, (float)var5 + (float)(var10 - var9.getHeight()) / 2.0F, RowStyle.textColor(var6 || var7));
      }

      @Override
      protected String elementToString(UIContext var1, int var2, String var3) {
         if (var1 == null) {
            EmotecraftParser.EmoteResult var4 = EmoteLibrary.METADATA.get(var3);
            if (var4 != null) {
               StringBuilder var5 = new StringBuilder(var3);
               if (var4.name != null && !var4.name.isEmpty()) {
                  var5.append(" ").append(var4.name);
               }

               if (var4.author != null && !var4.author.isEmpty()) {
                  var5.append(" ").append(var4.author);
               }

               if (UIEmoteBrowser.hasBendParts(var4)) {
                  var5.append(" bend bends");
               }

               if (var4.isLooped) {
                  var5.append(" loop looped");
               }

               if (UIEmoteBrowser.hasItemParts(var4)) {
                  var5.append(" item weapon sword");
               }

               return var5.toString();
            }
         }

         return var3;
      }
   }
}

package mchorse.bbs_mod.coop.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.CrewMember;
import mchorse.bbs_mod.coop.model.RemoteCursor;
import mchorse.bbs_mod.coop.model.RemoteCursorTracker;
import mchorse.bbs_mod.coop.net.CoOpChatBridge;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.icons.Icons;

public class CoOpCursorRenderer {
   private static long lastBroadcastMs;
   private static float lastTick = -1.0F;
   private static int lastPanel = -1;
   private static int lastReplay = -1;
   private static float lastNormY = -1.0F;

   public static void renderAndSync(UIFilmPanel var0, UIContext var1) {
      if (var0 != null && var1 != null) {
         CoOpSession var2 = CoOpSession.getInstance();
         if (var2.isActive()) {
            broadcastLocal(var0, var1);
            renderRemoteCursors(var0, var1);
            renderTeammateAvatars(var0, var1);
         }
      }
   }

   private static void broadcastLocal(UIFilmPanel var0, UIContext var1) {
      long var2 = System.currentTimeMillis();
      if (var2 - lastBroadcastMs >= 75L) {
         int var4 = var0.cameraEditor != null && var0.cameraEditor.isVisible() ? 0 : (var0.replayEditor != null && var0.replayEditor.isVisible() ? 1 : -1);
         if (var4 >= 0) {
            String var5 = var0.getData() != null ? var0.getData().getId() : "";
            float var6 = (float)var0.getCursor();
            int var7 = -1;
            float var8 = 0.0F;
            String var9 = "";
            Object var10 = Collections.emptyList();
            if (var4 == 1 && var0.replayEditor != null) {
               if (var0.replayEditor.getReplay() != null && var0.getData() != null) {
                  var7 = var0.getData().replays.getList().indexOf(var0.replayEditor.getReplay());
               }

               if (var0.replayEditor.keyframeEditor != null && var0.replayEditor.keyframeEditor.view != null) {
                  UIKeyframes var11 = var0.replayEditor.keyframeEditor.view;
                  if (var11.area != null && var11.area.h > 0) {
                     var8 = (float)(var1.mouseY - var11.area.y) / (float)var11.area.h;
                  }

                  if (var11.getDopeSheet() != null && var11.getDopeSheet().getSheets() != null) {
                     List var12 = var11.getDopeSheet().getSheets();
                     ArrayList var13 = new ArrayList();

                     for (int var14 = 0; var14 < var12.size(); var14++) {
                        UIKeyframeSheet var15 = (UIKeyframeSheet)var12.get(var14);
                        if (var15 != null && var15.selection != null && var15.selection.hasAny()) {
                           for (int var16 = 0; var16 < var15.channel.getKeyframes().size(); var16++) {
                              if (var15.selection.has(var16)) {
                                 var13.add(var14 << 16 | var16);
                              }
                           }
                        }
                     }

                     if (!var13.isEmpty()) {
                        var10 = var13;
                     }
                  }
               }
            } else if (var4 == 0
               && var0.cameraEditor != null
               && var0.cameraEditor.clips != null
               && var0.cameraEditor.clips.area != null
               && var0.cameraEditor.clips.area.h > 0) {
               var8 = (float)(var1.mouseY - var0.cameraEditor.clips.area.y) / (float)var0.cameraEditor.clips.area.h;
            }

            boolean var17 = Math.abs(var6 - lastTick) > 0.05F || Math.abs(var8 - lastNormY) > 0.02F || var4 != lastPanel || var7 != lastReplay;
            if (var17 || var2 - lastBroadcastMs > 250L) {
               lastBroadcastMs = var2;
               lastTick = var6;
               lastPanel = var4;
               lastReplay = var7;
               lastNormY = var8;
               CoOpChatBridge.broadcastCursor(var5, var4, var7, var6, var8, var9, (List<Integer>)var10);
            }
         }
      }
   }

   private static void renderRemoteCursors(UIFilmPanel var0, UIContext var1) {
      String var2 = var0.getData() != null ? var0.getData().getId() : "";
      int var3 = var0.cameraEditor != null && var0.cameraEditor.isVisible() ? 0 : (var0.replayEditor != null && var0.replayEditor.isVisible() ? 1 : -1);
      int var4 = -1;
      if (var3 == 1 && var0.replayEditor != null && var0.replayEditor.getReplay() != null && var0.getData() != null) {
         var4 = var0.getData().replays.getList().indexOf(var0.replayEditor.getReplay());
      }

      float var5 = var1.getTransition() > 0.0F ? var1.getTransition() : 0.35F;

      for (RemoteCursor var7 : RemoteCursorTracker.getInstance().getActiveCursors()) {
         if (var7 != null
            && !var7.isExpired()
            && (var2.isEmpty() || var7.getFilmId().isEmpty() || var2.equals(var7.getFilmId()))
            && var7.getPanelType() == var3) {
            var7.interpolate(var5);
            int var8 = -1;
            int var9 = -1;
            boolean var10 = false;
            if (var3 == 1 && var0.replayEditor != null && var0.replayEditor.keyframeEditor != null) {
               if (var7.getReplayIndex() == var4) {
                  UIKeyframes var11 = var0.replayEditor.keyframeEditor.view;
                  if (var11 != null && var11.area != null) {
                     var8 = var11.toGraphX((double)var7.getCurrentTick());
                     var9 = var11.area.y + (int)(var7.getCurrentNormY() * (float)var11.area.h);
                     if (var11.area.isInside(var8, var9)) {
                        var10 = true;
                        var1.batcher.box((float)var8, (float)var11.area.y, (float)(var8 + 1), (float)var11.area.ey(), var7.getColor() & 1728053247);
                     }
                  }
               }
            } else if (var3 == 0 && var0.cameraEditor != null && var0.cameraEditor.clips != null && var0.cameraEditor.clips.area != null) {
               var8 = var0.cameraEditor.clips.toGraphX((double)var7.getCurrentTick());
               var9 = var0.cameraEditor.clips.area.y + (int)(var7.getCurrentNormY() * (float)var0.cameraEditor.clips.area.h);
               if (var0.cameraEditor.clips.area.isInside(var8, var9)) {
                  var10 = true;
                  var1.batcher
                     .box(
                        (float)var8,
                        (float)var0.cameraEditor.clips.area.y,
                        (float)(var8 + 1),
                        (float)var0.cameraEditor.clips.area.ey(),
                        var7.getColor() & 1728053247
                     );
               }
            }

            if (var10 && var8 >= 0 && var9 >= 0) {
               var1.batcher.icon(Icons.CURSOR, var7.getColor() | 0xFF000000, (float)var8, (float)var9);
               FontRenderer var15 = var1.batcher.getFont();
               int var12 = var15 != null ? var15.getWidth(var7.getUsername()) : 32;
               int var13 = var8 + 9;
               int var14 = var9 - 4;
               var1.batcher.box((float)var13, (float)var14, (float)(var13 + var12 + 6), (float)(var14 + 11), -586082782);
               var1.batcher.outline((float)var13, (float)var14, (float)(var13 + var12 + 6), (float)(var14 + 11), var7.getColor());
               var1.batcher.text(var7.getUsername(), (float)(var13 + 3), (float)(var14 + 2), -1, false);
            }
         }
      }
   }

   private static void renderTeammateAvatars(UIFilmPanel var0, UIContext var1) {
      if (var0.area != null) {
         CoOpSession var2 = CoOpSession.getInstance();
         List var3 = var2.getCrewMembers();
         if (var3 != null && !var3.isEmpty()) {
            byte var4 = 18;
            byte var5 = 4;
            int var6 = var3.size() * (var4 + var5);
            int var7 = var0.area.ex() - var6 - 14;
            int var8 = var0.area.y + 5;

            for (int var9 = 0; var9 < var3.size(); var9++) {
               CrewMember var10 = (CrewMember)var3.get(var9);
               if (var10 != null) {
                  int var11 = var7 + var9 * (var4 + var5);
                  int var13 = RemoteCursorTracker.getInstance().getColor(var10.getUsername());
                  var1.batcher.box((float)var11, (float)var8, (float)(var11 + var4), (float)(var8 + var4), -300541404);
                  var1.batcher.outline((float)var11, (float)var8, (float)(var11 + var4), (float)(var8 + var4), var13);
                  String var14 = var10.getUsername().isEmpty() ? "?" : var10.getUsername().substring(0, 1).toUpperCase();
                  var1.batcher.text(var14, (float)(var11 + 6), (float)(var8 + 5), -1, false);
                  if (var1.mouseX >= var11 && var1.mouseX <= var11 + var4 && var1.mouseY >= var8 && var1.mouseY <= var8 + var4) {
                     String var15 = var10.getUsername() + " (" + var10.getRole().getTitle() + ")";
                     var1.batcher.textCard(var15, (float)(var1.mouseX - 10), (float)(var1.mouseY + 14), -1, var13 | -587202560);
                  }
               }
            }
         }
      }
   }
}

package mchorse.bbs_mod.coop.ui;

import java.util.List;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.model.RemoteCursor;
import mchorse.bbs_mod.coop.model.RemoteCursorTracker;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.graphs.UIKeyframeDopeSheet;
import mchorse.bbs_mod.utils.colors.Colors;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class CoOpDopeSheetHighlightRenderer {
   public static void renderHighlights(UIKeyframeDopeSheet var0, UIContext var1) {
      if (var0 != null && var1 != null) {
         CoOpSession var2 = CoOpSession.getInstance();
         if (var2.isActive()) {
            List var3 = var0.getSheets();
            if (var3 != null && !var3.isEmpty()) {
               for (RemoteCursor var5 : RemoteCursorTracker.getInstance().getActiveCursors()) {
                  if (var5 != null && !var5.isExpired() && var5.getPanelType() == 1) {
                     List var6 = var5.getSelectedKeyframes();
                     if (var6 != null && !var6.isEmpty()) {
                        int var7 = var5.getColor();
                        int var8 = Colors.setA(var7, 0.32F);

                        for (int var10 : var6) {
                           int var11 = var10 >> 16 & 65535;
                           int var12 = var10 & 65535;
                           if (var11 >= 0 && var11 < var3.size()) {
                              UIKeyframeSheet var13 = (UIKeyframeSheet)var3.get(var11);
                              if (var13 != null && var13.channel != null && var13.channel.getKeyframes() != null) {
                                 List var14 = var13.channel.getKeyframes();
                                 if (var12 >= 0 && var12 < var14.size()) {
                                    Keyframe var15 = (Keyframe)var14.get(var12);
                                    if (var15 != null) {
                                       int var16 = var0.getDopeSheetY(var13);
                                       int var17 = var0.getKeyframes().toGraphX((double)var15.getTick());
                                       var1.batcher.box((float)(var17 - 4), (float)(var16 - 4), (float)(var17 + 5), (float)(var16 + 5), var8);
                                       var1.batcher.outline((float)(var17 - 4), (float)(var16 - 4), (float)(var17 + 5), (float)(var16 + 5), var7);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}

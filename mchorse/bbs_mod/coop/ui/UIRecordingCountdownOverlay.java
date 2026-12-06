package mchorse.bbs_mod.coop.ui;

import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;

public class UIRecordingCountdownOverlay extends UIElement {
   @Override
   public void render(UIContext var1) {
      CoOpSession var2 = CoOpSession.getInstance();
      if (var2.isCountdownActive() || var2.isRecording()) {
         Area var3 = this.area;
         Batcher2D var4 = var1.batcher;
         FontRenderer var5 = var4.getFont();
         int var6 = var3.mx();
         int var7 = var3.my();
         if (var2.isCountdownActive()) {
            int var8 = var2.getCountdownTicks();
            String var9;
            int var10;
            if (var8 > 40) {
               var9 = "3";
               var10 = -43691;
            } else if (var8 > 20) {
               var9 = "2";
               var10 = -22016;
            } else {
               var9 = "1";
               var10 = -11141291;
            }

            int var11 = var5.getWidth(var9);
            var4.box((float)(var6 - 36), (float)(var7 - 36), (float)(var6 + 36), (float)(var7 + 36), -871558888);
            var4.outline((float)(var6 - 36), (float)(var7 - 36), (float)(var6 + 36), (float)(var7 + 36), var10);
            var4.textShadow(var9, (float)var6 - (float)var11 / 2.0F, (float)var7 - (float)var5.getHeight() / 2.0F, var10);
            String var12 = "SYNC REC TAKE #" + var2.getTakeCount();
            int var13 = var5.getWidth(var12);
            var4.textShadow(var12, (float)var6 - (float)var13 / 2.0F, (float)(var7 + 42), -1);
         } else if (var2.isRecording()) {
            boolean var14 = System.currentTimeMillis() / 500L % 2L == 0L;
            String var15 = (var14 ? "§c● " : "§8● ") + "§fREC TAKE #" + var2.getTakeCount();
            int var16 = var5.getWidth(var15);
            var4.box((float)(var3.x + 10), (float)(var3.y + 10), (float)(var3.x + var16 + 22), (float)(var3.y + 28), -1442840576);
            var4.outline((float)(var3.x + 10), (float)(var3.y + 10), (float)(var3.x + var16 + 22), (float)(var3.y + 28), -65485);
            var4.textShadow(var15, (float)(var3.x + 16), (float)(var3.y + 14), -1);
         }

         super.render(var1);
      }
   }
}

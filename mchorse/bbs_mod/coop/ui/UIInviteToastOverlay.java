package mchorse.bbs_mod.coop.ui;

import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.coop.InviteManager;
import mchorse.bbs_mod.coop.InviteNotification;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import net.minecraft.class_310;

public class UIInviteToastOverlay extends UIElement {
   private static final UIInviteToastOverlay INSTANCE = new UIInviteToastOverlay();

   public static UIInviteToastOverlay getInstance() {
      return INSTANCE;
   }

   public static void renderHud(Batcher2D var0) {
      if (var0 != null) {
         List var1 = InviteManager.getInstance().getActiveInvites();
         if (!var1.isEmpty()) {
            FontRenderer var2 = var0.getFont();
            int var3 = 400;

            try {
               class_310 var4 = class_310.method_1551();
               if (var4 != null && var4.method_22683() != null) {
                  var3 = var4.method_22683().method_4486();
               }
            } catch (Throwable var13) {
            }

            short var14 = 196;
            byte var5 = 46;
            int var6 = 0;

            for (InviteNotification var8 : var1) {
               float var9 = var8.getSlideProgress();
               if (!(var9 <= 0.001F)) {
                  int var10 = var3 - (int)((float)(var14 + 10) * var9);
                  int var11 = 10 + var6 * (var5 + 8);
                  var0.box((float)var10, (float)var11, (float)(var10 + var14), (float)(var11 + var5), -301133544);
                  var0.outline((float)var10, (float)var11, (float)(var10 + var14), (float)(var11 + var5), BBSSettings.dividerColor());
                  var0.box((float)var10, (float)var11, (float)(var10 + 3), (float)(var11 + var5), -6736897);
                  var0.textShadow("§d§lBBS STUDIO INVITE", (float)(var10 + 8), (float)(var11 + 6), -1);
                  String var12 = var8.getFromUser() + " invited you!";
                  var0.text(var2.limitToWidth(var12, var14 - 16), (float)(var10 + 8), (float)(var11 + 18), -2039584, false);
                  var0.box((float)(var10 + 8), (float)(var11 + 28), (float)(var10 + 72), (float)(var11 + 42), -16718218);
                  var0.textShadow("ACCEPT", (float)(var10 + 16), (float)(var11 + 31), -1);
                  var0.box((float)(var10 + 78), (float)(var11 + 28), (float)(var10 + 142), (float)(var11 + 42), -12303292);
                  var0.textShadow("DECLINE", (float)(var10 + 86), (float)(var11 + 31), -3355444);
                  var6++;
               }
            }
         }
      }
   }

   public static boolean checkClick(int var0, int var1) {
      List var2 = InviteManager.getInstance().getActiveInvites();
      if (var2.isEmpty()) {
         return false;
      } else {
         int var3 = 400;

         try {
            class_310 var4 = class_310.method_1551();
            if (var4 != null && var4.method_22683() != null) {
               var3 = var4.method_22683().method_4486();
            }
         } catch (Throwable var12) {
         }

         short var13 = 196;
         byte var5 = 46;
         int var6 = 0;

         for (InviteNotification var8 : var2) {
            float var9 = var8.getSlideProgress();
            if (!(var9 <= 0.001F)) {
               int var10 = var3 - (int)((float)(var13 + 10) * var9);
               int var11 = 10 + var6 * (var5 + 8);
               if (var0 >= var10 + 8 && var0 <= var10 + 72 && var1 >= var11 + 28 && var1 <= var11 + 42) {
                  InviteManager.getInstance().acceptInvite(var8.getId());
                  return true;
               }

               if (var0 >= var10 + 78 && var0 <= var10 + 142 && var1 >= var11 + 28 && var1 <= var11 + 42) {
                  InviteManager.getInstance().declineInvite(var8.getId());
                  return true;
               }

               var6++;
            }
         }

         return false;
      }
   }

   @Override
   public boolean subMouseClicked(UIContext var1) {
      return checkClick(var1.mouseX, var1.mouseY) ? true : super.subMouseClicked(var1);
   }

   @Override
   public void render(UIContext var1) {
      renderHud(var1.batcher);
      super.render(var1);
   }
}

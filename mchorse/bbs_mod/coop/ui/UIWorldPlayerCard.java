package mchorse.bbs_mod.coop.ui;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.coop.CoOpFriendManager;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.InviteManager;
import mchorse.bbs_mod.coop.StudioRole;
import mchorse.bbs_mod.coop.world.WorldPlayerScanner;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;

public class UIWorldPlayerCard extends UIElement {
   private final String username;
   private final UIButton joinButton;
   private final UIButton inviteButton;
   private final UIButton addFriendButton;
   private final Runnable refreshCallback;

   public UIWorldPlayerCard(String var1, Runnable var2) {
      this.username = var1 == null ? "Player" : var1;
      this.refreshCallback = var2;
      this.h(38);
      this.joinButton = new UIButton(IKey.constant("Join"), var1x -> {
         CoOpSession.getInstance().joinSameWorldSession(this.username, StudioRole.STUNT_ACTOR);
         var1x.label = IKey.constant("Joined ✓");
         var1x.color(-16718337);
         if (this.refreshCallback != null) {
            this.refreshCallback.run();
         }
      });
      this.joinButton.color(-16718337).w(48).h(20);
      this.inviteButton = new UIButton(IKey.constant("Invite"), var1x -> {
         InviteManager.getInstance().sendInvite(this.username, StudioRole.STUNT_ACTOR);
         var1x.label = IKey.constant("Invited ✓");
         var1x.color(-16718218);
      });
      this.inviteButton.color(-16718218).w(52).h(20);
      this.addFriendButton = new UIButton(IKey.constant("+ Friend"), var1x -> {
         CoOpFriendManager.getInstance().addFriend(this.username);
         var1x.label = IKey.constant("Added ✓");
         var1x.color(-10066313);
         if (this.refreshCallback != null) {
            this.refreshCallback.run();
         }
      });
      this.addFriendButton.color(-6736897).w(54).h(20);
      this.add(new IUIElement[]{this.joinButton, this.inviteButton});
      if (!CoOpFriendManager.getInstance().isFriend(this.username)) {
         this.add(this.addFriendButton);
      }
   }

   @Override
   public void resize() {
      super.resize();
      Area var1 = this.area;
      int var2 = var1.ex() - 8;
      this.joinButton.area.set(var2 - 48, var1.y + 9, 48, 20);
      var2 -= 52;
      this.inviteButton.area.set(var2 - 52, var1.y + 9, 52, 20);
      var2 -= 56;
      if (this.addFriendButton.getParent() != null) {
         this.addFriendButton.area.set(var2 - 54, var1.y + 9, 54, 20);
      }
   }

   @Override
   public void render(UIContext var1) {
      Area var2 = this.area;
      Batcher2D var3 = var1.batcher;
      FontRenderer var4 = var3.getFont();
      boolean var5 = var2.isInside(var1);
      int var6 = var5 ? -14407112 : -14933973;
      int var7 = var5 ? -14867922 : -15328990;
      var3.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), var6, var7);
      var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), var5 ? -16718218 : BBSSettings.dividerColor());
      var3.box((float)var2.x, (float)var2.y, (float)(var2.x + 3), (float)var2.ey(), -16718218);
      byte var8 = 22;
      int var9 = var2.x + 8;
      int var10 = var2.y + 8;
      var3.box((float)var9, (float)var10, (float)(var9 + var8), (float)(var10 + var8), -15526627);
      var3.outline((float)var9, (float)var10, (float)(var9 + var8), (float)(var10 + var8), 1090519039);
      String var11 = this.username.isEmpty() ? "?" : this.username.substring(0, 1).toUpperCase();
      int var12 = var4.getWidth(var11);
      var3.textShadow(var11, (float)(var9 + (var8 - var12) / 2), (float)(var10 + (var8 - var4.getHeight()) / 2 + 1), -16718218);
      int var13 = var9 + var8 + 8;
      String var14 = this.username;
      if (CoOpFriendManager.getInstance().isFriend(this.username)) {
         var14 = var14 + " §e[★ FRIEND]";
      }

      var3.textShadow(var14, (float)var13, (float)(var2.y + 7), -1);
      String var15 = "§a● §7In World: " + WorldPlayerScanner.getCurrentWorldOrServerName();
      int var16 = this.addFriendButton.getParent() != null ? this.addFriendButton.area.x : this.inviteButton.area.x;
      int var17 = Math.max(20, var16 - var13 - 6);
      var3.text(var4.limitToWidth(var15, var17), (float)var13, (float)(var2.y + 21), -7629401, false);
      super.render(var1);
   }
}

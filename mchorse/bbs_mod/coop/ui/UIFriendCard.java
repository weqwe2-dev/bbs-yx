package mchorse.bbs_mod.coop.ui;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.coop.CoOpFriend;
import mchorse.bbs_mod.coop.CoOpFriendManager;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.CrewMember;
import mchorse.bbs_mod.coop.InviteManager;
import mchorse.bbs_mod.coop.StudioRole;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;

public class UIFriendCard extends UIElement {
   private final CoOpFriend friend;
   private final UIButton favoriteButton;
   private final UIButton removeButton;
   private final UIButton inviteButton;
   private final Runnable refreshCallback;

   public UIFriendCard(CoOpFriend var1, Runnable var2) {
      this.friend = var1;
      this.refreshCallback = var2;
      this.h(38);
      this.inviteButton = new UIButton(IKey.constant("Invite"), var1x -> {
         InviteManager.getInstance().sendInvite(this.friend.getUsername(), StudioRole.STUNT_ACTOR);
         var1x.label = IKey.constant("Sent ✓");
         var1x.color(-16718337);
      });
      this.inviteButton.color(-16718218);
      this.inviteButton.w(54).h(20);
      this.favoriteButton = new UIButton(IKey.constant(var1.isFavorite() ? "★" : "☆"), var1x -> {
         CoOpFriendManager.getInstance().toggleFavorite(this.friend.getUsername());
         var1x.label = IKey.constant(this.friend.isFavorite() ? "★" : "☆");
         if (this.refreshCallback != null) {
            this.refreshCallback.run();
         }
      });
      this.favoriteButton.color(var1.isFavorite() ? -10496 : -10066313);
      this.favoriteButton.w(22).h(20);
      this.removeButton = new UIButton(IKey.constant("×"), var1x -> {
         CoOpFriendManager.getInstance().removeFriend(this.friend.getUsername());
         if (this.refreshCallback != null) {
            this.refreshCallback.run();
         }
      });
      this.removeButton.color(-52378);
      this.removeButton.w(22).h(20);
      this.add(new IUIElement[]{this.inviteButton, this.favoriteButton, this.removeButton});
   }

   @Override
   public void resize() {
      super.resize();
      Area var1 = this.area;
      this.removeButton.area.set(var1.ex() - 28, var1.y + 9, 22, 20);
      this.favoriteButton.area.set(var1.ex() - 54, var1.y + 9, 22, 20);
      this.inviteButton.area.set(var1.ex() - 112, var1.y + 9, 54, 20);
   }

   @Override
   public void render(UIContext var1) {
      Area var2 = this.area;
      Batcher2D var3 = var1.batcher;
      FontRenderer var4 = var3.getFont();
      boolean var5 = var2.isInside(var1);
      int var6 = var5 ? -14144195 : -14736851;
      int var7 = var5 ? -14736592 : -15197404;
      var3.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), var6, var7);
      var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), var5 ? -6736897 : BBSSettings.dividerColor());
      byte var8 = 22;
      int var9 = var2.x + 8;
      int var10 = var2.y + 8;
      int var11 = this.friend.isFavorite() ? -10496 : -16718337;
      var3.box((float)var9, (float)var10, (float)(var9 + var8), (float)(var10 + var8), -15526627);
      var3.outline((float)var9, (float)var10, (float)(var9 + var8), (float)(var10 + var8), 1090519039);
      String var12 = this.friend.getUsername().isEmpty() ? "?" : this.friend.getUsername().substring(0, 1).toUpperCase();
      int var13 = var4.getWidth(var12);
      var3.textShadow(var12, (float)(var9 + (var8 - var13) / 2), (float)(var10 + (var8 - var4.getHeight()) / 2 + 1), var11);
      int var14 = var9 + var8 + 8;
      String var15 = this.friend.getDisplayTitle();
      var3.textShadow(var15, (float)var14, (float)(var2.y + 7), this.friend.isFavorite() ? -10496 : -1);
      String var16 = "Saved Friend";
      CoOpSession var17 = CoOpSession.getInstance();
      boolean var18 = false;

      for (CrewMember var20 : var17.getCrewMembers()) {
         if (var20.getUsername().equalsIgnoreCase(this.friend.getUsername())) {
            var18 = true;
            break;
         }
      }

      if (var18) {
         var16 = "§a● In Active Studio";
         this.inviteButton.label = IKey.constant("In Studio");
         this.inviteButton.color(-13420476);
      } else if (!var17.isHosting()) {
         this.inviteButton.color(-12959922);
      } else {
         this.inviteButton.color(-16718218);
      }

      int var21 = Math.max(20, this.inviteButton.area.x - var14 - 6);
      var3.text(var4.limitToWidth(var16, var21), (float)var14, (float)(var2.y + 21), -7629401, false);
      super.render(var1);
   }
}

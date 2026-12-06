package mchorse.bbs_mod.coop.ui;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.coop.CoOpFriend;
import mchorse.bbs_mod.coop.CoOpFriendManager;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.InviteManager;
import mchorse.bbs_mod.coop.StudioRole;
import mchorse.bbs_mod.coop.world.WorldPlayerScanner;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;

public class UIInviteModalPanel extends UIOverlayPanel {
   private StudioRole selectedRole = StudioRole.ANIMATOR;
   private final UITextbox searchBox = new UITextbox(64, var1 -> this.rebuildList());
   private final UIButton roleBtn;
   private final UITextbox manualUserBox;
   private final UIButton sendManualBtn;
   private final UIButton addFriendManualBtn;
   private final UIScrollView playerList;

   public UIInviteModalPanel() {
      super(IKey.constant("Invite Collaborator to Project"));
      this.searchBox.placeholder(IKey.constant("Search online players or friends..."));
      this.roleBtn = new UIButton(IKey.constant("Role: " + this.selectedRole.name()), var1 -> this.cycleRole());
      this.roleBtn.color(this.selectedRole.getColor());
      this.manualUserBox = new UITextbox(32, null);
      this.manualUserBox.placeholder(IKey.constant("Enter Minecraft username..."));
      this.sendManualBtn = new UIButton(IKey.constant("Send Invite"), var1 -> this.sendManualInvite());
      this.sendManualBtn.color(-6736897);
      this.addFriendManualBtn = new UIButton(IKey.constant("+ Add Friend"), var1 -> this.addManualFriend());
      this.addFriendManualBtn.color(-16718337);
      this.playerList = UI.scrollView(4, 6);
      this.content.add(this.searchBox, this.roleBtn, this.manualUserBox, this.sendManualBtn, this.addFriendManualBtn, this.playerList);
      this.rebuildList();
   }

   private void cycleRole() {
      StudioRole[] var1 = StudioRole.values();
      int var2 = (this.selectedRole.ordinal() + 1) % var1.length;
      this.selectedRole = var1[var2];
      this.roleBtn.label = IKey.constant("Role: " + this.selectedRole.name());
      this.roleBtn.color(this.selectedRole.getColor());
   }

   private void sendManualInvite() {
      String var1 = this.manualUserBox.getText();
      if (var1 != null && !var1.trim().isEmpty()) {
         InviteManager.getInstance().sendInvite(var1.trim(), this.selectedRole);
         this.sendManualBtn.label = IKey.constant("Sent!");
         this.sendManualBtn.color(-16718218);
      }
   }

   private void addManualFriend() {
      String var1 = this.manualUserBox.getText();
      if (var1 != null && !var1.trim().isEmpty()) {
         CoOpFriendManager.getInstance().addFriend(var1.trim());
         this.addFriendManualBtn.label = IKey.constant("Added!");
         this.addFriendManualBtn.color(-16718218);
         this.rebuildList();
      }
   }

   public void rebuildList() {
      this.playerList.removeAll();
      String var1 = this.searchBox.getText() != null ? this.searchBox.getText().trim().toLowerCase(Locale.ROOT) : "";
      LinkedHashSet var2 = new LinkedHashSet();
      List var3 = WorldPlayerScanner.getPlayersInSameWorld();
      if (var3 != null) {
         var2.addAll(var3);
      }

      List var4 = CoOpFriendManager.getInstance().getFriends();
      if (var4 != null) {
         for (CoOpFriend var6 : var4) {
            var2.add(var6.getUsername());
         }
      }

      String var13 = CoOpSession.getInstance().getLocalUsername();
      var2.remove(var13);

      for (final String var7 : var2) {
         if (var1.isEmpty() || var7.toLowerCase(Locale.ROOT).contains(var1)) {
            final boolean var8 = var3 != null && var3.contains(var7);
            final boolean var9 = CoOpFriendManager.getInstance().isFriend(var7);
            UIElement var10 = new UIElement() {
               @Override
               public void render(UIContext var1) {
                  Area var2 = this.area;
                  Batcher2D var3 = var1.batcher;
                  FontRenderer var4 = var3.getFont();
                  var3.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14539212, -15131610);
                  var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
                  int var5 = var8 ? -16718218 : (var9 ? -10496 : -6736897);
                  var3.box((float)var2.x, (float)var2.y, (float)(var2.x + 3), (float)var2.ey(), var5);
                  byte var6 = 18;
                  int var7x = var2.x + 7;
                  int var8x = var2.y + (var2.h - var6) / 2;
                  var3.box((float)var7x, (float)var8x, (float)(var7x + var6), (float)(var8x + var6), -15592420);
                  var3.outline((float)var7x, (float)var8x, (float)(var7x + var6), (float)(var8x + var6), 1090519039);
                  String var9x = var7.isEmpty() ? "?" : var7.substring(0, 1).toUpperCase();
                  int var10 = var4.getWidth(var9x);
                  var3.textShadow(var9x, (float)(var7x + (var6 - var10) / 2), (float)(var8x + (var6 - var4.getHeight()) / 2 + 1), var5);
                  int var11 = var7x + var6 + 6;
                  String var12 = var8 ? "§a● In World" : "§e★ Friend";
                  var3.textShadow(var7 + "  " + var12, (float)var11, (float)(var2.y + 7), -1);
                  super.render(var1);
               }
            };
            var10.h(32);
            UIButton var11 = new UIButton(IKey.constant("Invite"), var2x -> {
               InviteManager.getInstance().sendInvite(var7, this.selectedRole);
               var2x.label = IKey.constant("Sent!");
               var2x.color(-16718218);
            });
            var11.color(-6736897).wh(54, 20);
            var10.add(var11);
            if (!var9) {
               UIButton var12 = new UIButton(IKey.constant("+ Friend"), var2x -> {
                  CoOpFriendManager.getInstance().addFriend(var7);
                  var2x.label = IKey.constant("Added!");
                  var2x.color(-16718218);
                  this.rebuildList();
               });
               var12.color(-16718337).wh(54, 20);
               var10.add(var12);
            }

            this.playerList.add(var10);
         }
      }

      if (this.playerList.getChildren().isEmpty()) {
         UIElement var15 = new UIElement() {
            @Override
            public void render(UIContext var1) {
               Area var2 = this.area;
               var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14934232, -15329248);
               var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
               var1.batcher.text("§7No players found in world or friends list.", (float)(var2.x + 12), (float)(var2.y + 12), -7829351, false);
               super.render(var1);
            }
         };
         var15.h(36);
         this.playerList.add(var15);
      }

      this.playerList.resize();
   }

   @Override
   public void resize() {
      super.resize();
      Area var1 = this.content.area;
      byte var2 = 8;
      int var3 = var1.y + var2;
      this.searchBox.set(var1.x + var2, var3, var1.w - var2 * 2 - 110, 20);
      this.roleBtn.set(var1.ex() - var2 - 104, var3, 104, 20);
      int var4 = var3 + 24;
      byte var5 = 82;
      int var6 = var1.w - var2 * 2 - (var5 * 2 + 4);
      this.manualUserBox.set(var1.x + var2, var4, var6, 20);
      this.sendManualBtn.set(var1.x + var2 + var6 + 4, var4, var5, 20);
      this.addFriendManualBtn.set(var1.ex() - var2 - var5, var4, var5, 20);
      int var7 = var4 + 26;
      int var8 = var1.ey() - var7 - var2;
      this.playerList.set(var1.x + var2, var7, var1.w - var2 * 2, Math.max(40, var8));

      for (IUIElement var10 : this.playerList.getChildren()) {
         if (var10 instanceof UIElement) {
            UIElement var11 = (UIElement)var10;
            List var12 = var11.getChildren();
            if (var12.size() == 2) {
               Object var16 = var12.get(0);
               if (var16 instanceof UIElement) {
                  UIElement var13 = (UIElement)var16;
                  if (var12.get(1) instanceof UIElement var14) {
                     var13.set(var11.area.ex() - 118, var11.area.y + 6, 54, 20);
                     var14.set(var11.area.ex() - 60, var11.area.y + 6, 54, 20);
                     continue;
                  }
               }
            }

            if (var12.size() == 1 && var12.get(0) instanceof UIElement var15) {
               var15.set(var11.area.ex() - 64, var11.area.y + 6, 58, 20);
            }
         }
      }
   }
}

package mchorse.bbs_mod.coop.ui;

import java.util.List;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.coop.CoOpFriend;
import mchorse.bbs_mod.coop.CoOpFriendManager;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.CrewMember;
import mchorse.bbs_mod.coop.InviteManager;
import mchorse.bbs_mod.coop.InviteNotification;
import mchorse.bbs_mod.coop.StudioRole;
import mchorse.bbs_mod.coop.net.CoOpChatBridge;
import mchorse.bbs_mod.coop.net.LanDiscovery;
import mchorse.bbs_mod.coop.net.MongoRoomSync;
import mchorse.bbs_mod.coop.skin.SkinFetcher;
import mchorse.bbs_mod.coop.voice.VoiceLipSyncEngine;
import mchorse.bbs_mod.coop.world.WorldPlayerScanner;
import mchorse.bbs_mod.keyframes.presets.AnimationPresetManager;
import mchorse.bbs_mod.keyframes.presets.AnimationPresetSummary;
import mchorse.bbs_mod.keyframes.presets.ui.UIAnimationPresetCard;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;
import net.minecraft.class_310;

public class UICoOpOverlayPanel extends UIOverlayPanel {
   private UICoOpOverlayPanel.Tab currentTab = UICoOpOverlayPanel.Tab.CREW_FRIENDS;
   private final UIElement header;
   private final UIElement tabsBar;
   private final UIElement viewContainer;
   private final UIButton tabCrewBtn;
   private final UIButton tabTimelineBtn;
   private final UIButton tabVoiceBtn;
   private final UIButton tabSkinBtn;
   private final UIButton tabPresetsBtn;
   private final UIButton tabLanBtn;
   private final UIButton hostBtn;
   private final UIButton joinBtn;
   private final UIButton disconnectBtn;
   private final UIButton inviteBtn;

   public UICoOpOverlayPanel() {
      super(IKey.constant("BBS Co-Op Filmmaking Studio"));
      this.wh(700, 480);
      this.getFlex().w.min = 540;
      this.getFlex().h.min = 380;
      this.content.relative(this).x(0).y(20).w(1.0F).h(1.0F, -20);
      this.header = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            Batcher2D var3 = var1.batcher;
            FontRenderer var4 = var3.getFont();
            int var5 = -6736897;
            var3.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -15197144, -15592420);
            var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
            var3.box((float)var2.x, (float)var2.y, (float)(var2.x + 4), (float)var2.ey(), var5);
            MongoRoomSync var6 = MongoRoomSync.getInstance();
            CoOpSession var7 = CoOpSession.getInstance();
            String var8 = "STUDIO OFFLINE";
            int var9 = -7829351;
            int var10 = 680036505;
            if (!var6.getRoomCode().isEmpty()) {
               var8 = "ROOM "
                  + var6.getRoomCode()
                  + " · "
                  + (var6.isHosting() ? "HOST" : "CREW")
                  + " · "
                  + (var6.isCloudConnected() ? "CLOUD SYNC" : "LOCAL/CHAT SYNC");
               var9 = var6.isHosting() ? -16718218 : -16718337;
               var10 = var6.isHosting() ? 671147638 : 671147519;
            } else if (var7.isHosting()) {
               var8 = "HOSTING STUDIO (Port 25585 · 1-Click Invites Ready)";
               var9 = -16718218;
               var10 = 671147638;
            } else if (var7.isConnectedClient()) {
               var8 = "CONNECTED (" + var7.getLocalPing() + "ms · Live Sync Active)";
               var9 = -16718337;
               var10 = 671147519;
            }

            var3.textShadow("§lBBS Co-Op §dStudio §7· Real-Time Multiplayer", (float)(var2.x + 14), (float)(var2.y + 10), -1);
            int var11 = var2.x + 14;
            int var12 = var2.y + 28;
            int var13 = var4.getWidth(var8) + 16;
            byte var14 = 16;
            var3.box((float)var11, (float)var12, (float)(var11 + var13), (float)(var12 + var14), var10);
            var3.outline((float)var11, (float)var12, (float)(var11 + var13), (float)(var12 + var14), 1342177280 | var9 & 16777215);
            var3.text(var8, (float)(var11 + 8), (float)(var12 + 4), var9, false);
            super.render(var1);
         }
      };
      this.header.relative(this.content).x(0).y(0).w(1.0F).h(52);
      this.hostBtn = new UIButton(IKey.constant("Host Room"), var1x -> {
         try {
            String var2 = MongoRoomSync.generateRoomCode();
            MongoRoomSync.getInstance().hostRoom(var2, StudioRole.CO_DIRECTOR);
            class_310 var3 = class_310.method_1551();
            if (var3 != null && var3.field_1774 != null) {
               var3.field_1774.method_1455(var2);
            }

            CoOpChatBridge.printLocalNotification("§a[BBS Cloud] §fRoom code §e" + var2 + " §fcopied to clipboard!");
            this.rebuildTabContent();
         } catch (Exception var4) {
         }
      });
      this.hostBtn.color(-16718218).w(82).h(24);
      this.joinBtn = new UIButton(IKey.constant("Join Room"), var1x -> {
         UIContext var2 = this.getContext();
         if (var2 != null) {
            UIJoinRoomModalPanel.open(var2);
         }
      });
      this.joinBtn.color(-16718337).w(78).h(24);
      this.disconnectBtn = new UIButton(IKey.constant("Disconnect"), var1x -> {
         MongoRoomSync.getInstance().leaveRoom();
         CoOpSession.getInstance().disconnect();
         this.rebuildTabContent();
      });
      this.disconnectBtn.color(-52378).w(82).h(24);
      this.inviteBtn = new UIButton(IKey.constant("+ Invite"), var1x -> {
         UIContext var2 = this.getContext();
         if (var2 != null) {
            UIOverlay.addOverlay(var2, new UIInviteModalPanel(), 360, 280);
         }
      });
      this.inviteBtn.color(-6736897).w(68).h(24);
      UIElement var1 = UI.row(6, this.inviteBtn, this.hostBtn, this.joinBtn, this.disconnectBtn);
      var1.relative(this.header).x(1.0F, -8).y(14).anchorX(1.0F).h(24);
      this.header.add(var1);
      this.tabsBar = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            var1.batcher.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -15460574);
            var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
            UIButton var3 = UICoOpOverlayPanel.this.getActiveTabBtn();
            if (var3 != null) {
               Area var4 = var3.area;
               var1.batcher.box((float)var4.x, (float)(var2.ey() - 3), (float)var4.ex(), (float)var2.ey(), -6736897);
            }

            super.render(var1);
         }
      };
      this.tabsBar.relative(this.content).x(0).y(54).w(1.0F).h(28).row(2);
      this.tabCrewBtn = new UIButton(IKey.constant("Crew & Friends"), var1x -> this.selectTab(UICoOpOverlayPanel.Tab.CREW_FRIENDS));
      this.tabTimelineBtn = new UIButton(IKey.constant("Director Sync"), var1x -> this.selectTab(UICoOpOverlayPanel.Tab.TIMELINE_REC));
      this.tabVoiceBtn = new UIButton(IKey.constant("Voice Lip-Sync"), var1x -> this.selectTab(UICoOpOverlayPanel.Tab.VOICE_LIPSYNC));
      this.tabSkinBtn = new UIButton(IKey.constant("Skin Broadcaster"), var1x -> this.selectTab(UICoOpOverlayPanel.Tab.SKIN_FETCHER));
      this.tabPresetsBtn = new UIButton(IKey.constant("Presets"), var1x -> this.selectTab(UICoOpOverlayPanel.Tab.ANIM_PRESETS));
      this.tabLanBtn = new UIButton(IKey.constant("LAN Studios"), var1x -> this.selectTab(UICoOpOverlayPanel.Tab.LAN_SESSIONS));
      this.tabCrewBtn.h(26);
      this.tabTimelineBtn.h(26);
      this.tabVoiceBtn.h(26);
      this.tabSkinBtn.h(26);
      this.tabPresetsBtn.h(26);
      this.tabLanBtn.h(26);
      this.tabsBar.add(this.tabCrewBtn, this.tabTimelineBtn, this.tabVoiceBtn, this.tabSkinBtn, this.tabPresetsBtn, this.tabLanBtn);
      this.viewContainer = new UIElement();
      this.viewContainer.relative(this.content).x(0).y(84).w(1.0F).h(1.0F, -84);
      this.content.add(this.header, this.tabsBar, this.viewContainer);
      this.selectTab(UICoOpOverlayPanel.Tab.CREW_FRIENDS);
   }

   public static void open(UIContext var0) {
      if (var0 != null) {
         UIOverlay.addOverlay(var0, new UICoOpOverlayPanel(), 700, 480);
      }
   }

   @Override
   public boolean isResizable() {
      return false;
   }

   @Override
   public int getPreferredWidth() {
      return 700;
   }

   @Override
   public int getContentHeight() {
      return 480;
   }

   private UIButton getActiveTabBtn() {
      if (this.currentTab == UICoOpOverlayPanel.Tab.CREW_FRIENDS) {
         return this.tabCrewBtn;
      } else if (this.currentTab == UICoOpOverlayPanel.Tab.TIMELINE_REC) {
         return this.tabTimelineBtn;
      } else if (this.currentTab == UICoOpOverlayPanel.Tab.VOICE_LIPSYNC) {
         return this.tabVoiceBtn;
      } else if (this.currentTab == UICoOpOverlayPanel.Tab.SKIN_FETCHER) {
         return this.tabSkinBtn;
      } else if (this.currentTab == UICoOpOverlayPanel.Tab.ANIM_PRESETS) {
         return this.tabPresetsBtn;
      } else {
         return this.currentTab == UICoOpOverlayPanel.Tab.LAN_SESSIONS ? this.tabLanBtn : null;
      }
   }

   private void selectTab(UICoOpOverlayPanel.Tab var1) {
      this.currentTab = var1;
      int var2 = -6736897;
      int var3 = -14539213;
      this.tabCrewBtn.color(var1 == UICoOpOverlayPanel.Tab.CREW_FRIENDS ? var2 : var3);
      this.tabTimelineBtn.color(var1 == UICoOpOverlayPanel.Tab.TIMELINE_REC ? var2 : var3);
      this.tabVoiceBtn.color(var1 == UICoOpOverlayPanel.Tab.VOICE_LIPSYNC ? var2 : var3);
      this.tabSkinBtn.color(var1 == UICoOpOverlayPanel.Tab.SKIN_FETCHER ? var2 : var3);
      this.tabPresetsBtn.color(var1 == UICoOpOverlayPanel.Tab.ANIM_PRESETS ? var2 : var3);
      this.tabLanBtn.color(var1 == UICoOpOverlayPanel.Tab.LAN_SESSIONS ? var2 : var3);
      this.rebuildTabContent();
   }

   private void rebuildTabContent() {
      this.viewContainer.removeAll();
      if (this.currentTab == UICoOpOverlayPanel.Tab.CREW_FRIENDS) {
         this.buildCrewFriendsTab();
      } else if (this.currentTab == UICoOpOverlayPanel.Tab.TIMELINE_REC) {
         this.buildTimelineRecTab();
      } else if (this.currentTab == UICoOpOverlayPanel.Tab.VOICE_LIPSYNC) {
         this.buildVoiceLipSyncTab();
      } else if (this.currentTab == UICoOpOverlayPanel.Tab.SKIN_FETCHER) {
         this.buildSkinFetcherTab();
      } else if (this.currentTab == UICoOpOverlayPanel.Tab.ANIM_PRESETS) {
         this.buildPresetsTab();
      } else if (this.currentTab == UICoOpOverlayPanel.Tab.LAN_SESSIONS) {
         this.buildLanSessionsTab();
      }

      this.resize();
   }

   private void buildCrewFriendsTab() {
      UIElement var1 = new UIElement();
      var1.relative(this.viewContainer).full(this.viewContainer);
      UIElement var2 = new UIElement();
      var2.relative(var1).x(8).y(8).w(0.5F, -12).h(1.0F, -16);
      var2.column(8);
      List var3 = InviteManager.getInstance().getActiveInvites();
      if (!var3.isEmpty()) {
         UIElement var4 = new UIElement() {
            @Override
            public void render(UIContext var1) {
               Area var2 = this.area;
               var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -13295806, -14543314);
               var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -6736897);
               var1.batcher.box((float)var2.x, (float)var2.y, (float)(var2.x + 3), (float)var2.ey(), -6736897);
               super.render(var1);
            }
         };
         var4.h(32 * var3.size() + 24);
         var4.column(4).padding(6);
         var4.add(UI.label(IKey.constant("§d● Pending Studio Invites:")));

         for (InviteNotification var6 : var3) {
            UIButton var7 = new UIButton(IKey.constant("Accept " + var6.getFromUser()), var2x -> {
               InviteManager.getInstance().acceptInvite(var6.getId());
               this.rebuildTabContent();
            });
            var7.color(-16718218).h(22);
            UIButton var8 = new UIButton(IKey.constant("Decline"), var2x -> {
               InviteManager.getInstance().declineInvite(var6.getId());
               this.rebuildTabContent();
            });
            var8.color(-52378).w(60).h(22);
            UIElement var9 = UI.row(4, var7, var8);
            var9.h(22);
            var4.add(var9);
         }

         var2.add(var4);
      }

      UIElement var21 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            CoOpSession var3 = CoOpSession.getInstance();
            int var4 = var3.getCrewMembers().size();
            String var5 = "§lActive Studio Crew §7(" + var4 + ")";
            var1.batcher.textShadow(var5, (float)(var2.x + 4), (float)(var2.y + 4), -1);
            super.render(var1);
         }
      };
      var21.h(18);
      var2.add(var21);
      UIScrollView var22 = UI.scrollView(4);
      var22.h(130);
      List var23 = CoOpSession.getInstance().getCrewMembers();
      if (var23.isEmpty()) {
         UIElement var24 = new UIElement() {
            @Override
            public void render(UIContext var1) {
               Area var2 = this.area;
               var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14934232, -15329248);
               var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
               var1.batcher.text("§7No active session. Click 'Host Studio' to begin.", (float)(var2.x + 12), (float)(var2.y + 12), -7829351, false);
               super.render(var1);
            }
         };
         var24.h(38);
         var22.add(var24);
      } else {
         for (CrewMember var28 : var23) {
            var22.add(new UICrewCard(var28));
         }
      }

      var2.add(var22);
      if (WorldPlayerScanner.isConnectedToWorld()) {
         UIElement var26 = new UIElement() {
            @Override
            public void render(UIContext var1) {
               Area var2 = this.area;
               String var3 = WorldPlayerScanner.getCurrentWorldOrServerName();
               String var4 = "§lWorld Players §7(" + var3 + ")";
               var1.batcher.textShadow(var4, (float)(var2.x + 4), (float)(var2.y + 4), -1);
               super.render(var1);
            }
         };
         var26.h(18);
         var2.add(var26);
         UIScrollView var29 = UI.scrollView(4);
         var29.h(140);
         List var31 = WorldPlayerScanner.getPlayersInSameWorld();
         if (var31.isEmpty()) {
            UIElement var33 = new UIElement() {
               @Override
               public void render(UIContext var1) {
                  Area var2 = this.area;
                  var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14934232, -15329248);
                  var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
                  var1.batcher.text("§7No other players detected in this world.", (float)(var2.x + 12), (float)(var2.y + 11), -7829351, false);
                  super.render(var1);
               }
            };
            var33.h(34);
            var29.add(var33);
         } else {
            for (String var11 : var31) {
               var29.add(new UIWorldPlayerCard(var11, this::rebuildTabContent));
            }
         }

         var2.add(var29);
      }

      UIElement var27 = new UIElement();
      var27.relative(var1).x(0.5F, 4).y(8).w(0.5F, -12).h(1.0F, -16);
      var27.column(8);
      final MongoRoomSync var30 = MongoRoomSync.getInstance();
      UIElement var32 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            Batcher2D var3 = var1.batcher;
            var3.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14998477, -15460058);
            var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -16718337);
            var3.box((float)var2.x, (float)var2.y, (float)(var2.x + 3), (float)var2.ey(), -16718337);
            var3.textShadow("§l§bMongoDB Cloud Room §7· Global Sync", (float)(var2.x + 10), (float)(var2.y + 6), -1);
            String var4 = var30.getStatusMessage();
            var3.text(var4, (float)(var2.x + 10), (float)(var2.y + 19), -7820596, false);
            super.render(var1);
         }
      };
      var32.h(62);
      UIElement var34 = new UIElement();
      var34.relative(var32).x(10).y(32).w(1.0F, -20).h(24);
      if (var30.getRoomCode().isEmpty()) {
         UIButton var35 = new UIButton(IKey.constant("+ Host Room"), var2x -> {
            String var3x = MongoRoomSync.generateRoomCode();
            var30.hostRoom(var3x, StudioRole.CO_DIRECTOR);
            class_310 var4x = class_310.method_1551();
            if (var4x != null && var4x.field_1774 != null) {
               var4x.field_1774.method_1455(var3x);
            }

            CoOpChatBridge.printLocalNotification("§a[BBS Cloud] §fRoom code §e" + var3x + " §fcopied to clipboard!");
            this.rebuildTabContent();
         });
         var35.color(-16718218).h(24);
         UIButton var12 = new UIButton(IKey.constant("Join Code"), var1x -> {
            UIContext var2x = this.getContext();
            if (var2x != null) {
               UIJoinRoomModalPanel.open(var2x);
            }
         });
         var12.color(-16718337).h(24);
         var34.row(6).add(var35, var12);
      } else {
         UIButton var36 = new UIButton(IKey.constant("Room: " + var30.getRoomCode() + " (Copy)"), var1x -> {
            class_310 var2x = class_310.method_1551();
            if (var2x != null && var2x.field_1774 != null) {
               var2x.field_1774.method_1455(var30.getRoomCode());
            }

            CoOpChatBridge.printLocalNotification("§a[BBS Cloud] §fRoom code §e" + var30.getRoomCode() + " §fcopied to clipboard!");
         });
         var36.color(-6736897).h(24);
         UIButton var38 = new UIButton(IKey.constant("Leave"), var2x -> {
            var30.leaveRoom();
            this.rebuildTabContent();
         });
         var38.color(-52378).w(70).h(24);
         var34.row(6).add(var36, var38);
      }

      var32.add(var34);
      var27.add(var32);
      UIElement var37 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            Batcher2D var3 = var1.batcher;
            var3.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14670798, -15263196);
            var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -6736897);
            var3.box((float)var2.x, (float)var2.y, (float)(var2.x + 3), (float)var2.ey(), -6736897);
            var3.textShadow("§l§d+ §rAdd Collaborator / Friend", (float)(var2.x + 10), (float)(var2.y + 7), -1);
            super.render(var1);
         }
      };
      var37.h(62);
      UIElement var39 = new UIElement();
      var39.relative(var37).x(10).y(26).w(1.0F, -20).h(24);
      UITextbox var13 = new UITextbox(32, null);
      var13.placeholder(IKey.constant("Enter Minecraft username..."));
      var13.relative(var39).x(0).y(0).w(1.0F, -104).h(24);
      UIButton var14 = new UIButton(IKey.constant("+ Add Friend"), var2x -> {
         String var3x = var13.getText();
         if (var3x != null && !var3x.trim().isEmpty()) {
            CoOpFriendManager.getInstance().addFriend(var3x.trim());
            var13.setText("");
            this.rebuildTabContent();
         }
      });
      var14.color(-6736897);
      var14.relative(var39).x(1.0F, -100).y(0).w(100).h(24);
      var39.add(var13, var14);
      var37.add(var39);
      var27.add(var37);
      List var15 = WorldPlayerScanner.getPlayersInSameWorld();
      if (!var15.isEmpty()) {
         UIElement var16 = new UIElement();
         var16.h(22);
         var16.row(4).padding(0);
         var16.add(UI.label(IKey.constant("§7Quick add:")));
         int var17 = 0;

         for (String var19 : var15) {
            if (!CoOpFriendManager.getInstance().isFriend(var19) && var17 < 3) {
               UIButton var20 = new UIButton(IKey.constant("+ " + var19), var2x -> {
                  CoOpFriendManager.getInstance().addFriend(var19);
                  this.rebuildTabContent();
               });
               var20.color(-16718337).h(20);
               var16.add(var20);
               var17++;
            }
         }

         if (var17 > 0) {
            var27.add(var16);
         }
      }

      UIElement var40 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            int var3 = CoOpFriendManager.getInstance().getFriends().size();
            String var4 = "§lSaved Collaborators & Friends §7(" + var3 + ")";
            var1.batcher.textShadow(var4, (float)(var2.x + 4), (float)(var2.y + 4), -1);
            super.render(var1);
         }
      };
      var40.h(18);
      var27.add(var40);
      UIScrollView var41 = UI.scrollView(4);
      var41.h(160);
      List var42 = CoOpFriendManager.getInstance().getFriends();
      if (var42.isEmpty()) {
         UIElement var43 = new UIElement() {
            @Override
            public void render(UIContext var1) {
               Area var2 = this.area;
               var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14934232, -15329248);
               var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
               var1.batcher
                  .text(
                     "§7No saved collaborators yet. Type a username above and click '+ Add Friend'!",
                     (float)(var2.x + 12),
                     (float)(var2.y + 12),
                     -7829351,
                     false
                  );
               super.render(var1);
            }
         };
         var43.h(38);
         var41.add(var43);
      } else {
         for (CoOpFriend var45 : var42) {
            var41.add(new UIFriendCard(var45, this::rebuildTabContent));
         }
      }

      var27.add(var41);
      var1.add(var2, var27);
      this.viewContainer.add(var1);
   }

   private void buildTimelineRecTab() {
      UIScrollView var1 = UI.scrollView(8);
      var1.full(this.viewContainer);
      CoOpSession var2 = CoOpSession.getInstance();
      UIElement var3 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14670800, -15197404);
            var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
            var1.batcher.textShadow("§lReal-Time Director Synchronization", (float)(var2.x + 10), (float)(var2.y + 8), -1);
            var1.batcher.text("§7Synchronize timeline scrubbing, actor poses, and camera angles.", (float)(var2.x + 10), (float)(var2.y + 22), -7629401, false);
            super.render(var1);
         }
      };
      var3.h(124);
      var3.column(6).padding(10);
      UIToggle var4 = new UIToggle(
         IKey.constant("Live Shared Timeline Scrubbing"), var2.isTimelineSyncEnabled(), var1x -> var2.setTimelineSyncEnabled(var1x.getValue())
      );
      var4.h(20);
      UIToggle var5 = new UIToggle(
         IKey.constant("Live Ghost Actor / Bone Pose Sync"), var2.isPoseSyncEnabled(), var1x -> var2.setPoseSyncEnabled(var1x.getValue())
      );
      var5.h(20);
      UIToggle var6 = new UIToggle(
         IKey.constant("BBS-POV First-Person Perspective Sync"), var2.isPovSyncEnabled(), var1x -> var2.setPovSyncEnabled(var1x.getValue())
      );
      var6.h(20);
      var3.add(var4, var5, var6);
      UIElement var7 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14670800, -15197404);
            var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
            var1.batcher.textShadow("§lSynchronized Studio Take Recording", (float)(var2.x + 10), (float)(var2.y + 8), -1);
            var1.batcher
               .text("§7Triggers synchronized 3.. 2.. 1.. recording countdown across all crew.", (float)(var2.x + 10), (float)(var2.y + 22), -7629401, false);
            super.render(var1);
         }
      };
      var7.h(104);
      var7.column(6).padding(10);
      UIButton var8 = new UIButton(IKey.constant("● START 3.. 2.. 1.. SYNC TAKE"), var1x -> var2.triggerSyncRecording("active_scene"));
      var8.color(-52378).h(28);
      UIButton var9 = new UIButton(IKey.constant("■ STOP RECORDING TAKE"), var1x -> var2.stopSyncRecording("active_scene"));
      var9.color(-12303275).h(22);
      var7.add(var8, var9);
      var1.add(new IUIElement[]{var3, var7});
      this.viewContainer.add(var1);
   }

   private void buildVoiceLipSyncTab() {
      UIScrollView var1 = UI.scrollView(8);
      var1.full(this.viewContainer);
      final VoiceLipSyncEngine var2 = VoiceLipSyncEngine.getInstance();
      UIElement var3 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14670800, -15197404);
            var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
            var1.batcher.textShadow("§lMicrophone Voice Lip-Sync Engine", (float)(var2.x + 10), (float)(var2.y + 8), -1);
            var1.batcher
               .text("§7Animates actor jaw bone procedurally based on live voice audio amplitude.", (float)(var2.x + 10), (float)(var2.y + 22), -7629401, false);
            super.render(var1);
         }
      };
      var3.h(150);
      var3.column(6).padding(10);
      UIToggle var4 = new UIToggle(IKey.constant("Enable Voice Lip-Sync"), var2.isEnabled(), var1x -> var2.setEnabled(var1x.getValue()));
      var4.h(20);
      UIElement var5 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            super.render(var1);
            Area var2x = this.area;
            Batcher2D var3 = var1.batcher;
            var3.box((float)var2x.x, (float)var2x.y, (float)var2x.ex(), (float)var2x.ey(), BBSSettings.deepSurface());
            var3.outline((float)var2x.x, (float)var2x.y, (float)var2x.ex(), (float)var2x.ey(), BBSSettings.dividerColor());
            float var4 = var2.getLiveLevel();
            int var5 = (int)((float)(var2x.w - 4) * var4);
            if (var5 > 0) {
               var3.gradientHBox((float)(var2x.x + 2), (float)(var2x.y + 2), (float)(var2x.x + 2 + var5), (float)(var2x.ey() - 2), -16718218, -10752);
            }

            var3.textShadow("MIC VOLUME METER: " + (int)(var4 * 100.0F) + "%", (float)(var2x.x + 8), (float)(var2x.y + 6), -1);
         }
      };
      var5.h(24);
      UIButton var6 = new UIButton(IKey.constant("Sensitivity +"), var2x -> {
         var2.setSensitivity(var2.getSensitivity() + 0.05F);
         this.rebuildTabContent();
      });
      var6.color(-16718337).h(20).w(96);
      UIButton var7 = new UIButton(IKey.constant("Sensitivity -"), var2x -> {
         var2.setSensitivity(var2.getSensitivity() - 0.05F);
         this.rebuildTabContent();
      });
      var7.color(-16718337).h(20).w(96);
      UIElement var8 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2x = this.area;
            String var3 = "§7Current Sensitivity: §f" + (int)(var2.getSensitivity() * 100.0F) + "%";
            var1.batcher.textShadow(var3, (float)(var2x.x + 4), (float)(var2x.y + 5), -1);
            super.render(var1);
         }
      };
      var8.h(20);
      UIElement var9 = UI.row(6, var7, var6, var8);
      var9.h(22);
      var3.add(var4, var5, var9);
      var1.add(var3);
      this.viewContainer.add(var1);
   }

   private void buildSkinFetcherTab() {
      UIScrollView var1 = UI.scrollView(8);
      var1.full(this.viewContainer);
      UIElement var2 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14670800, -15197404);
            var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
            var1.batcher.textShadow("§lNetwork Skin Fetcher & Broadcast", (float)(var2.x + 10), (float)(var2.y + 8), -1);
            var1.batcher
               .text(
                  "§7Fetch skins by Minecraft username and automatically broadcast them to your crew.",
                  (float)(var2.x + 10),
                  (float)(var2.y + 22),
                  -7629401,
                  false
               );
            super.render(var1);
         }
      };
      var2.h(130);
      var2.column(6).padding(10);
      UITextbox var3 = new UITextbox(16, var0 -> {
      });
      var3.placeholder(IKey.constant("Enter Minecraft Username (e.g. Notch)..."));
      var3.h(22);
      UIButton var4 = new UIButton(IKey.constant("Fetch & Broadcast Skin"), var1x -> {
         String var2x = var3.getText();
         if (var2x != null && !var2x.trim().isEmpty()) {
            SkinFetcher.fetchAndApply(var2x.trim(), var0x -> {
            });
            var1x.label = IKey.constant("Broadcasted ✓");
         }
      });
      var4.color(-16718218).h(24);
      UIButton var5 = new UIButton(IKey.constant("Notch"), var1x -> var3.setText("Notch"));
      var5.w(56).h(18);
      UIButton var6 = new UIButton(IKey.constant("Alex"), var1x -> var3.setText("Alex"));
      var6.w(56).h(18);
      UIButton var7 = new UIButton(IKey.constant("Steve"), var1x -> var3.setText("Steve"));
      var7.w(56).h(18);
      UIElement var8 = UI.row(4, UI.label(IKey.constant("§7Presets:")), var5, var6, var7);
      var8.h(20);
      var2.add(var3, var8, var4);
      var1.add(var2);
      this.viewContainer.add(var1);
   }

   private void buildLanSessionsTab() {
      UIScrollView var1 = UI.scrollView(6);
      var1.full(this.viewContainer);
      UIElement var2 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            var1.batcher.textShadow("§lLocal Network BBS Studios", (float)(var2.x + 6), (float)(var2.y + 4), -1);
            var1.batcher
               .text("§7Discovered LAN studios broadcasting on your local Wi-Fi or Ethernet.", (float)(var2.x + 6), (float)(var2.y + 18), -7629401, false);
            super.render(var1);
         }
      };
      var2.h(32);
      var1.add(var2);
      List var3 = LanDiscovery.getInstance().getActiveSessions();
      if (var3.isEmpty()) {
         UIElement var4 = new UIElement() {
            @Override
            public void render(UIContext var1) {
               Area var2 = this.area;
               var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14934232, -15329248);
               var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
               var1.batcher.text("§7Scanning local network for active BBS Co-Op studios...", (float)(var2.x + 12), (float)(var2.y + 12), -7829351, false);
               super.render(var1);
            }
         };
         var4.h(36);
         var1.add(var4);
      } else {
         for (final LanDiscovery.LanSessionInfo var5 : var3) {
            UIElement var6 = new UIElement() {
               @Override
               public void render(UIContext var1) {
                  Area var2 = this.area;
                  var1.batcher.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14539212, -15065818);
                  var1.batcher.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
                  var1.batcher.box((float)var2.x, (float)var2.y, (float)(var2.x + 3), (float)var2.ey(), -16718218);
                  var1.batcher.textShadow(var5.hostName + "'s Studio §e[LAN]", (float)(var2.x + 10), (float)(var2.y + 8), -1);
                  var1.batcher
                     .text(
                        "§7" + var5.address + ":" + var5.port + "  ·  Crew: " + var5.crewCount + " members",
                        (float)(var2.x + 10),
                        (float)(var2.y + 22),
                        -7629401,
                        false
                     );
                  super.render(var1);
               }
            };
            var6.h(42);
            UIButton var7 = new UIButton(IKey.constant("Join Studio"), var2x -> {
               try {
                  CoOpSession.getInstance().joinSession(var5.address, var5.port, StudioRole.STUNT_ACTOR);
                  this.rebuildTabContent();
               } catch (Exception var4x) {
               }
            });
            var7.color(-16718218).w(76).h(22);
            var7.area.set(var6.area.ex() - 84, var6.area.y + 10, 76, 22);
            var6.add(var7);
            var1.add(var6);
         }
      }

      this.viewContainer.add(var1);
   }

   private void buildPresetsTab() {
      UIScrollView var1 = new UIScrollView();
      var1.relative(this.viewContainer).x(8).y(8).w(1.0F, -16).h(1.0F, -16);
      var1.column().vertical().stretch().scroll().padding(4);
      UIElement var2 = new UIElement();
      var2.h(24);
      UITextbox var3 = new UITextbox(var1x -> this.rebuildTabContent());
      var3.placeholder(IKey.constant("Search studio presets..."));
      var3.relative(var2).x(8).y(2).w(1.0F, -36).h(20);
      UIIcon var4 = new UIIcon(Icons.FOLDER, var0 -> {
         UIUtils.openFolder(AnimationPresetManager.getPresetsDirectory());
         UIUtils.playClick();
      });
      var4.tooltip(IKey.constant("Open Presets Folder"), Direction.BOTTOM);
      var4.relative(var2).x(1.0F, -24).y(2).w(20).h(20);
      var2.add(var3, var4);
      var1.add(var2);
      List var5 = AnimationPresetManager.listPresets(var3.getText());
      if (var5.isEmpty()) {
         UIElement var6 = new UIElement() {
            @Override
            public void render(UIContext var1) {
               Area var2 = this.area;
               Batcher2D var3 = var1.batcher;
               var3.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), 1610612736);
               var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), 822083583);
               String var4 = "§7No animation presets found in presets/keyframes.";
               var3.text(var4, (float)(var2.x + 12), (float)(var2.y + 14), -6379592, false);
               super.render(var1);
            }
         };
         var6.h(40);
         var1.add(var6);
      } else {
         for (AnimationPresetSummary var7 : var5) {
            var1.add(new UIAnimationPresetCard(var7, null, this::rebuildTabContent));
         }
      }

      this.viewContainer.add(var1);
   }

   @Override
   public void resize() {
      if (this.area.w < 640 || this.area.h < 420) {
         this.wh(700, 480);
      }

      super.resize();
      CoOpSession var1 = CoOpSession.getInstance();
      boolean var2 = var1.isHosting() || var1.isConnectedClient();
      this.disconnectBtn.setVisible(var2);
   }

   private static enum Tab {
      CREW_FRIENDS,
      TIMELINE_REC,
      VOICE_LIPSYNC,
      SKIN_FETCHER,
      ANIM_PRESETS,
      LAN_SESSIONS;
   }
}

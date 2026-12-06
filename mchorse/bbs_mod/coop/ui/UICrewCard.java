package mchorse.bbs_mod.coop.ui;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.coop.CrewMember;
import mchorse.bbs_mod.coop.StudioRole;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;

public class UICrewCard extends UIElement {
   private final CrewMember member;
   private final UIButton roleButton;
   private final UIButton kickButton;

   public UICrewCard(CrewMember var1) {
      this.member = var1;
      this.h(44);
      this.roleButton = new UIButton(IKey.constant(var1.getRole().getTitle()), var1x -> {
         StudioRole var2x = this.member.getRole().next();
         CoOpSession.getInstance().setMemberRole(this.member.getUsername(), var2x);
         var1x.label = IKey.constant(var2x.getTitle());
      });
      this.roleButton.color(var1.getRole().getColor());
      this.roleButton.w(86).h(20);
      this.kickButton = new UIButton(IKey.constant("Kick"), var1x -> CoOpSession.getInstance().removeCrewMember(this.member.getUsername()));
      this.kickButton.color(-52378);
      this.kickButton.w(44).h(20);
      this.add(this.roleButton);
      CoOpSession var2 = CoOpSession.getInstance();
      if (var2.isHosting() && !var1.isHost()) {
         this.add(this.kickButton);
      }
   }

   @Override
   public void resize() {
      super.resize();
      Area var1 = this.area;
      int var2 = var1.ex() - 8;
      if (this.kickButton.getParent() != null) {
         this.kickButton.area.set(var2 - 44, var1.y + 12, 44, 20);
         var2 -= 48;
      }

      this.roleButton.area.set(var2 - 86, var1.y + 12, 86, 20);
   }

   @Override
   public void render(UIContext var1) {
      Area var2 = this.area;
      Batcher2D var3 = var1.batcher;
      FontRenderer var4 = var3.getFont();
      int var5 = this.member.getRole().getColor();
      var3.gradientHBox((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), -14539214, -15065818);
      var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
      var3.box((float)var2.x, (float)var2.y, (float)(var2.x + 3), (float)var2.ey(), 0xFF000000 | var5);
      int var6 = var2.x + 8;
      int var7 = var2.y + 8;
      byte var8 = 28;
      var3.box((float)var6, (float)var7, (float)(var6 + var8), (float)(var7 + var8), -15460576);
      var3.outline((float)var6, (float)var7, (float)(var6 + var8), (float)(var7 + var8), 1090519039);
      String var9 = this.member.getUsername().isEmpty() ? "?" : this.member.getUsername().substring(0, 1).toUpperCase();
      int var10 = var4.getWidth(var9);
      int var11 = var6 + (var8 - var10) / 2;
      int var12 = var7 + (var8 - var4.getHeight()) / 2 + 1;
      var3.textShadow(var9, (float)var11, (float)var12, var5);
      int var13 = var6 + var8 + 8;
      String var14 = this.member.getUsername();
      if (this.member.isHost()) {
         var14 = var14 + " §6[HOST]";
      }

      CoOpSession var15 = CoOpSession.getInstance();
      if (this.member.getUsername().equalsIgnoreCase(var15.getLocalUsername())) {
         var14 = var14 + " §a(You)";
      }

      var3.textShadow(var14, (float)var13, (float)(var2.y + 8), -1);
      String var16 = "§7" + this.member.getRole().getTitle();
      if (this.member.getPingMs() > 0) {
         String var17 = this.member.getPingMs() < 80 ? "§a" : (this.member.getPingMs() < 150 ? "§e" : "§c");
         var16 = var16 + "  ·  " + var17 + this.member.getPingMs() + "ms";
      }

      if (this.member.isMicActive()) {
         var16 = var16 + "  ·  §2[§a● VOICE TALKING§2]";
      }

      int var18 = Math.max(40, this.roleButton.area.x - var13 - 8);
      var3.text(var4.limitToWidth(var16, var18), (float)var13, (float)(var2.y + 24), -7629401, false);
      super.render(var1);
   }
}

package mchorse.bbs_mod.coop.ui;

import mchorse.bbs_mod.coop.StudioRole;
import mchorse.bbs_mod.coop.net.MongoRoomSync;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UI;

public class UIJoinRoomModalPanel extends UIOverlayPanel {
   private StudioRole selectedRole = StudioRole.STUNT_ACTOR;
   private final UITextbox codeBox;
   private final UIButton roleBtn;
   private final UIButton joinBtn;
   private final UIButton cancelBtn;

   public UIJoinRoomModalPanel() {
      super(IKey.constant("Join MongoDB Cloud Room"));
      this.wh(360, 180);
      this.content.relative(this).x(0).y(20).w(1.0F).h(1.0F, -20);
      UIElement var1 = new UIElement() {
         @Override
         public void render(UIContext var1) {
            Area var2 = this.area;
            Batcher2D var3 = var1.batcher;
            FontRenderer var4 = var3.getFont();
            var3.textShadow("§7Enter 4-character Room Code (e.g. BBS-1234):", (float)(var2.x + 12), (float)(var2.y + 10), -1);
            super.render(var1);
         }
      };
      var1.relative(this.content).x(0).y(0).w(1.0F).h(1.0F);
      this.codeBox = new UITextbox(16, null);
      this.codeBox.placeholder(IKey.constant("BBS-XXXX"));
      this.codeBox.setText("BBS-");
      this.codeBox.relative(var1).x(12).y(28).w(1.0F, -24).h(24);
      this.roleBtn = new UIButton(IKey.constant("Role: " + this.selectedRole.name()), var1x -> this.cycleRole());
      this.roleBtn.color(this.selectedRole.getColor());
      this.roleBtn.relative(var1).x(12).y(60).w(1.0F, -24).h(24);
      this.joinBtn = new UIButton(IKey.constant("Connect to Room"), var1x -> this.executeJoin());
      this.joinBtn.color(-16718218).h(24);
      this.cancelBtn = new UIButton(IKey.constant("Cancel"), var1x -> this.close());
      this.cancelBtn.color(-52378).w(80).h(24);
      UIElement var2 = UI.row(8, this.joinBtn, this.cancelBtn);
      var2.relative(var1).x(12).y(1.0F, -34).w(1.0F, -24).h(24);
      var1.add(this.codeBox, this.roleBtn, var2);
      this.content.add(var1);
   }

   public static void open(UIContext var0) {
      if (var0 != null) {
         UIOverlay.addOverlay(var0, new UIJoinRoomModalPanel(), 360, 180);
      }
   }

   @Override
   public boolean isResizable() {
      return false;
   }

   private void cycleRole() {
      StudioRole[] var1 = StudioRole.values();
      int var2 = (this.selectedRole.ordinal() + 1) % var1.length;
      this.selectedRole = var1[var2];
      this.roleBtn.label = IKey.constant("Role: " + this.selectedRole.name());
      this.roleBtn.color(this.selectedRole.getColor());
   }

   private void executeJoin() {
      String var1 = this.codeBox.getText();
      if (var1 != null && !var1.trim().isEmpty() && !var1.trim().equalsIgnoreCase("BBS-")) {
         MongoRoomSync.getInstance().joinRoom(var1.trim(), this.selectedRole);
         this.close();
      }
   }
}

package Glaxium.POV.actions.bossbar.editor;

import Glaxium.POV.actions.bossbar.BossBarLooks;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class UIBossBarLookKeyframeFactory extends UIKeyframeFactory<String> {
   private final UIBossBarLookKeyframeFactory.Mode mode;
   private final UIButton button;
   private String lastValue;

   public UIBossBarLookKeyframeFactory(Keyframe<String> var1, UIKeyframes var2, UIBossBarLookKeyframeFactory.Mode var3) {
      super(var1, var2);
      this.mode = var3;
      this.lastValue = (String)var1.getValue();
      this.button = new UIButton(IKey.constant(this.getButtonLabel()), this::onButtonClicked);
      this.scroll.add(this.button);
   }

   private String getButtonLabel() {
      String var1 = this.keyframe.getValue();
      return this.mode == UIBossBarLookKeyframeFactory.Mode.COLOR ? "Color: " + BossBarLooks.displayColor(var1) : "Style: " + BossBarLooks.displayStyle(var1);
   }

   private void updateButtonLabel() {
      this.button.label = IKey.constant(this.getButtonLabel());
   }

   private void onButtonClicked(UIButton var1) {
      String var2 = this.keyframe.getValue();
      String var3 = this.mode == UIBossBarLookKeyframeFactory.Mode.COLOR ? BossBarLooks.nextColor(var2) : BossBarLooks.nextStyle(var2);
      this.setValue(var3);
      this.lastValue = var3;
      this.updateButtonLabel();
   }

   @Override
   public void update() {
      super.update();
      String var1 = this.keyframe.getValue();
      if (var1 == null ? this.lastValue != null : !var1.equals(this.lastValue)) {
         this.lastValue = var1;
         this.updateButtonLabel();
      }
   }

   @Override
   public void render(UIContext var1) {
      var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -15461356);
      super.render(var1);
   }

   public static enum Mode {
      COLOR,
      STYLE;
   }
}

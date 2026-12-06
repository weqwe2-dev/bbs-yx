package mchorse.bbs_mod.keyframes.presets.ui;

import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.coop.CoOpSession;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.keyframes.presets.AnimationPresetManager;
import mchorse.bbs_mod.keyframes.presets.AnimationPresetSummary;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIPromptOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.Direction;

public class UIAnimationPresetCard extends UIElement {
   private final AnimationPresetSummary summary;
   private final UIKeyframes keyframes;
   private final Runnable onListChanged;
   private final UIButton applyPlayheadBtn;
   private final UIButton applyZeroBtn;
   private final UIIcon renameBtn;
   private final UIIcon shareBtn;
   private final UIIcon deleteBtn;

   public UIAnimationPresetCard(AnimationPresetSummary var1, UIKeyframes var2, Runnable var3) {
      this.summary = var1;
      this.keyframes = var2;
      this.onListChanged = var3;
      this.h(44);
      this.applyPlayheadBtn = new UIButton(IKey.constant("Apply"), var1x -> {
         MapType var2x = AnimationPresetManager.loadPreset(this.summary.getName());
         if (var2x != null && this.keyframes != null) {
            float var3x = this.keyframes.getTick();
            AnimationPresetManager.applyPresetToTimeline(this.keyframes, var2x, var3x);
            UIUtils.playClick();
         }
      });
      this.applyPlayheadBtn.tooltip(IKey.constant("Apply animation preset at current playhead cursor"), Direction.BOTTOM);
      this.applyPlayheadBtn.color(-14326805);
      this.applyZeroBtn = new UIButton(IKey.constant("@0"), var1x -> {
         MapType var2x = AnimationPresetManager.loadPreset(this.summary.getName());
         if (var2x != null && this.keyframes != null) {
            AnimationPresetManager.applyPresetToTimeline(this.keyframes, var2x, 0.0F);
            UIUtils.playClick();
         }
      });
      this.applyZeroBtn.tooltip(IKey.constant("Apply animation preset starting at tick 0"), Direction.BOTTOM);
      this.applyZeroBtn.color(-13156015);
      this.renameBtn = new UIIcon(Icons.EDIT, var1x -> {
         UIContext var2x = this.getContext();
         if (var2x != null) {
            UIPromptOverlayPanel var3x = new UIPromptOverlayPanel(IKey.constant("Rename Preset"), IKey.constant("Enter new name for preset:"), var1xx -> {
               if (AnimationPresetManager.renamePreset(this.summary.getName(), var1xx)) {
                  UIUtils.playClick();
                  if (this.onListChanged != null) {
                     this.onListChanged.run();
                  }
               }
            });
            var3x.text.setText(this.summary.getName());
            var3x.text.filename();
            UIOverlay.addOverlay(var2x, var3x);
         }
      });
      this.renameBtn.tooltip(IKey.constant("Rename this animation preset"), Direction.BOTTOM);
      this.shareBtn = new UIIcon(Icons.USER, var1x -> {
         MapType var2x = AnimationPresetManager.loadPreset(this.summary.getName());
         if (var2x != null) {
            AnimationPresetManager.broadcastPresetToStudio(this.summary.getName(), var2x);
            UIUtils.playClick();
         }
      });
      this.shareBtn.tooltip(IKey.constant("Share preset with connected BBS Co-Op crew"), Direction.BOTTOM);
      this.deleteBtn = new UIIcon(Icons.CLOSE, var1x -> {
         AnimationPresetManager.deletePreset(this.summary.getName());
         UIUtils.playClick();
         if (this.onListChanged != null) {
            this.onListChanged.run();
         }
      });
      this.deleteBtn.tooltip(IKey.constant("Delete this animation preset"), Direction.BOTTOM);
      this.add(new IUIElement[]{this.applyPlayheadBtn, this.applyZeroBtn, this.renameBtn, this.deleteBtn});
      if (CoOpSession.getInstance().isSessionActive()) {
         this.add(this.shareBtn);
      }
   }

   @Override
   public void resize() {
      super.resize();
      Area var1 = this.area;
      int var2 = var1.ex() - 6;
      this.deleteBtn.area.set(var2 - 20, var1.y + 12, 20, 20);
      var2 -= 24;
      if (this.shareBtn.getParent() != null) {
         this.shareBtn.area.set(var2 - 20, var1.y + 12, 20, 20);
         var2 -= 24;
      }

      this.renameBtn.area.set(var2 - 20, var1.y + 12, 20, 20);
      var2 -= 24;
      this.applyZeroBtn.area.set(var2 - 28, var1.y + 12, 28, 20);
      var2 -= 32;
      this.applyPlayheadBtn.area.set(var2 - 54, var1.y + 12, 54, 20);
   }

   @Override
   public void render(UIContext var1) {
      Area var2 = this.area;
      Batcher2D var3 = var1.batcher;
      FontRenderer var4 = var3.getFont();
      var3.box((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.raisedSurface());
      var3.outline((float)var2.x, (float)var2.y, (float)var2.ex(), (float)var2.ey(), BBSSettings.dividerColor());
      var3.box((float)var2.x, (float)var2.y, (float)(var2.x + 3), (float)var2.ey(), -12877066);
      int var5 = var2.x + 10;
      var3.textShadow(this.summary.getName(), (float)var5, (float)(var2.y + 6), -1);
      String var6 = "§b" + this.summary.getKeyframeCount() + " kfs§7 · " + this.summary.getTrackCount() + " tracks · " + this.summary.getFormattedDuration();
      if (!this.summary.getTracks().isEmpty()) {
         String var7 = String.join(", ", this.summary.getTracks());
         if (var7.length() > 30) {
            var7 = var7.substring(0, 27) + "...";
         }

         var6 = var6 + " §8[" + var7 + "]";
      }

      int var8 = Math.max(60, this.applyPlayheadBtn.area.x - var5 - 6);
      var3.text(var4.limitToWidth(var6, var8), (float)var5, (float)(var2.y + 24), -6379592, false);
      super.render(var1);
   }
}

package Glaxium.POV.actions.chat.editor;

import java.lang.invoke.StringConcatFactory;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UIColor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.utils.keyframes.Keyframe;

public class UIExecutedTextKeyframeFactory extends UIKeyframeFactory<String> {
   public static final String HIDE_HUD_PREFIX = "\u0001HIDE_HUD\u0001";
   private static final int[][] MC_COLORS = new int[][]{
      {0, 0},
      {170, 1},
      {43520, 2},
      {43690, 3},
      {11141120, 4},
      {11141290, 5},
      {16755200, 6},
      {11184810, 7},
      {5592405, 8},
      {5592575, 9},
      {5635925, 10},
      {5636095, 11},
      {16733525, 12},
      {16733695, 13},
      {16777045, 14},
      {16777215, 15}
   };
   private static final char[] MC_CHARS = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
   public UIFormattedTextarea textarea;
   public UIColor color;
   public UIButton btnN;
   public UIButton btnB;
   public UIButton btnU;
   public UIButton btnI;
   public UIToggle showOnHud;
   private String lastValue;
   private int lastEquippedColor = -1;

   public static boolean isHiddenFromHud(String var0) {
      return var0 != null && var0.startsWith("\u0001HIDE_HUD\u0001");
   }

   public static String getRawText(String var0) {
      if (var0 != null && var0.startsWith("\u0001HIDE_HUD\u0001")) {
         return var0.substring("\u0001HIDE_HUD\u0001".length());
      } else {
         return var0 != null ? var0 : "";
      }
   }

   public static String formatValue(String var0, boolean var1) {
      String var2 = var0 != null ? var0 : "";
      return var1 ? var2 : StringConcatFactory.makeConcatWithConstants<"makeConcatWithConstants","\u0002\u0001","\u0001HIDE_HUD\u0001">(var2);
   }

   public UIExecutedTextKeyframeFactory(Keyframe<String> var1, UIKeyframes var2) {
      super(var1, var2);
      this.lastValue = (String)var1.getValue();
      this.textarea = new UIFormattedTextarea(var1x -> this.updateKeyframeValue(var1x, this.showOnHud == null || this.showOnHud.getValue()));
      this.textarea.h(80);
      this.textarea.setFormattedText(getRawText(this.lastValue));
      this.color = new UIColor(var1x -> {
         String var2x = getClosestColorCode(var1x);
         this.textarea.applyFormat(var2x);
      });
      this.color.h(20);
      this.btnN = new UIButton(IKey.constant("N"), var1x -> this.textarea.applyNormal());
      this.btnN.tooltip(IKey.constant("Normal / Reset Style (Keep Color)"));
      this.btnB = new UIButton(IKey.constant("B"), var1x -> this.textarea.applyFormat("§l"));
      this.btnB.tooltip(IKey.constant("Bold (§l)"));
      this.btnU = new UIButton(IKey.constant("U"), var1x -> this.textarea.applyFormat("§n"));
      this.btnU.tooltip(IKey.constant("Underline (§n)"));
      this.btnI = new UIButton(IKey.constant("I"), var1x -> this.textarea.applyFormat("§o"));
      this.btnI.tooltip(IKey.constant("Italic (§o)"));
      this.showOnHud = new UIToggle(
         IKey.constant("Pop up on HUD"), !isHiddenFromHud(this.lastValue), var1x -> this.updateKeyframeValue(this.textarea.getText(), var1x.getValue())
      );
      this.showOnHud.tooltip(IKey.constant("When disabled, the text won't pop up and fade away on the HUD, but will still show in the chat screen history."));
      this.scroll
         .add(
            new IUIElement[]{
               UI.label(IKey.constant("Executed Text:")), this.textarea, this.color, UI.row(this.btnN, this.btnB, this.btnU, this.btnI), this.showOnHud
            }
         );
   }

   private void updateKeyframeValue(String var1, boolean var2) {
      String var3 = formatValue(var1, var2);
      this.setValue(var3);
      this.lastValue = var3;
   }

   private static String getClosestColorCode(int var0) {
      int var1 = var0 >> 16 & 0xFF;
      int var2 = var0 >> 8 & 0xFF;
      int var3 = var0 & 0xFF;
      int var4 = 15;
      double var5 = Double.MAX_VALUE;

      for (int var7 = 0; var7 < MC_COLORS.length; var7++) {
         int var8 = MC_COLORS[var7][0] >> 16 & 0xFF;
         int var9 = MC_COLORS[var7][0] >> 8 & 0xFF;
         int var10 = MC_COLORS[var7][0] & 0xFF;
         double var11 = (double)((var1 - var8) * (var1 - var8)) * 0.3
            + (double)((var2 - var9) * (var2 - var9)) * 0.59
            + (double)((var3 - var10) * (var3 - var10)) * 0.11;
         if (var11 < var5) {
            var5 = var11;
            var4 = var7;
         }
      }

      return "§" + MC_CHARS[var4];
   }

   @Override
   public void update() {
      super.update();
      String var1 = this.keyframe.getValue();
      if (var1 == null ? this.lastValue != null : !var1.equals(this.lastValue)) {
         this.lastValue = var1;
         this.textarea.setFormattedText(getRawText(var1));
         if (this.showOnHud != null) {
            this.showOnHud.setValue(!isHiddenFromHud(var1));
         }
      }
   }

   @Override
   public void render(UIContext var1) {
      var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -15461356);
      int var2;
      if (this.color != null && !this.color.isUserEditing() && this.lastEquippedColor != (var2 = this.textarea.getSelectedColor())) {
         this.lastEquippedColor = var2;
         this.color.setColor(var2);
      }

      super.render(var1);
   }
}

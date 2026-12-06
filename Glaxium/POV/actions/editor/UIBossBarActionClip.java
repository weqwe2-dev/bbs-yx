package Glaxium.POV.actions.editor;

import Glaxium.POV.actions.bossbar.BossBarLooks;
import Glaxium.POV.actions.bossbar.BossBarTypeEntry;
import Glaxium.POV.actions.clip.BossBarPovActionClip;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.utils.keyframes.UIFilmKeyframes;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;

public class UIBossBarActionClip extends UIPovActionClip<BossBarPovActionClip> {
   public UIButton bossType;
   public UIButton color;
   public UIButton style;
   public UITextbox name;
   public UIButton editKeyframes;
   public UIKeyframeEditor keyframes;

   public UIBossBarActionClip(BossBarPovActionClip var1, IUIClipsDelegate var2) {
      super(var1, var2);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.keyframes = new UIKeyframeEditor(var1 -> new UIFilmKeyframes(this.editor, var1));
      this.keyframes.view.duration(() -> this.clip.duration.get());
      this.editKeyframes = new UIButton(IKey.constant("Edit Keyframes"), var1 -> {
         this.updateKeyframeSheets();
         this.editor.embedView(this.keyframes);
         this.keyframes.view.resetView();
         if (this.keyframes.view.getGraph() != null) {
            this.keyframes.view.getGraph().clearSelection();
         }
      });
      this.bossType = new UIButton(IKey.constant("Boss"), var1 -> {
         BossBarTypeEntry var2 = BossBarTypeEntry.next(this.clip.resolveType());
         this.editor.editMultiple(this.clip.state, var1x -> setFirst(var1x, var2.id));
         this.editor.editMultiple(this.clip.name, var1x -> setFirst(var1x, var2.defaultTitle));
         this.editor.editMultiple(this.clip.color, var1x -> setFirst(var1x, var2.defaultColor));
         this.editor.editMultiple(this.clip.style, var1x -> setFirst(var1x, var2.defaultStyle));
         this.updateButtons();
      });
      this.color = new UIButton(IKey.constant("Color"), var1 -> {
         String var2 = BossBarLooks.nextColor(this.current(this.clip.color, "pink"));
         this.editor.editMultiple(this.clip.color, var1x -> setFirst(var1x, var2));
         this.updateButtons();
      });
      this.style = new UIButton(IKey.constant("Style"), var1 -> {
         String var2 = BossBarLooks.nextStyle(this.current(this.clip.style, "progress"));
         this.editor.editMultiple(this.clip.style, var1x -> setFirst(var1x, var2));
         this.updateButtons();
      });
      this.name = new UITextbox(10000, var1 -> this.editor.editMultiple(this.clip.name, var1x -> setFirst(var1x, var1)));
   }

   private void updateKeyframeSheets() {
      this.keyframes.view.removeAllSheets();
      this.keyframes
         .view
         .addSheet(new UIKeyframeSheet("name", IKey.constant("Name"), 16777215, this.clip.name, null).icon(Icons.FONT).seed(() -> "Ender Dragon"));
      this.keyframes
         .view
         .addSheet(new UIKeyframeSheet("percent", IKey.constant("Health"), 16733525, this.clip.percent, null).icon(Icons.HEART).seed(() -> 1.0F));
      this.keyframes
         .view
         .addSheet(new UIKeyframeSheet("bossbar_color", IKey.constant("Color"), 13386990, this.clip.color, null).icon(Icons.COLOR).seed(() -> "pink"));
      this.keyframes
         .view
         .addSheet(new UIKeyframeSheet("bossbar_style", IKey.constant("Style"), 11184810, this.clip.style, null).icon(Icons.LAYOUT).seed(() -> "progress"));
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(IKey.constant("Boss Bar"), new UIElement[]{this.bossType, this.name, this.color, this.style, this.editKeyframes}));
   }

   @Override
   public void fillData() {
      super.fillData();
      this.clip.ensureDefaults();
      this.updateButtons();
      this.name.setText(this.current(this.clip.name, "Ender Dragon"));
      this.updateKeyframeSheets();
      if (this.keyframes != null && this.keyframes.view != null && this.keyframes.view.getGraph() != null) {
         this.keyframes.view.getGraph().clearSelection();
      }
   }

   @Override
   public void render(UIContext var1) {
      if (this.keyframes != null
         && !this.keyframes.hasParent()
         && this.keyframes.view != null
         && this.keyframes.view.getGraph() != null
         && this.keyframes.view.getGraph().getSelected() != null) {
         this.keyframes.view.getGraph().clearSelection();
      }

      super.render(var1);
   }

   private void updateButtons() {
      BossBarTypeEntry var1 = BossBarTypeEntry.findById(this.clip.resolveType());
      String var2 = var1 == null ? "Ender Dragon" : var1.name;
      this.bossType.label = IKey.constant("Boss: " + var2);
      this.color.label = IKey.constant("Color: " + BossBarLooks.displayColor(this.current(this.clip.color, "pink")));
      this.style.label = IKey.constant("Style: " + BossBarLooks.displayStyle(this.current(this.clip.style, "progress")));
   }

   private String current(KeyframeChannel<String> var1, String var2) {
      return var1 != null && !var1.isEmpty() ? (String)var1.get(0).getValue() : var2;
   }

   private static <T> void setFirst(KeyframeChannel<T> var0, T var1) {
      if (var0.isEmpty()) {
         var0.insert(0.0F, var1);
      } else {
         var0.get(0).setValue(var1);
      }
   }
}

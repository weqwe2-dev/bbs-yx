package Glaxium.POV.actions.editor;

import Glaxium.POV.actions.clip.MenuPovActionClip;
import Glaxium.POV.actions.menu.MenuTypeEntry;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.utils.keyframes.UIFilmKeyframes;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeEditor;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.utils.icons.Icons;

public class UIMenuActionClip extends UIPovActionClip<MenuPovActionClip> {
   public UIButton editKeyframes;
   public UIButton menuType;
   public UIKeyframeEditor keyframes;
   public UIElement menuKeyframesSection;

   public UIMenuActionClip(MenuPovActionClip var1, IUIClipsDelegate var2) {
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
      this.menuType = new UIButton(IKey.constant("Menu Type"), var1 -> {
         MenuTypeEntry var2 = MenuTypeEntry.next(this.clip.resolveType());
         this.editor.editMultiple(this.clip.state, var1x -> {
            if (var1x.isEmpty()) {
               var1x.insert(0.0F, var2.id);
            } else {
               var1x.get(0).setValue(var2.id);
            }
         });
         this.updateMenuTypeButton(var2.id);
         this.updateKeyframeSectionVisibility();
         this.updateKeyframeSheets();
      });
   }

   private void updateKeyframeSheets() {
      String var1 = this.clip.resolveType();
      this.keyframes.view.removeAllSheets();
      if ("death".equals(var1)) {
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("death_message", IKey.constant("Death Message"), 16777215, this.clip.deathMessage, null).icon(Icons.FONT).seed(() -> "")
            );
         this.keyframes
            .view
            .addSheet(new UIKeyframeSheet("score", IKey.constant("Score"), 16777045, this.clip.score, null).icon(Icons.FONT).seed(() -> "Score: 0"));
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("bg_opacity", IKey.constant("Red Background"), 16733525, this.clip.bgOpacity, null).icon(Icons.COLOR).seed(() -> 1.0F)
            );
         this.keyframes
            .view
            .addSheet(
               new UIKeyframeSheet("buttons_active", IKey.constant("Buttons Active"), 11184810, this.clip.buttonsActive, null)
                  .icon(Icons.POINTER)
                  .seed(() -> false)
            );
      } else if ("sleep".equals(var1)) {
         this.keyframes
            .view
            .addSheet(new UIKeyframeSheet("opacity", IKey.constant("Darkness"), 8947848, this.clip.opacity, null).icon(Icons.FADING).seed(() -> 1.0F));
         this.keyframes
            .view
            .addSheet(new UIKeyframeSheet("leave_bed", IKey.constant("Leave Bed"), 13421772, this.clip.leaveBed, null).icon(Icons.POINTER).seed(() -> true));
      }
   }

   private void updateKeyframeSectionVisibility() {
      boolean var1 = !"game_menu".equals(this.clip.resolveType());
      if (this.menuKeyframesSection != null) {
         if (var1) {
            if (!this.menuKeyframesSection.hasParent()) {
               this.panels.add(this.menuKeyframesSection);
            }
         } else if (this.menuKeyframesSection.hasParent()) {
            this.menuKeyframesSection.removeFromParent();
         }

         this.resize();
         if (this.panels != null) {
            this.panels.resize();
         }
      }
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(IKey.constant("Menu Settings"), new UIElement[]{this.menuType}));
      this.menuKeyframesSection = this.section(IKey.constant("Menu Keyframes"), new UIElement[]{this.editKeyframes});
   }

   @Override
   public void fillData() {
      super.fillData();
      this.updateMenuTypeButton(this.clip.resolveType());
      this.updateKeyframeSectionVisibility();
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

   private void updateMenuTypeButton(String var1) {
      MenuTypeEntry var2 = MenuTypeEntry.findById(var1);
      String var3 = var2 == null ? (var1 != null && !var1.isBlank() ? var1 : "Game Menu") : var2.name;
      this.menuType.label = IKey.constant("Menu: " + var3);
   }
}

package Glaxium.POV.actions.editor;

import Glaxium.POV.actions.clip.StatusEffectsPovActionClip;
import Glaxium.POV.actions.statuseffect.StatusEffectEntry;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.context.ContextAction;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.context.MenuIcon;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.minecraft.class_1058;
import net.minecraft.class_1291;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4081;
import net.minecraft.class_7923;

public class UIStatusEffectsActionClip extends UIPovActionClip<StatusEffectsPovActionClip> {
   public UIStatusEffectsActionClip.UIStatusEffectList effectsList;
   public UIToggle unlimited;
   public UITrackpad duration;
   public UITrackpad amplifier;
   private StatusEffectEntry selected;

   public UIStatusEffectsActionClip(StatusEffectsPovActionClip var1, IUIClipsDelegate var2) {
      super(var1, var2);
   }

   public void syncOrderFromList() {
      ArrayList var1 = new ArrayList<>(this.effectsList.getList());
      this.clip.getEffects().clear();
      this.clip.getEffects().addAll(var1);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.effectsList = new UIStatusEffectsActionClip.UIStatusEffectList(this, var1 -> {
         List var2 = this.effectsList.getCurrent();
         this.selected = var2 != null && !var2.isEmpty() ? (StatusEffectEntry)var2.get(0) : null;
         this.updateProperties();
      });
      this.effectsList.h(160);
      this.unlimited = new UIToggle(IKey.constant("Unlimited (∞)"), var1 -> {
         if (this.selected != null) {
            this.selected.setUnlimited(var1.getValue());
            this.updateProperties();
            this.effectsList.update();
            this.editor.fillData();
         }
      });
      this.unlimited.tooltip(IKey.constant("Make this status effect duration infinite (∞)"));
      this.duration = new UITrackpad(var1 -> {
         if (this.selected != null) {
            int var2 = Math.max(1, var1.intValue());
            this.selected.setDurationSeconds(var2);
            this.updateDurationTooltip();
            this.effectsList.update();
            this.editor.fillData();
         }
      });
      this.duration.limit(1.0, 72000.0, true);
      this.duration.setValue(100.0);
      this.amplifier = new UITrackpad(var1 -> {
         if (this.selected != null) {
            int var2 = Math.max(0, var1.intValue());
            this.selected.setAmplifier(var2);
            this.effectsList.update();
            this.editor.fillData();
         }
      });
      this.amplifier.limit(0.0, 255.0, true);
      this.amplifier.setValue(0.0);
      this.amplifier.tooltip(IKey.constant("Effect amplifier / level (0 = Level I, 1 = Level II, etc.)"));
   }

   public void openAddEffectMenu(UIContext var1) {
      var1.replaceContextMenu(
         var2 -> {
            if (this.selected != null) {
               var2.icons.add(new MenuIcon(MenuVerb.REMOVE, () -> {
                  this.clip.removeEffect(this.selected);
                  this.selected = null;
                  this.refreshList();
                  this.editor.fillData();
               }));
            }

            var2.action(
               Icons.HEART,
               IKey.constant("Beneficial Effects"),
               () -> var1.replaceContextMenu(var2x -> this.populateCategoryMenu(var1, var2x, class_4081.field_18271))
            );
            var2.action(
               Icons.CLOSE,
               IKey.constant("Harmful Effects"),
               () -> var1.replaceContextMenu(var2x -> this.populateCategoryMenu(var1, var2x, class_4081.field_18272))
            );
            var2.action(Icons.BUBBLE, IKey.constant("Harmless Effects"), () -> var1.replaceContextMenu(var2x -> this.populateHarmlessMenu(var1, var2x)));
         }
      );
   }

   private void populateCategoryMenu(UIContext var1, ContextMenuManager var2, class_4081 var3) {
      ArrayList var4 = new ArrayList();

      for (class_2960 var6 : class_7923.field_41174.method_10235()) {
         class_1291 var7;
         if (!this.clip.hasEffect(var6.toString()) && (var7 = (class_1291)class_7923.field_41174.method_10223(var6)) != null && var7.method_18792() == var3) {
            var4.add(var7);
         }
      }

      var4.sort((var0, var1x) -> var0.method_5560().getString().compareToIgnoreCase(var1x.method_5560().getString()));

      for (class_1291 var11 : var4) {
         class_2960 var12 = class_7923.field_41174.method_10221(var11);
         if (var12 != null) {
            String var8 = var11.method_5560().getString();
            String var9 = var12.toString();
            var2.actions.add(new UIStatusEffectsActionClip.StatusEffectContextAction(var11, IKey.constant(var8), () -> {
               StatusEffectEntry var2x = new StatusEffectEntry(var9, false, 100, 0);
               this.clip.addEffect(var2x);
               this.selected = var2x;
               this.refreshList();
               this.editor.fillData();
            }));
         }
      }
   }

   private void populateHarmlessMenu(UIContext var1, ContextMenuManager var2) {
      ArrayList var3 = new ArrayList();

      for (class_2960 var5 : class_7923.field_41174.method_10235()) {
         class_1291 var6;
         if (!this.clip.hasEffect(var5.toString())
            && (var6 = (class_1291)class_7923.field_41174.method_10223(var5)) != null
            && var6.method_18792() != class_4081.field_18271
            && var6.method_18792() != class_4081.field_18272) {
            var3.add(var6);
         }
      }

      var3.sort((var0, var1x) -> var0.method_5560().getString().compareToIgnoreCase(var1x.method_5560().getString()));

      for (class_1291 var10 : var3) {
         class_2960 var11 = class_7923.field_41174.method_10221(var10);
         if (var11 != null) {
            String var7 = var10.method_5560().getString();
            String var8 = var11.toString();
            var2.actions.add(new UIStatusEffectsActionClip.StatusEffectContextAction(var10, IKey.constant(var7), () -> {
               StatusEffectEntry var2x = new StatusEffectEntry(var8, false, 100, 0);
               this.clip.addEffect(var2x);
               this.selected = var2x;
               this.refreshList();
               this.editor.fillData();
            }));
         }
      }
   }

   private void refreshList() {
      this.effectsList.setList(this.clip.getEffects());
      if (this.selected != null && this.clip.getEffects().contains(this.selected)) {
         this.effectsList.setCurrentScroll(this.selected);
      } else if (!this.clip.getEffects().isEmpty()) {
         this.selected = this.clip.getEffects().get(0);
         this.effectsList.setCurrentScroll(this.selected);
      } else {
         this.selected = null;
      }

      this.updateProperties();
   }

   private void updateProperties() {
      boolean var1 = this.selected != null;
      this.unlimited.setEnabled(var1);
      this.duration.setEnabled(var1 && !this.selected.isUnlimited());
      this.amplifier.setEnabled(var1);
      if (var1) {
         this.unlimited.setValue(this.selected.isUnlimited());
         this.duration.setValue((double)this.selected.getDurationSeconds());
         this.amplifier.setValue((double)this.selected.getAmplifier());
         this.updateDurationTooltip();
      }
   }

   private void updateDurationTooltip() {
      if (this.selected != null) {
         int var1 = this.selected.getDurationSeconds();
         this.duration.tooltip(IKey.constant("Duration: " + this.selected.formatDurationSecondsOnly(var1)));
      }
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(IKey.constant("Status Effects"), new UIElement[]{this.effectsList}));
      this.panels.add(this.section(IKey.constant("Selected Effect"), new UIElement[]{this.unlimited, this.duration, this.amplifier}));
   }

   @Override
   public void fillData() {
      super.fillData();
      this.refreshList();
   }

   public static class StatusEffectContextAction extends ContextAction {
      private final class_1291 effect;

      public StatusEffectContextAction(class_1291 var1, IKey var2, Runnable var3) {
         super(Icons.NONE, var2, var3);
         this.effect = var1;
      }

      @Override
      public int getWidth(FontRenderer var1) {
         return 32 + var1.getWidth(this.label.get());
      }

      @Override
      public void render(UIContext var1, FontRenderer var2, int var3, int var4, int var5, int var6, boolean var7, boolean var8) {
         this.renderBackground(var1, var3, var4, var5, var6, var7, var8);
         int var10 = var3 + 3;
         int var11 = var4 + (var6 - 16) / 2;
         var1.batcher.box((float)(var10 - 1), (float)(var11 - 1), (float)(var10 + 17), (float)(var11 + 17), -872415232);
         class_1058 var9;
         if (this.effect != null
            && var1.batcher.getContext() != null
            && (var9 = class_310.method_1551().method_18505().method_18663(class_7923.field_41174.method_47983(this.effect))) != null) {
            RenderSystem.enableBlend();
            var1.batcher.getContext().method_25298(var10, var11, 0, 16, 16, var9);
         }

         var1.batcher.text(this.label.get(), (float)(var3 + 24), (float)(var4 + (var6 - var2.getHeight()) / 2 + 1), -1, false);
      }
   }

   public static class UIStatusEffectList extends UIList<StatusEffectEntry> {
      private final UIStatusEffectsActionClip parent;

      public UIStatusEffectList(UIStatusEffectsActionClip var1, Consumer<List<StatusEffectEntry>> var2) {
         super(var2);
         this.parent = var1;
         this.scroll.scrollItemSize = 22;
         this.sorting();
         this.emptyState(IKey.constant("Right-click to add effects"));
      }

      @Override
      public boolean subMouseClicked(UIContext var1) {
         if (var1.mouseButton == 1 && this.area.isInside(var1)) {
            this.parent.openAddEffectMenu(var1);
            return true;
         } else {
            return super.subMouseClicked(var1);
         }
      }

      @Override
      protected void handleSwap(int var1, int var2) {
         super.handleSwap(var1, var2);
         this.parent.syncOrderFromList();
      }

      @Override
      public void render(UIContext var1) {
         var1.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), -871099372);
         var1.batcher.outline((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), 872415231);
         super.render(var1);
      }

      public void renderListElement(UIContext var1, StatusEffectEntry var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         int var8 = this.scroll.scrollItemSize;
         RowStyle.row(var1.batcher, var4, var5, this.area.w, var8, this.rowColor(var2), this.isHeader(var2), var6, var7);
         if (this.drag.isTarget(var2)) {
            RowStyle.dropTarget(var1.batcher, var4, var5, this.area.w, var8);
         }

         this.renderElementPart(var1, var2, var3, var4, var5, var6, var7);
      }

      protected void renderElementPart(UIContext var1, StatusEffectEntry var2, int var3, int var4, int var5, boolean var6, boolean var7) {
         int var9 = this.scroll.scrollItemSize;
         int var10 = var4 + 3;
         int var11 = var5 + (var9 - 16) / 2;
         var1.batcher.box((float)(var10 - 1), (float)(var11 - 1), (float)(var10 + 17), (float)(var11 + 17), -872415232);
         class_1058 var8;
         if (var2 != null
            && var2.getStatusEffectEntry() != null
            && var1.batcher.getContext() != null
            && (var8 = class_310.method_1551().method_18505().method_18663(var2.getStatusEffectEntry())) != null) {
            RenderSystem.enableBlend();
            var1.batcher.getContext().method_25298(var10, var11, 0, 16, 16, var8);
         }

         int var12 = var4 + 24;
         String var13 = this.elementToString(var1, var3, var2);
         var1.batcher.textShadow(var13, (float)var12, (float)(var5 + (var9 - var1.batcher.getFont().getHeight()) / 2), RowStyle.textColor(var6 || var7));
      }

      protected String elementToString(UIContext var1, int var2, StatusEffectEntry var3) {
         String var4 = var3.getAmplifier() > 0 ? " " + (var3.getAmplifier() + 1) : "";
         return var3.getDisplayName() + var4;
      }
   }
}

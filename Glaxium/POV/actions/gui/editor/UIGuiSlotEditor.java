package Glaxium.POV.actions.gui.editor;

import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIItemStack;
import mchorse.bbs_mod.ui.forms.editors.panels.widgets.UIUnifiedPickOverlayPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import net.minecraft.class_1799;
import net.minecraft.class_310;

public class UIGuiSlotEditor extends UIElement {
   public static final int SLOT_SIZE = 23;
   public static final int SLOT_GAP = 2;
   public static final int PICKER_HEIGHT = 23;
   private final GuiPovActionClip clip;
   private final IUIClipsDelegate editor;
   private List<UIGuiSlotEditor.SlotView> slots = List.of();
   private int contentWidth;
   private int contentHeight;
   private float editTick;
   private int selectedSlotIndex = 0;
   private long lastClickTime = 0L;
   private int lastClickedSlotKey = -1;
   private int poseIconX = -1;
   private int poseIconY = -1;
   public final UIItemStack itemWidget;
   public final UITrackpad countTrackpad;

   public UIGuiSlotEditor(GuiPovActionClip var1, IUIClipsDelegate var2) {
      this.clip = var1;
      this.editor = var2;
      this.itemWidget = new UIItemStack(this::updateCurrentSlotStack);
      this.countTrackpad = new UITrackpad(var1x -> {
         class_1799 var2x = this.getCurrentSlotStack();
         if (!var2x.method_7960()) {
            class_1799 var3 = var2x.method_7972();
            var3.method_7939(Math.max(1, Math.min(64, var1x.intValue())));
            this.updateCurrentSlotStack(var3);
         }
      });
      this.countTrackpad.limit(1.0, 64.0, true);
      this.add(new IUIElement[]{this.itemWidget, this.countTrackpad});
      if (this.clip != null) {
         this.configure("inventory", UIGuiSlotEditor.Mode.GUI, 0.0F);
      }
   }

   public void configure(String var1, boolean var2) {
      this.configure(var1, UIGuiSlotEditor.Mode.GUI, 0.0F);
   }

   public void configure(String var1, boolean var2, float var3) {
      this.configure(var1, UIGuiSlotEditor.Mode.GUI, var3);
   }

   public void configure(List<KeyframeChannel<class_1799>> var1, KeyframeChannel<Boolean> var2, float var3) {
      ArrayList var4 = new ArrayList();
      this.poseIconX = -1;
      this.poseIconY = -1;
      this.addGrid(var4, var1, var2, 9, 2, 2);
      this.slots = List.copyOf(var4);
      this.editTick = var3;
      this.selectedSlotIndex = 0;
      this.contentWidth = 0;
      this.contentHeight = 0;

      for (UIGuiSlotEditor.SlotView var6 : this.slots) {
         this.contentWidth = Math.max(this.contentWidth, var6.x() + 23);
         this.contentHeight = Math.max(this.contentHeight, var6.y() + 23);
      }

      this.h(this.contentHeight + 8 + 54);
      this.updateControlValues();
      this.resize();
   }

   public void configure(String var1, UIGuiSlotEditor.Mode var2, float var3) {
      if (this.clip != null) {
         GuiSlotSchema var4 = GuiSlotSchema.get(var1);
         ArrayList var5 = new ArrayList();
         byte var6 = 0;
         this.poseIconX = -1;
         this.poseIconY = -1;
         if (var2 == UIGuiSlotEditor.Mode.CRAFTING) {
            int var7 = "inventory".equals(var1) ? 2 : 3;
            ArrayList var8 = new ArrayList();
            KeyframeChannel var9 = null;

            for (GuiSlotSchema.Slot var11 : var4.getCraftingSlots()) {
               KeyframeChannel var12 = this.clip.getGuiSlot(var1, var11.id());
               if ("craft_result".equals(var11.id())) {
                  var9 = var12;
               } else if (var12 != null) {
                  var8.add(var12);
               }
            }

            KeyframeChannel var18 = this.clip.getCraftingSlotAnchor(var1);
            this.addGrid(var5, var8, var18, var7, 2, 2);
            int var19 = Math.max(1, (var8.size() + var7 - 1) / var7);
            byte var20 = 25;
            int var13 = 2 + var7 * var20;
            int var14 = var13 + 22;
            int var15 = 2 + Math.max(0, (var19 - 1) * var20 / 2);
            this.poseIconX = var13 + 2;
            this.poseIconY = var15 + 3;
            if (var9 != null) {
               var5.add(new UIGuiSlotEditor.SlotView(var9, var18, var14, var15));
            }
         } else {
            this.addGrid(
               var5,
               var4.groupedSlots ? this.clip.getGroupedGuiSlots(var1) : this.clip.getGuiSlots(var1),
               this.clip.getPrimarySlotAnchor(var1),
               Math.max(1, var4.groupColumns),
               2,
               2
            );
         }

         this.slots = List.copyOf(var5);
         this.editTick = var3;
         this.selectedSlotIndex = Math.min(var6, Math.max(0, this.slots.size() - 1));
         this.contentWidth = 0;
         this.contentHeight = 0;

         for (UIGuiSlotEditor.SlotView var17 : this.slots) {
            this.contentWidth = Math.max(this.contentWidth, var17.x() + 23);
            this.contentHeight = Math.max(this.contentHeight, var17.y() + 23);
         }

         this.h(this.contentHeight + 8 + 54);
         this.updateControlValues();
         this.resize();
      }
   }

   public void setEditTick(float var1) {
      if (Math.abs(this.editTick - var1) > 1.0E-4F) {
         this.editTick = var1;
         this.updateControlValues();
      }
   }

   private void addGrid(
      List<UIGuiSlotEditor.SlotView> var1, List<KeyframeChannel<class_1799>> var2, KeyframeChannel<Boolean> var3, int var4, int var5, int var6
   ) {
      byte var7 = 25;

      for (int var8 = 0; var8 < var2.size(); var8++) {
         if (var2.get(var8) != null) {
            var1.add(new UIGuiSlotEditor.SlotView((KeyframeChannel<class_1799>)var2.get(var8), var3, var5 + var8 % var4 * var7, var6 + var8 / var4 * var7));
         }
      }
   }

   private KeyframeChannel<class_1799> getSelectedChannel() {
      return this.selectedSlotIndex >= 0 && this.selectedSlotIndex < this.slots.size() ? this.slots.get(this.selectedSlotIndex).channel() : null;
   }

   public class_1799 getCurrentSlotStack() {
      KeyframeChannel var1 = this.getSelectedChannel();
      return var1 != null && !var1.isEmpty() ? var1.interpolate(this.editTick, class_1799.field_8037) : class_1799.field_8037;
   }

   public void updateCurrentSlotStack(class_1799 var1) {
      KeyframeChannel var3 = this.getSelectedChannel();
      if (var3 != null) {
         Consumer var4 = var2x -> {
            Keyframe var4x = null;

            for (Object var6x : var2x.getKeyframes()) {
               Keyframe var7 = (Keyframe)var6x;
               if (Math.abs(var7.getTick() - this.editTick) < 1.0E-4F) {
                  var4x = var7;
                  break;
               }
            }

            class_1799 var3x = var1 == null ? class_1799.field_8037 : var1.method_7972();
            if (var4x == null) {
               var2x.insert(this.editTick, var3x);
            } else {
               var4x.setValue(var3x);
            }
         };
         if (this.editor != null && this.editor.getClip() != null) {
            try {
               this.editor.editMultiple(var3, var4);
            } catch (Throwable var9) {
               var4.accept(var3);
            }
         } else {
            var4.accept(var3);
         }

         UIGuiSlotEditor.SlotView var2 = this.selectedSlotIndex >= 0 && this.selectedSlotIndex < this.slots.size()
            ? this.slots.get(this.selectedSlotIndex)
            : null;
         if (var2 != null && var2.anchor() != null) {
            Consumer var6 = var1x -> {
               for (Object var3x : var1x.getKeyframes()) {
                  Keyframe var4x = (Keyframe)var3x;
                  if (Math.abs(var4x.getTick() - this.editTick) < 1.0E-4F) {
                     var4x.setValue(true);
                     return;
                  }
               }

               var1x.insert(this.editTick, true);
            };
            if (this.editor != null && this.editor.getClip() != null) {
               try {
                  this.editor.editMultiple(var2.anchor(), var6);
               } catch (Throwable var8) {
                  var6.accept(var2.anchor());
               }
            } else {
               var6.accept(var2.anchor());
            }
         }

         this.updateControlValues();
      }
   }

   public void updateControlValues() {
      class_1799 var1 = this.getCurrentSlotStack();
      this.itemWidget.setStack(var1);
      this.countTrackpad.setValue(var1.method_7960() ? 1.0 : (double)Math.max(1, var1.method_7947()));
      this.countTrackpad.setEnabled(!var1.method_7960());
      int var2 = Math.max(120, this.contentWidth - 4);
      int var3 = this.contentHeight + 8;
      int var4 = var3 + 23 + 4;
      this.itemWidget.relative(this).x(2).y(var3).w(var2).h(23);
      this.countTrackpad.relative(this).x(2).y(var4).w(var2).h(23);
      this.itemWidget.resize();
      this.countTrackpad.resize();
   }

   private int pickerWidth() {
      class_1799 var1 = this.getCurrentSlotStack();
      String var2 = var1 != null && !var1.method_7960() ? var1.method_7964().getString() : "Pick an item...";
      int var3 = class_310.method_1551().field_1772.method_1727(var2);
      return 28 + var3 + 8;
   }

   public void openItemPicker(UIContext var1) {
      class_1799 var2 = this.getCurrentSlotStack();
      UIUnifiedPickOverlayPanel var3 = UIUnifiedPickOverlayPanel.forItem(var1x -> this.updateCurrentSlotStack(var1x), var2);
      UIOverlay.addOverlay(var1, var3, 0.9F, 0.5F);
      UIUtils.playClick();
   }

   @Override
   public void resize() {
      this.h(this.contentHeight + 8 + 54);
      super.resize();
      int var1 = Math.max(120, this.contentWidth - 4);
      int var2 = this.contentHeight + 8;
      int var3 = var2 + 23 + 4;
      this.itemWidget.relative(this).x(2).y(var2).w(var1).h(23);
      this.countTrackpad.relative(this).x(2).y(var3).w(var1).h(23);
      this.itemWidget.resize();
      this.countTrackpad.resize();
   }

   @Override
   protected boolean subMouseClicked(UIContext var1) {
      if (var1.mouseButton == 0 || var1.mouseButton == 1) {
         for (int var2 = 0; var2 < this.slots.size(); var2++) {
            UIGuiSlotEditor.SlotView var3 = this.slots.get(var2);
            int var4 = this.area.x + var3.x();
            int var5 = this.area.y + var3.y();
            if (var1.mouseX >= var4 && var1.mouseX <= var4 + 23 && var1.mouseY >= var5 && var1.mouseY <= var5 + 23) {
               this.onSlotClicked(var2, var1);
               return true;
            }
         }
      }

      return super.subMouseClicked(var1);
   }

   private void onSlotClicked(int var1, UIContext var2) {
      this.selectedSlotIndex = var1;
      this.updateControlValues();
      long var3 = System.currentTimeMillis();
      if (var2.mouseButton == 1) {
         this.updateCurrentSlotStack(class_1799.field_8037);
      } else if (var1 == this.lastClickedSlotKey && var3 - this.lastClickTime < 350L) {
         this.openItemPicker(var2);
      }

      this.lastClickTime = var3;
      this.lastClickedSlotKey = var1;
   }

   @Override
   public void render(UIContext var1) {
      for (int var2 = 0; var2 < this.slots.size(); var2++) {
         UIGuiSlotEditor.SlotView var3 = this.slots.get(var2);
         int var4 = this.area.x + var3.x();
         int var5 = this.area.y + var3.y();
         boolean var6 = this.selectedSlotIndex == var2;
         boolean var7 = var1.mouseX >= var4 && var1.mouseX <= var4 + 23 && var1.mouseY >= var5 && var1.mouseY <= var5 + 23;
         this.renderSlotBox(var1, var4, var5, var3.channel(), var6, var7);
      }

      if (this.poseIconX >= 0) {
         var1.batcher.icon(Icons.ARROW_RIGHT, -1, (float)(this.area.x + this.poseIconX), (float)(this.area.y + this.poseIconY));
      }

      super.render(var1);
   }

   private void renderSlotBox(UIContext var1, int var2, int var3, KeyframeChannel<class_1799> var4, boolean var5, boolean var6) {
      int var8 = var6 ? -2008791996 : -2011028958;
      int var10 = var5 ? -256 : (var6 ? -1 : 1157627903);
      var1.batcher.box((float)var2, (float)var3, (float)(var2 + 23), (float)(var3 + 23), var8);
      var1.batcher.outline((float)var2, (float)var3, (float)(var2 + 23), (float)(var3 + 23), var10);
      class_1799 var7;
      if (var4 != null && !var4.isEmpty() && (var7 = var4.interpolate(this.editTick, class_1799.field_8037)) != null && !var7.method_7960()) {
         try {
            byte var11 = 3;
            var1.batcher.getContext().method_51427(var7, var2 + var11, var3 + var11);
            var1.batcher.getContext().method_51431(class_310.method_1551().field_1772, var7, var2 + var11, var3 + var11);
         } catch (Exception var12) {
         }
      }
   }

   public static enum Mode {
      GUI,
      CRAFTING;
   }

   private static record SlotView(KeyframeChannel<class_1799> channel, KeyframeChannel<Boolean> anchor, int x, int y) {
   }
}

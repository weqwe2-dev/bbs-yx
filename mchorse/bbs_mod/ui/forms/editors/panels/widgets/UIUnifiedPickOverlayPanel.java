package mchorse.bbs_mod.ui.forms.editors.panels.widgets;

import com.mojang.brigadier.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.data.GameRegistries;
import mchorse.bbs_mod.forms.CustomVertexConsumerProvider;
import mchorse.bbs_mod.forms.FormUtilsClient;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.context.UISimpleContextMenu;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.list.UISearchList;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIStringList;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextarea;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.input.text.utils.TextLine;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.context.ContextAction;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1299;
import net.minecraft.class_1661;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1826;
import net.minecraft.class_1935;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2487;
import net.minecraft.class_2522;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_5321;
import net.minecraft.class_7923;
import net.minecraft.class_9334;

@Environment(EnvType.CLIENT)
public class UIUnifiedPickOverlayPanel extends UIOverlayPanel {
   private static final int PADDING = 6;
   private static final int GAP = 6;
   private static final int HEADER_HEIGHT = 20;
   private static final int HOTBAR_HEIGHT = 24;
   private static final List<String> ITEM_IDS = new ArrayList<>();
   private static final List<String> BLOCK_IDS = new ArrayList<>();
   private static final List<String> MOB_IDS = new ArrayList<>();
   private static final Map<String, String> ITEM_LABEL_CACHE = new HashMap<>();
   private static final Map<String, String> BLOCK_LABEL_CACHE = new HashMap<>();
   private static final Map<String, String> MOB_LABEL_CACHE = new HashMap<>();
   private static final int LIST_ROW_HEIGHT = 32;
   private static final int LIST_ICON_SLOT = 18;
   private static final int LIST_ICON_GAP = 4;
   private static final Map<String, class_1799> PREVIEW_STACK_CACHE = new HashMap<>();
   private final UIUnifiedPickOverlayPanel.PickerMode mode;
   private final Consumer<class_1799> itemCallback;
   private final Consumer<class_2680> blockCallback;
   private final BiConsumer<String, String> mobCallback;
   private final UISearchList<String> list;
   private final UIElement itemPanel;
   private final UIElement blockPanel;
   private final UIElement blockPropertiesWrap;
   private final UIElement blockProperties;
   private final UIElement mobPanel;
   private final UIUnifiedPickOverlayPanel.UIItemHotbar hotbar;
   private final UITrackpad itemCount;
   private final UITextbox itemName;
   private final UITextarea itemNbt;
   private final UITextarea<TextLine> mobNbt;
   private class_1799 itemStack = class_1799.field_8037;
   private class_2680 blockState = class_2246.field_10124.method_9564();
   private String mobNbtText = "";
   private String selectedId = "";

   private static String minecraftLanguageKey() {
      class_310 mc = class_310.method_1551();
      if (mc != null && mc.field_1690 != null) {
         String lang = mc.field_1690.field_1883;
         return lang != null && !lang.isEmpty() ? lang : "en_us";
      } else {
         return "en_us";
      }
   }

   private static String itemLabel(String id) {
      String cacheKey = minecraftLanguageKey() + "\u0000" + id;
      return ITEM_LABEL_CACHE.computeIfAbsent(cacheKey, k -> {
         try {
            class_1792 item = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60654(id));
            return new class_1799(item).method_7964().getString();
         } catch (Exception var3) {
            return id;
         }
      });
   }

   private static String blockLabel(String id) {
      String cacheKey = minecraftLanguageKey() + "\u0000" + id;
      return BLOCK_LABEL_CACHE.computeIfAbsent(cacheKey, k -> {
         try {
            return ((class_2248)class_7923.field_41175.method_10223(class_2960.method_60654(id))).method_9518().getString();
         } catch (Exception var3) {
            return id;
         }
      });
   }

   public static String mobLabel(String id) {
      String cacheKey = minecraftLanguageKey() + "\u0000" + id;
      return MOB_LABEL_CACHE.computeIfAbsent(cacheKey, k -> {
         try {
            return ((class_1299)class_7923.field_41177.method_10223(class_2960.method_60654(id))).method_5897().getString();
         } catch (Exception var3) {
            return id;
         }
      });
   }

   private static class_1799 previewStackFor(UIUnifiedPickOverlayPanel.PickerMode mode, String id) {
      return PREVIEW_STACK_CACHE.computeIfAbsent(mode.name() + "\u0000" + id, k -> {
         try {
            class_2960 rid = class_2960.method_60654(id);
            if (mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
               return new class_1799((class_1935)class_7923.field_41178.method_10223(rid));
            } else if (mode == UIUnifiedPickOverlayPanel.PickerMode.MOB) {
               class_1826 egg = class_1826.method_8019((class_1299)class_7923.field_41177.method_10223(rid));
               return egg == null ? class_1799.field_8037 : new class_1799(egg);
            } else {
               class_2248 block = (class_2248)class_7923.field_41175.method_10223(rid);
               class_1792 item = block.method_8389();
               return item == class_1802.field_8162 ? class_1799.field_8037 : new class_1799(item);
            }
         } catch (Exception var6) {
            return class_1799.field_8037;
         }
      });
   }

   private static IKey titleFor(UIUnifiedPickOverlayPanel.PickerMode mode) {
      if (mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
         return UIKeys.ACTIONS_ITEM_STACK;
      } else {
         return mode == UIUnifiedPickOverlayPanel.PickerMode.MOB ? UIKeys.FORMS_EDITORS_MOB_TITLE : UIKeys.FORMS_EDITORS_BLOCK_TITLE;
      }
   }

   public static UIUnifiedPickOverlayPanel forItem(Consumer<class_1799> callback, class_1799 current) {
      return new UIUnifiedPickOverlayPanel(
         UIUnifiedPickOverlayPanel.PickerMode.ITEM, callback, null, null, current == null ? class_1799.field_8037 : current.method_7972(), null, "", ""
      );
   }

   public static UIUnifiedPickOverlayPanel forBlock(Consumer<class_2680> callback, class_2680 current) {
      return new UIUnifiedPickOverlayPanel(
         UIUnifiedPickOverlayPanel.PickerMode.BLOCK,
         null,
         callback,
         null,
         class_1799.field_8037,
         current == null ? class_2246.field_10124.method_9564() : current,
         "",
         ""
      );
   }

   public static UIUnifiedPickOverlayPanel forMob(BiConsumer<String, String> callback, String mobID, String mobNBT) {
      return new UIUnifiedPickOverlayPanel(
         UIUnifiedPickOverlayPanel.PickerMode.MOB,
         null,
         null,
         callback,
         class_1799.field_8037,
         class_2246.field_10124.method_9564(),
         mobID == null ? "" : mobID,
         mobNBT == null ? "" : mobNBT
      );
   }

   private UIUnifiedPickOverlayPanel(
      UIUnifiedPickOverlayPanel.PickerMode mode,
      Consumer<class_1799> itemCallback,
      Consumer<class_2680> blockCallback,
      BiConsumer<String, String> mobCallback,
      class_1799 itemStack,
      class_2680 blockState,
      String mobID,
      String mobNbt
   ) {
      super(titleFor(mode));
      this.mode = mode;
      this.itemCallback = itemCallback;
      this.blockCallback = blockCallback;
      this.mobCallback = mobCallback;
      this.itemStack = itemStack;
      this.blockState = blockState;
      this.mobNbtText = mobNbt;
      this.list = new UISearchList<>(new UIUnifiedPickOverlayPanel.RegistryIdList(values -> {
         if (!values.isEmpty()) {
            this.selectId(values.get(0));
         }
      }, mode));
      this.list.label(UIKeys.GENERAL_SEARCH);
      this.list.list.background();
      this.itemPanel = new UIElement();
      this.itemPanel.relative(this.content).xy(6, 6).w(1.0F, -12).h(1.0F, -12);
      this.itemPanel.setVisible(mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM);
      this.blockPanel = new UIElement();
      this.blockPanel.relative(this.content).xy(6, 6).w(1.0F, -12).h(1.0F, -12);
      this.blockPanel.setVisible(mode == UIUnifiedPickOverlayPanel.PickerMode.BLOCK);
      this.mobPanel = new UIElement();
      this.mobPanel.relative(this.content).xy(6, 6).w(1.0F, -12).h(1.0F, -12);
      this.mobPanel.setVisible(mode == UIUnifiedPickOverlayPanel.PickerMode.MOB);
      this.blockPropertiesWrap = new UIElement();
      this.blockPropertiesWrap.relative(this.blockPanel).x(0.5F, 6).y(0).w(0.5F, -6).h(1.0F);
      this.hotbar = new UIUnifiedPickOverlayPanel.UIItemHotbar();
      this.hotbar.relative(this.itemPanel).x(0).y(1.0F, -24).w(1.0F).h(24);
      this.itemName = new UITextbox(1000, value -> {
         if (this.mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
            if (value.isEmpty()) {
               this.itemStack.method_57381(class_9334.field_49631);
            } else {
               this.itemStack.method_57379(class_9334.field_49631, class_2561.method_43470(value));
            }

            this.acceptItem(this.itemStack.method_7972());
            this.updateItemNbt();
         }
      });
      this.itemCount = new UITrackpad(v -> {
         if (this.mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
            this.itemStack.method_7939(v.intValue());
            this.acceptItem(this.itemStack.method_7972());
            this.updateItemNbt();
         }
      });
      this.itemCount.integer().limit(1.0, 64.0, true);
      this.itemNbt = new UITextarea(v -> {
         if (this.mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
            try {
               class_2487 nbt = new class_2522(new StringReader(v.toString())).method_10727();
               class_1799 parsed = class_1799.field_24671.parse(GameRegistries.nbtOps(), nbt).result().orElse(class_1799.field_8037);
               this.acceptItem(parsed);
               String id = class_7923.field_41178.method_10221(parsed.method_7909()).toString();
               if (!id.equals(this.selectedId)) {
                  this.selectedId = id;
                  this.list.list.setCurrentScroll(id);
               }
            } catch (Exception var5) {
            }
         }
      }).background();
      this.itemNbt.wrap();
      this.mobNbt = new UITextarea<>(v -> {
         if (this.mode == UIUnifiedPickOverlayPanel.PickerMode.MOB) {
            this.mobNbtText = v;
            this.acceptMob(this.selectedId, this.mobNbtText);
         }
      });
      this.mobNbt.background().wrap();
      this.blockProperties = UI.scrollView(4, 0);
      this.blockProperties.relative(this.blockPropertiesWrap).xy(0, 20).w(1.0F).h(1.0F, -20);
      if (mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
         UIElement fields = UI.column(5, 6, this.itemName, this.itemCount);
         fields.relative(this.itemPanel).y(1.0F).w(0.5F, -6).anchorY(1.0F);
         this.hotbar.relative(this.itemPanel).x(0.5F, 6).y(1.0F, -24).w(0.5F, -6).h(24);
         this.itemNbt.relative(this.itemPanel).x(0.5F, 6).y(0).w(0.5F, -6).h(1.0F, -30);
         this.list.relative(this.itemPanel).xy(0, 0).w(0.5F, -6).hTo(fields.area, 0.0F, -6);
         this.itemPanel.add(this.itemNbt, fields, this.list, this.hotbar);
      } else if (mode == UIUnifiedPickOverlayPanel.PickerMode.MOB) {
         UIElement nbtWrap = new UIElement();
         nbtWrap.relative(this.mobPanel).x(0.5F, 6).y(0).w(0.5F, -6).h(1.0F);
         nbtWrap.add(UI.label(UIKeys.FORMS_EDITORS_MOB_NBT).relative(nbtWrap).xy(0, 0).w(1.0F).h(20));
         this.mobNbt.relative(nbtWrap).xy(0, 20).w(1.0F).h(1.0F, -20);
         nbtWrap.add(this.mobNbt);
         this.list.relative(this.mobPanel).xy(0, 0).w(0.5F, -6).h(1.0F);
         this.mobPanel.add(this.list, nbtWrap);
      } else {
         this.hotbar.relative(this.blockPropertiesWrap).x(0).y(1.0F, -24).w(1.0F).h(24);
         this.list.relative(this.blockPanel).xy(0, 0).w(0.5F, -6).h(1.0F);
         this.blockPropertiesWrap.add(UI.label(UIKeys.FORMS_EDITORS_BLOCK_PROPERTIES).relative(this.blockPropertiesWrap).xy(0, 0).w(1.0F).h(20));
         this.blockPropertiesWrap.add(this.blockProperties);
         this.blockProperties.h(1.0F, -50);
         this.blockPanel.add(this.list, this.blockPropertiesWrap, this.hotbar);
      }

      if (mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
         this.content.add(this.itemPanel);
      } else if (mode == UIUnifiedPickOverlayPanel.PickerMode.MOB) {
         this.content.add(this.mobPanel);
      } else {
         this.content.add(this.blockPanel);
      }

      if (mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
         this.selectedId = class_7923.field_41178.method_10221(this.itemStack.method_7909()).toString();
         this.itemCount.limit(1.0, (double)this.itemStack.method_7914(), true).setValue((double)this.itemStack.method_7947());
         this.itemName.setText(this.itemStack.method_7964().getString());
         this.updateItemNbt();
      } else if (mode == UIUnifiedPickOverlayPanel.PickerMode.MOB) {
         this.selectedId = mobID;
         this.mobNbt.setText(this.mobNbtText);
      } else {
         this.selectedId = class_7923.field_41175.method_10221(this.blockState.method_26204()).toString();
         this.fillBlockProperties(this.blockState);
      }

      this.refreshEntries();
   }

   private void refreshEntries() {
      this.list.list.clear();

      for (String id : this.mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM
         ? ITEM_IDS
         : (this.mode == UIUnifiedPickOverlayPanel.PickerMode.MOB ? MOB_IDS : BLOCK_IDS)) {
         this.list.list.add(id);
      }

      if (!this.selectedId.isEmpty()) {
         this.list.list.setCurrentScroll(this.selectedId);
      }
   }

   private void selectId(String id) {
      if (id != null && !id.isEmpty()) {
         this.selectedId = id;
         if (this.mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
            class_1792 item = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60654(id));
            class_1799 selected;
            if (this.itemStack != null && !this.itemStack.method_7960() && this.itemStack.method_7909() == item) {
               selected = this.itemStack.method_7972();
            } else {
               selected = new class_1799(item);
               selected.method_7939(Math.max(1, this.itemStack.method_7947()));
               if (this.itemStack.method_57826(class_9334.field_49631)) {
                  selected.method_57379(class_9334.field_49631, this.itemStack.method_7964());
               }
            }

            this.acceptItem(selected);
            this.itemCount.limit(1.0, (double)selected.method_7914(), true).setValue((double)selected.method_7947());
            this.itemName.setText(selected.method_7964().getString());
            this.updateItemNbt();
         } else if (this.mode == UIUnifiedPickOverlayPanel.PickerMode.MOB) {
            this.acceptMob(id, this.mobNbtText);
         } else {
            class_2248 block = (class_2248)class_7923.field_41175.method_10223(class_2960.method_60654(id));
            class_2680 selectedState = block.method_9564();
            if (this.blockState != null && this.blockState.method_26204() == block) {
               selectedState = this.blockState;
            }

            this.acceptBlock(selectedState);
            this.fillBlockProperties(this.blockState);
         }
      }
   }

   private void acceptItem(class_1799 stack) {
      this.itemStack = stack.method_7972();
      if (this.itemCallback != null) {
         this.itemCallback.accept(this.itemStack.method_7972());
      }
   }

   private void acceptBlock(class_2680 state) {
      this.blockState = state;
      if (this.blockCallback != null) {
         this.blockCallback.accept(this.blockState);
      }
   }

   private void acceptMob(String id, String nbt) {
      this.selectedId = id;
      this.mobNbtText = nbt;
      if (this.mobCallback != null) {
         this.mobCallback.accept(this.selectedId, this.mobNbtText);
      }
   }

   private void updateItemNbt() {
      this.itemNbt.setText(class_1799.field_24671.encodeStart(GameRegistries.nbtOps(), this.itemStack).result().map(Object::toString).orElse("{}"));
   }

   private void fillBlockProperties(class_2680 state) {
      this.blockProperties.removeAll();
      if (state.method_28501().isEmpty()) {
         this.blockProperties.add(UI.label(IKey.constant("-")));
      } else {
         for (class_2769<?> property : state.method_28501()) {
            UIButton[] buttonRef = new UIButton[1];
            buttonRef[0] = new UIButton(this.propertyLabel(state, property), b -> this.openPropertyContextMenu(buttonRef[0], property));
            UIButton button = buttonRef[0];
            button.tooltip(IKey.constant(property.method_11899()));
            this.blockProperties.add(button);
         }
      }

      this.blockProperties.invalidateLayout();
   }

   private void openPropertyContextMenu(UIButton button, class_2769<?> property) {
      UISimpleContextMenu menu = new UISimpleContextMenu() {
         @Override
         public void setMouse(UIContext context) {
            int w = 100;

            for (ContextAction action : this.actions.getList()) {
               w = Math.max(action.getWidth(context.batcher.getFont()), w);
            }

            int x = button.area.ex() + 2;
            int y = button.area.y;
            this.set(x, y, w, 0).h(this.actions.scroll.scrollSize).maxH(context.menu.height - 10).bounds(context.menu.overlay, 5);
         }
      };

      for (Object value : property.method_11898()) {
         IKey key = IKey.constant(value.toString());
         menu.actions.add(new ContextAction(Icons.BLOCK, key, () -> {
            class_2680 nextState = (class_2680)this.blockState.method_11657(property, (Comparable)value);
            this.acceptBlock(nextState);
            this.fillBlockProperties(nextState);
         }));
      }

      this.getContext().replaceContextMenu(menu);
   }

   private IKey propertyLabel(class_2680 state, class_2769<?> property) {
      return IKey.constant(property.method_11899() + ": " + state.method_11654(property));
   }

   static {
      for (class_5321<class_1792> key : class_7923.field_41178.method_42021()) {
         ITEM_IDS.add(key.method_29177().toString());
      }

      for (class_5321<class_2248> key : class_7923.field_41175.method_42021()) {
         BLOCK_IDS.add(key.method_29177().toString());
      }

      for (class_5321<class_1299<?>> key : class_7923.field_41177.method_42021()) {
         MOB_IDS.add(key.method_29177().toString());
      }

      ITEM_IDS.sort(String::compareToIgnoreCase);
      BLOCK_IDS.sort(String::compareToIgnoreCase);
      MOB_IDS.sort(String::compareToIgnoreCase);
   }

   @Environment(EnvType.CLIENT)
   public static enum PickerMode {
      ITEM,
      BLOCK,
      MOB;
   }

   @Environment(EnvType.CLIENT)
   private static final class RegistryIdList extends UIStringList {
      private final UIUnifiedPickOverlayPanel.PickerMode mode;

      RegistryIdList(Consumer<List<String>> callback, UIUnifiedPickOverlayPanel.PickerMode mode) {
         super(callback);
         this.mode = mode;
         this.scroll.scrollItemSize = 32;
      }

      private String labelFor(String id) {
         if (this.mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
            return UIUnifiedPickOverlayPanel.itemLabel(id);
         } else {
            return this.mode == UIUnifiedPickOverlayPanel.PickerMode.MOB ? UIUnifiedPickOverlayPanel.mobLabel(id) : UIUnifiedPickOverlayPanel.blockLabel(id);
         }
      }

      @Override
      protected String elementToString(UIContext context, int i, String element) {
         return this.labelFor(element) + " " + element;
      }

      protected void renderElementPart(UIContext context, String element, int i, int x, int y, boolean hover, boolean selected) {
         FontRenderer font = context.batcher.getFont();
         int lineH = font.getHeight();
         int iconLeft = x + 4;
         int iconTop = y + (this.scroll.scrollItemSize - 18) / 2;
         context.batcher.box((float)iconLeft, (float)iconTop, (float)(iconLeft + 18), (float)(iconTop + 18), 1140850688);
         context.batcher.box((float)(iconLeft + 1), (float)(iconTop + 1), (float)(iconLeft + 18 - 1), (float)(iconTop + 18 - 1), 570425344);
         class_1799 stack = UIUnifiedPickOverlayPanel.previewStackFor(this.mode, element);
         if (!stack.method_7960()) {
            class_4587 matrices = context.batcher.getContext().method_51448();
            CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
            matrices.method_22903();
            consumers.setUI(true);
            context.batcher.getContext().method_51427(stack, iconLeft + 1, iconTop + 1);
            context.batcher.getContext().method_51431(context.batcher.getFont().getRenderer(), stack, iconLeft + 1, iconTop + 1);
            consumers.setUI(false);
            matrices.method_22909();
         } else if (this.mode == UIUnifiedPickOverlayPanel.PickerMode.MOB) {
            context.batcher.icon(Icons.MORPH, -1, (float)(iconLeft + 1), (float)(iconTop + 1));
         }

         int textX = iconLeft + 18 + 4;
         int maxW = this.area.w - (textX - x) - 4;
         if (maxW < 8) {
            maxW = 8;
         }

         String title = font.limitToWidth(this.labelFor(element), maxW);
         String idLine = font.limitToWidth(element, maxW);
         int colorTitle = RowStyle.textColor(hover || selected);
         int colorId = hover ? -5592406 : -7829368;
         int padY = (this.scroll.scrollItemSize - (lineH * 2 + 2)) / 2;
         if (padY < 2) {
            padY = 2;
         }

         context.batcher.textShadow(title, (float)textX, (float)(y + padY), colorTitle);
         context.batcher.textShadow(idLine, (float)textX, (float)(y + padY + lineH + 1), colorId);
      }
   }

   @Environment(EnvType.CLIENT)
   private class UIItemHotbar extends UIElement {
      private static final int SLOTS = 9;
      private static final int SLOT_SIZE = 20;
      private static final int SLOT_GAP = 2;

      @Override
      public boolean subMouseClicked(UIContext context) {
         if (this.area.isInside(context) && context.mouseButton == 0) {
            class_310 mc = class_310.method_1551();
            if (mc.field_1724 == null) {
               return false;
            } else {
               int contentWidth = 196;
               int startX = this.area.mx(contentWidth);
               int y = this.area.my(20);
               int index = (context.mouseX - startX) / 22;
               if (index >= 0 && index < 9) {
                  int slotX = startX + index * 22;
                  if (context.mouseX >= slotX && context.mouseX < slotX + 20 && context.mouseY >= y && context.mouseY < y + 20) {
                     class_1799 stack = mc.field_1724.method_31548().method_5438(index).method_7972();
                     if (stack.method_7960()) {
                        return true;
                     } else {
                        if (UIUnifiedPickOverlayPanel.this.mode == UIUnifiedPickOverlayPanel.PickerMode.ITEM) {
                           UIUnifiedPickOverlayPanel.this.acceptItem(stack);
                           UIUnifiedPickOverlayPanel.this.selectId(class_7923.field_41178.method_10221(stack.method_7909()).toString());
                        } else if (stack.method_7909() instanceof class_1747 blockItem) {
                           class_2680 state = blockItem.method_7711().method_9564();
                           UIUnifiedPickOverlayPanel.this.acceptBlock(state);
                           UIUnifiedPickOverlayPanel.this.selectId(class_7923.field_41175.method_10221(state.method_26204()).toString());
                        }

                        return true;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            }
         } else {
            return false;
         }
      }

      @Override
      public void render(UIContext context) {
         super.render(context);
         class_310 mc = class_310.method_1551();
         if (mc.field_1724 != null) {
            class_1661 inventory = mc.field_1724.method_31548();
            int contentWidth = 196;
            int startX = this.area.mx(contentWidth);
            int y = this.area.my(20);

            for (int i = 0; i < 9; i++) {
               int x = startX + i * 22;
               class_1799 stack = inventory.method_5438(i);
               int border = i == inventory.field_7545 ? 0xFF000000 | BBSSettings.primaryColor.get() : -5592406;
               context.batcher.box((float)x, (float)y, (float)(x + 20), (float)(y + 20), border);
               context.batcher.box((float)(x + 1), (float)(y + 1), (float)(x + 20 - 1), (float)(y + 20 - 1), -2013265920);
               if (!stack.method_7960()) {
                  class_4587 matrices = context.batcher.getContext().method_51448();
                  CustomVertexConsumerProvider consumers = FormUtilsClient.getProvider();
                  matrices.method_22903();
                  consumers.setUI(true);
                  context.batcher.getContext().method_51427(stack, x + 2, y + 2);
                  context.batcher.getContext().method_51431(context.batcher.getFont().getRenderer(), stack, x + 2, y + 2);
                  consumers.setUI(false);
                  matrices.method_22909();
               }
            }
         }
      }
   }
}

package mchorse.bbs_mod.ui.selectors;

import com.mojang.brigadier.StringReader;
import java.util.List;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.selectors.EntitySelector;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.UIFormPalette;
import mchorse.bbs_mod.ui.forms.UINestedEdit;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextarea;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.input.text.utils.TextLine;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2522;
import net.minecraft.class_2960;

@Environment(EnvType.CLIENT)
public class UISelectorsOverlayPanel extends UIOverlayPanel {
   public static final int SIDE_WIDTH = 150;
   public UISelectorList selectors = new UISelectorList(l -> this.setSelector(l.get(0), false));
   public UIScrollView column;
   public UIToggle enabled;
   public UINestedEdit form;
   public UITextbox entity;
   public UITextbox name;
   public UITextarea<TextLine> nbt;
   private EntitySelector current;

   public UISelectorsOverlayPanel() {
      super(UIKeys.SELECTORS_TITLE);
      this.selectors.setList(BBSModClient.getSelectors().selectors);
      this.selectors.update();
      this.enabled = new UIToggle(UIKeys.CAMERA_PANELS_ENABLED, b -> {
         this.current.enabled = b.getValue();
         BBSModClient.getSelectors().update();
      });
      this.form = new UINestedEdit(editing -> UIFormPalette.open(this.getParent(UIOverlay.class), editing, this.current.form, true, form -> {
            this.current.form = FormUtils.copy(form);
            BBSModClient.getSelectors().update();
         }));
      this.entity = new UITextbox(100, t -> {
         String id = t.trim();

         try {
            this.current.entity = id.isEmpty() ? null : class_2960.method_60654(id);
         } catch (Exception var4) {
            this.current.entity = null;
         }

         BBSModClient.getSelectors().update();
      });
      this.name = new UITextbox(100, t -> {
         this.current.name = t;
         BBSModClient.getSelectors().update();
      });
      this.nbt = new UITextarea<>(t -> {
         try {
            if (t.trim().isEmpty()) {
               this.current.nbt = null;
            } else {
               this.current.nbt = new class_2522(new StringReader(t)).method_10727();
            }

            BBSModClient.getSelectors().update();
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      });
      this.nbt.background().wrap().h(80);
      this.selectors.context(menu -> {
         menu.icon(MenuVerb.ADD, () -> {
            EntitySelector element = new EntitySelector();
            this.selectors.add(element);
            this.setSelector(element, true);
            BBSModClient.getSelectors().update();
         }).label(UIKeys.SELECTORS_CONTEXT_ADD);
         menu.icon(MenuVerb.REMOVE, () -> {
            List<EntitySelector> list = this.selectors.getList();
            list.remove(this.current);
            this.setSelector(list.isEmpty() ? null : list.get(0), true);
            BBSModClient.getSelectors().update();
         }).label(UIKeys.SELECTORS_CONTEXT_REMOVE).enabled(this.current != null);
      });
      this.column = UI.scrollView(
         3,
         6,
         this.enabled,
         this.form,
         UI.labelRow(UIKeys.SELECTORS_ENTITY_ID, this.entity).marginTop(3),
         UI.labelRow(UIKeys.SELECTORS_NAME_TAG, this.name).marginTop(3),
         UI.label(UIKeys.SELECTORS_NBT).marginTop(3),
         this.nbt
      );
      this.selectors.relative(this.content).w(150).h(1.0F);
      this.column.relative(this.content).x(150).w(1.0F, -150).h(1.0F);
      this.add(new IUIElement[]{this.column, this.selectors});
      this.onClose(e -> BBSModClient.getSelectors().save());
      this.setSelector(this.selectors.getList().isEmpty() ? null : this.selectors.getList().get(0), true);
   }

   private void setSelector(EntitySelector selector, boolean select) {
      this.current = selector;
      this.column.setVisible(selector != null);
      if (selector != null) {
         this.enabled.setValue(selector.enabled);
         this.form.setForm(selector.form);
         this.entity.setText(selector.entity == null ? "" : selector.entity.toString());
         this.name.setText(selector.name);
         this.nbt.setText(selector.nbt == null ? "" : selector.nbt.toString());
      }

      if (select) {
         this.selectors.setCurrentScroll(selector);
      }
   }

   @Override
   protected void renderBackground(UIContext context) {
      super.renderBackground(context);
      this.content.area.render(context.batcher, BBSSettings.baseSurface());
      int x = this.content.area.x;
      context.batcher.box((float)x, (float)this.content.area.y, (float)(x + 150), (float)this.content.area.ey(), BBSSettings.chromeSurface());
   }
}

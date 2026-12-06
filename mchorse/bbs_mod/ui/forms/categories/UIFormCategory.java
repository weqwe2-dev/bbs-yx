package mchorse.bbs_mod.ui.forms.categories;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.data.DataStringifier;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.FormCategories;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.categories.FormCategory;
import mchorse.bbs_mod.forms.categories.UserFormCategory;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.forms.forms.ModelForm;
import mchorse.bbs_mod.forms.sections.UserFormSection;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.network.ClientNetwork;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.forms.FormCellRenderer;
import mchorse.bbs_mod.ui.forms.FormGridLayout;
import mchorse.bbs_mod.ui.forms.UIFormList;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.input.items.ItemDrag;
import mchorse.bbs_mod.ui.framework.elements.input.items.UIItemGrid;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIList;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIPromptOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.model_editor.UIModelEditorPanel;
import mchorse.bbs_mod.ui.morphing.UIMorphingPanel;
import mchorse.bbs_mod.ui.utils.Area;
import mchorse.bbs_mod.ui.utils.UIUtils;
import mchorse.bbs_mod.ui.utils.cells.CellState;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.context.MenuVerb;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_640;

@Environment(EnvType.CLIENT)
public class UIFormCategory extends UIItemGrid<Form> {
   public UIFormList list;
   public FormCategory category;
   public Form selected;
   private Form contextForm;
   private String search = "";
   private final List<Form> view = new ArrayList<>();
   private int viewMod = -1;
   private String viewSearch;
   private boolean hoverHeader;
   private final Area window = new Area();

   public UIFormCategory(FormCategory category, UIFormList list) {
      super(null, (a, b) -> a == b, list.selection, list.drag, new FormGridLayout());
      this.category = category;
      this.list = list;
      this.embedded().multi().sorting();
      this.setCellSize(list.getCellSize());
      this.context(this::buildContextMenu);
   }

   public Form getContextForm() {
      return this.contextForm == null ? this.selected : this.contextForm;
   }

   protected void pasteFormAction(ContextMenuManager menu) {
      try {
         Form form = FormUtils.fromData(Window.getClipboardMap());
         menu.action(Icons.PASTE, UIKeys.FORMS_CATEGORIES_CONTEXT_PASTE_FORM, () -> this.category.addForm(form));
      } catch (Exception var3) {
      }
   }

   protected void removeFormAction(ContextMenuManager menu, Form form) {
      if (!this.isGroupContext()) {
         menu.icon(MenuVerb.REMOVE, () -> {
            this.category.removeForm(form);
            this.list.reconcile();
         }).label(UIKeys.FORMS_CATEGORIES_CONTEXT_REMOVE_FORM);
      }
   }

   public boolean isGroupContext() {
      Form form = this.getContextForm();
      return form != null && this.selection.isGroup() && this.selection.contains(form);
   }

   public FormGridLayout getLayout() {
      return (FormGridLayout)this.layout;
   }

   private void buildContextMenu(ContextMenuManager menu) {
      FormCategories formCategories = BBSModClient.getFormCategories();
      UserFormSection userForms = formCategories.getUserForms();
      Form form = this.getContextForm();
      if (this.isGroupContext()) {
         this.buildGroupContextMenu(menu, userForms);
      } else {
         menu.action(Icons.EDIT, UIKeys.GENERAL_EDIT, () -> {
            if (form != null) {
               this.selection.set(form, this.category);
               this.select(form, true);
            }

            this.list.palette.toggleEditor();
         });
         if (form instanceof ModelForm modelForm) {
            menu.action(
               Icons.FOLDER,
               UIKeys.FORMS_CATEGORIES_CONTEXT_OPEN_MODEL_FOLDER,
               () -> UIUtils.openFolder(BBSMod.getAssetsPath("models/" + modelForm.model.get() + "/"))
            );
            this.openModelEditorAction(menu, modelForm);
         }

         menu.icon(
               MenuVerb.ADD,
               () -> UIOverlay.addOverlay(
                     this.getContext(),
                     new UIPromptOverlayPanel(
                        UIKeys.FORMS_CATEGORIES_ADD_CATEGORY_TITLE,
                        UIKeys.FORMS_CATEGORIES_ADD_CATEGORY_DESCRIPTION,
                        str -> {
                           userForms.addUserCategory(
                              new UserFormCategory(IKey.constant(str), formCategories.preferences.visible(UUID.randomUUID().toString()), userForms)
                           );
                           this.list.setupForms(formCategories);
                        }
                     )
                  )
            )
            .label(UIKeys.FORMS_CATEGORIES_CONTEXT_ADD_CATEGORY);
         if (form != null) {
            menu.action(Icons.COPY, UIKeys.FORMS_CATEGORIES_CONTEXT_COPY_FORM, () -> Window.setClipboard(FormUtils.toData(form)));
            menu.action(
               Icons.COPY,
               UIKeys.FORMS_CATEGORIES_CONTEXT_COPY_TO_CATEGORY,
               () -> this.getContext()
                     .replaceContextMenu(
                        m -> this.addCategoryTargets(m, userForms, UIKeys.FORMS_CATEGORIES_CONTEXT_COPY_TO, to -> to.addForm(FormUtils.copy(form)))
                     )
            );
            if (this.category.canModify(form)) {
               menu.action(
                  Icons.MOVE_TO,
                  UIKeys.FORMS_CATEGORIES_CONTEXT_MOVE_TO_CATEGORY,
                  () -> this.getContext().replaceContextMenu(m -> this.addCategoryTargets(m, userForms, UIKeys.FORMS_CATEGORIES_CONTEXT_MOVE_TO, to -> {
                           this.category.removeForm(form);
                           to.addForm(form);
                           this.list.reconcile();
                        }))
               );
            }

            menu.action(Icons.COPY, UIKeys.FORMS_CATEGORIES_CONTEXT_COPY_COMMAND, () -> {
               MapType data = FormUtils.toData(form);
               DataStringifier stringifier = new DataStringifier();
               String name = class_310.method_1551().field_1724.method_7334().getName();
               stringifier.jsonLike();
               stringifier.indent = "";
               Window.setClipboard("/bbs morph " + name + " " + stringifier.toString(data));
            });
            Collection<class_640> playerList = class_310.method_1551().method_1562().method_2880();
            if (playerList.size() > 1) {
               menu.action(
                  Icons.ARROW_RIGHT,
                  UIKeys.FORMS_CATEGORIES_CONTEXT_SHARE_FORM,
                  () -> this.getContext()
                        .replaceContextMenu(
                           newMenu -> {
                              for (class_640 entry : playerList) {
                                 if (!entry.method_2966().getId().equals(class_310.method_1551().field_1724.method_7334().getId())) {
                                    newMenu.action(
                                       Icons.ARROW_RIGHT,
                                       IKey.constant(entry.method_2966().getName()),
                                       () -> ClientNetwork.sendSharedForm(form, entry.method_2966().getId())
                                    );
                                 }
                              }
                           }
                        )
               );
            }
         }
      }
   }

   private void openModelEditorAction(ContextMenuManager menu, ModelForm form) {
      UIMorphingPanel morphing = this.getParent(UIMorphingPanel.class);
      String model = form.model.get();
      if (morphing != null && !model.isEmpty()) {
         menu.action(Icons.POSE, UIKeys.FORMS_CATEGORIES_CONTEXT_OPEN_MODEL_EDITOR, () -> {
            UIDashboard dashboard = morphing.dashboard;
            UIModelEditorPanel panel = dashboard.getPanel(UIModelEditorPanel.class);
            dashboard.setPanel(panel);
            panel.pickData(model);
         });
      }
   }

   private void buildGroupContextMenu(ContextMenuManager menu, UserFormSection userForms) {
      String count = String.valueOf(this.selection.size());
      menu.action(
         Icons.COPY,
         UIKeys.FORMS_CATEGORIES_CONTEXT_COPY_SELECTED.format(count),
         () -> this.getContext()
               .replaceContextMenu(
                  m -> this.addCategoryTargets(m, userForms, UIKeys.FORMS_CATEGORIES_CONTEXT_COPY_TO, to -> this.list.copySelectionTo(to, false))
               )
      );
      if (this.list.canModifySelection()) {
         menu.action(
            Icons.MOVE_TO,
            UIKeys.FORMS_CATEGORIES_CONTEXT_MOVE_SELECTED.format(count),
            () -> this.getContext()
                  .replaceContextMenu(
                     m -> this.addCategoryTargets(m, userForms, UIKeys.FORMS_CATEGORIES_CONTEXT_MOVE_TO, to -> this.list.copySelectionTo(to, true))
                  )
         );
         menu.icon(MenuVerb.REMOVE, this.list::removeSelection).label(UIKeys.FORMS_CATEGORIES_CONTEXT_REMOVE_SELECTED.format(count));
      }
   }

   private void addCategoryTargets(ContextMenuManager menu, UserFormSection userForms, IKey label, Consumer<FormCategory> action) {
      for (UserFormCategory formCategory : userForms.categories) {
         if (formCategory != this.category) {
            menu.action(Icons.ADD, label.format(formCategory.getProcessedTitle()), () -> action.accept(formCategory));
         }
      }
   }

   public void search(String search) {
      this.search = search.toLowerCase();
   }

   public List<Form> getForms() {
      if (this.viewMod != this.category.getModCount() || !this.search.equals(this.viewSearch)) {
         this.view.clear();

         for (Form form : this.category.getForms()) {
            if (this.search.isEmpty() || form.getFormId().toLowerCase().contains(this.search) || form.getDisplayName().toLowerCase().contains(this.search)) {
               this.view.add(form);
            }
         }

         this.viewMod = this.category.getModCount();
         this.viewSearch = this.search;
      }

      return this.view;
   }

   @Override
   protected List<Form> visible() {
      return this.getForms();
   }

   private boolean isHiddenBySearch() {
      return !this.search.isEmpty() && this.getForms().isEmpty();
   }

   @Override
   protected boolean isExpanded() {
      return this.category.visible.get();
   }

   @Override
   protected int contentSize() {
      return this.isHiddenBySearch() ? 0 : super.contentSize();
   }

   @Override
   protected Object scope() {
      return this.category;
   }

   public int getFormY(Form form) {
      int index = this.selection.indexOf(this.getForms(), form);
      if (index == -1) {
         return -1;
      } else {
         return this.isExpanded() ? this.layout.getY(index) : 0;
      }
   }

   public void toggle() {
      this.category.visible.set(Boolean.valueOf(!this.category.visible.get()));
   }

   public List<Form> getFormsIn(Area area) {
      List<Form> hit = new ArrayList<>();
      if (this.isExpanded() && !this.isHiddenBySearch()) {
         List<Form> forms = this.getForms();

         for (int index : this.layout.getIndicesIn(area)) {
            hit.add(forms.get(index));
         }

         return hit;
      } else {
         return hit;
      }
   }

   public void select(Form form, boolean notify) {
      if (this.list != null) {
         this.list.selectCategory(this, form, notify);
      }

      this.selected = form;
   }

   protected String caption(Form form) {
      return form.getDisplayName();
   }

   protected boolean showsCaption(UIContext context, Form form, int cellWidth) {
      return FormCellRenderer.showsWholeName(context, form, cellWidth);
   }

   protected boolean onOpen(Form form) {
      if (Window.isCtrlPressed()) {
         return false;
      } else {
         this.list.palette.confirm();
         return true;
      }
   }

   @Override
   protected boolean onDelete(List<Form> forms) {
      if (!this.list.canModifySelection()) {
         return false;
      } else {
         this.list.removeSelection();
         return true;
      }
   }

   @Override
   public boolean subMouseClicked(UIContext context) {
      if (this.area.isInside(context) && !this.isHiddenBySearch()) {
         int x = this.contentX(context);
         int y = this.contentY(context);
         int button = context.mouseButton;
         if (this.layout.isHeader(y)) {
            this.contextForm = null;
            if (button != 0) {
               return false;
            } else {
               this.list.pressHeader(this, context);
               return true;
            }
         } else if (button == 1) {
            int index = this.indexAt(x, y);
            this.contextForm = index == -1 ? null : this.visible().get(index);
            return false;
         } else {
            return super.subMouseClicked(context);
         }
      } else {
         return false;
      }
   }

   @Override
   protected boolean pressItem(int index, UIContext context) {
      if (Window.isShiftPressed()) {
         this.list.pressMarquee(this, this.visible().get(index), context);
         return true;
      } else {
         return super.pressItem(index, context);
      }
   }

   @Override
   protected boolean pressEmpty(UIContext context) {
      if (Window.isShiftPressed()) {
         this.list.pressMarquee(this, null, context);
         return true;
      } else {
         this.selection.clear();
         this.fireCallback();
         return true;
      }
   }

   protected void applySelectionOnClick(Form form, int index) {
      super.applySelectionOnClick(form, index);
      if (!Window.isCtrlPressed()) {
         this.select(form, true);
      }
   }

   protected List<Form> dragPayload(Form form) {
      return (List<Form>)(this.selection.contains(form) ? new ArrayList<>(this.selection.getItems()) : Collections.singletonList(form));
   }

   @Override
   public boolean subMouseReleased(UIContext context) {
      if (this.list.getPressedHeader() == this
         && !this.list.categoryDrag.isActive()
         && this.area.isInside(context)
         && this.layout.isHeader(this.contentY(context))) {
         this.toggle();
      }

      return super.subMouseReleased(context);
   }

   @Override
   protected void scrollIntoView(int index) {
      if (index >= 0 && index < this.layout.getCount()) {
         UIScrollView forms = this.list.forms;
         int y = this.area.y - forms.area.y + this.layout.getY(index);
         forms.scroll.scrollIntoView(y, this.layout.getCellHeight() + this.layout.getGap(), this.layout.getGap());
      }
   }

   @Override
   protected void updateDropTarget(boolean inside, int x, int y) {
      if (inside) {
         this.drag.clearTarget();
         this.reportDropTarget(x, y);
      } else if (this.drag.getTarget() == this) {
         this.drag.clearTarget();
      }
   }

   @Override
   protected void reportDropTarget(int x, int y) {
      if (this.category.canModify(null)) {
         super.reportDropTarget(x, y);
      }
   }

   @Override
   protected void reorder(List<Form> forms, int insertion) {
      this.list.dropForms(this, insertion, forms);
   }

   @Override
   protected void onDrop(Object target, List<Form> forms) {
      if (target instanceof UIFormCategory category) {
         this.list.dropForms(category, this.drag.getInsertion(), forms);
      }
   }

   private void reportCategoryDropTarget(UIContext context) {
      ItemDrag<UserFormCategory> drag = this.list.categoryDrag;
      if (drag.isActive() && this.area.isInside(context) && this.category instanceof UserFormCategory user && !drag.isDragging(user)) {
         drag.setTarget(this, this.contentY(context) < this.area.h / 2 ? 0 : 1);
      }
   }

   @Override
   public void render(UIContext context) {
      if (this.isHiddenBySearch()) {
         this.relayout();
      } else {
         super.render(context);
         if (this.hoverHeader) {
            context.requestCursor(221188);
         }
      }
   }

   @Override
   protected void updateHover(UIContext context) {
      if (this.list.categoryDrag.isActive()) {
         this.hoverIndex = -1;
         this.hoverHeader = false;
      } else {
         super.updateHover(context);
         boolean inside = this.area.isInside(context) && !this.drag.isActive() && !context.hasContextMenu();
         this.hoverHeader = inside && this.layout.isHeader(this.contentY(context));
      }
   }

   @Override
   protected Area visibleWindow() {
      UIScrollView forms = this.list.forms;
      this.window.set(forms.area.x, forms.area.y + (int)forms.scroll.getScroll(), forms.area.w, forms.area.h);
      return this.window;
   }

   @Override
   protected void renderContent(UIContext context) {
      this.updateHover(context);
      this.reportCategoryDropTarget(context);
      this.renderHeader(context);
      if (this.isExpanded()) {
         this.renderCells(context);
      }

      if (this.list.categoryDrag.isTarget(this)) {
         this.renderCategoryDropTarget(context);
      }
   }

   private void renderHeader(UIContext context) {
      Batcher2D batcher;
      FontRenderer font;
      int x;
      int y;
      int ex;
      int ey;
      boolean expanded;
      boolean var10000;
      label31: {
         batcher = context.batcher;
         font = batcher.getFont();
         x = this.area.x;
         y = this.area.y;
         ex = this.area.ex();
         ey = y + 20;
         expanded = this.isExpanded();
         if (this.category instanceof UserFormCategory user && this.list.categoryDrag.isDragging(user)) {
            var10000 = true;
            break label31;
         }

         var10000 = false;
      }

      boolean dragged = var10000;
      batcher.box((float)x, (float)y, (float)ex, (float)ey, BBSSettings.color(BBSSettings.chromeSurface(), -2013265920));
      RowStyle.row(batcher, x, y, this.area.w, 20, 0, false, this.hoverHeader, this.selected != null);
      boolean lit = this.hoverHeader || this.selected != null;
      int textColor = dragged ? RowStyle.textColor(lit, -7829368) : RowStyle.textColor(lit);
      int my = y + 10;
      int ix = x + 4;
      int textX = x + UIList.iconRowTextX(4);
      UISection.renderArrow(context, (float)ix + 5.0F, (float)my, expanded, RowStyle.iconColor(lit));
      batcher.icon(this.category.icon, RowStyle.iconColor(lit), (float)(ix + 10) + 8.0F, (float)my, 0.5F, 0.5F);
      String title = this.category.getProcessedTitle();
      String count = String.valueOf(this.category.getForms().size());
      int textY = y + (20 - font.getHeight()) / 2 + 1;
      batcher.textShadow(title, (float)textX, (float)textY, textColor);
      batcher.text(count, (float)(textX + font.getWidth(title) + 6), (float)textY, -7829368);
   }

   protected void renderCell(UIContext context, Form form, int x, int y, int w, int h, CellState state) {
      state.selected = form == this.selected;
      FormCellRenderer.render(context, form, x, y, w, h, state);
   }

   @Override
   protected void renderInsertion(UIContext context, int insertion) {
      context.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), 570425344 | BBSSettings.primaryColor.get());
      super.renderInsertion(context, insertion);
   }

   private void renderCategoryDropTarget(UIContext context) {
      Batcher2D batcher = context.batcher;
      int primary = BBSSettings.primaryColor.get();
      int y = this.list.categoryDrag.getInsertion() == 0 ? this.area.y : this.area.ey() - 2;
      batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), 570425344 | primary);
      batcher.box((float)this.area.x, (float)y, (float)this.area.ex(), (float)(y + 2), 0xFF000000 | primary);
   }
}

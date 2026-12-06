package mchorse.bbs_mod.ui.forms.editors.panels;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.forms.editors.UIFormEditor;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;
import mchorse.bbs_mod.ui.framework.elements.UISection;
import mchorse.bbs_mod.ui.framework.elements.utils.UISplitter;
import mchorse.bbs_mod.ui.utils.BoneSelection;
import mchorse.bbs_mod.ui.utils.IBoneSelectionHost;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.bones.UIBonePicker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class UIFormPanel<T extends Form> extends UIElement {
   private static final float DEFAULT_OPTIONS_WIDTH = 0.2F;
   private static final Map<String, Boolean> sectionFolds = new HashMap<>();
   protected UIForm editor;
   protected T form;
   public UIScrollView options;
   public UISplitter draggable;
   private final BoneSelection detachedSelection = new BoneSelection();

   public UIFormPanel(UIForm editor) {
      this.editor = editor;
      this.draggable = UISplitter.fraction("form_panel." + this.getClass().getSimpleName(), this.getDefaultOptionsWidth(), 0.0F, 0.5F);
      this.draggable.measure(this, this::getParent).fromEnd().onChange(() -> {
         this.options.w(this.draggable.getValue()).resize();
         this.draggable.resize();
      });
      this.options = UI.scrollView(3, 6);
      this.options.scroll.cancelScrolling();
      this.options.relative(this).x(1.0F).w(this.draggable.getValue()).minW(120).h(1.0F).anchorX(1.0F);
      this.draggable.relative(this.options).x(0.0F).y(0.5F).w(6).h(40).anchor(0.5F, 0.5F);
      this.add(new IUIElement[]{this.options, this.draggable});
   }

   protected float getDefaultOptionsWidth() {
      return 0.2F;
   }

   protected UISection section(IKey title, String id, boolean defaultExpanded) {
      return new UISection(title).remember(sectionFolds, id, defaultExpanded);
   }

   public void startEdit(T form) {
      this.form = form;
   }

   public void finishEdit() {
   }

   public void pickBone(String bone) {
   }

   public boolean pickBoneInList(String bone) {
      return false;
   }

   protected BoneSelection boneSelection() {
      IBoneSelectionHost host = this.getAncestor(IBoneSelectionHost.class);
      return host == null ? this.detachedSelection : host.getBoneSelection();
   }

   protected UIBonePicker.Viewport viewportBonePicking() {
      return new UIBonePicker.Viewport() {
         @Override
         public void startPicking(Consumer<String> callback) {
            UIFormEditor formEditor = UIFormPanel.this.getParent(UIFormEditor.class);
            if (formEditor == null) {
               callback.accept(null);
            } else {
               formEditor.startBonePicking(pair -> callback.accept(pair != null && pair.a == UIFormPanel.this.form ? pair.b : null));
            }
         }

         @Override
         public void stopPicking() {
            UIFormEditor formEditor = UIFormPanel.this.getParent(UIFormEditor.class);
            if (formEditor != null) {
               formEditor.stopBonePicking();
            }
         }
      };
   }
}

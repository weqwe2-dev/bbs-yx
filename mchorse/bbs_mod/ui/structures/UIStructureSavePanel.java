package mchorse.bbs_mod.ui.structures;

import java.util.Locale;
import java.util.function.BiConsumer;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.forms.forms.StructureForm;
import mchorse.bbs_mod.forms.structure.StructureManager;
import mchorse.bbs_mod.forms.structure.StructurePreview;
import mchorse.bbs_mod.forms.structure.StructureRenderData;
import mchorse.bbs_mod.forms.structure.StructureSelection;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.forms.editors.utils.UIFormRenderer;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.events.UITrackpadDragEndEvent;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.Batcher2D;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.utils.UI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2382;

@Environment(EnvType.CLIENT)
public class UIStructureSavePanel extends UIOverlayPanel {
   private static final int SIDE = 200;
   private static final int PAD = 10;
   public UIFormRenderer renderer;
   public UITextbox name;
   public UITrackpad ax;
   public UITrackpad ay;
   public UITrackpad az;
   public UITrackpad bx;
   public UITrackpad by;
   public UITrackpad bz;
   public UIToggle recent;
   public UIButton save;
   public UILabel hint;
   private final UIElement column;
   private final StructureForm form = new StructureForm();
   private final BiConsumer<String, Boolean> callback;
   private boolean tooBig;
   private boolean filling;

   public UIStructureSavePanel(String name, BiConsumer<String, Boolean> callback) {
      super(UIKeys.STRUCTURE_WAND_SAVE_TITLE);
      this.callback = callback;
      this.renderer = new UIFormRenderer();
      this.renderer.form = this.form;
      this.renderer.setRotation(-35.0F, 22.0F);
      this.name = new UITextbox(100, t -> this.updateHint());
      this.name.placeholder(UIKeys.STRUCTURE_WAND_SAVE_NAME);
      this.name.setText(name);
      this.hint = new UILabel(IKey.EMPTY, -5592406);
      this.hint.h(this.getFont().getHeight());
      this.ax = this.corner(5223679);
      this.ay = this.corner(5223679);
      this.az = this.corner(5223679);
      this.bx = this.corner(16756810);
      this.by = this.corner(16756810);
      this.bz = this.corner(16756810);
      this.recent = new UIToggle(UIKeys.STRUCTURE_WAND_SAVE_RECENT, true, null);
      this.save = new UIButton(UIKeys.GENERAL_SAVE, bx -> this.save());
      UIElement a = UI.row(this.ax, this.ay, this.az);
      UIElement b = UI.row(this.bx, this.by, this.bz);
      int label = this.getFont().getHeight();
      a.h(16);
      b.h(16);
      this.column = UI.column(
         5,
         this.name,
         this.hint,
         UI.label(UIKeys.STRUCTURE_WAND_CORNER_A, label, 5223679).marginTop(6),
         a,
         UI.label(UIKeys.STRUCTURE_WAND_CORNER_B, label, 16756810).marginTop(6),
         b,
         this.recent.marginTop(6)
      );
      this.renderer.relative(this.content).xy(10, 10).w(1.0F, -230).h(1.0F, -20);
      this.column.relative(this.content).x(1.0F, -10).y(10).w(200).anchorX(1.0F);
      this.save.relative(this.content).x(1.0F, -10).y(1.0F, -10).w(200).anchor(1.0F, 1.0F);
      this.content.add(this.renderer, this.column, this.save);
      this.fill();
      this.updateHint();
      this.rebuildPreview();
   }

   private FontRenderer getFont() {
      return Batcher2D.getDefaultTextRenderer();
   }

   private UITrackpad corner(int color) {
      UITrackpad trackpad = new UITrackpad(v -> this.applyCorners());
      trackpad.integer();
      trackpad.textbox.setColor(color);
      trackpad.getEvents().register(UITrackpadDragEndEvent.class, e -> this.rebuildPreview());
      return trackpad;
   }

   private boolean isDragging() {
      for (UITrackpad trackpad : new UITrackpad[]{this.ax, this.ay, this.az, this.bx, this.by, this.bz}) {
         if (trackpad.isDragging()) {
            return true;
         }
      }

      return false;
   }

   private void fill() {
      class_2338 a = StructureSelection.getA();
      class_2338 b = StructureSelection.getB();
      this.filling = true;
      this.ax.setValue((double)a.method_10263());
      this.ay.setValue((double)a.method_10264());
      this.az.setValue((double)a.method_10260());
      this.bx.setValue((double)b.method_10263());
      this.by.setValue((double)b.method_10264());
      this.bz.setValue((double)b.method_10260());
      this.filling = false;
   }

   private void applyCorners() {
      if (!this.filling) {
         StructureSelection.setA(new class_2338((int)this.ax.getValue(), (int)this.ay.getValue(), (int)this.az.getValue()));
         StructureSelection.setB(new class_2338((int)this.bx.getValue(), (int)this.by.getValue(), (int)this.bz.getValue()));
         if (!this.isDragging()) {
            this.rebuildPreview();
         }
      }
   }

   private void rebuildPreview() {
      class_2338 min = StructureSelection.getMin();
      class_2382 size = StructureSelection.getSize();
      if (min != null) {
         this.tooBig = StructureSelection.getVolume() > 200000L;
         if (this.tooBig) {
            StructureManager.setPreview(null);
            this.form.structure.set("");
         } else {
            String id = StructureManager.nextPreviewId();
            StructureRenderData data = StructurePreview.capture(id, min, size);
            StructureManager.setPreview(data);
            this.form.structure.set(data == null ? "" : id);
            float extent = (float)Math.max(size.method_10263(), Math.max(size.method_10264(), size.method_10260()));
            this.renderer.setPosition(0.0F, (float)size.method_10264() / 2.0F, 0.0F);
            this.renderer.setDistance(Math.max(3.0F, extent * 1.1F + 1.5F));
         }
      }
   }

   private static String sanitize(String name) {
      return name.trim().toLowerCase(Locale.ROOT).replace(' ', '_').replaceAll("[^a-z0-9/._-]", "");
   }

   private static boolean isValid(String path) {
      return !path.isEmpty() && !path.contains("..") && !path.startsWith("/") && !path.endsWith("/");
   }

   private void updateHint() {
      String path = sanitize(this.name.getText());
      boolean ok = isValid(path);
      this.hint.label = ok ? IKey.constant(StructureManager.assetId(path)) : UIKeys.STRUCTURE_WAND_SAVE_INVALID;
      this.hint.color = ok ? -5592406 : 16728153;
   }

   private void save() {
      String name = sanitize(this.name.getText());
      if (!isValid(name)) {
         this.getContext().notifyError(UIKeys.STRUCTURE_WAND_SAVE_INVALID);
         this.getContext().focus(this.name);
      } else {
         this.callback.accept(name, this.recent.getValue());
         this.close();
      }
   }

   @Override
   public void confirm() {
      this.save();
   }

   @Override
   protected void onAdd(UIElement parent) {
      super.onAdd(parent);
      this.name.textbox.moveCursorToEnd();
      parent.getContext().focus(this.name);
   }

   @Override
   public void onClose() {
      StructureManager.setPreview(null);
      super.onClose();
   }

   @Override
   protected void renderBackground(UIContext context) {
      super.renderBackground(context);
      this.renderer.area.render(context.batcher, BBSSettings.chromeSurface());
   }

   @Override
   public void render(UIContext context) {
      super.render(context);
      FontRenderer font = context.batcher.getFont();
      class_2382 size = StructureSelection.getSize();
      if (size != null) {
         String dimensions = size.method_10263() + " × " + size.method_10264() + " × " + size.method_10260();
         String blocks = "   ·   " + UIKeys.STRUCTURE_WAND_BLOCKS.format(String.valueOf(StructureSelection.getVolume())).get();
         int x = this.column.area.x;
         int y = this.recent.area.ey() + 10;
         context.batcher.textShadow(dimensions, (float)x, (float)y, -1);
         context.batcher.textShadow(blocks, (float)(x + font.getWidth(dimensions)), (float)y, -5592406);
      }

      if (this.tooBig) {
         String label = UIKeys.STRUCTURE_WAND_SAVE_TOO_BIG.get();
         context.batcher
            .textShadow(
               label, (float)this.renderer.area.mx() - (float)font.getWidth(label) / 2.0F, (float)(this.renderer.area.ey() - 6 - font.getHeight()), -5592406
            );
      }
   }
}

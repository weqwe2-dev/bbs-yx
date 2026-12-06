package mchorse.bbs_mod.ui.film.replays;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;
import mchorse.bbs_mod.film.Film;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.ReplayKeyframes;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIPanelBase;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.framework.elements.input.list.UILabelList;
import mchorse.bbs_mod.ui.framework.elements.input.list.UIStringList;
import mchorse.bbs_mod.ui.framework.elements.input.text.UITextbox;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIConfirmOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.utils.RowStyle;
import mchorse.bbs_mod.ui.framework.elements.utils.UILabel;
import mchorse.bbs_mod.ui.framework.elements.utils.UIText;
import mchorse.bbs_mod.ui.utils.Label;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.Direction;
import mchorse.bbs_mod.utils.RayTracing;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public class UIProcessReplaysPanel extends UIConfirmOverlayPanel {
   private static final UIProcessReplaysPanel.ProcessReplaysState PROCESS_STATE = new UIProcessReplaysPanel.ProcessReplaysState();
   private final UIFilmPanel filmPanel;
   private final List<Replay> replays;
   private final UIStringList properties = new UIStringList(null) {
      protected void renderElementPart(UIContext context, String element, int i, int x, int y, boolean hover, boolean selected) {
         int h = this.scroll.scrollItemSize;
         int color = UIReplaysEditor.getColor(element);
         Icon icon = UIReplaysEditor.getIcon(element);
         RowStyle.swatch(context.batcher, x, y, h, color);
         context.batcher.icon(icon, RowStyle.iconColor(hover || selected), (float)(x + 2), (float)y + (float)h / 2.0F, 0.0F, 0.5F);
         context.batcher
            .textShadow(
               this.elementToString(context, i, element),
               (float)(x + 24),
               (float)(y + (h - context.batcher.getFont().getHeight()) / 2),
               RowStyle.textColor(hover || selected)
            );
      }
   };
   private final UIPanelBase<UIElement> modes = new UIPanelBase<>(Direction.TOP);
   private final UIProcessReplaysPanel.UINormalProcessView normal = new UIProcessReplaysPanel.UINormalProcessView();
   private final UIProcessReplaysPanel.UIAdvancedProcessView advanced = new UIProcessReplaysPanel.UIAdvancedProcessView();

   public UIProcessReplaysPanel(UIFilmPanel filmPanel, List<Replay> replays) {
      super(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_TITLE, IKey.EMPTY, null);
      this.filmPanel = filmPanel;
      this.replays = replays;
      this.message.setVisible(false);
      this.properties.scroll.scrollItemSize = 16;

      for (String id : collectProcessChannelIds(replays.get(0))) {
         this.properties.add(id);
      }

      this.properties.background().multi();
      this.properties.update();
      if (!PROCESS_STATE.properties.isEmpty()) {
         this.properties.setCurrentScroll(PROCESS_STATE.properties.get(0));
      }

      for (String property : PROCESS_STATE.properties) {
         this.properties.addIndex(this.properties.getList().indexOf(property));
      }

      this.modes.registerPanel(this.normal, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_MODE_NORMAL, Icons.SHAPES);
      this.modes.registerPanel(this.advanced, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_MODE_ADVANCED, Icons.CODE);
      this.modes.setPanel((UIElement)(PROCESS_STATE.advanced ? this.advanced : this.normal));
      UIElement body = new UIElement();
      body.relative(this.content).xy(6, 6).w(1.0F, -12).h(1.0F, -40);
      this.modes.relative(body).x(0).y(0).w(1.0F, -126).h(1.0F);
      this.properties.relative(body).x(1.0F, -120).y(20).w(120).h(1.0F, -20);
      this.confirm.w(1.0F, -10);
      this.content.add(body);
      body.add(this.modes, this.properties);
   }

   private static List<String> collectProcessChannelIds(Replay replay) {
      ArrayList<String> out = new ArrayList<>();
      HashSet<String> added = new HashSet<>();

      for (String id : ReplayKeyframes.CURATED_CHANNELS) {
         BaseValue baseValue = replay.keyframes.get(id);
         if (baseValue instanceof KeyframeChannel) {
            KeyframeChannel<?> channel = (KeyframeChannel<?>)baseValue;
            if (KeyframeFactories.isNumeric(channel.getFactory())) {
               out.add(id);
               added.add(id);
            }
         }
      }

      for (KeyframeChannel<?> channel : replay.keyframes.getChannels()) {
         if (KeyframeFactories.isNumeric(channel.getFactory()) && !added.contains(channel.getId())) {
            out.add(channel.getId());
         }
      }

      return out;
   }

   @Override
   public void confirm() {
      if (this.apply()) {
         super.confirm();
      }
   }

   private boolean apply() {
      UIContext context = this.getContext();
      if (context == null) {
         return false;
      } else {
         List<String> selectedProperties = new ArrayList<>(this.properties.getCurrent());
         List<ReplayBatchProcessor.VisibleReplay> visible = this.collectVisibleReplays();
         if (visible.isEmpty()) {
            return false;
         } else {
            boolean isAdvanced = this.modes.view == this.advanced;
            PROCESS_STATE.advanced = isAdvanced;
            if (isAdvanced) {
               if (selectedProperties.isEmpty()) {
                  context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_NO_CHANNELS);
                  return false;
               }

               PROCESS_STATE.properties = new ArrayList<>(selectedProperties);
               if (!this.applyAdvanced(context, visible, selectedProperties)) {
                  return false;
               }
            } else {
               UIProcessReplaysPanel.NormalOperation operation = this.normal.getSelectedOperation();
               if (operation == null) {
                  operation = UIProcessReplaysPanel.NormalOperation.RANDOM;
               }

               if (operation != UIProcessReplaysPanel.NormalOperation.LOOK_AT && selectedProperties.isEmpty()) {
                  context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_NO_CHANNELS);
                  return false;
               }

               if (operation == UIProcessReplaysPanel.NormalOperation.FIT_HEIGHT && !selectedProperties.contains("y")) {
                  context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_NEED_Y_CHANNEL);
                  return false;
               }

               PROCESS_STATE.properties = new ArrayList<>(selectedProperties);
               if (!this.applyNormal(context, visible, selectedProperties)) {
                  return false;
               }
            }

            this.filmPanel.getController().createEntities();
            this.filmPanel.replayEditor.updateChannelsList();
            return true;
         }
      }
   }

   private List<ReplayBatchProcessor.VisibleReplay> collectVisibleReplays() {
      List<Replay> all = this.filmPanel.getData().replays.getList();
      int min = Integer.MAX_VALUE;

      for (Replay replay : this.replays) {
         int index = CollectionUtils.getIndex(all, replay);
         if (index >= 0) {
            min = Math.min(min, index);
         }
      }

      if (min == Integer.MAX_VALUE) {
         return new ArrayList<>();
      } else {
         List<ReplayBatchProcessor.VisibleReplay> out = new ArrayList<>();

         for (Replay replayx : this.replays) {
            int index = CollectionUtils.getIndex(all, replayx);
            if (index >= 0) {
               out.add(new ReplayBatchProcessor.VisibleReplay(replayx, index, index - min));
            }
         }

         return out;
      }
   }

   private boolean applyAdvanced(UIContext context, List<ReplayBatchProcessor.VisibleReplay> selected, List<String> selectedProperties) {
      String expressionText = this.advanced.expression.getText();
      ReplayBatchProcessor.Error error = ReplayBatchProcessor.applyAdvanced(selected, selectedProperties, expressionText);
      if (error == ReplayBatchProcessor.Error.INVALID_EXPRESSION) {
         context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_INVALID_EXPRESSION);
         return false;
      } else {
         return error == null;
      }
   }

   private boolean applyNormal(UIContext context, List<ReplayBatchProcessor.VisibleReplay> selected, List<String> selectedProperties) {
      UIProcessReplaysPanel.NormalOperation operation = this.normal.getSelectedOperation();
      if (operation == null) {
         operation = UIProcessReplaysPanel.NormalOperation.RANDOM;
      }

      PROCESS_STATE.operation = operation;
      if (operation == UIProcessReplaysPanel.NormalOperation.RANDOM) {
         PROCESS_STATE.randomMin = this.normal.randomMin.getValue();
         PROCESS_STATE.randomMax = this.normal.randomMax.getValue();
      } else if (operation == UIProcessReplaysPanel.NormalOperation.LINE) {
         PROCESS_STATE.lineOffset = this.normal.lineOffset.getValue();
      } else if (operation == UIProcessReplaysPanel.NormalOperation.SQUARE
         || operation == UIProcessReplaysPanel.NormalOperation.SQUARE_OUTLINE
         || operation == UIProcessReplaysPanel.NormalOperation.CUBE
         || operation == UIProcessReplaysPanel.NormalOperation.CIRCLE
         || operation == UIProcessReplaysPanel.NormalOperation.CIRCLE_OUTLINE
         || operation == UIProcessReplaysPanel.NormalOperation.SPHERE) {
         PROCESS_STATE.size = this.normal.size.getValue();
      } else if (operation == UIProcessReplaysPanel.NormalOperation.SHIFT) {
         PROCESS_STATE.shift = this.normal.shift.getValue();
      }

      ReplayBatchProcessor.NormalParams params = new ReplayBatchProcessor.NormalParams();
      params.randomMin = PROCESS_STATE.randomMin;
      params.randomMax = PROCESS_STATE.randomMax;
      params.lineOffset = PROCESS_STATE.lineOffset;
      params.size = PROCESS_STATE.size;
      params.shift = PROCESS_STATE.shift;
      params.fill = PROCESS_STATE.fill;
      params.lookAtTarget = this.resolveLookAtTargetReplay();
      params.groundProvider = operation == UIProcessReplaysPanel.NormalOperation.FIT_HEIGHT ? this.createGroundProvider() : null;
      ReplayBatchProcessor.Error error = ReplayBatchProcessor.applyNormal(selected, selectedProperties, operation.op, params);
      if (error == ReplayBatchProcessor.Error.NEED_TWO_CHANNELS) {
         context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_NEED_TWO_CHANNELS);
         return false;
      } else if (error == ReplayBatchProcessor.Error.NEED_THREE_CHANNELS) {
         context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_NEED_THREE_CHANNELS);
         return false;
      } else if (error == ReplayBatchProcessor.Error.NEED_Y_CHANNEL) {
         context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_NEED_Y_CHANNEL);
         return false;
      } else if (error == ReplayBatchProcessor.Error.NEED_TARGET) {
         context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_NO_TARGET);
         return false;
      } else if (error == ReplayBatchProcessor.Error.NO_WORLD) {
         context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_NO_WORLD);
         return false;
      } else if (error == ReplayBatchProcessor.Error.NEED_POSITION_CHANNELS) {
         context.notifyError(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_ERROR_NEED_THREE_CHANNELS);
         return false;
      } else {
         return error == null;
      }
   }

   private ReplayBatchProcessor.GroundProvider createGroundProvider() {
      class_310 mc = class_310.method_1551();
      class_1937 world = mc.field_1687;
      if (world == null) {
         return null;
      } else {
         HashMap<Long, Double> cache = new HashMap<>();
         return (x, z) -> {
            int bx = (int)Math.floor(x);
            int bz = (int)Math.floor(z);
            long key = (long)bx << 32 ^ (long)bz & 4294967295L;
            Double cached = cache.get(key);
            if (cached != null) {
               return cached;
            } else {
               double top = (double)(world.method_31600() + 5);
               class_243 pos = new class_243(x, top, z);
               class_3965 result = RayTracing.rayTrace(world, pos, new class_243(0.0, -1.0, 0.0), top - (double)world.method_31607() + 5.0);
               double y = Double.NaN;
               if (result != null && result.method_17783() != class_240.field_1333) {
                  y = result.method_17784().field_1351;
               }

               cache.put(key, y);
               return y;
            }
         };
      }
   }

   private Replay resolveLookAtTargetReplay() {
      if (PROCESS_STATE.operation != UIProcessReplaysPanel.NormalOperation.LOOK_AT) {
         return null;
      } else {
         Film film = this.filmPanel.getData();
         if (film == null) {
            return null;
         } else {
            List<Replay> replays = film.replays.getList();
            int index = PROCESS_STATE.lookAtTarget;
            return index >= 0 && index < replays.size() ? replays.get(index) : null;
         }
      }
   }

   @Environment(EnvType.CLIENT)
   private static enum NormalOperation {
      RANDOM(
         ReplayBatchProcessor.Operation.RANDOM,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_RANDOM,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_RANDOM,
         Icons.SIX_STAR
      ),
      LINE(ReplayBatchProcessor.Operation.LINE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_LINE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_LINE, Icons.LINE),
      SQUARE(
         ReplayBatchProcessor.Operation.SQUARE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_SQUARE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_SHAPES, Icons.SQUARE
      ),
      SQUARE_OUTLINE(
         ReplayBatchProcessor.Operation.SQUARE_OUTLINE,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_SQUARE_OUTLINE,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_SHAPES,
         Icons.OUTLINE
      ),
      CUBE(ReplayBatchProcessor.Operation.CUBE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_CUBE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_CUBE, Icons.BLOCK),
      CIRCLE(
         ReplayBatchProcessor.Operation.CIRCLE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_CIRCLE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_SHAPES, Icons.CIRCLE
      ),
      CIRCLE_OUTLINE(
         ReplayBatchProcessor.Operation.CIRCLE_OUTLINE,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_CIRCLE_OUTLINE,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_SHAPES,
         Icons.OUTLINE_SPHERE
      ),
      SPHERE(
         ReplayBatchProcessor.Operation.SPHERE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_SPHERE, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_SPHERE, Icons.SPHERE
      ),
      FIT_HEIGHT(
         ReplayBatchProcessor.Operation.FIT_HEIGHT,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_FIT_HEIGHT,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_FIT_HEIGHT,
         Icons.ARROW_DOWN
      ),
      LOOK_AT(
         ReplayBatchProcessor.Operation.LOOK_AT,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_LOOK_AT,
         UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_LOOK_AT,
         Icons.LOOKING
      ),
      SHIFT(
         ReplayBatchProcessor.Operation.SHIFT, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_OP_SHIFT, UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_HINT_SHIFT, Icons.SHIFT_TO
      );

      public final ReplayBatchProcessor.Operation op;
      public final IKey title;
      public final IKey hint;
      public final Icon icon;

      private NormalOperation(ReplayBatchProcessor.Operation op, IKey title, IKey hint, Icon icon) {
         this.op = op;
         this.title = title;
         this.hint = hint;
         this.icon = icon;
      }
   }

   @Environment(EnvType.CLIENT)
   private static class ProcessReplaysState {
      public String expression = "v";
      public List<String> properties = new ArrayList<>(List.of("x"));
      public boolean advanced;
      public boolean fill = false;
      public int lookAtTarget = -1;
      public UIProcessReplaysPanel.NormalOperation operation = UIProcessReplaysPanel.NormalOperation.RANDOM;
      public double randomMin = -1.0;
      public double randomMax = 1.0;
      public double lineOffset = 1.0;
      public double size = 3.0;
      public double shift = 1.0;
   }

   @Environment(EnvType.CLIENT)
   private class UIAdvancedProcessView extends UIElement {
      private final UITextbox expression = new UITextbox(t -> UIProcessReplaysPanel.PROCESS_STATE.expression = t);
      private final UIText description = new UIText(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_DESCRIPTION).padding(0, 0);

      public UIAdvancedProcessView() {
         this.expression.setText(UIProcessReplaysPanel.PROCESS_STATE.expression);
         this.expression.tooltip(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_EXPRESSION_TOOLTIP);
         this.expression.relative(this).xy(0, 0).w(1.0F).h(20);
         this.description.relative(this.expression).y(1.0F, 6).w(1.0F);
         this.add(new IUIElement[]{this.expression, this.description});
      }
   }

   @Environment(EnvType.CLIENT)
   private class UINormalProcessView extends UIElement {
      private final UILabelList<UIProcessReplaysPanel.NormalOperation> operations;
      private final UITrackpad randomMin;
      private final UITrackpad randomMax;
      private final UITrackpad lineOffset;
      private final UITrackpad size;
      private final UITrackpad shift;
      private final UIToggle fill;
      private final UIButton lookAtTarget;
      private final UIElement params = new UIElement();
      private final UIText hint = new UIText(IKey.EMPTY).padding(0, 0).lineHeight(10);

      public UINormalProcessView() {
         this.operations = new UILabelList<UIProcessReplaysPanel.NormalOperation>(l -> this.updateOperation()) {
            protected void renderElementPart(
               UIContext context, Label<UIProcessReplaysPanel.NormalOperation> element, int i, int x, int y, boolean hover, boolean selected
            ) {
               int h = this.scroll.scrollItemSize;
               Icon icon = element.value.icon;
               context.batcher.icon(icon, RowStyle.iconColor(hover || selected), (float)(x + 3), (float)y + (float)(h - 16) / 2.0F);
               context.batcher
                  .textShadow(
                     element.title.get(), (float)(x + 22), (float)(y + (h - context.batcher.getFont().getHeight()) / 2), RowStyle.textColor(hover || selected)
                  );
            }
         };
         this.operations.background();
         this.operations.scroll.scrollItemSize = 16;

         for (UIProcessReplaysPanel.NormalOperation operation : UIProcessReplaysPanel.NormalOperation.values()) {
            this.operations.add(operation.title, operation);
         }

         this.randomMin = new UITrackpad();
         this.randomMin.limit(-10000.0, 10000.0, false);
         this.randomMin.setValue(UIProcessReplaysPanel.PROCESS_STATE.randomMin);
         this.randomMax = new UITrackpad();
         this.randomMax.limit(-10000.0, 10000.0, false);
         this.randomMax.setValue(UIProcessReplaysPanel.PROCESS_STATE.randomMax);
         this.lineOffset = new UITrackpad();
         this.lineOffset.limit(-10000.0, 10000.0, false);
         this.lineOffset.setValue(UIProcessReplaysPanel.PROCESS_STATE.lineOffset);
         this.size = new UITrackpad();
         this.size.limit(0.0, 10000.0, false);
         this.size.setValue(UIProcessReplaysPanel.PROCESS_STATE.size);
         this.shift = new UITrackpad();
         this.shift.limit(-10000.0, 10000.0, false);
         this.shift.setValue(UIProcessReplaysPanel.PROCESS_STATE.shift);
         this.fill = new UIToggle(
            UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_FILL,
            UIProcessReplaysPanel.PROCESS_STATE.fill,
            b -> UIProcessReplaysPanel.PROCESS_STATE.fill = b.getValue()
         );
         this.fill.tooltip(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_FILL_TOOLTIP);
         this.lookAtTarget = new UIButton(IKey.EMPTY, b -> this.openLookAtTargetMenu());
         this.lookAtTarget.tooltip(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_LOOK_AT_TARGET_TOOLTIP);
         int opsHeight = 16 * UIProcessReplaysPanel.NormalOperation.values().length;
         this.operations.relative(this).xy(0, 0).w(1.0F).h(opsHeight);
         this.params.relative(this.operations).y(1.0F, 6).w(1.0F).h(35);
         this.hint.relative(this.params).y(1.0F, 3).w(1.0F);
         this.add(new IUIElement[]{this.operations, this.params, this.hint});
         this.operations.setCurrentValue(UIProcessReplaysPanel.PROCESS_STATE.operation);
         this.updateOperation();
      }

      private void updateOperation() {
         UIProcessReplaysPanel.NormalOperation operation = null;
         Label<UIProcessReplaysPanel.NormalOperation> operationLabel = this.operations.getCurrentFirst();
         if (operationLabel != null) {
            operation = operationLabel.value;
         }

         this.params.removeAll();
         int rows = 0;
         if (operation == UIProcessReplaysPanel.NormalOperation.RANDOM) {
            UILabel minLabel = this.paramLabel(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_MIN, 36);
            UILabel maxLabel = this.paramLabel(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_MAX, 36);
            UIElement row = UI.row(minLabel, this.randomMin, maxLabel, this.randomMax);
            row.relative(this.params).w(1.0F).h(16).resize();
            this.params.add(row);
            rows = 1;
            this.hint.text(operation.hint);
         } else if (operation == UIProcessReplaysPanel.NormalOperation.LINE) {
            UILabel offsetLabel = this.paramLabel(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_OFFSET, 56);
            UIElement row = UI.row(offsetLabel, this.lineOffset);
            row.relative(this.params).w(1.0F).h(16).resize();
            this.params.add(row);
            rows = 1;
            this.hint.text(operation.hint);
         } else if (operation == UIProcessReplaysPanel.NormalOperation.SQUARE || operation == UIProcessReplaysPanel.NormalOperation.SQUARE_OUTLINE) {
            UILabel sizeLabel = this.paramLabel(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_SIZE, 56);
            UIElement row1 = UI.row(sizeLabel, this.size);
            row1.relative(this.params).w(1.0F).h(16).resize();
            this.params.add(row1);
            rows = 1;
            this.hint.text(operation.hint);
         } else if (operation == UIProcessReplaysPanel.NormalOperation.CUBE || operation == UIProcessReplaysPanel.NormalOperation.SPHERE) {
            UILabel sizeLabel = this.paramLabel(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_SIZE, 56);
            UIElement row = UI.row(sizeLabel, this.size);
            row.relative(this.params).w(1.0F).h(16).resize();
            this.params.add(row);
            rows = 1;
            this.hint.text(operation.hint);
         } else if (operation == UIProcessReplaysPanel.NormalOperation.CIRCLE || operation == UIProcessReplaysPanel.NormalOperation.CIRCLE_OUTLINE) {
            UILabel sizeLabel = this.paramLabel(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_SIZE, 56);
            UIElement row = UI.row(sizeLabel, this.size);
            row.relative(this.params).w(1.0F).h(16).resize();
            this.params.add(row);
            rows = 1;
            this.hint.text(operation.hint);
         } else if (operation == UIProcessReplaysPanel.NormalOperation.FIT_HEIGHT) {
            this.hint.text(operation.hint);
         } else if (operation == UIProcessReplaysPanel.NormalOperation.LOOK_AT) {
            UILabel targetLabel = this.paramLabel(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_LOOK_AT_TARGET, 56);
            this.updateLookAtTargetLabel();
            UIElement row = UI.row(targetLabel, this.lookAtTarget);
            row.relative(this.params).w(1.0F).h(16).resize();
            this.params.add(row);
            rows = 1;
            this.hint.text(operation.hint);
         } else if (operation == UIProcessReplaysPanel.NormalOperation.SHIFT) {
            UILabel shiftLabel = this.paramLabel(UIKeys.SCENE_REPLAYS_CONTEXT_PROCESS_PARAM_SHIFT, 56);
            UIElement row = UI.row(shiftLabel, this.shift);
            row.relative(this.params).w(1.0F).h(16).resize();
            this.params.add(row);
            rows = 1;
            this.hint.text(operation.hint);
         } else {
            this.hint.text(IKey.EMPTY);
         }

         int y = 19;
         boolean showFill = operation == UIProcessReplaysPanel.NormalOperation.CUBE || operation == UIProcessReplaysPanel.NormalOperation.SPHERE;
         if (showFill) {
            this.fill.relative(this.params).x(0).y(y).w(1.0F).h(16);
            this.params.add(this.fill);
            rows++;
         }

         int height = rows <= 0 ? 0 : rows * 16 + (rows - 1) * 3;
         this.params.h(height);
         this.resize();
      }

      private UIProcessReplaysPanel.NormalOperation getSelectedOperation() {
         Label<UIProcessReplaysPanel.NormalOperation> operationLabel = this.operations.getCurrentFirst();
         return operationLabel == null ? null : operationLabel.value;
      }

      private void updateLookAtTargetLabel() {
         Film film = UIProcessReplaysPanel.this.filmPanel.getData();
         if (film == null) {
            this.lookAtTarget.label = IKey.constant("-");
         } else {
            List<Replay> replays = film.replays.getList();
            int index = UIProcessReplaysPanel.PROCESS_STATE.lookAtTarget;
            if (index >= 0 && index < replays.size()) {
               this.lookAtTarget.label = IKey.constant(replays.get(index).getName());
            } else {
               this.lookAtTarget.label = IKey.constant("-");
            }
         }
      }

      private void openLookAtTargetMenu() {
         UIContext context = this.getContext();
         if (context != null) {
            Film film = UIProcessReplaysPanel.this.filmPanel.getData();
            if (film != null) {
               context.replaceContextMenu(manager -> {
                  manager.autoKeys();
                  List<Replay> replays = film.replays.getList();

                  for (int i = 0; i < replays.size(); i++) {
                     int index = i;
                     Replay replay = replays.get(i);
                     manager.action(Icons.FILM, IKey.constant(replay.getName()), () -> {
                        UIProcessReplaysPanel.PROCESS_STATE.lookAtTarget = index;
                        this.updateLookAtTargetLabel();
                     });
                  }
               });
            }
         }
      }

      private UILabel paramLabel(IKey key, int width) {
         UILabel label = UI.label(key, 16);
         label.w(width);
         return label.labelAnchor(0.0F, 0.5F);
      }
   }
}

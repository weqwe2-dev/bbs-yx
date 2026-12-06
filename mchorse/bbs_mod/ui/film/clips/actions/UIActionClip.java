package mchorse.bbs_mod.ui.film.clips.actions;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import mchorse.bbs_mod.actions.types.ActionClip;
import mchorse.bbs_mod.graphics.window.Window;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.clips.UIClip;
import mchorse.bbs_mod.ui.film.utils.UICameraUtils;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.ui.utils.context.ContextMenuManager;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public abstract class UIActionClip<T extends ActionClip> extends UIClip<T> {
   public UITrackpad frequency;

   public UIActionClip(T clip, IUIClipsDelegate editor) {
      super(clip, editor);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.frequency = this.trackpad(this.clip.frequency).limit(0.0);
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(UIKeys.ACTIONS_FREQUENCY, new UIElement[]{this.frequency}));
   }

   @Override
   protected void addEnvelopes() {
   }

   protected void addBlockPositionContext(UITrackpad x, UITrackpad y, UITrackpad z, ValueInt vx, ValueInt vy, ValueInt vz) {
      this.addBlockPositionContext(
         x,
         y,
         z,
         vx::get,
         vy::get,
         vz::get,
         value -> this.editor.editMultiple(vx, v -> v.set(Integer.valueOf(value))),
         value -> this.editor.editMultiple(vy, v -> v.set(Integer.valueOf(value))),
         value -> this.editor.editMultiple(vz, v -> v.set(Integer.valueOf(value)))
      );
   }

   private void addBlockPositionContext(
      UITrackpad x, UITrackpad y, UITrackpad z, IntSupplier getX, IntSupplier getY, IntSupplier getZ, IntConsumer setX, IntConsumer setY, IntConsumer setZ
   ) {
      x.context(menu -> this.populateBlockPositionContext(menu, getX, getY, getZ, setX, setY, setZ));
      y.context(menu -> this.populateBlockPositionContext(menu, getX, getY, getZ, setX, setY, setZ));
      z.context(menu -> this.populateBlockPositionContext(menu, getX, getY, getZ, setX, setY, setZ));
   }

   private void populateBlockPositionContext(
      ContextMenuManager menu, IntSupplier getX, IntSupplier getY, IntSupplier getZ, IntConsumer setX, IntConsumer setY, IntConsumer setZ
   ) {
      menu.action(Icons.COPY, UIKeys.CAMERA_PANELS_CONTEXT_COPY_POINT, 5888320, () -> {
         Map<String, Double> map = new LinkedHashMap<>();
         map.put("X", (double)getX.getAsInt());
         map.put("Y", (double)getY.getAsInt());
         map.put("Z", (double)getZ.getAsInt());
         Window.setClipboard(UICameraUtils.mapToString(map));
      });
      menu.action(Icons.PASTE, UIKeys.CAMERA_PANELS_CONTEXT_PASTE_POINT, () -> {
         Map<String, Double> map = UICameraUtils.stringToMap(Window.getClipboard());
         if (map.containsKey("x") && map.containsKey("y") && map.containsKey("z")) {
            setX.accept(map.get("x").intValue());
            setY.accept(map.get("y").intValue());
            setZ.accept(map.get("z").intValue());
            this.editor.fillData();
         }
      });
      menu.action(Icons.BLOCK, UIKeys.ACTIONS_BLOCK_POSITION_FROM_LOOK, () -> {
         class_310 mc = class_310.method_1551();
         class_239 result = mc == null ? null : mc.field_1765;
         if (result instanceof class_3965 bhr && result.method_17783() == class_240.field_1332) {
            class_2338 pos = bhr.method_17777();
            setX.accept(pos.method_10263());
            setY.accept(pos.method_10264());
            setZ.accept(pos.method_10260());
            this.editor.fillData();
         }
      });
   }
}

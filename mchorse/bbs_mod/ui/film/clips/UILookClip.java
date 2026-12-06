package mchorse.bbs_mod.ui.film.clips;

import mchorse.bbs_mod.camera.Camera;
import mchorse.bbs_mod.camera.clips.modifiers.LookClip;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.film.clips.modules.UIPointModule;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIToggle;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIAnchorKeyframeFactory;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.RayTracing;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public class UILookClip extends UIClip<LookClip> {
   public UIButton selector;
   public UIToggle relative;
   public UIPointModule offset;
   public UIToggle atBlock;
   public UIPointModule block;
   public UIToggle forward;
   public UIElement row;

   public UILookClip(LookClip clip, IUIClipsDelegate editor) {
      super(clip, editor);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.selector = new UIButton(
         UIKeys.CAMERA_PANELS_TARGET_TITLE,
         b -> {
            UIFilmPanel panel = this.getParent(UIFilmPanel.class);
            if (panel != null) {
               UIAnchorKeyframeFactory.displayActors(
                  this.getContext(), panel.getController().getEntities(), this.clip.selector.get(), i -> this.clip.selector.set(i)
               );
            }
         }
      );
      this.selector.tooltip(UIKeys.CAMERA_PANELS_TARGET_TOOLTIP);
      this.block = (UIPointModule)this.bind(new UIPointModule(this.editor, UIKeys.CAMERA_PANELS_BLOCK).contextMenu(), () -> this.block.fill(this.clip.block));
      this.block.context(menu -> {
         menu.action(Icons.VISIBLE, UIKeys.CAMERA_PANELS_CONTEXT_LOOK_COORDS, () -> this.rayTrace(false));
         menu.action(Icons.BLOCK, UIKeys.CAMERA_PANELS_CONTEXT_LOOK_BLOCK, () -> this.rayTrace(true));
      });
      this.offset = (UIPointModule)this.bind(
         new UIPointModule(this.editor, UIKeys.CAMERA_PANELS_OFFSET).contextMenu(), () -> this.offset.fill(this.clip.offset)
      );
      this.relative = this.toggle(UIKeys.CAMERA_PANELS_RELATIVE, this.clip.relative);
      this.relative.tooltip(UIKeys.CAMERA_PANELS_RELATIVE_TOOLTIP);
      this.atBlock = this.toggle(UIKeys.CAMERA_PANELS_AT_BLOCK, this.clip.atBlock);
      this.forward = this.toggle(UIKeys.CAMERA_PANELS_FORWARD, this.clip.forward);
      this.forward.tooltip(UIKeys.CAMERA_PANELS_FORWARD_TOOLTIP);
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(UIKeys.CAMERA_PANELS_TARGET, new UIElement[]{this.selector, this.relative}));
      this.panels.add(this.offset);
      this.panels.add(this.atBlock);
      this.panels.add(this.block);
      this.panels.add(this.forward);
   }

   private void rayTrace(boolean center) {
      Camera camera = this.editor.getCamera();
      class_1937 world = class_310.method_1551().field_1687;
      class_239 result = RayTracing.rayTraceEntity(world, camera, 128.0);
      if (center && result instanceof class_3965 bhr && bhr.method_17783() != class_240.field_1333) {
         class_2338 pos = bhr.method_17777();
         BaseValue.edit(
            this.clip.block, block -> block.get().set((double)pos.method_10263() + 0.5, (double)pos.method_10264() + 0.5, (double)pos.method_10260() + 0.5)
         );
         this.fillData();
         return;
      }

      if (!center && result instanceof class_3966 ehr && ehr.method_17783() != class_240.field_1333) {
         class_243 vec = ehr.method_17784();
         BaseValue.edit(this.clip.block, block -> block.get().set(vec.field_1352, vec.field_1351, vec.field_1350));
         this.fillData();
      }
   }
}

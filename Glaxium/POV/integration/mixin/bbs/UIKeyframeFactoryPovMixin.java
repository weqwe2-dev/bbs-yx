package Glaxium.POV.integration.mixin.bbs;

import Glaxium.POV.actions.bossbar.editor.UIBossBarLookKeyframeFactory;
import Glaxium.POV.actions.chat.editor.UIChatTextKeyframeFactory;
import Glaxium.POV.actions.chat.editor.UIExecutedTextKeyframeFactory;
import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.gui.GuiSlotSchema;
import Glaxium.POV.actions.gui.editor.UIGuiSlotKeyframeFactory;
import Glaxium.POV.hud.editor.UIConstrainedNumericKeyframeFactory;
import Glaxium.POV.hud.editor.UIHotbarItemKeyframeFactory;
import Glaxium.POV.hud.editor.UIHotbarTransformKeyframeFactory;
import Glaxium.POV.replay.PovReplaySettings;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframeSheet;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.UIKeyframes;
import mchorse.bbs_mod.ui.framework.elements.input.keyframes.factories.UIKeyframeFactory;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {UIKeyframeFactory.class},
   remap = false
)
public abstract class UIKeyframeFactoryPovMixin {
   @Inject(
      method = {"createPanel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bbsPov$createLayoutPanel(Keyframe var0, UIKeyframes var1, CallbackInfoReturnable<UIKeyframeFactory> var2) {
      UIKeyframeSheet var3 = null;
      if (var1 != null && var1.getGraph() != null) {
         var3 = var1.getGraph().getSheet(var0);
      }

      if (var3 == null && var1 != null && var1.getDopeSheet() != null) {
         var3 = var1.getDopeSheet().getSheet(var0);
      }

      if (var3 == null && var1 != null && var1.getDopeSheet() != null) {
         for (UIKeyframeSheet var5 : var1.getDopeSheet().getSheets()) {
            if (var5.channel == var0.getParent() || var5.channel != null && var5.channel.getKeyframes().contains(var0)) {
               var3 = var5;
               break;
            }
         }
      }

      if (var3 == null && var1 != null && var1.getGraph() != null) {
         for (UIKeyframeSheet var14 : var1.getGraph().getSheets()) {
            if (var14.channel == var0.getParent() || var14.channel != null && var14.channel.getKeyframes().contains(var0)) {
               var3 = var14;
               break;
            }
         }
      }

      String var13 = null;
      if (var3 != null && var3.id != null) {
         var13 = var3.id;
      } else if (var0.getParent() != null) {
         var13 = var0.getParent().getId();
      }

      if (var0.getValue() instanceof Transform) {
         boolean var15 = var13 != null && (var13.contains("layout") || var13.contains("cursor"))
            || var3 != null && var3.title != null && var3.title.get() != null && var3.title.get().toLowerCase().contains("layout");
         if (var15) {
            var2.setReturnValue(new UIHotbarTransformKeyframeFactory(var0, var1));
            return;
         }
      }

      if (var0.getValue() instanceof class_1799) {
         var2.setReturnValue(new UIHotbarItemKeyframeFactory(var0, var1));
      } else {
         if (var0.getValue() instanceof String var6) {
            if ("bossbar_color".equals(var13) || "color".equals(var13)) {
               var2.setReturnValue(new UIBossBarLookKeyframeFactory(var0, var1, UIBossBarLookKeyframeFactory.Mode.COLOR));
               return;
            }

            if ("bossbar_style".equals(var13) || "style".equals(var13)) {
               var2.setReturnValue(new UIBossBarLookKeyframeFactory(var0, var1, UIBossBarLookKeyframeFactory.Mode.STYLE));
               return;
            }

            if ("executed_text".equals(var13) || "execution_text".equals(var13)) {
               var2.setReturnValue(new UIExecutedTextKeyframeFactory(var0, var1));
               return;
            }

            if ("chat_text".equals(var13)) {
               var2.setReturnValue(new UIChatTextKeyframeFactory(var0, var1));
               return;
            }
         }

         if (var13 != null) {
            if ("crafting_grid".equals(var13) || "inventory_slots".equals(var13) || "hotbar_inventory_slots".equals(var13)) {
               var2.setReturnValue(new UIGuiSlotKeyframeFactory(var0, var1));
            } else if ("gui_slots".equals(var13)) {
               UIFilmPanel var9 = PovReplaySettings.getFilmPanel();
               GuiPovActionClip var10 = null;
               BaseValue var8;
               if (var0.getParent() != null && (var8 = var0.getParent().getParent()) instanceof GuiPovActionClip) {
                  GuiPovActionClip var18;
                  var10 = var18 = (GuiPovActionClip)var8;
               } else {
                  Clip var17;
                  if (var9 != null && var9.cameraEditor != null && (var17 = var9.cameraEditor.getClip()) instanceof GuiPovActionClip) {
                     GuiPovActionClip var11;
                     var10 = var11 = (GuiPovActionClip)var17;
                  }
               }

               if (var10 != null && GuiSlotSchema.get(var10.state.isEmpty() ? "inventory" : var10.state.get(0).getValue()).getGroupedSlots().size() > 9) {
                  var2.setReturnValue(null);
               } else {
                  var2.setReturnValue(new UIGuiSlotKeyframeFactory(var0, var1));
               }
            } else {
               if ("gui_opacity".equals(var13) || "bg_opacity".equals(var13)) {
                  var2.setReturnValue(floatPanel(var0, var1, 0.0F, 1.0F));
               } else if ("selected_slot".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 8));
               } else if ("hotbar_heart_type".equals(var13) || "heart_type".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 4));
               } else if ("hotbar_armor".equals(var13) || "hotbar_hunger".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 20));
               } else if ("hotbar_air".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 300));
               } else if ("hotbar_experience_level".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 9999));
               } else if ("hotbar_experience".equals(var13)) {
                  var2.setReturnValue(doublePanel(var0, var1, 0.0, 1.0));
               } else if ("pov_hand_active_hand".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 2));
               } else if ("book_page".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 99));
               } else if ("horse_variant".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 34));
               } else if ("beacon_primary".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 5));
               } else if ("beacon_level".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 4));
               } else if ("beacon_secondary".equals(var13)) {
                  var2.setReturnValue(integerPanel(var0, var1, 0, 2));
               } else if (!"pov_hand_right_swing_progress".equals(var13)
                  && !"right_swing_progress".equals(var13)
                  && !"pov_hand_left_swing_progress".equals(var13)
                  && !"left_swing_progress".equals(var13)
                  && !"pov_hand_main_equip".equals(var13)
                  && !"pov_hand_off_equip".equals(var13)) {
                  if (!"bossbar_color".equals(var13) && (!"color".equals(var13) || !(var0.getValue() instanceof String))) {
                     if ("bossbar_style".equals(var13) || "style".equals(var13) && var0.getValue() instanceof String) {
                        var2.setReturnValue(new UIBossBarLookKeyframeFactory(var0, var1, UIBossBarLookKeyframeFactory.Mode.STYLE));
                     }
                  } else {
                     var2.setReturnValue(new UIBossBarLookKeyframeFactory(var0, var1, UIBossBarLookKeyframeFactory.Mode.COLOR));
                  }
               } else {
                  var2.setReturnValue(floatPanel(var0, var1, 0.0F, 1.0F));
               }
            }
         }
      }
   }

   private static UIKeyframeFactory<Integer> integerPanel(Keyframe var0, UIKeyframes var1, int var2, int var3) {
      return new UIConstrainedNumericKeyframeFactory<>(var0, var1, (double)var2, (double)var3, true, var0x -> (int)Math.round(var0x));
   }

   private static UIKeyframeFactory<Double> doublePanel(Keyframe var0, UIKeyframes var1, double var2, double var4) {
      return new UIConstrainedNumericKeyframeFactory<>(var0, var1, var2, var4, false, var0x -> var0x);
   }

   private static UIKeyframeFactory<Float> floatPanel(Keyframe var0, UIKeyframes var1, float var2, float var3) {
      return new UIConstrainedNumericKeyframeFactory<>(var0, var1, (double)var2, (double)var3, false, var0x -> (float)var0x);
   }
}

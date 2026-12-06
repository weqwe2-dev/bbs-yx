package Glaxium.POV.actions.toast.recording;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.RecordedPovActions;
import Glaxium.POV.actions.clip.ToastPovActionClip;
import Glaxium.POV.actions.toast.ToastPresets;
import Glaxium.POV.actions.toast.ToastTypeEntry;
import Glaxium.POV.config.PovSettings;
import Glaxium.POV.integration.access.bbs.ReplayKeyframesPovAccess;
import Glaxium.POV.integration.mixin.minecraft.AdvancementToastPovAccessor;
import java.lang.reflect.Field;
import java.util.List;
import mchorse.bbs_mod.utils.clips.Clip;
import net.minecraft.class_1799;
import net.minecraft.class_185;
import net.minecraft.class_310;
import net.minecraft.class_366;
import net.minecraft.class_367;
import net.minecraft.class_368;
import net.minecraft.class_370;
import net.minecraft.class_372;
import net.minecraft.class_638;
import net.minecraft.class_7923;
import net.minecraft.class_8779;
import net.minecraft.class_8786;

public final class ToastRecorder {
   private ToastRecorder() {
   }

   public static void finish(ReplayKeyframesPovAccess var0, int var1) {
      if (var0 != null && var0.bbsPov$getActions() != null) {
         for (Clip var3 : var0.bbsPov$getActions().get()) {
            if (var3 instanceof ToastPovActionClip var4) {
               var4.trimToRecording(var1);
            }
         }
      }
   }

   public static void onToastAdded(class_368 var0, RecordedPovActions var1, int var2) {
      if (var1 != null && var0 != null && PovSettings.isBakeToasts()) {
         int var3 = PovActionType.TOASTS.seedLayer();
         boolean[] var4 = new boolean[5];

         for (Clip var6 : var1.get()) {
            if (var6 instanceof ToastPovActionClip) {
               ToastPovActionClip var8 = (ToastPovActionClip)var6;
               int var9 = var8.tick.get();
               int var10 = var9 + var8.duration.get();
               int var7;
               if (var2 >= var9 && var2 < var10 && (var7 = var8.layer.get() - var3) >= 0 && var7 < 5) {
                  var4[var7] = true;
               }
            }
         }

         int var22 = var3;

         for (int var23 = 0; var23 < 5; var23++) {
            if (!var4[var23]) {
               var22 = var3 + var23;
               break;
            }
         }

         ToastPovActionClip var24 = (ToastPovActionClip)var1.add(PovActionType.TOASTS, var2, 100);
         var24.layer.set(Integer.valueOf(var22));
         if (var0 instanceof class_367 var25) {
            try {
               class_8779 var27 = null;
               if (var25 instanceof AdvancementToastPovAccessor var29) {
                  var27 = var29.bbsPov$getAdvancement();
               }

               if (var27 == null) {
                  for (Field var12 : class_367.class.getDeclaredFields()) {
                     var12.setAccessible(true);
                     Object var14 = var12.get(var25);
                     if (var14 instanceof class_8779) {
                        class_8779 var13;
                        var27 = var13 = (class_8779)var14;
                        break;
                     }
                  }
               }

               if (var27 != null && var27.comp_1920().comp_1913().isPresent()) {
                  class_185 var31 = (class_185)var27.comp_1920().comp_1913().get();
                  String var34 = var31.method_815().method_30756().getString();
                  String var36 = var31.method_811().getString();
                  var24.setCustomTitle(var34);
                  var24.setCustomDescription(var36);
                  var24.title.set(var36);
                  class_1799 var38 = var31.method_821();
                  if (var38 != null && !var38.method_7960()) {
                     var24.setCustomIcon(class_7923.field_41178.method_10221(var38.method_7909()).toString());
                  }

                  var24.setFrameType(var31.method_815().method_15434());
                  ToastTypeEntry var40 = ToastPresets.findByTitleOrDesc(var36);
                  if (var40 != null) {
                     var24.setPresetId(var40.id);
                  }
               }
            } catch (Exception var20) {
            }
         } else if (var0 instanceof class_366 var26) {
            var24.setPresetId("rec_crafting_table");
            var24.setFrameType("recipe");
            var24.setCustomTitle("New Recipes Unlocked!");
            var24.setCustomDescription("Check your recipe book");
            var24.title.set("Recipe Unlocked");

            try {
               for (Field var37 : class_366.class.getDeclaredFields()) {
                  var37.setAccessible(true);
                  Object var42 = var37.get(var26);
                  List var41;
                  if (var42 instanceof List && !(var41 = (List)var42).isEmpty()) {
                     Object var17 = var41.get(0);
                     class_1799 var16;
                     if (var17 instanceof class_1799 && !(var16 = (class_1799)var17).method_7960()) {
                        var24.setCustomIcon(class_7923.field_41178.method_10221(var16.method_7909()).toString());
                     }

                     if (!(var17 instanceof class_8786 var18)) {
                        continue;
                     }

                     class_638 var19 = class_310.method_1551().field_1687;
                     class_1799 var15;
                     if (var19 == null || (var15 = var18.comp_1933().method_8110(var19.method_30349())) == null || var15.method_7960()) {
                        continue;
                     }

                     var24.setCustomIcon(class_7923.field_41178.method_10221(var15.method_7909()).toString());
                  }

                  class_1799 var39;
                  if (var42 instanceof class_1799 && !(var39 = (class_1799)var42).method_7960()) {
                     var24.setCustomIcon(class_7923.field_41178.method_10221(var39.method_7909()).toString());
                  }
               }
            } catch (Exception var21) {
            }
         } else if (var0 instanceof class_372) {
            var24.setPresetId("tut_movement");
            var24.setFrameType("tutorial");
            var24.title.set("Tutorial");
         } else if (var0 instanceof class_370) {
            var24.setPresetId("sys_screenshot");
            var24.setFrameType("system");
            var24.title.set("System Toast");
         }
      }
   }
}

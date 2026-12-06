package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.chat.ChatMorphHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_3222;
import net.minecraft.class_3324;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_3324.class})
public class PlayerManagerPovMixin {
   @Shadow
   @Final
   private List<class_3222> field_14351;

   @Inject(
      method = {"method_14566"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$getPlayerByMorphOrReplay(String var1, CallbackInfoReturnable<class_3222> var2) {
      if (var2.getReturnValue() == null && var1 != null && !var1.isEmpty()) {
         for (class_3222 var4 : this.field_14351) {
            String var5 = ChatMorphHelper.getActiveReplayName();
            if (var5 != null && var5.equalsIgnoreCase(var1)) {
               var2.setReturnValue(var4);
               return;
            }

            String var6 = ChatMorphHelper.getPlayerMorphName(var4);
            if (var6 != null && var6.equalsIgnoreCase(var1)) {
               var2.setReturnValue(var4);
               return;
            }
         }
      }
   }

   @Inject(
      method = {"method_14580"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$getPlayerNames(CallbackInfoReturnable<String[]> var1) {
      ArrayList var2 = new ArrayList();
      String var3 = ChatMorphHelper.getActiveReplayName();

      for (class_3222 var5 : this.field_14351) {
         if (var3 != null && !var3.isEmpty()) {
            var2.add(var3);
         } else {
            String var6 = ChatMorphHelper.getPlayerMorphName(var5);
            if (var6 != null && !var6.isEmpty()) {
               var2.add(var6);
            } else {
               var2.add(var5.method_7334().getName());
            }
         }
      }

      if (var3 != null && !var3.isEmpty()) {
         for (class_3222 var8 : this.field_14351) {
            String var9 = ChatMorphHelper.getPlayerMorphName(var8);
            if (var9 != null && !var9.equalsIgnoreCase(var3)) {
               var2.removeIf(var1x -> var1x.equalsIgnoreCase(var9));
            }
         }
      }

      var1.setReturnValue(var2.toArray(new String[0]));
   }
}

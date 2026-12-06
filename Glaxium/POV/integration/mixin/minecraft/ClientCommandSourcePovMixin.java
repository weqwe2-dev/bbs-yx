package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.chat.ChatMorphHelper;
import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.class_310;
import net.minecraft.class_637;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({class_637.class})
public class ClientCommandSourcePovMixin {
   @Shadow
   @Final
   private class_310 field_3725;

   @Inject(
      method = {"method_9262"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void bbsPov$replacePlayerNames(CallbackInfoReturnable<Collection<String>> var1) {
      Collection var2 = (Collection)var1.getReturnValue();
      if (var2 != null) {
         String var3 = this.field_3725.field_1724 != null && this.field_3725.field_1724.method_7334() != null
            ? this.field_3725.field_1724.method_7334().getName()
            : null;
         String var4 = this.field_3725.field_1724 != null ? ChatMorphHelper.getPlayerMorphName(this.field_3725.field_1724) : null;
         String var5 = ChatMorphHelper.getActiveReplayName();
         ArrayList var6 = new ArrayList();

         for (String var8 : var2) {
            if (var3 != null && var8.equalsIgnoreCase(var3)) {
               if (var5 != null && !var5.isEmpty()) {
                  if (!var6.contains(var5)) {
                     var6.add(var5);
                  }
               } else if (var4 != null && !var4.isEmpty()) {
                  if (!var6.contains(var4)) {
                     var6.add(var4);
                  }
               } else if (!var6.contains(var8)) {
                  var6.add(var8);
               }
            } else if (var4 != null && var8.equalsIgnoreCase(var4)) {
               if (var5 != null && !var5.isEmpty()) {
                  if (!var6.contains(var5)) {
                     var6.add(var5);
                  }
               } else if (!var6.contains(var8)) {
                  var6.add(var8);
               }
            } else if (!var6.contains(var8)) {
               var6.add(var8);
            }
         }

         if (var5 != null && !var5.isEmpty() && var4 != null && !var4.equalsIgnoreCase(var5)) {
            var6.removeIf(var1x -> var1x.equalsIgnoreCase(var4));
         }

         var1.setReturnValue(var6);
      }
   }
}

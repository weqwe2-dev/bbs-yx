package Glaxium.POV.integration.mixin.minecraft;

import Glaxium.POV.actions.chat.ChatMorphHelper;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_310;
import net.minecraft.class_4717;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_4717.class})
public class ChatInputSuggestorPovMixin {
   @Shadow
   @Final
   class_310 field_21597;
   @Shadow
   private CompletableFuture<Suggestions> field_21611;

   @Inject(
      method = {"method_23937"},
      at = {@At("HEAD")}
   )
   private void bbsPov$filterAndReplacePlayerName(CallbackInfo var1) {
      if (this.field_21611 != null && this.field_21611.isDone()) {
         try {
            Suggestions var2 = this.field_21611.getNow(null);
            if (var2 != null && !var2.isEmpty()) {
               String var3 = this.field_21597.field_1724 != null && this.field_21597.field_1724.method_7334() != null
                  ? this.field_21597.field_1724.method_7334().getName()
                  : null;
               String var4 = this.field_21597.field_1724 != null ? ChatMorphHelper.getPlayerMorphName(this.field_21597.field_1724) : null;
               String var5 = ChatMorphHelper.getActiveReplayName();
               if (var4 != null && !var4.isEmpty() || var5 != null && !var5.isEmpty()) {
                  ArrayList var6 = new ArrayList();
                  ArrayList var7 = new ArrayList();
                  String var8 = var5 != null && !var5.isEmpty() ? var5 : var4;

                  for (Suggestion var10 : var2.getList()) {
                     if (var3 != null && var10.getText().equalsIgnoreCase(var3)) {
                        if (var8 != null && !var7.contains(var8)) {
                           var6.add(new Suggestion(var10.getRange(), var8, var10.getTooltip()));
                           var7.add(var8);
                        }
                     } else if (var5 != null && !var5.isEmpty() && var4 != null && var10.getText().equalsIgnoreCase(var4)) {
                        if (!var7.contains(var5)) {
                           var6.add(new Suggestion(var10.getRange(), var5, var10.getTooltip()));
                           var7.add(var5);
                        }
                     } else if (!var7.contains(var10.getText())) {
                        var6.add(var10);
                        var7.add(var10.getText());
                     }
                  }

                  if (var5 != null && !var5.isEmpty() && var4 != null && !var4.equalsIgnoreCase(var5)) {
                     var6.removeIf(var1x -> var1x.getText().equalsIgnoreCase(var4));
                  }

                  this.field_21611 = CompletableFuture.completedFuture(new Suggestions(var2.getRange(), var6));
               }
            }
         } catch (Throwable var11) {
         }
      }
   }
}

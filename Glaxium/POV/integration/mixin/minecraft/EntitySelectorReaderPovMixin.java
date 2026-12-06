package Glaxium.POV.integration.mixin.minecraft;

import com.mojang.brigadier.StringReader;
import net.minecraft.class_2303;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_2303.class})
public class EntitySelectorReaderPovMixin {
   @Shadow
   @Final
   private StringReader field_10860;
   @Shadow
   private String field_10876;

   @Inject(
      method = {"method_9849"},
      at = {@At("TAIL")}
   )
   private void bbsPov$allowSlashAndActorNames(CallbackInfo var1) {
      if (this.field_10876 != null && this.field_10860.canRead() && !Character.isWhitespace(this.field_10860.peek())) {
         StringBuilder var2 = new StringBuilder(this.field_10876);

         while (this.field_10860.canRead() && !Character.isWhitespace(this.field_10860.peek())) {
            var2.append(this.field_10860.read());
         }

         this.field_10876 = var2.toString();
      }
   }
}

package mchorse.bbs_mod.mixin.client;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import mchorse.bbs_mod.forms.renderers.mob.IBBSModelPart;
import mchorse.bbs_mod.forms.renderers.mob.MobRenderContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_630;
import net.minecraft.class_630.class_628;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_630.class})
public abstract class ModelPartMixin implements IBBSModelPart {
   @Shadow
   @Final
   private Map<String, class_630> field_3661;
   @Unique
   private String bbs$name;
   @Unique
   private class_630 bbs$parent;

   @Override
   public String bbs$getName() {
      return this.bbs$name;
   }

   @Override
   public void bbs$setName(String name) {
      this.bbs$name = name;
   }

   @Override
   public class_630 bbs$getParent() {
      return this.bbs$parent;
   }

   @Override
   public void bbs$setParent(class_630 parent) {
      this.bbs$parent = parent;
   }

   @Override
   public Map<String, class_630> bbs$children() {
      return this.field_3661;
   }

   @ModifyVariable(
      method = {"method_22699"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private int bbs$pickingLight(int light) {
      MobRenderContext context = MobRenderContext.current();
      return context != null && context.isPicking() ? context.partLight((class_630)this) : light;
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void bbs$nameChildren(List<class_628> cuboids, Map<String, class_630> children, CallbackInfo info) {
      for (Entry<String, class_630> entry : children.entrySet()) {
         IBBSModelPart child = (IBBSModelPart)entry.getValue();
         child.bbs$setName(entry.getKey());
         child.bbs$setParent((class_630)this);
      }
   }
}

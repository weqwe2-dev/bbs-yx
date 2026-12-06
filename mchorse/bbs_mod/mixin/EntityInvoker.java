package mchorse.bbs_mod.mixin;

import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_1297.class})
public interface EntityInvoker {
   @Invoker("method_5729")
   void bbs$setFlag(int var1, boolean var2);
}

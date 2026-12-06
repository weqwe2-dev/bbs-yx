package mchorse.bbs_mod.mixin.client.emotecraft;

import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.onboarding.welcome.UIWelcomePage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   value = {UIWelcomePage.class},
   remap = false
)
public interface IWelcomePageAccessor {
   @Accessor("body")
   UIElement bbsMsGetBody();
}

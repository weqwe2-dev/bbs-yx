package com.bbsyx.mixin;

import com.bbsyx.Scenes;
import mchorse.bbs_mod.ui.dashboard.UIDashboard;
import mchorse.bbs_mod.ui.film.UIFilmPanel;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIIcon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = UIFilmPanel.class, remap = false)
public abstract class UIFilmPanelMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void bbsyx$addScenesButton(UIDashboard dashboard, CallbackInfo ci) {
        UIFilmPanel self = (UIFilmPanel) (Object) this;
        UIIcon icon = new UIIcon(Icons.SCENE, b -> Scenes.open(self));
        icon.tooltip(Scenes.TITLE);
        self.actions().action(icon);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void bbsyx$sceneTick(UIContext context, CallbackInfo ci) {
        Scenes.tick((UIFilmPanel) (Object) this);
    }
}

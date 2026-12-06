package Glaxium.POV.actions.editor;

import Glaxium.POV.actions.clip.ParticleEffectPovActionClip;
import java.util.stream.Collectors;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.film.IUIClipsDelegate;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIListOverlayPanel;
import mchorse.bbs_mod.ui.framework.elements.overlay.UIOverlay;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public class UIParticleEffectActionClip extends UIPovActionClip<ParticleEffectPovActionClip> {
   public UIButton pickParticle;

   public UIParticleEffectActionClip(ParticleEffectPovActionClip var1, IUIClipsDelegate var2) {
      super(var1, var2);
   }

   @Override
   protected void registerUI() {
      super.registerUI();
      this.pickParticle = new UIButton(IKey.constant("Particle"), var1 -> this.openParticlePicker());
      this.pickParticle.tooltip(IKey.constant(this.clip.particle.get()));
   }

   @Override
   protected void registerPanels() {
      super.registerPanels();
      this.panels.add(this.section(IKey.constant("Particle Effect"), new UIElement[]{this.pickParticle}));
   }

   @Override
   public void fillData() {
      super.fillData();
      this.pickParticle.tooltip(IKey.constant(this.clip.particle.get()));
   }

   private void openParticlePicker() {
      UIContext var1 = this.getContext();
      if (var1 != null) {
         UIListOverlayPanel var2 = new UIListOverlayPanel(IKey.constant("Choose Particle"), var1x -> {
            this.editor.editMultiple(this.clip.particle, var1xx -> var1xx.set(var1x));
            this.pickParticle.tooltip(IKey.constant(var1x));
         });
         var2.addValues(class_7923.field_41180.method_10235().stream().<String>map(class_2960::toString).sorted().collect(Collectors.toList()));
         UIOverlay.addOverlay(var1, var2, 0.45F, 0.7F);
      }
   }
}

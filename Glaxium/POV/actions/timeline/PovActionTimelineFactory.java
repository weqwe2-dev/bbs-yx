package Glaxium.POV.actions.timeline;

import Glaxium.POV.actions.PovActionType;
import Glaxium.POV.actions.clip.BossBarPovActionClip;
import Glaxium.POV.actions.clip.CameraShakePovActionClip;
import Glaxium.POV.actions.clip.ChatPovActionClip;
import Glaxium.POV.actions.clip.GuiPovActionClip;
import Glaxium.POV.actions.clip.MenuPovActionClip;
import Glaxium.POV.actions.clip.ParticleEffectPovActionClip;
import Glaxium.POV.actions.clip.PovActionClip;
import Glaxium.POV.actions.clip.ScreenEffectPovActionClip;
import Glaxium.POV.actions.clip.SemanticHudPovActionClip;
import Glaxium.POV.actions.clip.StatusEffectsPovActionClip;
import Glaxium.POV.actions.clip.ToastPovActionClip;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import mchorse.bbs_mod.BBSModClient;
import mchorse.bbs_mod.camera.clips.ClipFactoryData;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.factory.IFactory;

public final class PovActionTimelineFactory implements IFactory<Clip, ClipFactoryData> {
   private final Map<Link, PovActionType> types = new LinkedHashMap<>();
   private final Map<PovActionType, Link> links = new EnumMap<>(PovActionType.class);

   public PovActionTimelineFactory() {
      for (PovActionType var4 : PovActionType.values()) {
         Link var5 = new Link("bbs_pov", var4.id);
         this.types.put(var5, var4);
         this.links.put(var4, var5);
      }

      this.registerFriendlyNames();
   }

   private void registerFriendlyNames() {
      if (BBSModClient.getL10n() != null) {
         for (PovActionType var4 : PovActionType.values()) {
            Link var5 = this.links.get(var4);
            BBSModClient.getL10n().getKey("bbs.ui.camera.clips." + var5, var4.title).content = var4.title;
         }
      }
   }

   public Link getType(Clip var1) {
      PovActionType var2;
      if (var1 instanceof PovActionClip var3) {
         var2 = var3.getActionType();
      } else {
         var2 = PovActionType.GUI;
      }

      return this.links.get(var2);
   }

   public Clip create(Link var1) {
      PovActionType var2 = this.types.getOrDefault(var1, PovActionType.GUI);

      Object var3 = switch (var2) {
         case GUI -> new GuiPovActionClip();
         case MENU -> new MenuPovActionClip();
         case CAMERA_SHAKE -> new CameraShakePovActionClip();
         case PARTICLE_EFFECT -> new ParticleEffectPovActionClip();
         case BOSS_BARS -> new BossBarPovActionClip();
         case SCREEN_EFFECT -> new ScreenEffectPovActionClip();
         case STATUS_EFFECTS -> new StatusEffectsPovActionClip();
         case TOASTS -> new ToastPovActionClip();
         case CHAT -> new ChatPovActionClip();
         default -> new SemanticHudPovActionClip(var2);
      };
      ((PovActionClip)var3).layer.set(Integer.valueOf(var2.seedLayer()));
      return (Clip)var3;
   }

   public ClipFactoryData getData(Clip var1) {
      return this.getData(this.getType(var1));
   }

   public ClipFactoryData getData(Link var1) {
      PovActionType var2 = this.types.getOrDefault(var1, PovActionType.GUI);
      Icon var3 = Icons.ACTION;
      int var4 = 5627289;
      if (var2 == PovActionType.GUI) {
         var3 = Icons.LAYOUT;
         var4 = 5614335;
      } else if (var2 == PovActionType.MENU) {
         var3 = Icons.LAYOUT;
         var4 = 6737151;
      } else if (var2 == PovActionType.PARTICLE_EFFECT) {
         var3 = Icons.PARTICLE;
         var4 = 16755251;
      } else if (var2 == PovActionType.CAMERA_SHAKE) {
         var3 = Icons.SPHERE;
         var4 = 16733559;
      } else if (var2 == PovActionType.SCREEN_EFFECT) {
         var3 = Icons.FADING;
         var4 = 11163135;
      } else if (var2 == PovActionType.STATUS_EFFECTS) {
         var3 = Icons.HEART;
         var4 = 15615078;
      } else if (var2 == PovActionType.TOASTS) {
         var3 = Icons.BUBBLE;
         var4 = 16755268;
      } else if (var2 == PovActionType.CHAT) {
         var3 = Icons.CONSOLE;
         var4 = 4513194;
      } else if (var2 == PovActionType.BOSS_BARS) {
         var3 = Icons.SKULL;
         var4 = 13386990;
      }

      return new ClipFactoryData(var3, var4);
   }

   @Override
   public Collection<Link> getKeys() {
      return new ArrayList<>(this.types.keySet());
   }
}

package Glaxium.POV.actions;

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
import Glaxium.POV.actions.timeline.PovActionTimelineFactory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.utils.clips.Clip;
import mchorse.bbs_mod.utils.clips.Clips;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.pose.Transform;
import net.minecraft.class_1799;

public final class RecordedPovActions extends Clips {
   private final List<PovActionClip> sessionClips = new ArrayList<>();

   public RecordedPovActions() {
      super("pov_actions", new PovActionTimelineFactory());
   }

   public PovActionClip add(PovActionType var1, int var2, int var3) {
      Object var4 = switch (var1) {
         case GUI -> new GuiPovActionClip();
         case MENU -> new MenuPovActionClip();
         case CAMERA_SHAKE -> new CameraShakePovActionClip();
         case PARTICLE_EFFECT -> new ParticleEffectPovActionClip();
         case BOSS_BARS -> new BossBarPovActionClip();
         case SCREEN_EFFECT -> new ScreenEffectPovActionClip();
         case STATUS_EFFECTS -> new StatusEffectsPovActionClip();
         case TOASTS -> new ToastPovActionClip();
         case CHAT -> new ChatPovActionClip();
         default -> new SemanticHudPovActionClip(var1);
      };
      ((PovActionClip)var4).tick.set(Integer.valueOf(Math.max(0, var2)));
      ((PovActionClip)var4).duration.set(Integer.valueOf(Math.max(1, var3)));
      ((PovActionClip)var4).layer.set(Integer.valueOf(var1.seedLayer()));
      this.addClip((Clip)var4);
      this.sessionClips.add((PovActionClip)var4);
      this.sync();
      return (PovActionClip)var4;
   }

   public ChatPovActionClip getActiveChat(float var1) {
      ChatPovActionClip var2 = null;

      for (Clip var4 : this.get()) {
         ChatPovActionClip var5;
         if (var4 instanceof ChatPovActionClip && (var5 = (ChatPovActionClip)var4).isActive(var1) && (var2 == null || var5.layer.get() >= var2.layer.get())) {
            var2 = var5;
         }
      }

      return var2;
   }

   public CameraShakePovActionClip getActiveCameraShake(float var1) {
      CameraShakePovActionClip var2 = null;

      for (Clip var4 : this.get()) {
         CameraShakePovActionClip var5;
         if (var4 instanceof CameraShakePovActionClip
            && (var5 = (CameraShakePovActionClip)var4).isActive(var1)
            && (var2 == null || var5.layer.get() >= var2.layer.get())) {
            var2 = var5;
         }
      }

      return var2;
   }

   public StatusEffectsPovActionClip getActiveStatusEffects(float var1) {
      StatusEffectsPovActionClip var2 = null;

      for (Clip var4 : this.get()) {
         StatusEffectsPovActionClip var5;
         if (var4 instanceof StatusEffectsPovActionClip
            && (var5 = (StatusEffectsPovActionClip)var4).isActive(var1)
            && (var2 == null || var5.layer.get() >= var2.layer.get())) {
            var2 = var5;
         }
      }

      return var2;
   }

   public List<PovActionClip> takeSessionClips() {
      ArrayList var1 = new ArrayList<>(this.sessionClips);
      this.sessionClips.clear();
      return var1;
   }

   public void clearAll() {
      for (Clip var2 : new ArrayList<>(this.get())) {
         this.remove(var2);
      }

      this.sync();
   }

   public void trimForRecordingRange(int var1, int var2) {
      ArrayList var3 = new ArrayList();

      for (Clip var5 : new ArrayList<>(this.get())) {
         int var7 = var5.tick.get();
         int var8 = var7 + var5.duration.get();
         if (var8 > var1 && var7 < var2) {
            if (var7 >= var1 && var8 <= var2) {
               this.remove(var5);
            } else if (var7 < var1 && var8 > var2) {
               Clip var18 = var5.copy();
               int var20 = var2 - var7;
               var18.tick.set(Integer.valueOf(var2));
               var18.duration.set(Integer.valueOf(Math.max(1, var8 - var2)));
               if (var18 instanceof PovActionClip var22) {
                  for (KeyframeChannel var13 : var22.getChannels()) {
                     trimLeftChannel(var13, (float)var20);
                  }
               }

               var3.add(var18);
               int var23 = Math.max(1, var1 - var7);
               var5.duration.set(Integer.valueOf(var23));
               if (var5 instanceof PovActionClip var26) {
                  for (KeyframeChannel var14 : var26.getChannels()) {
                     trimRightChannel(var14, (float)var23);
                  }
               }
            } else if (var7 < var1 && var8 <= var2) {
               int var17 = Math.max(1, var1 - var7);
               var5.duration.set(Integer.valueOf(var17));
               if (var5 instanceof PovActionClip var19) {
                  for (KeyframeChannel var24 : var19.getChannels()) {
                     trimRightChannel(var24, (float)var17);
                  }
               }
            } else if (var7 < var2 && var8 > var2) {
               int var9 = var2 - var7;
               var5.tick.set(Integer.valueOf(var2));
               var5.duration.set(Integer.valueOf(Math.max(1, var8 - var2)));
               if (var5 instanceof PovActionClip var10) {
                  for (KeyframeChannel var12 : var10.getChannels()) {
                     trimLeftChannel(var12, (float)var9);
                  }
               }
            }
         }
      }

      for (Clip var16 : var3) {
         this.addClip(var16);
      }

      this.sync();
   }

   public void trimForRecordingAt(int var1) {
      this.trimForRecordingRange(var1, Integer.MAX_VALUE);
   }

   private static void trimRightChannel(KeyframeChannel var0, float var1) {
      if (!var0.isEmpty()) {
         boolean var2 = false;

         for (Object var4 : var0.getKeyframes()) {
            Keyframe var5 = (Keyframe)var4;
            if (Math.abs(var5.getTick() - var1) < 1.0E-4F) {
               var2 = true;
               break;
            }
         }

         Object var8;
         if (!var2 && (var8 = var0.interpolate(var1, ((Keyframe)var0.getKeyframes().get(0)).getValue())) != null) {
            if (var8 instanceof class_1799 var9) {
               var8 = var9.method_7972();
            } else if (var8 instanceof Transform var6) {
               var8 = var6.copy();
            }

            var0.insert(var1, var8);
         }

         List var10 = var0.getKeyframes();

         for (int var11 = var10.size() - 1; var11 >= 0; var11--) {
            Keyframe var7 = (Keyframe)var10.get(var11);
            if (var7.getTick() > var1 + 1.0E-4F) {
               var0.remove(var11);
            }
         }

         var0.sort();
      }
   }

   private static void trimLeftChannel(KeyframeChannel var0, float var1) {
      if (!var0.isEmpty()) {
         boolean var2 = false;

         for (Object var4 : var0.getKeyframes()) {
            Keyframe var5 = (Keyframe)var4;
            if (Math.abs(var5.getTick() - var1) < 1.0E-4F) {
               var2 = true;
               break;
            }
         }

         Object var9;
         if (!var2 && (var9 = var0.interpolate(var1, ((Keyframe)var0.getKeyframes().get(0)).getValue())) != null) {
            if (var9 instanceof class_1799 var10) {
               var9 = var10.method_7972();
            } else if (var9 instanceof Transform var6) {
               var9 = var6.copy();
            }

            var0.insert(var1, var9);
         }

         List var11 = var0.getKeyframes();

         for (int var12 = var11.size() - 1; var12 >= 0; var12--) {
            Keyframe var7 = (Keyframe)var11.get(var12);
            if (var7.getTick() < var1 - 1.0E-4F) {
               var0.remove(var12);
            }
         }

         for (Object var14 : var0.getKeyframes()) {
            Keyframe var8 = (Keyframe)var14;
            var8.setTick(var8.getTick() - var1);
         }

         var0.sort();
      }
   }

   public List<PovActionClip> getActive(float var1) {
      ArrayList var2 = new ArrayList();

      for (Clip var4 : this.get()) {
         PovActionClip var5;
         if (var4 instanceof PovActionClip && (var5 = (PovActionClip)var4).isActive(var1)) {
            var2.add(var5);
         }
      }

      var2.sort(Comparator.comparingInt(var0 -> var0.layer.get()));
      return var2;
   }

   public MenuPovActionClip getActiveMenu(float var1) {
      MenuPovActionClip var2 = null;

      for (Clip var4 : this.get()) {
         MenuPovActionClip var5;
         if (var4 instanceof MenuPovActionClip && (var5 = (MenuPovActionClip)var4).isActive(var1) && (var2 == null || var5.layer.get() >= var2.layer.get())) {
            var2 = var5;
         }
      }

      return var2;
   }

   public GuiPovActionClip getActiveGui(float var1) {
      GuiPovActionClip var2 = null;

      for (Clip var4 : this.get()) {
         GuiPovActionClip var5;
         if (var4 instanceof GuiPovActionClip && (var5 = (GuiPovActionClip)var4).isActive(var1) && (var2 == null || var5.layer.get() >= var2.layer.get())) {
            var2 = var5;
         }
      }

      return var2;
   }

   public List<BossBarPovActionClip> getActiveBossBars(float var1) {
      ArrayList var2 = new ArrayList();

      for (Clip var4 : this.get()) {
         BossBarPovActionClip var5;
         if (var4 instanceof BossBarPovActionClip && (var5 = (BossBarPovActionClip)var4).isActive(var1)) {
            var2.add(var5);
         }
      }

      var2.sort(Comparator.comparingInt(var0 -> var0.layer.get()));
      return var2;
   }

   public BossBarPovActionClip getActiveBossBar(float var1) {
      BossBarPovActionClip var2 = null;

      for (Clip var4 : this.get()) {
         BossBarPovActionClip var5;
         if (var4 instanceof BossBarPovActionClip
            && (var5 = (BossBarPovActionClip)var4).isActive(var1)
            && (var2 == null || var5.layer.get() >= var2.layer.get())) {
            var2 = var5;
         }
      }

      return var2;
   }

   @Override
   public void fromData(BaseType var1) {
      super.fromData(var1);

      for (Clip var3 : this.get()) {
         if (var3 instanceof PovActionClip var4) {
            var4.normalize();
         }
      }
   }
}

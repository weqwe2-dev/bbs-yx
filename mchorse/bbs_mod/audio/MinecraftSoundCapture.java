package mchorse.bbs_mod.audio;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1111;
import net.minecraft.class_1113;
import net.minecraft.class_1117;
import net.minecraft.class_1144;
import net.minecraft.class_1145;
import net.minecraft.class_1146;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3419;
import net.minecraft.class_9054;
import net.minecraft.class_1113.class_1114;

@Environment(EnvType.CLIENT)
public class MinecraftSoundCapture implements class_1145 {
   private final List<MinecraftSoundCapture.CapturedSound> sounds = new ArrayList<>();
   private final List<MinecraftSoundCapture.ListenerFrame> frames = new ArrayList<>();
   private final List<MinecraftSoundCapture.CapturedSound> playingLoops = new ArrayList<>();
   private boolean active;

   public boolean isActive() {
      return this.active;
   }

   public List<MinecraftSoundCapture.CapturedSound> getSounds() {
      return this.sounds;
   }

   public List<MinecraftSoundCapture.ListenerFrame> getFrames() {
      return this.frames;
   }

   public void begin() {
      this.end();
      this.sounds.clear();
      this.frames.clear();
      this.active = true;
      class_310.method_1551().method_1483().method_4878(this);
   }

   public void end() {
      if (this.active) {
         this.active = false;
         class_310.method_1551().method_1483().method_4866(this);

         for (MinecraftSoundCapture.CapturedSound loop : this.playingLoops) {
            loop.instance = null;
         }

         this.playingLoops.clear();
      }
   }

   public void captureFrame() {
      if (this.active) {
         class_1144 soundManager = class_310.method_1551().method_1483();
         Iterator<MinecraftSoundCapture.CapturedSound> it = this.playingLoops.iterator();

         while (it.hasNext()) {
            MinecraftSoundCapture.CapturedSound loop = it.next();

            try {
               if (!this.hasLoopEnded(soundManager, loop)) {
                  loop.track
                     .add(
                        new MinecraftSoundCapture.LoopFrame(
                           MathUtils.clamp(loop.instance.method_4781(), 0.0F, 1.0F),
                           MathUtils.clamp(loop.instance.method_4782(), 0.5F, 2.0F),
                           loop.instance.method_4784(),
                           loop.instance.method_4779(),
                           loop.instance.method_4778()
                        )
                     );
                  continue;
               }
            } catch (Exception var6) {
               var6.printStackTrace();
            }

            loop.endFrame = this.frames.size();
            loop.instance = null;
            it.remove();
         }

         class_9054 transform = soundManager.method_55593();
         class_243 position = transform.comp_2165();
         class_243 right = transform.method_55586();
         this.frames
            .add(
               new MinecraftSoundCapture.ListenerFrame(
                  position.field_1352, position.field_1351, position.field_1350, right.field_1352, right.field_1351, right.field_1350
               )
            );
      }
   }

   private boolean hasLoopEnded(class_1144 soundManager, MinecraftSoundCapture.CapturedSound loop) {
      if (loop.instance instanceof class_1117 tickable && tickable.method_4793()) {
         return true;
      }

      if (soundManager.method_4877(loop.instance)) {
         loop.seenPlaying = true;
         return false;
      } else {
         return loop.seenPlaying;
      }
   }

   public void method_4884(class_1113 instance, class_1146 soundSet, float range) {
      if (this.active) {
         try {
            this.capture(instance, range);
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }
   }

   private void capture(class_1113 instance, float range) {
      class_3419 category = instance.method_4774();
      if (category != class_3419.field_15253) {
         boolean relative = instance.method_4787();
         class_1114 attenuationType = instance.method_4777();
         if (category != class_3419.field_15250 || !relative || attenuationType != class_1114.field_5478) {
            class_1111 sound = instance.method_4776();
            if (sound != null) {
               float volume = MathUtils.clamp(instance.method_4781(), 0.0F, 1.0F);
               float pitch = MathUtils.clamp(instance.method_4782(), 0.5F, 2.0F);
               boolean loop = instance.method_4786() && instance.method_4780() == 0;
               if (!(volume <= 0.0F) || loop) {
                  MinecraftSoundCapture.CapturedSound captured = new MinecraftSoundCapture.CapturedSound(
                     sound.method_4766(),
                     this.frames.size(),
                     instance.method_4784(),
                     instance.method_4779(),
                     instance.method_4778(),
                     relative,
                     attenuationType == class_1114.field_5476,
                     volume,
                     pitch,
                     range,
                     loop
                  );
                  this.sounds.add(captured);
                  if (loop) {
                     captured.instance = instance;
                     this.playingLoops.add(captured);
                  }
               }
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static class CapturedSound {
      public final class_2960 location;
      public final int frame;
      public final double x;
      public final double y;
      public final double z;
      public final boolean relative;
      public final boolean attenuate;
      public final float volume;
      public final float pitch;
      public final float range;
      public final boolean loop;
      public final List<MinecraftSoundCapture.LoopFrame> track;
      public int endFrame = -1;
      private class_1113 instance;
      private boolean seenPlaying;

      public CapturedSound(
         class_2960 location,
         int frame,
         double x,
         double y,
         double z,
         boolean relative,
         boolean attenuate,
         float volume,
         float pitch,
         float range,
         boolean loop
      ) {
         this.location = location;
         this.frame = frame;
         this.x = x;
         this.y = y;
         this.z = z;
         this.relative = relative;
         this.attenuate = attenuate;
         this.volume = volume;
         this.pitch = pitch;
         this.range = range;
         this.loop = loop;
         this.track = loop ? new ArrayList<>() : null;
      }

      public MinecraftSoundCapture.LoopFrame getTrackFrame(int frameIndex) {
         return this.track != null && !this.track.isEmpty() ? this.track.get(MathUtils.clamp(frameIndex - this.frame, 0, this.track.size() - 1)) : null;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class ListenerFrame {
      public final double x;
      public final double y;
      public final double z;
      public final double rightX;
      public final double rightY;
      public final double rightZ;

      public ListenerFrame(double x, double y, double z, double rightX, double rightY, double rightZ) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.rightX = rightX;
         this.rightY = rightY;
         this.rightZ = rightZ;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class LoopFrame {
      public final float volume;
      public final float pitch;
      public final double x;
      public final double y;
      public final double z;

      public LoopFrame(float volume, float pitch, double x, double y, double z) {
         this.volume = volume;
         this.pitch = pitch;
         this.x = x;
         this.y = y;
         this.z = z;
      }
   }
}

package mchorse.bbs_mod.audio;

import com.mojang.logging.LogUtils;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector3f;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALCapabilities;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SoundPlayer {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static float gainLimit = -1.0F;
   private int source;
   private SoundBuffer buffer;
   private boolean unique;
   private Object owner;
   private long lastUsed = System.currentTimeMillis();

   public SoundPlayer(SoundBuffer buffer) {
      this.buffer = buffer;
      this.source = AL10.alGenSources();
      AL10.alSourcei(this.source, 4105, buffer.getBuffer());
      AL10.alSourcef(this.source, 4131, 60.0F);
      this.setRelative(false);
   }

   public SoundPlayer unique() {
      this.unique = true;
      return this;
   }

   public SoundPlayer owner(Object owner) {
      this.owner = owner;
      return this;
   }

   public Object getOwner() {
      return this.owner;
   }

   public void refresh() {
      this.lastUsed = System.currentTimeMillis();
   }

   public long getLastUsed() {
      return this.lastUsed;
   }

   public int getSource() {
      return this.source;
   }

   public SoundBuffer getBuffer() {
      return this.buffer;
   }

   public boolean isUnique() {
      return this.unique;
   }

   public boolean canBeRemoved() {
      return !this.unique && this.isStopped();
   }

   public static float getGainLimit() {
      if (gainLimit < 0.0F) {
         ALCapabilities capabilities = AL.getCapabilities();
         gainLimit = capabilities != null && capabilities.AL_SOFT_gain_clamp_ex ? Math.max(AL10.alGetFloat(8206), 1.0F) : 1.0F;
         if (gainLimit <= 1.0F) {
            LOGGER.warn("AL_SOFT_gain_clamp_ex is missing, sounds can't be played louder than 100%");
         }
      }

      return gainLimit;
   }

   public void setVolume(float volume) {
      float gain = MathUtils.clamp(volume, 0.0F, getGainLimit());
      if (gain > 1.0F) {
         AL10.alSourcef(this.source, 4110, gain);
      }

      AL10.alSourcef(this.source, 4106, gain);
   }

   public void setPitch(float pitch) {
      AL10.alSourcef(this.source, 4099, pitch);
   }

   public void setRelative(boolean relative) {
      AL10.alSourcei(this.source, 514, relative ? 1 : 0);
   }

   public void setLooping(boolean looping) {
      AL10.alSourcei(this.source, 4103, looping ? 1 : 0);
   }

   public void setPosition(Vector3f vector) {
      this.setPosition(vector.x, vector.y, vector.z);
   }

   public void setPosition(float x, float y, float z) {
      AL10.alSource3f(this.source, 4100, x, y, z);
   }

   public void setVelocity(Vector3f vector) {
      this.setVelocity(vector.x, vector.y, vector.z);
   }

   public void setVelocity(float x, float y, float z) {
      AL10.alSource3f(this.source, 4102, x, y, z);
   }

   public void play() {
      AL10.alSourcePlay(this.source);
   }

   public void pause() {
      AL10.alSourcePause(this.source);
   }

   public void stop() {
      AL10.alSourceStop(this.source);
   }

   public int getSourceState() {
      return AL10.alGetSourcei(this.source, 4112);
   }

   public boolean isPlaying() {
      return this.getSourceState() == 4114;
   }

   public boolean isPaused() {
      return this.getSourceState() == 4115;
   }

   public boolean isStopped() {
      if (this.source == -1) {
         return true;
      } else {
         int state = this.getSourceState();
         return state == 4116 || state == 4113;
      }
   }

   public float getPlaybackPosition() {
      return AL10.alGetSourcef(this.source, 4132);
   }

   public void setPlaybackPosition(float seconds) {
      seconds = MathUtils.clamp(seconds, 0.0F, this.buffer.getDuration());
      AL10.alSourcef(this.source, 4132, seconds);
   }

   public void delete() {
      AL10.alDeleteSources(this.source);
      this.source = -1;
      this.buffer = null;
   }
}

package mchorse.bbs_mod.graphics.texture;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.data.DataToString;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.ListType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.utils.CollectionUtils;
import mchorse.bbs_mod.utils.IOUtils;
import mchorse.bbs_mod.utils.keyframes.KeyframeChannel;
import mchorse.bbs_mod.utils.keyframes.KeyframeSegment;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;
import mchorse.bbs_mod.utils.resources.GifFrames;
import mchorse.bbs_mod.utils.resources.Pixels;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimatedTexture {
   private static final int TICK = 50;
   public final List<Texture> textures = new ArrayList<>();
   public final KeyframeChannel<Integer> index;
   public final int length;

   public static AnimatedTexture load(InputStream stream, Pixels pixels) throws Exception {
      MapType data = DataToString.mapFromString(IOUtils.readText(stream));
      MapType animation = data.getMap("animation");
      ListType listFrames = animation.getList("frames");
      int frameTime = animation.getInt("frametime", 1);
      int w = animation.getInt("width", Math.min(pixels.width, pixels.height));
      int h = animation.getInt("height", Math.min(pixels.width, pixels.height));
      AnimatedTexture texture = computeFrames(pixels, listFrames, h, frameTime);
      texture.addFrames(pixels, w, h);
      if (texture.textures.isEmpty()) {
         throw new Exception("For some reason, the animated texture is empty...");
      } else {
         return texture;
      }
   }

   public static AnimatedTexture fromGif(InputStream stream) throws Exception {
      GifFrames gif = GifFrames.read(stream);

      AnimatedTexture var3;
      try {
         AnimatedTexture texture = computeFrames(gif.delays);
         texture.addFrames(gif.strip, gif.strip.width, gif.frameHeight());
         var3 = texture;
      } finally {
         gif.strip.delete();
      }

      return var3;
   }

   private static AnimatedTexture computeFrames(Pixels pixels, ListType frames, int h, int frameTime) {
      KeyframeChannel<Integer> index = new KeyframeChannel<>("", KeyframeFactories.INTEGER);
      int length = 0;
      if (frames != null && !frames.isEmpty()) {
         int x = 0;

         for (BaseType frame : frames) {
            int i = 0;
            int time = frameTime;
            if (frame.isNumeric()) {
               i = frame.asNumeric().intValue();
            } else if (frame.isMap()) {
               MapType map = frame.asMap();
               i = map.getInt("index", 0);
               time = map.getInt("time", frameTime);
            }

            index.insert((float)x, i);
            x += time;
         }

         length = x;
      } else {
         int c = pixels.height / h;

         for (int i = 0; i < c; i++) {
            index.insert((float)(i * frameTime), i);
         }

         length = c * frameTime;
      }

      return new AnimatedTexture(index, length);
   }

   private static AnimatedTexture computeFrames(int[] delays) {
      KeyframeChannel<Integer> index = new KeyframeChannel<>("", KeyframeFactories.INTEGER);
      int time = 0;

      for (int i = 0; i < delays.length; i++) {
         index.insert((float)toTicks(time), i);
         time += delays[i];
      }

      return new AnimatedTexture(index, Math.max(1, toTicks(time)));
   }

   private static int toTicks(int milliseconds) {
      return Math.round((float)milliseconds / 50.0F);
   }

   public AnimatedTexture(KeyframeChannel<Integer> index, int length) {
      this.index = index;
      this.length = length;
   }

   private void addFrames(Pixels strip, int w, int h) {
      int i = 0;

      for (int c = strip.height / h; i < c; i++) {
         Pixels frame = strip.createCopy(0, i * h, w, h);
         frame.rewindBuffer();
         Texture texture = Texture.textureFromPixels(frame, 9728);
         this.textures.add(texture);
         texture.setParent(this);
      }
   }

   public Texture getTexture(int tick) {
      if (this.length == 0) {
         return null;
      } else {
         KeyframeSegment<Integer> segment = this.index.find((float)(tick % this.length));
         int frame = segment == null ? 0 : segment.a.getValue();
         Texture texture = CollectionUtils.getSafe(this.textures, frame);
         return texture == null ? CollectionUtils.getSafe(this.textures, 0) : texture;
      }
   }

   public void delete() {
      for (Texture texture : this.textures) {
         texture.delete();
      }
   }
}

package mchorse.bbs_mod.ui.framework.elements.input.color;

import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.UIKeys;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.input.UITrackpad;
import mchorse.bbs_mod.utils.MathUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIColorFields extends UIElement {
   public static final int CHANNELS = 4;
   private static final IKey[] RGB_LABELS = new IKey[]{
      UIKeys.COLOR_CHANNEL_RED, UIKeys.COLOR_CHANNEL_GREEN, UIKeys.COLOR_CHANNEL_BLUE, UIKeys.COLOR_CHANNEL_ALPHA
   };
   private static final IKey[] HSV_LABELS = new IKey[]{
      UIKeys.COLOR_CHANNEL_HUE, UIKeys.COLOR_CHANNEL_SATURATION, UIKeys.COLOR_CHANNEL_VALUE, UIKeys.COLOR_CHANNEL_ALPHA
   };
   private static final float[] RGB_SCALE = new float[]{255.0F, 255.0F, 255.0F, 255.0F};
   private static final float[] HSV_SCALE = new float[]{360.0F, 100.0F, 100.0F, 100.0F};
   private final UITrackpad[] fields = new UITrackpad[4];
   private final UIColorFields.ChannelConsumer callback;
   private boolean hsv;
   private boolean alpha;
   private boolean built;

   public UIColorFields(UIColorFields.ChannelConsumer callback) {
      this.callback = callback;

      for (int i = 0; i < 4; i++) {
         int channel = i;
         UITrackpad field = new UITrackpad(value -> this.channelEdited(channel, value));
         field.h(16);
         this.fields[i] = field;
      }

      this.row(2);
      this.h(16);
   }

   public void mode(boolean hsv, boolean alpha) {
      if (!this.built || this.hsv != hsv || this.alpha != alpha) {
         this.hsv = hsv;
         this.alpha = alpha;
         this.built = true;
         this.removeAll();
         int count = alpha ? 4 : 3;

         for (int i = 0; i < count; i++) {
            UITrackpad field = this.fields[i];
            field.limit(0.0, (double)this.scale(i), true);
            field.increment(1.0);
            field.values(1.0);
            field.tooltip((hsv ? HSV_LABELS : RGB_LABELS)[i]);
            this.add(field);
         }
      }
   }

   public void update(float c0, float c1, float c2, float a) {
      this.show(0, c0);
      this.show(1, c1);
      this.show(2, c2);
      this.show(3, a);
   }

   private void show(int channel, float value) {
      UITrackpad field = this.fields[channel];
      if (!field.isFocused()) {
         field.setValue((double)Math.round(MathUtils.clamp(value, 0.0F, 1.0F) * this.scale(channel)));
      }
   }

   private void channelEdited(int channel, double value) {
      if (this.callback != null) {
         this.callback.accept(channel, (float)MathUtils.clamp(value / (double)this.scale(channel), 0.0, 1.0));
      }
   }

   private float scale(int channel) {
      return (this.hsv ? HSV_SCALE : RGB_SCALE)[channel];
   }

   @FunctionalInterface
   @Environment(EnvType.CLIENT)
   public interface ChannelConsumer {
      void accept(int var1, float var2);
   }
}

package mchorse.bbs_mod.utils.keyframes;

import mchorse.bbs_mod.data.types.MapType;

public record KeyframeLoop(String id, float start, float sourceEnd, float end) {
   public boolean isValid() {
      return this.id != null
         && !this.id.isEmpty()
         && Float.isFinite(this.start)
         && Float.isFinite(this.sourceEnd)
         && Float.isFinite(this.end)
         && this.sourceEnd > this.start
         && this.end >= this.sourceEnd
         && Float.isFinite(this.period())
         && Float.isFinite(this.end - this.start);
   }

   public float period() {
      return this.sourceEnd - this.start;
   }

   public float passes() {
      return (this.end - this.start) / this.period();
   }

   public boolean containsSource(float tick) {
      return tick >= this.start && tick <= this.sourceEnd;
   }

   public float sourceTick(float tick) {
      if (tick <= this.sourceEnd) {
         return Math.max(this.start, tick);
      } else {
         double offset = ((double)Math.min(tick, this.end) - (double)this.start) % (double)this.period();
         return offset == 0.0 ? this.sourceEnd : (float)((double)this.start + offset);
      }
   }

   public KeyframeLoop withEnd(float end) {
      return new KeyframeLoop(this.id, this.start, this.sourceEnd, Math.max(this.sourceEnd, end));
   }

   public KeyframeLoop move(float delta) {
      return new KeyframeLoop(this.id, this.start + delta, this.sourceEnd + delta, this.end + delta);
   }

   public MapType toData() {
      MapType data = new MapType();
      data.putString("id", this.id);
      data.putFloat("start", this.start);
      data.putFloat("source_end", this.sourceEnd);
      data.putFloat("end", this.end);
      return data;
   }

   public static KeyframeLoop fromData(MapType data) {
      return new KeyframeLoop(data.getString("id"), data.getFloat("start"), data.getFloat("source_end"), data.getFloat("end"));
   }
}

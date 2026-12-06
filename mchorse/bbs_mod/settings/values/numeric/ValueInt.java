package mchorse.bbs_mod.settings.values.numeric;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.settings.values.base.BaseValueNumber;
import mchorse.bbs_mod.utils.MathUtils;
import mchorse.bbs_mod.utils.keyframes.factories.KeyframeFactories;

public class ValueInt extends BaseValueNumber<Integer> {
   private ValueInt.Subtype subtype = ValueInt.Subtype.INTEGER;
   private List<IKey> labels;

   public ValueInt(String id, Integer defaultValue) {
      this(id, defaultValue, Integer.MIN_VALUE, Integer.MAX_VALUE);
   }

   public ValueInt(String id, Integer defaultValue, Integer min, Integer max) {
      super(id, KeyframeFactories.INTEGER, defaultValue, min, max);
   }

   protected Integer clamp(Integer value) {
      return MathUtils.clamp(value, this.min, this.max);
   }

   @Override
   public void fromData(BaseType data) {
      super.fromData(data);
      if (this.subtype == ValueInt.Subtype.COLOR) {
         this.value = this.value & 16777215;
      }
   }

   public ValueInt.Subtype getSubtype() {
      return this.subtype;
   }

   public List<IKey> getLabels() {
      return this.labels;
   }

   public ValueInt slider() {
      super.slider();
      return this;
   }

   public ValueInt slider(double step) {
      super.slider(step);
      return this;
   }

   public ValueInt subtype(ValueInt.Subtype subtype) {
      this.subtype = subtype;
      return this;
   }

   public ValueInt color() {
      return this.subtype(ValueInt.Subtype.COLOR);
   }

   public ValueInt colorAlpha() {
      return this.subtype(ValueInt.Subtype.COLOR_ALPHA);
   }

   public ValueInt modes(IKey... labels) {
      this.labels = new ArrayList<>();
      Collections.addAll(this.labels, labels);
      return this.subtype(ValueInt.Subtype.MODES);
   }

   @Override
   public String toString() {
      return this.subtype != ValueInt.Subtype.COLOR && this.subtype != ValueInt.Subtype.COLOR_ALPHA
         ? Integer.toString(this.value)
         : "#" + Integer.toHexString(this.value);
   }

   @Override
   public void setNumber(double value) {
      this.set(Integer.valueOf((int)Math.round(value)));
   }

   public static enum Subtype {
      INTEGER,
      COLOR,
      COLOR_ALPHA,
      MODES;
   }
}

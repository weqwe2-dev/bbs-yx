package mchorse.bbs_mod.forms.forms.utils;

import mchorse.bbs_mod.settings.values.core.ValueColor;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.utils.colors.Color;

public class FormMaterial extends ValueGroup {
   public final ValueColor color = new ValueColor("color", Color.white());
   public final ValueColor overlayColor = new ValueColor("color_overlay", new Color(1.0F, 1.0F, 1.0F, 0.0F));
   public final ValueFloat lighting = new ValueFloat("lighting", 1.0F);
   public final ValueBoolean visible = new ValueBoolean("visible", true);
   public final ValueInt culling = new ValueInt("culling", 0);
   public final ValueFloat smoothness = new ValueFloat("smoothness", 0.0F);
   public final ValueFloat metallic = new ValueFloat("metallic", 0.0F);
   public final ValueFloat sss = new ValueFloat("sss", 0.0F);
   public final ValueFloat pixelEmission = new ValueFloat("pixel_emission", 0.0F);
   public final ValueFloat relief = new ValueFloat("relief", 0.0F);
   public static final int CULLING_MODEL = 0;
   public static final int CULLING_ON = 1;
   public static final int CULLING_OFF = 2;

   public FormMaterial(String id) {
      super(id);
      this.color.invisible();
      this.overlayColor.invisible();
      this.lighting.invisible();
      this.culling.invisible();
      this.visible.invisible();
      this.smoothness.invisible();
      this.metallic.invisible();
      this.sss.invisible();
      this.pixelEmission.invisible();
      this.relief.invisible();
      this.add(this.color);
      this.add(this.overlayColor);
      this.add(this.lighting);
      this.add(this.culling);
      this.add(this.visible);
      this.add(this.smoothness);
      this.add(this.metallic);
      this.add(this.sss);
      this.add(this.pixelEmission);
      this.add(this.relief);
   }

   public boolean hasPbr() {
      return this.smoothness.get() > 0.0F || this.metallic.get() > 0.0F || this.sss.get() > 0.0F || this.pixelEmission.get() > 0.0F || this.relief.get() > 0.0F;
   }

   public String getPbrKey() {
      return "pbr"
         + Math.round(this.smoothness.get() * 255.0F)
         + "_"
         + Math.round(this.metallic.get() * 255.0F)
         + "_"
         + Math.round(this.sss.get() * 255.0F)
         + "_"
         + Math.round(this.pixelEmission.get() * 255.0F)
         + "_"
         + Math.round(this.relief.get() * 255.0F);
   }
}

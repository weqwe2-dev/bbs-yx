package mchorse.bbs_mod.cubic.chains;

import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.utils.interps.IInterp;

public abstract class ChainControl<C extends ChainControl<C>> implements IMapSerializable {
   public abstract void identity();

   public abstract C copy();

   public abstract void copy(C var1);

   public abstract boolean isDefault();

   public abstract void lerp(C var1, C var2, C var3, C var4, IInterp var5, float var6);

   public abstract void autoLerp(C var1, C var2, C var3, C var4, float var5, float var6, float var7, float var8, boolean var9, float var10);
}

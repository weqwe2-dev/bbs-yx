package mchorse.bbs_mod.ui.framework.elements.input.text.highlighting;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextLineNumber {
   public String line;
   public int x;
   public int y;
   public boolean render;

   public void set(String line, int x, int y) {
      this.line = line;
      this.x = x;
      this.y = y;
      this.render = true;
   }
}

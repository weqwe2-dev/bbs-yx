package mchorse.bbs_mod.ui.framework.elements.input.text.highlighting;

import mchorse.bbs_mod.data.IMapSerializable;
import mchorse.bbs_mod.data.types.MapType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SyntaxStyle implements IMapSerializable {
   public String title;
   public boolean shadow;
   public int primary;
   public int secondary;
   public int identifier;
   public int special;
   public int strings;
   public int comments;
   public int numbers;
   public int other;
   public int lineNumbers;
   public int background;

   public SyntaxStyle() {
      this.title = "Monokai";
      this.shadow = true;
      this.primary = 16327794;
      this.secondary = 6805743;
      this.identifier = 10936875;
      this.special = 16619042;
      this.strings = 15194996;
      this.comments = 7630941;
      this.numbers = 11305215;
      this.other = 16777215;
      this.lineNumbers = 9474443;
      this.background = 2631971;
   }

   public SyntaxStyle(MapType data) {
      this.fromData(data);
   }

   @Override
   public void toData(MapType data) {
      data.putString("title", this.title);
      data.putBool("shadow", this.shadow);
      data.putInt("primary", this.primary);
      data.putInt("secondary", this.secondary);
      data.putInt("identifier", this.identifier);
      data.putInt("special", this.special);
      data.putInt("strings", this.strings);
      data.putInt("comments", this.comments);
      data.putInt("numbers", this.numbers);
      data.putInt("other", this.other);
      data.putInt("lineNumbers", this.lineNumbers);
      data.putInt("background", this.background);
   }

   public void fromData(MapType data) {
      this.title = data.getString("title");
      this.shadow = data.getBool("shadow");
      this.primary = data.getInt("primary");
      this.secondary = data.getInt("secondary");
      this.identifier = data.getInt("identifier");
      this.special = data.getInt("special");
      this.strings = data.getInt("strings");
      this.comments = data.getInt("comments");
      this.numbers = data.getInt("numbers");
      this.other = data.getInt("other");
      this.lineNumbers = data.getInt("lineNumbers");
      this.background = data.getInt("background");
   }
}

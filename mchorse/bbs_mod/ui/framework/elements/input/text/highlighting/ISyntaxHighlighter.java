package mchorse.bbs_mod.ui.framework.elements.input.text.highlighting;

import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ISyntaxHighlighter {
   SyntaxStyle getStyle();

   void setStyle(SyntaxStyle var1);

   List<TextSegment> parse(FontRenderer var1, List<HighlightedTextLine> var2, String var3, int var4);
}

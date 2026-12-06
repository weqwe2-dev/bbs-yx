package mchorse.bbs_mod.ui.framework.elements.input.text.highlighting;

import java.util.Arrays;
import java.util.HashSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JSSyntaxHighlighter extends BaseSyntaxHighlighter {
   public JSSyntaxHighlighter() {
      this.primaryKeywords = new HashSet<>(
         Arrays.asList(
            "break",
            "continue",
            "switch",
            "case",
            "default",
            "try",
            "catch",
            "delete",
            "do",
            "while",
            "else",
            "finally",
            "if",
            "else",
            "for",
            "each",
            "in",
            "instanceof",
            "new",
            "throw",
            "typeof",
            "with",
            "yield",
            "return"
         )
      );
      this.secondaryKeywords = new HashSet<>(Arrays.asList("const", "function", "var", "let", "prototype", "Math", "JSON", "bbs"));
      this.special = new HashSet<>(Arrays.asList("this", "arguments"));
      this.typeKeyswords = new HashSet<>(Arrays.asList("true", "false", "null", "undefined"));
   }
}

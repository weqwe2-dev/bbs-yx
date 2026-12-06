package mchorse.bbs_mod.ui.particles.utils;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import mchorse.bbs_mod.BBSSettings;
import mchorse.bbs_mod.math.molang.expressions.MolangExpression;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIClickable;
import mchorse.bbs_mod.ui.framework.elements.input.text.highlighting.TextSegment;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import mchorse.bbs_mod.ui.utils.icons.Icon;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.utils.colors.Colors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UIMolangExpression extends UIClickable<UIMolangExpression> {
   private static final int BAR_WIDTH_PX = 1;
   private static final int BAR_INSET_PX = 1;
   private static final int CODE_GAP_PX = 4;
   private static final MolangSyntaxHighlighter HIGHLIGHTER = new MolangSyntaxHighlighter();
   public Icon icon = Icons.CODE;
   public Supplier<MolangExpression> expression;
   public int barColor;
   private String cachedCode;
   private List<TextSegment> cachedSegments;

   public UIMolangExpression(Supplier<MolangExpression> expression, Consumer<UIMolangExpression> callback) {
      super(callback);
      this.expression = expression;
      this.h(16);
   }

   public UIMolangExpression icon(Icon icon) {
      this.icon = icon;
      return this;
   }

   public UIMolangExpression barColor(int color) {
      this.barColor = color | 0xFF000000;
      return this;
   }

   protected UIMolangExpression get() {
      return this;
   }

   @Override
   protected void renderSkin(UIContext context) {
      this.area.render(context.batcher, this.hover ? BBSSettings.chromeSurface() : BBSSettings.deepSurface());
      int gutter = this.area.h;
      int barX = this.area.x + gutter + 2;
      int bar = this.barColor == 0 ? BBSSettings.primaryColor(-16777216) : this.barColor;
      context.batcher.box((float)this.area.x, (float)this.area.y, (float)this.area.ex(), (float)this.area.ey(), Colors.setA(-1, 0.1F));
      context.batcher.box((float)barX, (float)(this.area.y + 1), (float)(barX + 1), (float)(this.area.ey() - 1), bar);
      context.batcher.icon(this.icon, this.hover ? -3355444 : -1, (float)(this.area.x + gutter / 2), (float)this.area.my(), 0.5F, 0.5F);
      MolangExpression expression = this.expression == null ? null : this.expression.get();
      String code = expression == null ? "" : expression.toString();
      FontRenderer font = context.batcher.getFont();
      int textX = barX + 1 + 4;
      this.renderCode(context, font, this.segments(code, font), textX);
      this.renderLockedArea(context);
   }

   private List<TextSegment> segments(String code, FontRenderer font) {
      if (!code.equals(this.cachedCode)) {
         this.cachedCode = code;
         this.cachedSegments = HIGHLIGHTER.parse(font, Collections.emptyList(), code, 0);

         for (TextSegment segment : this.cachedSegments) {
            segment.width = font.getWidth(segment.text);
         }
      }

      return this.cachedSegments;
   }

   private void renderCode(UIContext context, FontRenderer font, List<TextSegment> segments, int textX) {
      boolean shadow = HIGHLIGHTER.getStyle().shadow;
      int maxX = this.area.ex() - 4;
      int y = this.area.my(font.getHeight());
      int x = textX;

      for (TextSegment segment : segments) {
         if (x >= maxX) {
            break;
         }

         int color = segment.color | 0xFF000000;
         if (x + segment.width > maxX) {
            context.batcher.text(font.limitToWidth(segment.text, maxX - x), (float)x, (float)y, color, shadow);
            break;
         }

         context.batcher.text(segment.text, (float)x, (float)y, color, shadow);
         x += segment.width;
      }
   }
}

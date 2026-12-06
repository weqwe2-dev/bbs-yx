package mchorse.bbs_mod.ui.framework.elements.input.text.highlighting;

import java.util.ArrayList;
import java.util.List;
import mchorse.bbs_mod.ui.framework.elements.input.text.utils.TextLine;
import mchorse.bbs_mod.ui.framework.elements.utils.FontRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class HighlightedTextLine extends TextLine {
   public List<TextSegment> segments;
   public List<List<TextSegment>> wrappedSegments;

   public HighlightedTextLine(String text) {
      super(text);
   }

   public void resetSegments() {
      this.segments = null;
      this.wrappedSegments = null;
   }

   public void setSegments(List<TextSegment> segments) {
      this.segments = segments;
   }

   @Override
   public void resetWrapping() {
      super.resetWrapping();
      this.wrappedSegments = null;
   }

   @Override
   public void calculateWrappedLines(FontRenderer font, int w) {
      Object wrappedLines = this.wrappedLines;
      super.calculateWrappedLines(font, w);
      if (wrappedLines != this.wrappedLines) {
         this.resetSegments();
      }
   }

   public void calculateWrappedSegments(FontRenderer font) {
      if (this.wrappedLines == null) {
         this.wrappedSegments = null;
      } else {
         List<TextSegment> segments = new ArrayList<>();
         int w = 0;
         int i = 0;
         String line = this.wrappedLines.get(i);
         this.wrappedSegments = new ArrayList<>();

         for (TextSegment segment : this.segments) {
            int sw = segment.text.length();

            for (int total = w + sw; total > line.length(); total = w + sw) {
               int endIndex = line.length() - w;
               TextSegment cutOff = new TextSegment(segment.text.substring(0, endIndex), segment.color, segment.width);
               TextSegment remainder = new TextSegment(segment.text.substring(endIndex), segment.color, segment.width);
               if (!cutOff.text.isEmpty()) {
                  cutOff.width = font.getWidth(cutOff.text);
                  segments.add(cutOff);
               }

               this.wrappedSegments.add(segments);
               segments = new ArrayList<>();
               segment = remainder;
               remainder.width = font.getWidth(remainder.text);
               sw = remainder.text.length();
               w = 0;
               if (++i >= this.wrappedLines.size()) {
                  break;
               }

               line = this.wrappedLines.get(i);
               if (remainder.text.isEmpty()) {
                  break;
               }
            }

            w += sw;
            segments.add(segment);
         }

         if (!segments.isEmpty()) {
            this.wrappedSegments.add(segments);
         }
      }
   }
}

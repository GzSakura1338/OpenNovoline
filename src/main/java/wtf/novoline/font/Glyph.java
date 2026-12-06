package wtf.novoline.font;

import cc.novoline.synthetic.GlyphAccess;

public class Glyph {
   private int height;
   private int width;
   private int y;
   private int x;

   public static int xOf(Glyph glyph) {
      return glyph.x;
   }

   public static int setX(Glyph glyph, int n) {
      return glyph.x = n;
   }

   public static int heightOf(Glyph glyph) {
      return glyph.height;
   }

   public static int widthOf(Glyph glyph) {
      return glyph.width;
   }

   public Glyph(GlyphAccess glyphAccess) {
      this();
   }

   public static int setHeight(Glyph glyph, int n) {
      return glyph.height = n;
   }

   public static int setY(Glyph glyph, int n) {
      return glyph.y = n;
   }

   public static int setWidth(Glyph glyph, int n) {
      return glyph.width = n;
   }

   private Glyph() {
   }

   public static int yOf(Glyph glyph) {
      return glyph.y;
   }
}

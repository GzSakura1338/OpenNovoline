package wtf.novoline.font;

import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import java.awt.Font;

public final class SizedFontFamily extends Int2ObjectAVLTreeMap<CustomFontRenderer> implements FontFamily {
   private final FontType fontType;
   private final Font font;

   @Override
   public FontType getType() {
      return this.fontType;
   }

   public static FontFamily create(FontType fontType, Font font) {
      return new SizedFontFamily(fontType, font);
   }

   @Override
   public CustomFontRenderer ofSize(int n) {
      return this.computeIfAbsent(n, n2 -> TrueTypeFontRenderer.create(this.font.deriveFont(0, n), true, true));
   }

   private SizedFontFamily(FontType fontType, Font font) {
      this.fontType = fontType;
      this.font = font;
   }
}

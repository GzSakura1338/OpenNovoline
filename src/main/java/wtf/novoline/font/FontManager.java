package wtf.novoline.font;


@FunctionalInterface
public interface FontManager {
   FontFamily getFamily(FontType fontType);

   default CustomFontRenderer getFont(FontType fontType, int n) {
      return this.getFamily(fontType).ofSize(n);
   }
}

package wtf.novoline.font;


public final class CachedFontManager implements FontManager {
   private final FontFamilyCache families = new FontFamilyCache(null);

   public static FontManager create() {
      return new CachedFontManager();
   }

   private CachedFontManager() {
   }

   @Override
   public FontFamily getFamily(FontType fontType) {
      return FontFamilyCache.getOrLoad(this.families, fontType);
   }
}

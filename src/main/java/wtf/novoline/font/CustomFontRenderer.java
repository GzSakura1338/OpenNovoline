package wtf.novoline.font;

public interface CustomFontRenderer {
   int getHeight();

   default String trimToWidth(CharSequence charSequence, int n) {
      return this.trimToWidth(charSequence, n, false);
   }

   default void drawCenteredString(CharSequence charSequence, double d, double d2, int n, boolean flag, boolean flag2) {
      this.drawString(charSequence, d - this.getStringWidth(charSequence) / 2.0F, d2, n, flag, flag2);
   }

   default void drawCenteredOutlinedString(CharSequence charSequence, double d, double d2, int n, float f) {
      this.drawOutlinedString(charSequence, d - this.getStringWidth(charSequence) / 2.0F, d2, n, f, false);
   }

   void drawString(CharSequence charSequence, double d, double d2, int n, boolean flag, boolean flag2);

   double getCharWidth(char c);

   double getExactHeight();

   void drawOutlinedString(CharSequence charSequence, double d, double d2, int n, float f, boolean flag);

   boolean hasFractionalMetrics();

   boolean isAntiAliased();

   String getFontFamily();

   default void drawCenteredString(CharSequence charSequence, double d, double d2, int n, boolean flag) {
      this.drawString(charSequence, d - this.getStringWidth(charSequence) / 2.0F, d2, n, flag, false);
   }

   default void drawString(CharSequence charSequence, float f, float f2, int n) {
      this.drawString(charSequence, (double)f, (double)f2, n, false, false);
   }

   default void drawString(CharSequence charSequence, double d, double d2, int n) {
      this.drawString(charSequence, d, d2, n, false, false);
   }

   void drawString(CharSequence charSequence, double d, double d2, int n, boolean flag);

   String trimToWidth(CharSequence charSequence, int n, boolean flag);

   default void drawCenteredOutlinedString(CharSequence charSequence, double d, double d2, int n, float f, boolean flag) {
      this.drawOutlinedString(charSequence, d - this.getStringWidth(charSequence) / 2.0F, d2, n, f, flag);
   }

   default void drawCenteredString(CharSequence charSequence, float f, float f2, int n, boolean flag, boolean flag2) {
      this.drawString(charSequence, (double)(f - this.getStringWidth(charSequence) / 2.0F), (double)f2, n, flag, flag2);
   }

   int getStringWidth(CharSequence charSequence);

   default void drawCenteredString(CharSequence charSequence, float f, float f2, int n, boolean flag) {
      this.drawString(charSequence, (double)(f - this.getStringWidth(charSequence) / 2.0F), (double)f2, n, flag, false);
   }

   void drawOutlinedString(CharSequence charSequence, double d, double d2, int n, float f);
}

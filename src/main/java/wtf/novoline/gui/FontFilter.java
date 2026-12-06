package wtf.novoline.gui;

public enum FontFilter {
   ALL("All"),
   FAVORITE("Favorites");

   private final String text;

   public String getText() {
      return this.text;
   }

   private FontFilter(String text) {
      this.text = text;
   }
}

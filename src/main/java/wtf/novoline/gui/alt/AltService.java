package wtf.novoline.gui.alt;

public enum AltService {
   MOJANG("https://authserver.mojang.com/", "https://sessionserver.mojang.com/"),
   THEALTENING("http://authserver.thealtening.com/", "http://sessionserver.thealtening.com/");

   private final String text;
   private final String text2;

   public String getText() {
      return this.text2;
   }

   public String getText2() {
      return this.text;
   }

   private AltService(String text, String text2) {
      this.text = text;
      this.text2 = text2;
   }
}

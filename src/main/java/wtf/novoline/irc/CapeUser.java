package wtf.novoline.irc;

public class CapeUser {
   private int capeId;
   private String playerName;
   private String text2;

   public static CapeUser create() {
      return new CapeUser();
   }

   public CapeUser playerName(String string) {
      this.playerName = string;
      return this;
   }

   public CapeUser capeId(int n) {
      this.capeId = n;
      return this;
   }

   public String getPlayerName() {
      return this.playerName;
   }

   public String getText2() {
      return this.text2;
   }

   public int getCapeId() {
      return this.capeId;
   }

   public CapeUser computeCapeUser2(String string) {
      this.text2 = string;
      return this;
   }
}

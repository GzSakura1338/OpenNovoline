package cc.novoline.misc;

public class Helper70 {
   private long longValue;
   private String text;

   public String getText() {
      return this.text;
   }

   public static String createText(Helper70 helper70) {
      return helper70.text;
   }

   public long getNumber() {
      return this.longValue;
   }

   public Helper70(String text, long longValue) {
      this.text = text;
      this.longValue = longValue;
   }
}

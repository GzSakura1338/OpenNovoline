package ninja.leaping.configurate;

public enum ValueType {
   SCALAR,
   MAP,
   LIST,
   NULL;

   private static String[] textArray;

   public static void handleTextArray(String[] stringArray) {
      textArray = stringArray;
   }

   public static String[] createTextArray() {
      return textArray;
   }

   public boolean canHaveChildren() {
      String[] stringArray = createTextArray();
      return this == MAP || this == LIST;
   }

   static {
      String[] stringArray = new String[3];
      handleTextArray(stringArray);
   }
}

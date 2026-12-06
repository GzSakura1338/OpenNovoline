package wtf.novoline.enums;

public class ViaRelease {
   private final String date;
   private final String name;
   private final String description;

   public ViaRelease(String name, String description, String date) {
      this.name = name;
      this.description = description;
      this.date = date;
   }

   public String getName() {
      return this.name;
   }

   public String getDate() {
      return this.date;
   }

   public String getDescription() {
      return this.description;
   }
}

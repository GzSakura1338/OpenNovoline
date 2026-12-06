package wtf.novoline.event;

public class OpenContainerEvent implements Event {
   public String guiId;

   public OpenContainerEvent(String guiId) {
      this.guiId = guiId;
   }

   public String getGuiId() {
      return this.guiId;
   }
}
